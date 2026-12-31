package com.example.tools

import android.util.Log
import com.example.utils.StorageHelper
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.BufferedWriter
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.io.OutputStream
import java.io.OutputStreamWriter
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import org.luaj.vm2.LoadState
import org.luaj.vm2.compiler.DumpState
import org.luaj.vm2.compiler.SafeLuaC

/**
 * Full open Lua toolchain combining:
 * - Real streaming compilation to executable Lua 5.2 bytecode via LuaJ (`SafeLuaC` + `DumpState`).
 * - Real streaming verification via LuaJ `LoadState.undump`.
 * - Primary streaming decompilation via the official `unluac.jar` API (`BHeader` + `Decompiler` +
 *   `Output` / `OutputProvider`) writing directly to a sibling temp file (never `ByteArrayOutputStream`).
 *   Intentionally avoids `unluac.Main.main()` because `Main.error()` invokes `System.exit(1)`.
 * - Automatic streaming fallback to the pure-Kotlin `LuaBytecodeParser.parseStream` +
 *   `LuaDecompiler.decompile(..., Appendable)` engine (Lua 5.1 / 5.2 / 5.3 / 5.4, including
 *   register-spill bounds that prevent exponential O(2^N) string expansion).
 */
object LuaTool {
    private const val TAG = "LuaTool"
    const val ENGINE_TEXT = "text"
    const val ENGINE_UNLUAC = "unluac"
    const val ENGINE_FALLBACK = "kotlin-fallback"

    private const val STREAM_BUFFER_BYTES = 64 * 1024
    private const val MMAP_THRESHOLD_BYTES = 256L * 1024L
    private const val MAX_OUTPUT_FILE_BYTES = 128L * 1024L * 1024L

    /** Conservative max Lua bytecode file size allowed for reflection-based `unluac.jar`. */
    fun maxUnluacInputBytes(): Long {
        val maxMem = Runtime.getRuntime().maxMemory().coerceAtLeast(32L * 1024L * 1024L)
        return (maxMem * 0.06).toLong().coerceIn(2L * 1024L * 1024L, 12L * 1024L * 1024L)
    }

    /** Conservative max Lua bytecode file size allowed for streaming Kotlin fallback parsing. */
    fun maxFallbackInputBytes(): Long {
        val maxMem = Runtime.getRuntime().maxMemory().coerceAtLeast(32L * 1024L * 1024L)
        return (maxMem * 0.15).toLong().coerceIn(4L * 1024L * 1024L, 24L * 1024L * 1024L)
    }

    /** Conservative max Lua source text file size accepted by LuaJ compilation. */
    fun maxCompileSourceBytes(): Long {
        val maxMem = Runtime.getRuntime().maxMemory().coerceAtLeast(32L * 1024L * 1024L)
        return (maxMem * 0.12).toLong().coerceIn(4L * 1024L * 1024L, 16L * 1024L * 1024L)
    }

    data class SingleDecompileOutcome(
        val summary: String,
        val version: String,
        val usedTolerant: Boolean,
        val sanitizedJumps: Int,
        val decoyMarkersFound: Int,
        val engine: String = ENGINE_FALLBACK,
    )

    data class SingleCompileOutcome(
        val bytecode: ByteArray,
        val verified: Boolean,
        val instructionCount: Int,
        val prototypeCount: Int,
        val disassembly: String?,
    )

    fun isLuaBytecode(bytes: ByteArray): Boolean = LuaBytecodeParser.hasSignature(bytes)

    /** Returns true when the official `unluac.jar` classes are linked into the runtime classpath. */
    fun isUnluacAvailable(): Boolean = UnluacRunner.isAvailable

