package com.example.tools

import android.util.Log
import com.example.utils.StorageHelper
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.zip.DataFormatException
import java.util.zip.Deflater
import java.util.zip.Inflater
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

/**
 * Streaming Unreal Engine PAK reader & writer (magic 0x5A6F12E1, zlib compression).
 *
 * Key guarantees:
 * - Uses RandomAccessFile for bounded, streaming reads on large PAK archives (no full-file readBytes).
 * - Validates footer length (44 bytes), indexOffset/indexSize overflow, entry/block counts, and FString lengths.
 * - Enforces canonical path traversal protection (canonicalPath.startsWith).
 * - Writes repacked archives atomically via a sibling temp file + rename and prevents overwriting the source PAK.
 * - Always releases native Deflater/Inflater handles inside try/finally and rethrows CancellationException.
 */
object PakTool {
    const val PAK_MAGIC: Int = 0x5A6F12E1
    const val PAK_VERSION_DEFAULT: Int = 4
    private const val FOOTER_SIZE: Long = 44L
    private const val MAX_FOOTER_SCAN: Long = 256L
    private const val MAX_INDEX_BYTES: Long = 128L * 1024L * 1024L // 128 MB sanity cap
    private const val MAX_ENTRY_COUNT: Int = 1_000_000
    private const val MAX_BLOCK_COUNT: Int = 200_000
    private const val MAX_FSTRING_BYTES: Int = 16 * 1024
    private const val COMPRESS_NONE: Int = 0
    private const val COMPRESS_ZLIB: Int = 1
    private const val INLINE_HEADER_SIZE: Long = 53L
    private const val IO_BUFFER_SIZE: Int = 16 * 1024
    private const val TAG = "PakTool"

    data class PakEntry(
        val name: String,
        val pos: Long,
        val compSize: Long,
        val uncompSize: Long,
        val compMethod: Int,
        val sha1: ByteArray,
        val blocks: List<Pair<Long, Long>>,
        val encrypted: Boolean,
        val compBlockSize: Int,
    )

    data class PakFooter(
        val version: Int,
        val indexOffset: Long,
        val indexSize: Long,
    )

    data class PakIndex(
        val mountPoint: String,
        val entries: List<PakEntry>,
    )

