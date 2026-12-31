package com.example.tools

import android.util.Log
import com.example.utils.StorageHelper
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy
import java.nio.ByteBuffer
import java.nio.ByteOrder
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
 * - Real compilation to executable Lua 5.2 bytecode via LuaJ (`LuaC` + `DumpState`).
 * - Real verification via LuaJ `LoadState.undump`.
 * - Primary decompilation via the official `unluac.jar` API (`BHeader` + `Decompiler` +
 *   `Output` / `OutputProvider`) — intentionally avoiding `unluac.Main.main()` because
 *   `Main.error()` invokes `System.exit(1)` and would terminate the Android process.
 * - Automatic fallback to the pure-Kotlin `LuaBytecodeParser` + `LuaDecompiler` engine
 *   (Lua 5.1 / 5.2 / 5.3 / 5.4, including tolerant sanitization of protected/decoy jumps)
 *   whenever `app/libs/unluac.jar` is absent or throws on obfuscated chunks.
 */
object LuaTool {
    private const val TAG = "LuaTool"
    const val ENGINE_TEXT = "text"
    const val ENGINE_UNLUAC = "unluac"
    const val ENGINE_FALLBACK = "kotlin-fallback"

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
                try {
                    if (!file.isFile || !file.canRead()) {
                        throw IOException("File missing or unreadable")
                    }
                    val outFile = File(outputDir, file.name)
                    val outcome = decompileSingleFile(file, outFile, tolerant)
                    completed++
                    log("[LUA] ${file.name}: ${outcome.summary}")
                } catch (ce: CancellationException) {
                    throw ce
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
                    val srcBytes = file.readBytes()

                    emit(
                        TaskProgress(
                            current = idx * 100 + 45,
                            total = totalScale,
                            stage = "compile_luaj",
                            fileName = file.name,
                            elapsedSeconds = elapsed(startedNs),
                        )
                    )
                    val outcome = compileSingle(srcBytes, "@${file.name}", options)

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

                    val outFile = File(outputDir, file.name)
                    StorageHelper.atomicWriteStream(outFile, ByteArrayInputStream(outcome.bytecode)).getOrThrow()

                    if (options.emitDisassembly && outcome.disassembly != null) {
                        val asmFile = File(outputDir, "${file.nameWithoutExtension}.lasm")
                        StorageHelper.atomicWriteStream(
                            asmFile,
                            ByteArrayInputStream(outcome.disassembly.toByteArray(Charsets.UTF_8)),
                        ).getOrThrow()
                    }

                    completed++
                    val msg = "[LUA] Compiled ${file.name} -> ${outcome.bytecode.size} B " +
                        "(protos=${outcome.prototypeCount}, instrs=${outcome.instructionCount}, strip=${options.stripDebug}, verified=${outcome.verified})"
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

    /**
     * Compile Lua source text into genuine executable Lua 5.2 binary bytecode using LuaJ (`LuaC` + `DumpState`).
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
        val proto = SafeLuaC.compile(ByteArrayInputStream(cleanBytes), chunkName)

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
     * Decompile a Lua 5.1 / 5.2 / 5.3 / 5.4 binary chunk (or pass through plain text Lua source).
     * Strategy:
     * 1. Try official `unluac.jar` (`BHeader` + `Decompiler`) when bundled in `app/libs/unluac.jar`.
     * 2. Fall back to pure-Kotlin `LuaBytecodeParser` + `LuaDecompiler` if `unluac.jar` is unavailable
     *    or throws on non-standard / obfuscated bytecode (when `tolerant == true`).
     * Uses atomic writes so `src == dst` never truncates the input file.
     */
    fun decompileSingleFile(src: File, dst: File, tolerant: Boolean): SingleDecompileOutcome {
        if (!src.isFile || !src.canRead()) {
            throw IOException("Cannot read Lua file: ${src.absolutePath}")
        }
        val raw = src.readBytes()
        if (LuaBytecodeParser.isLuaJitBytecode(raw)) {
            throw UnsupportedOperationException(
                "LuaJIT bytecode (\\x1bLJ) is not supported (supported: Lua 5.1, 5.2, 5.3, 5.4)"
            )
        }
        if (!isLuaBytecode(raw)) {
            if (LuaBytecodeParser.isLikelyBinaryNonLua(raw)) {
                throw IllegalArgumentException(
                    "Unrecognized binary file (${raw.size} B): not valid Lua 5.1-5.4 bytecode or UTF-8 Lua source"
                )
            }
            StorageHelper.atomicWriteStream(dst, ByteArrayInputStream(raw)).getOrThrow()
            return SingleDecompileOutcome(
                summary = "Plain text Lua source copied (${raw.size} B)",
                version = "text",
                usedTolerant = false,
                sanitizedJumps = 0,
                decoyMarkersFound = 0,
                engine = ENGINE_TEXT,
            )
        }

        val versionLabel = if (raw.size >= 5) {
            val verByte = raw[4].toInt() and 0xFF
            "${verByte ushr 4}.${verByte and 0x0F}"
        } else {
            "unknown"
        }

        var unluacFailure: Throwable? = null
        if (UnluacRunner.isAvailable) {
            try {
                val outputBytes = UnluacRunner.decompile(raw)
                StorageHelper.atomicWriteStream(dst, ByteArrayInputStream(outputBytes)).getOrThrow()
                return SingleDecompileOutcome(
                    summary = "unluac Lua $versionLabel -> ${outputBytes.size} B",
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
                    throw IllegalStateException("unluac failed for ${src.name}: ${err.message ?: err.javaClass.simpleName}", err)
                }
            }
        }

        var usedTolerant = unluacFailure != null
        val chunk = try {
            LuaBytecodeParser.parse(raw, tolerant = false)
        } catch (strictErr: Exception) {
            if (!tolerant) throw strictErr
            usedTolerant = true
            LuaBytecodeParser.parse(raw, tolerant = true)
        }

        val (sanitizedJumps, decoyCount) = LuaBytecodeParser.sanitizeProtectedControlFlow(chunk.root)
        if (decoyCount > 0 && !tolerant) {
            throw IllegalStateException("Protected decoy markers found ($decoyCount); enable tolerant mode to continue")
        }
        if (sanitizedJumps > 0 || decoyCount > 0) {
            usedTolerant = true
        }

        val listing = LuaDecompiler.decompile(chunk, src.name)
        val outputBytes = listing.toByteArray(Charsets.UTF_8)
        StorageHelper.atomicWriteStream(dst, ByteArrayInputStream(outputBytes)).getOrThrow()

        val summary = buildString {
            append("fallback Lua ${chunk.header.versionString} -> ${outputBytes.size} B")
            append(" (${LuaBytecodeParser.countInstructions(chunk.root)} instrs")
            if (unluacFailure != null) append(", after unluac error")
            if (sanitizedJumps > 0) append(", sanitizedJumps=$sanitizedJumps")
            if (decoyCount > 0) append(", decoys=$decoyCount")
            append(')')
        }
        return SingleDecompileOutcome(
            summary = summary,
            version = chunk.header.versionString,
            usedTolerant = usedTolerant,
            sanitizedJumps = sanitizedJumps,
            decoyMarkersFound = decoyCount,
            engine = ENGINE_FALLBACK,
        )
    }

    /**
     * Reflection adapter for official `unluac.jar` (SourceForge / GitHub releases).
     * Calls `BHeader` + `Decompiler` + `Output` directly rather than `Main.main()` so
     * malformed bytecode raises an exception instead of triggering `System.exit(1)`.
     */
    private object UnluacRunner {
        private val configClass: Class<*>? by lazy { loadClass("unluac.Configuration") }
        private val bHeaderClass: Class<*>? by lazy { loadClass("unluac.parse.BHeader") }
        private val lFunctionClass: Class<*>? by lazy { loadClass("unluac.parse.LFunction") }
        private val decompilerClass: Class<*>? by lazy { loadClass("unluac.decompile.Decompiler") }
        private val outputClass: Class<*>? by lazy { loadClass("unluac.decompile.Output") }
        private val outputProviderClass: Class<*>? by lazy { loadClass("unluac.decompile.OutputProvider") }

        val isAvailable: Boolean
            get() = configClass != null &&
                bHeaderClass != null &&
                lFunctionClass != null &&
                decompilerClass != null &&
                outputClass != null &&
                outputProviderClass != null

        fun decompile(bytecode: ByteArray): ByteArray {
            val attempts = listOf(
                UnluacMode(useLuaj = false, noDebug = false),
                UnluacMode(useLuaj = true, noDebug = false),
                UnluacMode(useLuaj = false, noDebug = true),
            )
            var lastError: Throwable? = null
            for (mode in attempts) {
                try {
                    val result = runOnce(bytecode, mode)
                    if (result.isNotEmpty()) return result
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

        private fun runOnce(bytecode: ByteArray, mode: UnluacMode): ByteArray {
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

            val buffer = ByteBuffer.wrap(bytecode).order(ByteOrder.LITTLE_ENDIAN)
            val header = hdrCls.getConstructor(ByteBuffer::class.java, cfgCls).newInstance(buffer, config)
            val mainFn = hdrCls.getField("main").get(header)
                ?: throw IllegalStateException("unluac BHeader.main was null")

            val decompiler = decCls.getConstructor(fnCls).newInstance(mainFn)
            val state = decCls.getMethod("decompile").invoke(decompiler)

            val byteOut = ByteArrayOutputStream(bytecode.size.coerceAtLeast(1024) * 2)
            val lineSepBytes = "\n".toByteArray(Charsets.UTF_8)
            val provider = Proxy.newProxyInstance(
                provCls.classLoader,
                arrayOf(provCls),
            ) { proxy, method, args ->
                when (method.name) {
                    "print" -> {
                        val arg = args?.firstOrNull()
                        when (arg) {
                            is String -> byteOut.write(arg.toByteArray(Charsets.ISO_8859_1))
                            is Byte -> byteOut.write(arg.toInt() and 0xFF)
                        }
                        null
                    }
                    "println" -> {
                        byteOut.write(lineSepBytes)
                        null
                    }
                    "finish" -> {
                        byteOut.flush()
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
            return byteOut.toByteArray()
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

    private fun stripUtf8Bom(bytes: ByteArray): ByteArray =
        if (bytes.size >= 3 &&
            bytes[0] == 0xEF.toByte() &&
            bytes[1] == 0xBB.toByte() &&
            bytes[2] == 0xBF.toByte()
        ) {
            bytes.copyOfRange(3, bytes.size)
        } else {
            bytes
        }

    private fun elapsed(startedNs: Long): Double = (System.nanoTime() - startedNs) / 1_000_000_000.0
}