    fun decompileLuaFiles(
        files: List<File>,
        outputDir: File,
        tolerant: Boolean,
    ): Flow<TaskProgress> = flow {
        val startedNs = System.nanoTime()
        val logs = StringBuilder()
        var completed = 0
        var failed = 0

        fun log(line: String) {
            if (logs.isNotEmpty()) logs.append('\n')
            logs.append(line)
        }

        try {
            if (files.isEmpty()) throw IllegalArgumentException("No .lua files selected")
            StorageHelper.ensureDirectory(outputDir).getOrThrow()

            val totalScale = files.size * 100
            files.forEachIndexed { idx, file ->
                emit(
                    TaskProgress(
                        current = idx * 100,
                        total = totalScale,
                        stage = "Decompiling ${idx + 1}/${files.size}",
                        fileName = file.name,
                        elapsedSeconds = elapsed(startedNs),
                    )
                )
                val outFile = File(outputDir, file.name)
                try {
                    if (!file.isFile || !file.canRead()) {
                        throw IOException("File missing or unreadable")
                    }
                    val outcome = decompileSingleFile(file, outFile, tolerant)
                    completed++
                    log("[LUA] ${file.name}: ${outcome.summary}")
                } catch (ce: CancellationException) {
                    throw ce
                } catch (oom: OutOfMemoryError) {
                    failed++
                    Log.e(TAG, "OOM decompiling ${file.name}", oom)
                    log("[WARN] ${file.name}: Out of memory (${oom.message ?: "heap limit reached"}); skipped")
                } catch (e: Exception) {
                    failed++
                    log("[WARN] ${file.name}: ${e.message ?: e.javaClass.simpleName}")
                }
                emit(
                    TaskProgress(
                        current = (idx + 1) * 100,
                        total = totalScale,
                        stage = "Processed ${idx + 1}/${files.size}",
                        fileName = file.name,
                        elapsedSeconds = elapsed(startedNs),
                    )
                )
            }

            val ok = completed > 0 || failed == 0
            val message = "Decompiled $completed file(s)" + if (failed > 0) " ($failed failed)" else ""
            emit(
                TaskProgress(
                    current = totalScale,
                    total = totalScale,
                    stage = if (ok) "Done" else "Error",
                    fileName = "",
                    elapsedSeconds = elapsed(startedNs),
                    result = ToolJsonResult(ok = ok, count = completed, log = logs.toString(), message = message),
                )
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (oom: OutOfMemoryError) {
            Log.e(TAG, "OOM during Lua decompile", oom)
            log("[ERROR] OutOfMemoryError: ${oom.message}")
            emitError(logs.toString(), completed, "Out of memory during Lua decompile", elapsed(startedNs)).let { emit(it) }
        } catch (e: Exception) {
            Log.e(TAG, "Decompile failed", e)
            log("[ERROR] ${e.message ?: e.javaClass.simpleName}")
            emitError(logs.toString(), completed, e.message ?: "Lua decompile failed", elapsed(startedNs)).let { emit(it) }
        }
    }.flowOn(Dispatchers.IO)

    fun compileLuaFiles(
        files: List<File>,
        outputDir: File,
        options: LuaCompileOptions,
    ): Flow<TaskProgress> = flow {
        val startedNs = System.nanoTime()
        val logs = StringBuilder()
        var completed = 0
        var failed = 0

        fun log(line: String) {
            if (logs.isNotEmpty()) logs.append('\n')
            logs.append(line)
        }

        try {
            if (files.isEmpty()) throw IllegalArgumentException("No .lua files selected")
            StorageHelper.ensureDirectory(outputDir).getOrThrow()

            val totalScale = files.size * 100
            files.forEachIndexed { idx, file ->
                try {
                    if (!file.isFile || !file.canRead()) {
                        throw IOException("File missing or unreadable")
                    }
                    emit(
                        TaskProgress(
                            current = idx * 100 + 15,
                            total = totalScale,
                            stage = "read_source",
                            fileName = file.name,
                            elapsedSeconds = elapsed(startedNs),
                        )
                    )
                    emit(
                        TaskProgress(
                            current = idx * 100 + 45,
                            total = totalScale,
                            stage = "compile_luaj",
                            fileName = file.name,
                            elapsedSeconds = elapsed(startedNs),
                        )
                    )
                    val outFile = File(outputDir, file.name)
                    val asmFile = if (options.emitDisassembly) {
                        File(outputDir, "${file.nameWithoutExtension}.lasm")
                    } else {
                        null
                    }
                    val stats = compileSingleFile(file, outFile, asmFile, options)

                    if (options.verifyBytecode) {
                        emit(
                            TaskProgress(
                                current = idx * 100 + 75,
                                total = totalScale,
                                stage = "verify_bytecode",
                                fileName = file.name,
                                elapsedSeconds = elapsed(startedNs),
                            )
                        )
                    }

                    completed++
                    val loweredNote = if (stats.loweredLocals > 0) {
                        ", loweredLocals=${stats.loweredLocals}"
                    } else {
                        ""
                    }
                    val msg = "[LUA] Compiled ${file.name} -> ${stats.bytesWritten} B " +
                        "(protos=${stats.prototypeCount}, instrs=${stats.instructionCount}, strip=${options.stripDebug}, verified=${stats.verified}$loweredNote)"
                    log(msg)
                    emit(
                        TaskProgress(
                            current = (idx + 1) * 100,
                            total = totalScale,
                            stage = "write_bytecode",
                            fileName = file.name,
                            logLine = msg,
                            elapsedSeconds = elapsed(startedNs),
                        )
                    )
                } catch (ce: CancellationException) {
                    throw ce
                } catch (oom: OutOfMemoryError) {
                    failed++
                    Log.e(TAG, "OOM compiling ${file.name}", oom)
                    val msg = "[WARN] ${file.name}: Out of memory (${oom.message ?: "heap limit reached"}); skipped"
                    log(msg)
                    emit(
                        TaskProgress(
                            current = (idx + 1) * 100,
                            total = totalScale,
                            stage = "error_file",
                            fileName = file.name,
                            logLine = msg,
                            elapsedSeconds = elapsed(startedNs),
                        )
                    )
                } catch (e: Exception) {
                    failed++
                    val msg = "[WARN] ${file.name}: ${e.message ?: e.javaClass.simpleName}"
                    log(msg)
                    emit(
                        TaskProgress(
                            current = (idx + 1) * 100,
                            total = totalScale,
                            stage = "error_file",
                            fileName = file.name,
                            logLine = msg,
                            elapsedSeconds = elapsed(startedNs),
                        )
                    )
                }
            }

            val ok = completed > 0 || failed == 0
            val message = "Compiled $completed Lua file(s)" + if (failed > 0) " ($failed failed)" else ""
            emit(
                TaskProgress(
                    current = totalScale,
                    total = totalScale,
                    stage = if (ok) "Done" else "Error",
                    fileName = "",
                    elapsedSeconds = elapsed(startedNs),
                    result = ToolJsonResult(ok = ok, count = completed, log = logs.toString(), message = message),
                )
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (oom: OutOfMemoryError) {
            Log.e(TAG, "OOM during Lua compile", oom)
            log("[ERROR] OutOfMemoryError: ${oom.message}")
            emitError(logs.toString(), completed, "Out of memory during Lua compile", elapsed(startedNs)).let { emit(it) }
        } catch (e: Exception) {
            Log.e(TAG, "Compile failed", e)
            log("[ERROR] ${e.message ?: e.javaClass.simpleName}")
            emitError(logs.toString(), completed, e.message ?: "Lua compile failed", elapsed(startedNs)).let { emit(it) }
        }
    }.flowOn(Dispatchers.IO)

    private data class FileCompileStats(
        val bytesWritten: Long,
        val verified: Boolean,
        val instructionCount: Int,
        val prototypeCount: Int,
        val loweredLocals: Int = 0,
    )

    private fun compileSingleFile(
        src: File,
        dst: File,
        asmDst: File?,
        options: LuaCompileOptions,
    ): FileCompileStats {
        val srcSize = src.length()
        if (srcSize == 0L) {
            throw IllegalArgumentException("Lua source file is empty: ${src.name}")
        }
        val maxSrc = maxCompileSourceBytes()
        if (srcSize > maxSrc) {
            throw IllegalArgumentException(
                "Lua source file too large to compile safely (${formatMb(srcSize)} > limit ${formatMb(maxSrc)})"
            )
        }
        val sniff = LuaBytecodeParser.sniffFileHeader(src)
        if (sniff.isLuaJit) {
            throw IllegalArgumentException("Input is LuaJIT bytecode, not Lua source text: ${src.name}")
        }
        if (sniff.isLuaBytecode) {
            throw IllegalArgumentException("Input is already compiled Lua bytecode, not source text: ${src.name}")
        }
        if (srcSize <= 3L && hasUtf8Bom(sniff.head)) {
            throw IllegalArgumentException("Lua source file is empty after BOM: ${src.name}")
        }

        val chunkName = "@${src.name}"
        var loweredLocals = 0
        val proto = try {
            BufferedInputStream(FileInputStream(src), STREAM_BUFFER_BYTES).use { stream ->
                skipUtf8BomIfPresent(stream)
                SafeLuaC.compile(stream, chunkName)
            }
        } catch (err: Exception) {
            if (!LuaLocalLimitLowerer.isLocalLimitError(err.message)) throw err
            // Re-compile after packing ONLY overflow (>150 active) locals into a function-scoped
            // table (`local __rj_fN = {}`) — preserves semantics, closures, order, and line numbers.
            val rawSource = BufferedInputStream(FileInputStream(src), STREAM_BUFFER_BYTES).use { stream ->
                skipUtf8BomIfPresent(stream)
                stream.readBytes().toString(Charsets.UTF_8)
            }
            val lowered = LuaLocalLimitLowerer.lower(rawSource)
            if (lowered.loweredVariables <= 0) throw err
            loweredLocals = lowered.loweredVariables
            Log.i(TAG, "Lowered ${lowered.loweredVariables} overflow local(s) in ${src.name} across ${lowered.framesCreated} frame(s)")
            SafeLuaC.compile(ByteArrayInputStream(lowered.source.toByteArray(Charsets.UTF_8)), chunkName)
        }

        // Stream compiled bytecode directly to sibling temp file (no ByteArrayOutputStream).
        StorageHelper.atomicWriteWith(dst) { out ->
            val bufOut = BufferedOutputStream(out, STREAM_BUFFER_BYTES)
            DumpState.dump(
                proto,
                bufOut,
                options.stripDebug,
                DumpState.NUMBER_FORMAT_FLOATS_OR_DOUBLES,
                /* littleEndian = */ true,
            )
            bufOut.flush()
        }.getOrThrow()

        var verified = false
        if (options.verifyBytecode) {
            val reloaded = BufferedInputStream(FileInputStream(dst), STREAM_BUFFER_BYTES).use { stream ->
                LoadState.undump(stream, chunkName)
            }
            val headOk = LuaBytecodeParser.sniffFileHeader(dst).isLuaBytecode
            verified = reloaded != null && headOk
            if (!verified) {
                StorageHelper.safeDelete(dst)
                throw IllegalStateException("Compiled bytecode verification failed for $chunkName")
            }
        }

        var instrCount = proto.code.size
        var protoCount = 1 + (proto.p?.size ?: 0)
        val parsed = runCatching {
            LuaBytecodeParser.parseStream(
                streamProvider = { BufferedInputStream(FileInputStream(dst), STREAM_BUFFER_BYTES) },
                totalSize = dst.length(),
                tolerant = true,
            )
        }.getOrNull()
        if (parsed != null) {
            instrCount = LuaBytecodeParser.countInstructions(parsed.root)
            protoCount = LuaBytecodeParser.countProtos(parsed.root)
            if (asmDst != null) {
                StorageHelper.atomicWriteWith(asmDst) { out ->
                    val writer = BufferedWriter(OutputStreamWriter(out, Charsets.UTF_8), STREAM_BUFFER_BYTES)
                    LuaDecompiler.disassemble(parsed, src.name, writer)
                    writer.flush()
                }.getOrThrow()
            }
        }

        return FileCompileStats(
            bytesWritten = dst.length(),
            verified = verified,
            instructionCount = instrCount,
            prototypeCount = protoCount,
            loweredLocals = loweredLocals,
        )
    }

    /**
     * Compile in-memory Lua source text into genuine executable Lua 5.2 binary bytecode using
     * LuaJ (`SafeLuaC` + `DumpState`). Intended for small scripts and unit tests.
     */
    fun compileSingle(
        sourceBytes: ByteArray,
        chunkName: String,
        options: LuaCompileOptions = LuaCompileOptions(),
    ): SingleCompileOutcome {
        if (sourceBytes.isEmpty()) {
            throw IllegalArgumentException("Lua source file is empty: $chunkName")
        }
        if (LuaBytecodeParser.isLuaJitBytecode(sourceBytes)) {
            throw IllegalArgumentException("Input is LuaJIT bytecode, not Lua source text: $chunkName")
        }
        if (isLuaBytecode(sourceBytes)) {
            throw IllegalArgumentException("Input is already compiled Lua bytecode, not source text: $chunkName")
        }
        val cleanBytes = stripUtf8Bom(sourceBytes)
        if (cleanBytes.isEmpty()) {
            throw IllegalArgumentException("Lua source file is empty after BOM: $chunkName")
        }
        val proto = try {
            SafeLuaC.compile(ByteArrayInputStream(cleanBytes), chunkName)
        } catch (err: Exception) {
            if (!LuaLocalLimitLowerer.isLocalLimitError(err.message)) throw err
            val lowered = LuaLocalLimitLowerer.lower(cleanBytes.toString(Charsets.UTF_8))
            if (lowered.loweredVariables <= 0) throw err
            SafeLuaC.compile(ByteArrayInputStream(lowered.source.toByteArray(Charsets.UTF_8)), chunkName)
        }

        val out = ByteArrayOutputStream()
        // Emit standard little-endian Lua 5.2 bytecode for broad compatibility (LuaJ, luac 5.2, unluac).
        DumpState.dump(
            proto,
            out,
            options.stripDebug,
            DumpState.NUMBER_FORMAT_FLOATS_OR_DOUBLES,
            /* littleEndian = */ true,
        )
        val bytecode = out.toByteArray()

        var verified = false
        if (options.verifyBytecode) {
            val reloaded = LoadState.undump(ByteArrayInputStream(bytecode), chunkName)
            verified = reloaded != null && isLuaBytecode(bytecode)
            if (!verified) {
                throw IllegalStateException("Compiled bytecode verification failed for $chunkName")
            }
        }

        val parsed = runCatching { LuaBytecodeParser.parse(bytecode, tolerant = true) }.getOrNull()
        val instrCount = parsed?.let { LuaBytecodeParser.countInstructions(it.root) } ?: proto.code.size
        val protoCount = parsed?.let { LuaBytecodeParser.countProtos(it.root) } ?: (1 + (proto.p?.size ?: 0))
        val disasm = if (options.emitDisassembly && parsed != null) {
            LuaDecompiler.disassemble(parsed, chunkName.removePrefix("@"))
        } else {
            null
        }
        return SingleCompileOutcome(
            bytecode = bytecode,
            verified = verified,
            instructionCount = instrCount,
            prototypeCount = protoCount,
            disassembly = disasm,
        )
    }

    /** Convenience method returning raw executable Lua bytecode bytes. */
    fun compileSingleBytes(
        sourceBytes: ByteArray,
        options: LuaCompileOptions = LuaCompileOptions(),
        chunkName: String = "@script.lua",
    ): ByteArray = compileSingle(sourceBytes, chunkName, options).bytecode

    /**
     * Decompile a Lua 5.1 / 5.2 / 5.3 / 5.4 binary chunk (or stream-copy plain text Lua source)
     * without loading the full file into memory.
     *
     * Strategy:
     * 1. Sniff only the first 4 KB to reject LuaJIT / unrecognized binary blobs or stream-copy text.
     * 2. Try official `unluac.jar` streaming directly to a sibling temp file when within safe RAM limit.
     * 3. Fall back to streaming pure-Kotlin `LuaBytecodeParser.parseStream` + `LuaDecompiler.decompile`
     *    writing straight to a sibling temp file with bounded register expressions.
     */
    fun decompileSingleFile(
        src: File,
        dst: File,
        tolerant: Boolean,
        maxUnluacBytes: Long = maxUnluacInputBytes(),
        maxFallbackBytes: Long = maxFallbackInputBytes(),
        maxParseBudgetBytes: Long = LuaBytecodeParser.defaultBudgetBytes(),
    ): SingleDecompileOutcome {
        if (!src.isFile || !src.canRead()) {
            throw IOException("Cannot read Lua file: ${src.absolutePath}")
        }
        val fileSize = src.length()
        val sniff = LuaBytecodeParser.sniffFileHeader(src)
        if (sniff.isLuaJit) {
            throw UnsupportedOperationException(
                "LuaJIT bytecode (\\x1bLJ) is not supported (supported: Lua 5.1, 5.2, 5.3, 5.4)"
            )
        }
        if (!sniff.isLuaBytecode) {
            if (sniff.isBinaryNonLua) {
                throw IllegalArgumentException(
                    "Unrecognized binary file ($fileSize B): not valid Lua 5.1-5.4 bytecode or UTF-8 Lua source"
                )
            }
            BufferedInputStream(FileInputStream(src), STREAM_BUFFER_BYTES).use { stream ->
                StorageHelper.atomicWriteStream(dst, stream, bufferSize = STREAM_BUFFER_BYTES).getOrThrow()
            }
            return SingleDecompileOutcome(
                summary = "Plain text Lua source copied ($fileSize B)",
                version = "text",
                usedTolerant = false,
                sanitizedJumps = 0,
                decoyMarkersFound = 0,
                engine = ENGINE_TEXT,
            )
        }

        val versionLabel = sniff.versionLabel
        var unluacFailure: Throwable? = null
        if (UnluacRunner.isAvailable) {
            if (fileSize <= maxUnluacBytes) {
                try {
                    val written = UnluacRunner.decompileToFile(
                        src = src,
                        dst = dst,
                        maxOutputBytes = MAX_OUTPUT_FILE_BYTES,
                    )
                    return SingleDecompileOutcome(
                        summary = "unluac Lua $versionLabel -> $written B",
                        version = versionLabel,
                        usedTolerant = false,
                        sanitizedJumps = 0,
                        decoyMarkersFound = 0,
                        engine = ENGINE_UNLUAC,
                    )
                } catch (ce: CancellationException) {
                    throw ce
                } catch (err: Throwable) {
                    unluacFailure = err
                    Log.w(TAG, "unluac failed for ${src.name}: ${err.message}; fallback allowed=$tolerant")
                    if (!tolerant) {
                        throw IllegalStateException(
                            "unluac failed for ${src.name}: ${err.message ?: err.javaClass.simpleName}",
                            err,
                        )
                    }
                }
            } else {
                val msg = "File too large for unluac (${formatMb(fileSize)} > safe limit ${formatMb(maxUnluacBytes)})"
                unluacFailure = IllegalStateException(msg)
                Log.w(TAG, "$msg; fallback allowed=$tolerant")
                if (!tolerant) {
                    throw unluacFailure
                }
            }
        }

        if (fileSize > maxFallbackBytes) {
            throw IllegalArgumentException(
                "Lua bytecode file too large to decompile safely (${formatMb(fileSize)} > limit ${formatMb(maxFallbackBytes)})"
            )
        }

        var usedTolerant = unluacFailure != null
        val chunk = try {
            LuaBytecodeParser.parseStream(
                streamProvider = { BufferedInputStream(FileInputStream(src), STREAM_BUFFER_BYTES) },
                totalSize = fileSize,
                tolerant = false,
                maxBudgetBytes = maxParseBudgetBytes,
            )
        } catch (strictErr: Exception) {
            if (!tolerant) throw strictErr
            usedTolerant = true
            LuaBytecodeParser.parseStream(
                streamProvider = { BufferedInputStream(FileInputStream(src), STREAM_BUFFER_BYTES) },
                totalSize = fileSize,
                tolerant = true,
                maxBudgetBytes = maxParseBudgetBytes,
            )
        }

        val (sanitizedJumps, decoyCount) = LuaBytecodeParser.sanitizeProtectedControlFlow(chunk.root)
        if (decoyCount > 0 && !tolerant) {
            throw IllegalStateException("Protected decoy markers found ($decoyCount); enable tolerant mode to continue")
        }
        if (sanitizedJumps > 0 || decoyCount > 0) {
            usedTolerant = true
        }

        val instrCount = LuaBytecodeParser.countInstructions(chunk.root)
        val version = chunk.header.versionString

        StorageHelper.atomicWriteWith(dst) { out ->
            val writer = BufferedWriter(OutputStreamWriter(out, Charsets.UTF_8), STREAM_BUFFER_BYTES)
            LuaDecompiler.decompile(chunk, src.name, writer)
            writer.flush()
        }.getOrThrow()

        val writtenBytes = dst.length()
        val summary = buildString {
            append("fallback Lua ").append(version).append(" -> ").append(writtenBytes).append(" B")
            append(" (").append(instrCount).append(" instrs")
            if (unluacFailure != null) append(", after unluac error")
            if (sanitizedJumps > 0) append(", sanitizedJumps=").append(sanitizedJumps)
            if (decoyCount > 0) append(", decoys=").append(decoyCount)
            append(')')
        }
        return SingleDecompileOutcome(
            summary = summary,
            version = version,
            usedTolerant = usedTolerant,
            sanitizedJumps = sanitizedJumps,
            decoyMarkersFound = decoyCount,
            engine = ENGINE_FALLBACK,
        )
    }

    /**
     * Streaming reflection adapter for official `unluac.jar`.
     * Writes directly to a sibling temp file via [BufferedOutputStream] and a reusable scratch
     * buffer (zero `ByteArrayOutputStream`, zero `toByteArray()` doubling, zero per-token allocation).
     */
    private object UnluacRunner {
        private val configClass: Class<*>? by lazy { loadClass("unluac.Configuration") }
        private val bHeaderClass: Class<*>? by lazy { loadClass("unluac.parse.BHeader") }
        private val lFunctionClass: Class<*>? by lazy { loadClass("unluac.parse.LFunction") }
        private val decompilerClass: Class<*>? by lazy { loadClass("unluac.decompile.Decompiler") }
        private val outputClass: Class<*>? by lazy { loadClass("unluac.decompile.Output") }
        private val outputProviderClass: Class<*>? by lazy { loadClass("unluac.decompile.OutputProvider") }

        private val isWindows: Boolean =
            System.getProperty("os.name").orEmpty().lowercase().contains("win")

        val isAvailable: Boolean
            get() = configClass != null &&
                bHeaderClass != null &&
                lFunctionClass != null &&
                decompilerClass != null &&
                outputClass != null &&
                outputProviderClass != null

        fun decompileToFile(src: File, dst: File, maxOutputBytes: Long): Long {
            val attempts = listOf(
                UnluacMode(useLuaj = false, noDebug = false),
                UnluacMode(useLuaj = true, noDebug = false),
                UnluacMode(useLuaj = false, noDebug = true),
            )
            var lastError: Throwable? = null
            for (mode in attempts) {
                try {
                    val bytes = runOnceToFile(src, dst, mode, maxOutputBytes)
                    if (bytes > 0L) return bytes
                } catch (oom: OutOfMemoryError) {
                    throw oom
                } catch (t: Throwable) {
                    lastError = unwrap(t)
                }
            }
            throw IllegalStateException(
                lastError?.message ?: "unluac returned empty output",
                lastError,
            )
        }

        private data class UnluacMode(val useLuaj: Boolean, val noDebug: Boolean)

        private fun openInputBuffer(src: File, dst: File): ByteBuffer {
            val len = src.length()
            val sameFile = runCatching { src.canonicalFile == dst.canonicalFile }.getOrDefault(false)
            if (len > MMAP_THRESHOLD_BYTES && !(isWindows && sameFile)) {
                try {
                    FileChannel.open(src.toPath(), StandardOpenOption.READ).use { ch ->
                        return ch.map(FileChannel.MapMode.READ_ONLY, 0L, len)
                            .order(ByteOrder.LITTLE_ENDIAN)
                    }
                } catch (_: Throwable) {
                    // Fall back to bounded heap buffer if memory mapping is unsupported.
                }
            }
            val data = ByteArray(len.toInt())
            FileInputStream(src).use { fis ->
                var offset = 0
                while (offset < data.size) {
                    val n = fis.read(data, offset, data.size - offset)
                    if (n <= 0) throw IOException("Unexpected EOF reading ${src.name}")
                    offset += n
                }
            }
            return ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        }

        private fun runOnceToFile(
            src: File,
            dst: File,
            mode: UnluacMode,
            maxOutputBytes: Long,
        ): Long {
            val cfgCls = checkNotNull(configClass)
            val hdrCls = checkNotNull(bHeaderClass)
            val fnCls = checkNotNull(lFunctionClass)
            val decCls = checkNotNull(decompilerClass)
            val outCls = checkNotNull(outputClass)
            val provCls = checkNotNull(outputProviderClass)

            val config = cfgCls.getDeclaredConstructor().newInstance()
            if (mode.useLuaj) {
                runCatching { cfgCls.getField("luaj").setBoolean(config, true) }
            }
            if (mode.noDebug) {
                runCatching {
                    val varModeField = cfgCls.getField("variable")
                    val enumCls = varModeField.type
                    val nodebug = enumCls.enumConstants?.firstOrNull { it.toString() == "NODEBUG" }
                    if (nodebug != null) varModeField.set(config, nodebug)
                }
            }

            val buffer = openInputBuffer(src, dst)
            val header = hdrCls.getConstructor(ByteBuffer::class.java, cfgCls).newInstance(buffer, config)
            val mainFn = hdrCls.getField("main").get(header)
                ?: throw IllegalStateException("unluac BHeader.main was null")

            val decompiler = decCls.getConstructor(fnCls).newInstance(mainFn)
            val state = decCls.getMethod("decompile").invoke(decompiler)

            var writtenBytes = 0L
            StorageHelper.atomicWriteWith(dst) { rawOut ->
                val bufOut = BufferedOutputStream(rawOut, STREAM_BUFFER_BYTES)
                val scratch = ByteArray(1024)

                fun checkLimit(add: Long) {
                    if (maxOutputBytes > 0L && writtenBytes > maxOutputBytes - add) {
                        throw IllegalStateException(
                            "unluac output exceeded safety limit ($maxOutputBytes bytes)"
                        )
                    }
                    writtenBytes += add
                }

                fun writeLatin1(text: String) {
                    val len = text.length
                    checkLimit(len.toLong())
                    var i = 0
                    while (i < len) {
                        val chunk = (len - i).coerceAtMost(scratch.size)
                        for (j in 0 until chunk) {
                            scratch[j] = (text[i + j].code and 0xFF).toByte()
                        }
                        bufOut.write(scratch, 0, chunk)
                        i += chunk
                    }
                }

                val provider = Proxy.newProxyInstance(
                    provCls.classLoader,
                    arrayOf(provCls),
                ) { proxy, method, args ->
                    when (method.name) {
                        "print" -> {
                            when (val arg = args?.firstOrNull()) {
                                is String -> writeLatin1(arg)
                                is Byte -> {
                                    checkLimit(1L)
                                    bufOut.write(arg.toInt() and 0xFF)
                                }
                            }
                            null
                        }
                        "println" -> {
                            checkLimit(1L)
                            bufOut.write('\n'.code)
                            null
                        }
                        "finish" -> {
                            bufOut.flush()
                            null
                        }
                        "equals" -> proxy === args?.firstOrNull()
                        "hashCode" -> System.identityHashCode(proxy)
                        "toString" -> "RJToolUnluacOutputProvider"
                        else -> null
                    }
                }

                val output = outCls.getConstructor(provCls).newInstance(provider)
                decCls.getMethod("print", state.javaClass, outCls).invoke(decompiler, state, output)
                outCls.getMethod("finish").invoke(output)
                bufOut.flush()
                if (writtenBytes <= 0L) {
                    throw IllegalStateException("unluac returned empty output")
                }
            }.getOrThrow()

            return writtenBytes
        }

        private fun loadClass(name: String): Class<*>? = try {
            Class.forName(name, false, LuaTool::class.java.classLoader)
        } catch (_: Throwable) {
            null
        }

        private fun unwrap(t: Throwable): Throwable =
            if (t is InvocationTargetException && t.targetException != null) t.targetException else t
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

    private fun hasUtf8Bom(bytes: ByteArray): Boolean =
        bytes.size >= 3 &&
            bytes[0] == 0xEF.toByte() &&
            bytes[1] == 0xBB.toByte() &&
            bytes[2] == 0xBF.toByte()

    private fun skipUtf8BomIfPresent(stream: BufferedInputStream) {
        stream.mark(3)
        val b0 = stream.read()
        val b1 = stream.read()
        val b2 = stream.read()
        if (!(b0 == 0xEF && b1 == 0xBB && b2 == 0xBF)) {
            stream.reset()
        }
    }

    private fun stripUtf8Bom(bytes: ByteArray): ByteArray =
        if (hasUtf8Bom(bytes)) bytes.copyOfRange(3, bytes.size) else bytes

    private fun formatMb(bytes: Long): String = "%.1f MB".format(bytes / (1024.0 * 1024.0))

    private fun elapsed(startedNs: Long): Double = (System.nanoTime() - startedNs) / 1_000_000_000.0
}