    fun unpackPakFiles(
        files: List<File>,
        outputRootDir: File,
        options: PakUnpackOptions,
    ): Flow<TaskProgress> = flow {
        val startedNs = System.nanoTime()
        val logs = StringBuilder()
        var totalExtracted = 0
        var nonEmptyExtracted = 0
        var emptyLegitEntries = 0
        var failedEntries = 0
        var luaBytecodeCount = 0
        var luaSourceCount = 0
        var invalidLuaCount = 0
        val totalScale = (files.size.coerceAtLeast(1)) * 100

        fun log(line: String) {
            if (logs.isNotEmpty()) logs.append('\n')
            logs.append(line)
        }

        try {
            if (files.isEmpty()) {
                throw IllegalArgumentException("No .pak files selected")
            }
            StorageHelper.ensureDirectory(outputRootDir).getOrThrow()

            files.forEachIndexed { fileIdx, pakFile ->
                if (!pakFile.isFile || !pakFile.canRead()) {
                    throw IOException("Cannot read PAK archive: ${pakFile.absolutePath}")
                }
                val baseName = pakFile.nameWithoutExtension
                val targetDir = File(outputRootDir, baseName)
                StorageHelper.ensureDirectory(targetDir).getOrThrow()

                log("[PAK] Opening ${pakFile.name} (${pakFile.length()} B)")
                emit(
                    TaskProgress(
                        current = fileIdx * 100,
                        total = totalScale,
                        stage = "Reading archive",
                        fileName = pakFile.name,
                        logLine = "[PAK] Opening ${pakFile.name}",
                        elapsedSeconds = elapsed(startedNs),
                    )
                )

                RandomAccessFile(pakFile, "r").use { raf ->
                    val footer = findFooter(raf)
                    val index = parseIndex(raf, footer.indexOffset, footer.indexSize)
                    log("[PAK] Version=${footer.version}, Mount='${index.mountPoint}', Entries=${index.entries.size}")

                    val filtered = if (options.luaOnly) {
                        index.entries.filter { it.name.lowercase().endsWith(".lua") }
                    } else {
                        index.entries
                    }

                    filtered.forEachIndexed { entryIdx, entry ->
                        val normalized = entry.name.replace('\\', '/').trimStart('/')
                        if (normalized.isEmpty()) {
                            log("[SKIP] Empty entry name")
                            return@forEachIndexed
                        }
                        val outFile = File(targetDir, normalized)
                        if (!StorageHelper.isSafeChildPath(targetDir, outFile)) {
                            log("[SKIP] Unsafe path traversal entry: ${entry.name}")
                            return@forEachIndexed
                        }
                        val parent = outFile.parentFile
                        if (parent == null) {
                            failedEntries++
                            log("[FAIL] ${entry.name}: Entry has no parent directory")
                            return@forEachIndexed
                        }

                        // Extract entry via streaming temp file -> strict size/header verification -> atomic replace.
                        val tempOut = File(parent, ".${outFile.name}.${System.nanoTime()}.tmp")
                        try {
                            StorageHelper.ensureDirectory(parent).getOrThrow()
                            val writtenBytes = BufferedOutputStream(FileOutputStream(tempOut, false), IO_BUFFER_SIZE).use { bos ->
                                val bytes = extractEntryToStream(raf, entry, bos)
                                bos.flush()
                                bytes
                            }

                            if (writtenBytes != entry.uncompSize) {
                                throw IOException(
                                    "Size mismatch: extracted $writtenBytes B, expected ${entry.uncompSize} B"
                                )
                            }
                            if (entry.uncompSize > 0L && tempOut.length() == 0L) {
                                throw IOException("Extracted file is unexpectedly empty (expected ${entry.uncompSize} B)")
                            }

                            if (outFile.exists() && !StorageHelper.safeDelete(outFile)) {
                                throw IOException("Cannot replace output file: ${outFile.absolutePath}")
                            }
                            if (!tempOut.renameTo(outFile)) {
                                tempOut.copyTo(outFile, overwrite = true)
                                StorageHelper.safeDelete(tempOut)
                            }

                            totalExtracted++
                            if (outFile.length() > 0L) {
                                nonEmptyExtracted++
                            } else {
                                emptyLegitEntries++
                                log("[WARN] ${entry.name}: Legitimate 0-byte archive entry")
                            }

                            // Verify extracted Lua content headers honestly (never rename or fake files).
                            if (normalized.lowercase().endsWith(".lua") && outFile.length() > 0L) {
                                val sniff = LuaBytecodeParser.sniffFileHeader(outFile)
                                when {
                                    sniff.isLuaBytecode -> {
                                        luaBytecodeCount++
                                        if (options.decompileLua) {
                                            val decompTarget = File(parent, "${outFile.nameWithoutExtension}.decompiled.lua")
                                            try {
                                                val outcome = LuaTool.decompileSingleFile(outFile, decompTarget, options.tolerant)
                                                log("[LUA] ${decompTarget.name}: ${outcome.summary}")
                                            } catch (ce: CancellationException) {
                                                throw ce
                                            } catch (e: Exception) {
                                                log("[WARN] Lua decompile skipped for ${outFile.name}: ${e.message}")
                                            }
                                        }
                                    }
                                    sniff.isLuaJit -> {
                                        invalidLuaCount++
                                        log("[WARN] ${entry.name}: LuaJIT bytecode detected (${outFile.length()} B); not Lua 5.1-5.4")
                                    }
                                    sniff.isBinaryNonLua -> {
                                        invalidLuaCount++
                                        log("[WARN] ${entry.name}: binary/non-Lua data (${outFile.length()} B) — verify encryption/compression")
                                    }
                                    else -> luaSourceCount++
                                }
                            }
                        } catch (ce: CancellationException) {
                            StorageHelper.safeDelete(tempOut)
                            throw ce
                        } catch (oom: OutOfMemoryError) {
                            StorageHelper.safeDelete(tempOut)
                            throw oom
                        } catch (e: Exception) {
                            StorageHelper.safeDelete(tempOut)
                            failedEntries++
                            log("[FAIL] ${entry.name}: ${e.message ?: e.javaClass.simpleName}")
                        }

                        if (entryIdx == filtered.lastIndex || entryIdx % 10 == 0) {
                            val pct = ((entryIdx + 1) * 100) / filtered.size.coerceAtLeast(1)
                            emit(
                                TaskProgress(
                                    current = fileIdx * 100 + pct.coerceIn(0, 100),
                                    total = totalScale,
                                    stage = "Unpacking ${entryIdx + 1}/${filtered.size}",
                                    fileName = normalized,
                                    elapsedSeconds = elapsed(startedNs),
                                )
                            )
                        }
                    }
                }
            }

            log(
                "[STATS] nonEmpty=$nonEmptyExtracted, empty=$emptyLegitEntries, failed=$failedEntries, " +
                    "luaBytecode=$luaBytecodeCount, luaSource=$luaSourceCount, invalidLua=$invalidLuaCount"
            )
            val ok = nonEmptyExtracted > 0
            val message = if (ok) {
                buildString {
                    append("Unpacked ").append(nonEmptyExtracted).append(" file(s)")
                    if (failedEntries > 0) append(" ($failedEntries failed)")
                    if (emptyLegitEntries > 0) append(" ($emptyLegitEntries empty)")
                    append(" to ").append(outputRootDir.absolutePath)
                }
            } else {
                "Failed to extract valid non-empty files (0 extracted, $emptyLegitEntries empty, $failedEntries failed)"
            }
            log(if (ok) "[DONE] $message" else "[ERROR] $message")
            emit(
                TaskProgress(
                    current = totalScale,
                    total = totalScale,
                    stage = if (ok) "Done" else "Error",
                    fileName = "",
                    elapsedSeconds = elapsed(startedNs),
                    result = ToolJsonResult(
                        ok = ok,
                        count = nonEmptyExtracted,
                        log = logs.toString(),
                        message = message,
                    ),
                )
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (oom: OutOfMemoryError) {
            Log.e(TAG, "Out of memory unpacking PAK", oom)
            log("[ERROR] OutOfMemoryError: ${oom.message ?: "Insufficient memory"}")
            emitError(logs.toString(), nonEmptyExtracted, "Out of memory while unpacking PAK", elapsed(startedNs))?.let { emit(it) }
        } catch (e: SecurityException) {
            Log.e(TAG, "Permission error unpacking PAK", e)
            log("[ERROR] SecurityException: ${e.message}")
            emitError(logs.toString(), nonEmptyExtracted, e.message ?: "Storage permission denied", elapsed(startedNs))?.let { emit(it) }
        } catch (e: Exception) {
            Log.e(TAG, "Unpack failed", e)
            log("[ERROR] ${e.message ?: e.javaClass.simpleName}")
            emitError(logs.toString(), nonEmptyExtracted, e.message ?: "PAK unpack failed", elapsed(startedNs))?.let { emit(it) }
        }
    }.flowOn(Dispatchers.IO)

    fun repackPakFiles(
        originalPaks: List<File>,
        editedDir: File,
        outputDir: File,
        indexCsvFile: File?,
        mode: PakCustomMode,
        explicitOutputFile: File? = null,
    ): Flow<TaskProgress> = flow {
        val startedNs = System.nanoTime()
        val logs = StringBuilder()
        var packedArchives = 0

        fun log(line: String) {
            if (logs.isNotEmpty()) logs.append('\n')
            logs.append(line)
        }

        try {
            if (!editedDir.isDirectory || !editedDir.canRead()) {
                throw IOException("EDITTED directory is missing or unreadable: ${editedDir.absolutePath}")
            }
            StorageHelper.ensureDirectory(outputDir).getOrThrow()

            val csvMap = if (mode == PakCustomMode.INDEX) {
                if (indexCsvFile == null || !indexCsvFile.isFile || !indexCsvFile.canRead()) {
                    throw IOException("index.csv is missing or unreadable for INDEX mode")
                }
                log("[INDEX] Loading ${indexCsvFile.name}")
                loadIndexCsv(indexCsvFile)
            } else {
                emptyMap()
            }

            val targets = if (originalPaks.isNotEmpty()) originalPaks else listOf<File?>(null)
            val totalScale = targets.size * 100

            targets.forEachIndexed { idx, originalPak ->
                val outFile = if (explicitOutputFile != null && targets.size == 1) {
                    explicitOutputFile
                } else {
                    File(outputDir, originalPak?.name ?: "repacked_open.pak")
                }
                emit(
                    TaskProgress(
                        current = idx * 100,
                        total = totalScale,
                        stage = "Repacking ${idx + 1}/${targets.size}",
                        fileName = outFile.name,
                        logLine = "[PAK] Building ${outFile.name}",
                        elapsedSeconds = elapsed(startedNs),
                    )
                )

                val entryCount = buildPakArchive(
                    originalPak = originalPak,
                    editedDir = editedDir,
                    outputPak = outFile,
                    csvMap = csvMap,
                    mode = mode,
                    log = ::log,
                )
                packedArchives++
                log("[DONE] ${outFile.name} ($entryCount entries)")
                emit(
                    TaskProgress(
                        current = (idx + 1) * 100,
                        total = totalScale,
                        stage = "Packed ${idx + 1}/${targets.size}",
                        fileName = outFile.name,
                        elapsedSeconds = elapsed(startedNs),
                    )
                )
            }

            val message = "Repacked $packedArchives PAK archive(s) into ${outputDir.absolutePath}"
            emit(
                TaskProgress(
                    current = totalScale,
                    total = totalScale,
                    stage = "Done",
                    fileName = "",
                    elapsedSeconds = elapsed(startedNs),
                    result = ToolJsonResult(ok = true, count = packedArchives, log = logs.toString(), message = message),
                )
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (oom: OutOfMemoryError) {
            Log.e(TAG, "Out of memory repacking PAK", oom)
            log("[ERROR] OutOfMemoryError: ${oom.message ?: "Insufficient memory"}")
            emitError(logs.toString(), packedArchives, "Out of memory while repacking PAK", elapsed(startedNs))?.let { emit(it) }
        } catch (e: SecurityException) {
            Log.e(TAG, "Permission error repacking PAK", e)
            log("[ERROR] SecurityException: ${e.message}")
            emitError(logs.toString(), packedArchives, e.message ?: "Storage permission denied", elapsed(startedNs))?.let { emit(it) }
        } catch (e: Exception) {
            Log.e(TAG, "Repack failed", e)
            log("[ERROR] ${e.message ?: e.javaClass.simpleName}")
            emitError(logs.toString(), packedArchives, e.message ?: "PAK repack failed", elapsed(startedNs))?.let { emit(it) }
        }
    }.flowOn(Dispatchers.IO)

    /**
     * Build a valid Unreal PAK archive atomically using a sibling temp file.
     * Existing entries from [originalPak] are streamed directly without buffering the whole archive in RAM.
     */
    fun buildPakArchive(
        originalPak: File?,
        editedDir: File,
        outputPak: File,
        csvMap: Map<String, String>,
        mode: PakCustomMode,
        log: (String) -> Unit,
    ): Int {
        if (originalPak != null && originalPak.canonicalFile == outputPak.canonicalFile) {
            throw IllegalArgumentException("Output PAK must not overwrite original PAK: ${outputPak.absolutePath}")
        }
        if (!editedDir.isDirectory || !editedDir.canRead()) {
            throw IOException("EDITTED directory is missing or unreadable: ${editedDir.absolutePath}")
        }

        val parent = outputPak.parentFile ?: throw IOException("Output PAK has no parent directory")
        StorageHelper.ensureDirectory(parent).getOrThrow()

        // Collect overlay files from EDITTED with collision detection in INDEX mode.
        val overlayFiles = linkedMapOf<String, File>()
        val editedBasenameSeen = HashMap<String, String>()
        editedDir.walkTopDown()
            .filter { it.isFile && it.canRead() }
            .sortedBy { it.absolutePath }
            .forEach { file ->
                var relPath = file.relativeTo(editedDir).path.replace('\\', '/')
                if (mode == PakCustomMode.INDEX) {
                    val key = file.name.lowercase()
                    val prev = editedBasenameSeen.putIfAbsent(key, relPath)
                    if (prev != null && prev != relPath) {
                        log("[WARN] Basename collision in INDEX mode: '$prev' vs '$relPath' -> using latest")
                    }
                    val mapped = csvMap[key]
                    if (mapped != null) {
                        relPath = mapped
                    }
                }
                if (relPath.startsWith("/") || relPath.split('/').any { it == ".." }) {
                    log("[SKIP] Unsafe overlay path: $relPath")
                } else {
                    overlayFiles[relPath] = file
                }
            }

        var mountPoint = "../../../"
        val origRaf = if (originalPak != null && originalPak.isFile) {
            if (!originalPak.canRead()) throw IOException("Cannot read base PAK: ${originalPak.absolutePath}")
            RandomAccessFile(originalPak, "r")
        } else {
            null
        }

        val tempPak = File(parent, ".${outputPak.name}.${System.nanoTime()}.tmp")
        try {
            origRaf.use { raf ->
                val baseEntries = linkedMapOf<String, PakEntry>()
                if (raf != null) {
                    val footer = findFooter(raf)
                    val index = parseIndex(raf, footer.indexOffset, footer.indexSize)
                    mountPoint = index.mountPoint
                    log("[PAK] Base ${originalPak!!.name}: ${index.entries.size} entries")
                    index.entries.forEach { entry -> baseEntries[entry.name] = entry }
                }

                val allKeys = (baseEntries.keys + overlayFiles.keys).toSortedSet()
                if (allKeys.isEmpty()) {
                    throw IllegalStateException("No files found to pack in EDITTED or original PAK")
                }

                log("[PAK] Packing ${allKeys.size} entry(ies) (${overlayFiles.size} from EDITTED, mode=${mode.key})")
                val indexOut = ByteArrayOutputStream()
                writeFString(indexOut, mountPoint)
                writeIntLE(indexOut, allKeys.size)

                BufferedOutputStream(FileOutputStream(tempPak, false), IO_BUFFER_SIZE * 2).use { out ->
                    var cursor = 0L
                    for (relPath in allKeys) {
                        val overlayFile = overlayFiles[relPath]
                        val rawBytes = if (overlayFile != null) {
                            overlayFile.readBytes()
                        } else {
                            val baseEntry = baseEntries.getValue(relPath)
                            val baos = ByteArrayOutputStream()
                            extractEntryToStream(raf!!, baseEntry, baos)
                            baos.toByteArray()
                        }

                        val compressed = compressZlib(rawBytes)
                        val useZlib = compressed.size < rawBytes.size
                        val body = if (useZlib) compressed else rawBytes
                        val method = if (useZlib) COMPRESS_ZLIB else COMPRESS_NONE
                        val sha1 = sha1Digest(body)
                        val entryPos = cursor

                        val hdr = ByteArrayOutputStream(53)
                        writeLongLE(hdr, 0L)
                        writeLongLE(hdr, body.size.toLong())
                        writeLongLE(hdr, rawBytes.size.toLong())
                        writeIntLE(hdr, method)
                        hdr.write(sha1)
                        hdr.write(0) // unencrypted flag
                        writeIntLE(hdr, if (useZlib) rawBytes.size else 0)
                        val hdrBytes = hdr.toByteArray()
                        out.write(hdrBytes)
                        cursor += hdrBytes.size

                        val blockStart = cursor
                        out.write(body)
                        cursor += body.size
                        val blockEnd = cursor

                        writeFString(indexOut, relPath)
                        writeLongLE(indexOut, entryPos)
                        writeLongLE(indexOut, body.size.toLong())
                        writeLongLE(indexOut, rawBytes.size.toLong())
                        writeIntLE(indexOut, method)
                        indexOut.write(sha1)
                        if (useZlib) {
                            writeIntLE(indexOut, 1)
                            writeLongLE(indexOut, blockStart)
                            writeLongLE(indexOut, blockEnd)
                        }
                        indexOut.write(0) // unencrypted flag
                        writeIntLE(indexOut, if (useZlib) rawBytes.size else 0)
                    }

                    val indexBytes = indexOut.toByteArray()
                    val indexOffset = cursor
                    out.write(indexBytes)

                    val footerOut = ByteArrayOutputStream(44)
                    writeIntLE(footerOut, PAK_MAGIC)
                    writeIntLE(footerOut, PAK_VERSION_DEFAULT)
                    writeLongLE(footerOut, indexOffset)
                    writeLongLE(footerOut, indexBytes.size.toLong())
                    footerOut.write(sha1Digest(indexBytes))
                    out.write(footerOut.toByteArray())
                    out.flush()
                }

                if (outputPak.exists() && !StorageHelper.safeDelete(outputPak)) {
                    throw IOException("Cannot replace output PAK: ${outputPak.absolutePath}")
                }
                if (!tempPak.renameTo(outputPak)) {
                    tempPak.copyTo(outputPak, overwrite = true)
                    StorageHelper.safeDelete(tempPak)
                }
                return allKeys.size
            }
        } catch (t: Throwable) {
            StorageHelper.safeDelete(tempPak)
            throw t
        }
    }

    private fun loadIndexCsv(file: File): Map<String, String> {
        val map = HashMap<String, String>()
        file.bufferedReader(Charsets.UTF_8).useLines { lines ->
            for (line in lines) {
                val rel = line.trim().replace('\\', '/').trimStart('/')
                if (rel.isEmpty()) continue
                val key = rel.substringAfterLast('/').lowercase()
                map.putIfAbsent(key, rel)
            }
        }
        return map
    }

    fun findFooter(raf: RandomAccessFile): PakFooter {
        val fileLen = raf.length()
        if (fileLen < FOOTER_SIZE) {
            throw IllegalArgumentException("File too small to be an Unreal PAK archive ($fileLen B)")
        }
        val scanLen = minOf(fileLen, MAX_FOOTER_SCAN).toInt()
        val scanStart = fileLen - scanLen
        val tail = ByteArray(scanLen)
        raf.seek(scanStart)
        raf.readFully(tail)

        val magicBytes = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(PAK_MAGIC).array()
        var relPos = -1
        for (i in scanLen - 4 downTo 0) {
            if (tail[i] == magicBytes[0] &&
                tail[i + 1] == magicBytes[1] &&
                tail[i + 2] == magicBytes[2] &&
                tail[i + 3] == magicBytes[3]
            ) {
                relPos = i
                break
            }
        }
        if (relPos == -1 || scanStart + relPos + FOOTER_SIZE > fileLen) {
            throw IllegalArgumentException("Valid PAK footer magic 0x${PAK_MAGIC.toUInt().toString(16).uppercase()} not found")
        }
        // UE4 v7+ places bEncryptedIndex (1 byte) immediately before the 4-byte magic.
        val buf = ByteBuffer.wrap(tail, relPos + 4, 20).order(ByteOrder.LITTLE_ENDIAN)
        val version = buf.int
        val indexOffset = buf.long
        val indexSize = buf.long
        if (version >= 7 && relPos >= 1 && tail[relPos - 1].toInt() == 1) {
            throw IllegalStateException("PAK index is encrypted (UE4 v$version); AES decryption key is required")
        }
        if (indexOffset < 0L || indexSize < 0L || indexSize > MAX_INDEX_BYTES || indexOffset > fileLen - indexSize) {
            throw IllegalArgumentException("Invalid PAK index bounds (offset=$indexOffset, size=$indexSize, fileLen=$fileLen)")
        }
        return PakFooter(version, indexOffset, indexSize)
    }

    fun parseIndex(raf: RandomAccessFile, indexOffset: Long, indexSize: Long): PakIndex {
        if (indexSize > Int.MAX_VALUE.toLong() || indexSize > MAX_INDEX_BYTES) {
            throw IllegalArgumentException("PAK index too large: $indexSize bytes")
        }
        val fileLen = raf.length()
        if (indexOffset < 0L || indexSize < 0L || indexOffset > fileLen - indexSize) {
            throw IllegalArgumentException("PAK index out of file bounds")
        }
        val indexBytes = ByteArray(indexSize.toInt())
        raf.seek(indexOffset)
        raf.readFully(indexBytes)

        val buf = ByteBuffer.wrap(indexBytes).order(ByteOrder.LITTLE_ENDIAN)
        val mountPoint = readFString(buf)
        if (buf.remaining() < 4) throw IllegalArgumentException("Truncated PAK index entry count")
        val count = buf.int
        if (count < 0 || count > MAX_ENTRY_COUNT) {
            throw IllegalArgumentException("Invalid PAK entry count: $count")
        }

        val entries = ArrayList<PakEntry>(count.coerceAtMost(4096))
        repeat(count) { idx ->
            val name = readFString(buf).replace('\\', '/').trimStart('/')
            if (buf.remaining() < 48) {
                throw IllegalArgumentException("Truncated PAK entry #$idx metadata")
            }
            val pos = buf.long
            val compSize = buf.long
            val uncompSize = buf.long
            val compMethod = buf.int
            val sha1 = ByteArray(20).also { buf.get(it) }
            if (pos < 0L || compSize < 0L || uncompSize < 0L) {
                throw IllegalArgumentException("Negative offset/size in PAK entry '$name'")
            }

            val blocks = if (compMethod != COMPRESS_NONE) {
                if (buf.remaining() < 4) throw IllegalArgumentException("Truncated block count in '$name'")
                val bCount = buf.int
                if (bCount < 0 || bCount > MAX_BLOCK_COUNT || buf.remaining() < bCount.toLong() * 16L) {
                    throw IllegalArgumentException("Invalid block count ($bCount) in PAK entry '$name'")
                }
                List(bCount) {
                    val bStart = buf.long
                    val bEnd = buf.long
                    if (bStart < 0L || bEnd < bStart || bEnd > fileLen) {
                        throw IllegalArgumentException("Invalid block range [$bStart, $bEnd] in '$name'")
                    }
                    bStart to bEnd
                }
            } else {
                emptyList()
            }
            if (buf.remaining() < 5) {
                throw IllegalArgumentException("Truncated flags in PAK entry '$name'")
            }
            val encrypted = buf.get().toInt() != 0
            val compBlockSize = buf.int
            entries.add(PakEntry(name, pos, compSize, uncompSize, compMethod, sha1, blocks, encrypted, compBlockSize))
        }
        return PakIndex(mountPoint, entries)
    }

    private fun extractEntryToStream(raf: RandomAccessFile, entry: PakEntry, out: OutputStream): Long {
        if (entry.encrypted) {
            throw IllegalStateException("Entry '${entry.name}' is encrypted; decryption key is required")
        }
        val fileLen = raf.length()
        if (entry.uncompSize == 0L && entry.compSize == 0L) {
            return 0L
        }
        return when (entry.compMethod) {
            COMPRESS_NONE -> {
                var start = entry.pos + INLINE_HEADER_SIZE
                if (start < 0L || entry.uncompSize > fileLen - start) {
                    start = entry.pos
                }
                if (start < 0L || entry.uncompSize > fileLen - start) {
                    throw IOException("Entry '${entry.name}' exceeds archive bounds (pos=${entry.pos}, size=${entry.uncompSize}, fileLen=$fileLen)")
                }
                val checkSha = entry.sha1.any { it != 0.toByte() }
                val digest = if (checkSha) MessageDigest.getInstance("SHA-1") else null
                raf.seek(start)
                val written = copyBounded(raf, out, entry.uncompSize, digest)
                if (digest != null && !digest.digest().contentEquals(entry.sha1)) {
                    throw IOException("SHA-1 mismatch extracting '${entry.name}' — data may be encrypted or corrupt")
                }
                written
            }
            COMPRESS_ZLIB -> {
                var totalOut = 0L
                if (entry.blocks.isNotEmpty()) {
                    for ((rawStart, rawEnd) in entry.blocks) {
                        val len = rawEnd - rawStart
                        if (len < 0L) {
                            throw IOException("Invalid negative compressed block length in '${entry.name}'")
                        }
                        // Support both absolute block offsets (UE4 v4) and entry-relative offsets (UE4 v7+).
                        val absStart = if (rawStart < entry.pos && entry.pos + rawEnd <= fileLen) {
                            entry.pos + rawStart
                        } else {
                            rawStart
                        }
                        if (absStart < 0L || len > fileLen - absStart) {
                            throw IOException("Compressed block [$rawStart, $rawEnd] out of bounds in '${entry.name}'")
                        }
                        raf.seek(absStart)
                        totalOut += inflateBounded(raf, out, len)
                    }
                } else {
                    val start = entry.pos + INLINE_HEADER_SIZE
                    if (start < 0L || entry.compSize > fileLen - start) {
                        throw IOException("Compressed entry '${entry.name}' exceeds archive bounds")
                    }
                    raf.seek(start)
                    totalOut = inflateBounded(raf, out, entry.compSize)
                }
                totalOut
            }
            else -> throw UnsupportedOperationException("Unsupported compression method ${entry.compMethod} in '${entry.name}'")
        }
    }

    private fun copyBounded(
        raf: RandomAccessFile,
        out: OutputStream,
        byteCount: Long,
        digest: MessageDigest? = null,
    ): Long {
        val buffer = ByteArray(IO_BUFFER_SIZE)
        var remaining = byteCount
        var written = 0L
        while (remaining > 0L) {
            val toRead = minOf(remaining, buffer.size.toLong()).toInt()
            val n = raf.read(buffer, 0, toRead)
            if (n == -1) throw IOException("Unexpected EOF reading uncompressed PAK entry (missing $remaining B)")
            out.write(buffer, 0, n)
            digest?.update(buffer, 0, n)
            remaining -= n
            written += n
        }
        return written
    }

    private fun inflateBounded(raf: RandomAccessFile, out: OutputStream, compressedLength: Long): Long {
        val inflater = Inflater()
        val inBuf = ByteArray(IO_BUFFER_SIZE)
        val outBuf = ByteArray(IO_BUFFER_SIZE)
        var remaining = compressedLength
        var totalProduced = 0L
        try {
            while (!inflater.finished()) {
                if (inflater.needsInput()) {
                    if (remaining <= 0L) break
                    val toRead = minOf(remaining, inBuf.size.toLong()).toInt()
                    val n = raf.read(inBuf, 0, toRead)
                    if (n == -1) throw IOException("Unexpected EOF in zlib stream")
                    remaining -= n
                    inflater.setInput(inBuf, 0, n)
                }
                if (inflater.needsDictionary()) {
                    throw DataFormatException("Zlib stream requires an external preset dictionary")
                }
                val produced = inflater.inflate(outBuf)
                if (produced > 0) {
                    out.write(outBuf, 0, produced)
                    totalProduced += produced
                } else if (!inflater.finished() && !inflater.needsInput()) {
                    throw DataFormatException("Stalled zlib stream in PAK entry")
                }
            }
            if (!inflater.finished()) {
                throw DataFormatException("Truncated zlib stream in PAK entry")
            }
            return totalProduced
        } finally {
            inflater.end()
        }
    }

    private fun compressZlib(input: ByteArray): ByteArray {
        val deflater = Deflater(Deflater.DEFAULT_COMPRESSION)
        val out = ByteArrayOutputStream(input.size.coerceAtLeast(64))
        val buffer = ByteArray(8192)
        try {
            deflater.setInput(input)
            deflater.finish()
            while (!deflater.finished()) {
                val n = deflater.deflate(buffer)
                if (n > 0) out.write(buffer, 0, n)
            }
            return out.toByteArray()
        } finally {
            deflater.end()
        }
    }

    private fun hasLuaSignature(file: File): Boolean = try {
        FileInputStream(file).use { input ->
            val hdr = ByteArray(4)
            input.read(hdr) == 4 && LuaTool.isLuaBytecode(hdr)
        }
    } catch (_: Exception) {
        false
    }

    private fun sha1Digest(bytes: ByteArray): ByteArray =
        MessageDigest.getInstance("SHA-1").digest(bytes)

    private fun readFString(buf: ByteBuffer): String {
        if (buf.remaining() < 4) throw IllegalArgumentException("Truncated FString length")
        val len = buf.int
        if (len == 0) return ""
        if (len == Int.MIN_VALUE) throw IllegalArgumentException("Invalid FString length (Int.MIN_VALUE)")
        return if (len < 0) {
            val charCount = -len.toLong()
            val byteLenLong = charCount * 2L
            if (byteLenLong > MAX_FSTRING_BYTES || byteLenLong > buf.remaining()) {
                throw IllegalArgumentException("UTF-16 FString out of bounds (bytes=$byteLenLong)")
            }
            val arr = ByteArray(byteLenLong.toInt()).also { buf.get(it) }
            String(arr, Charsets.UTF_16LE).trimEnd('\u0000')
        } else {
            if (len > MAX_FSTRING_BYTES || len > buf.remaining()) {
                throw IllegalArgumentException("UTF-8 FString out of bounds (bytes=$len)")
            }
            val arr = ByteArray(len).also { buf.get(it) }
            String(arr, Charsets.UTF_8).trimEnd('\u0000')
        }
    }

    private fun writeFString(out: ByteArrayOutputStream, text: String) {
        val bytes = text.toByteArray(Charsets.UTF_8) + byteArrayOf(0)
        writeIntLE(out, bytes.size)
        out.write(bytes)
    }

    private fun writeIntLE(out: ByteArrayOutputStream, value: Int) {
        out.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(value).array())
    }

    private fun writeLongLE(out: ByteArrayOutputStream, value: Long) {
        out.write(ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(value).array())
    }

    private fun emitError(log: String, count: Int, message: String, elapsedSec: Double): TaskProgress =
        TaskProgress(
            current = 0,
            total = 100,
            stage = "Error",
            fileName = "",
            elapsedSeconds = elapsedSec,
            result = ToolJsonResult(ok = false, count = count, log = log, message = message),
        )

    private fun elapsed(startedNs: Long): Double = (System.nanoTime() - startedNs) / 1_000_000_000.0
}
