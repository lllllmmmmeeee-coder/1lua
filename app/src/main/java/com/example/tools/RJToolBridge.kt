package com.example.tools

import com.chaquo.python.PyObject
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import com.example.MainActivity
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

object RJToolBridge {
    private fun pyBridge(): PyObject? = try {
        if (!Python.isStarted()) {
            Python.start(AndroidPlatform(MainActivity.appContext))
        }
        Python.getInstance().getModule("bridge")
    } catch (_: Throwable) {
        null
    }

    private fun parseResult(json: String): ToolJsonResult = try {
        val o = JSONObject(json)
        val ok = o.optBoolean("ok", false)
        val count = o.optInt("count", 0)
        val log = o.optString("log", "")
        val msg = o.optString("message", "").ifBlank { o.optString("data", "") }
        ToolJsonResult(ok = ok, count = count, log = log, message = msg)
    } catch (_: Throwable) {
        ToolJsonResult(false, 0, "", "Invalid JSON")
    }

    private fun countFilesOnDisk(dir: File): Pair<Int, Int> {
        if (!dir.isDirectory) return 0 to 0
        var nonEmpty = 0
        var empty = 0
        dir.walkTopDown().forEach { f ->
            if (f.isFile && !f.name.endsWith(".tmp")) {
                if (f.length() > 0L) nonEmpty++ else empty++
            }
        }
        return nonEmpty to empty
    }

    private fun snapshotFilesOnDisk(dir: File): Map<String, Pair<Long, Long>> {
        if (!dir.isDirectory) return emptyMap()
        val snap = HashMap<String, Pair<Long, Long>>()
        dir.walkTopDown().forEach { f ->
            if (f.isFile && !f.name.endsWith(".tmp")) {
                snap[f.absolutePath] = f.length() to f.lastModified()
            }
        }
        return snap
    }

    fun unpackPakFlow(
        files: List<File>,
        outputDir: File,
        options: PakUnpackOptions,
    ): Flow<TaskProgress> = flow {
        emit(TaskProgress(0, 100, "Starting", files.firstOrNull()?.name ?: ""))
        val bridge = pyBridge()
        if (bridge != null && files.size == 1) {
            var bridgeNote: String? = null
            try {
                val temp = outputDir.resolve(".tmp").apply { mkdirs() }.absolutePath
                val before = snapshotFilesOnDisk(outputDir)
                val json = bridge.callAttr(
                    "unpack_pak",
                    files.first().absolutePath,
                    outputDir.absolutePath,
                    temp,
                    options.luaOnly,
                    options.decompileLua,
                    options.tolerant,
                ).toString()
                val parsed = parseResult(json)
                val after = snapshotFilesOnDisk(outputDir)
                var newNonEmpty = 0
                var newEmpty = 0
                for ((path, meta) in after) {
                    if (before[path] != meta) {
                        if (meta.first > 0L) newNonEmpty++ else newEmpty++
                    }
                }
                if (parsed.ok && newNonEmpty > 0) {
                    val (totalNonEmpty, totalEmpty) = countFilesOnDisk(outputDir)
                    val verifiedCount = newNonEmpty.coerceAtLeast(if (totalNonEmpty > 0) totalNonEmpty else 0)
                    val summary = parsed.message.ifBlank {
                        "Unpacked $verifiedCount non-empty file(s)" + if (newEmpty > 0) " ($newEmpty empty)" else ""
                    }
                    val verifiedLog = buildString {
                        if (parsed.log.isNotBlank()) appendLine(parsed.log)
                        append("[VERIFY] Extracted nonEmpty=$newNonEmpty, empty=$newEmpty (totalNonEmpty=$totalNonEmpty, totalEmpty=$totalEmpty)")
                    }
                    emit(
                        TaskProgress(
                            100,
                            100,
                            "Done",
                            files.first().name,
                            result = ToolJsonResult(ok = true, count = verifiedCount, log = verifiedLog, message = summary),
                        )
                    )
                    return@flow
                }
                bridgeNote = if (!parsed.ok) {
                    "rjcore unpack failed: ${parsed.message}"
                } else {
                    "rjcore unpack produced 0 non-empty files (empty=$newEmpty)"
                }
                android.util.Log.w("RJToolBridge", "$bridgeNote; falling back to PakTool")
            } catch (t: Throwable) {
                bridgeNote = "rjcore unpack error: ${t.message ?: t.javaClass.simpleName}"
                android.util.Log.w("RJToolBridge", "$bridgeNote; falling back to PakTool")
            }
            // Fall back cleanly to the verified streaming Kotlin PakTool.
            PakTool.unpackPakFiles(files, outputDir, options).collect { progress ->
                val res = progress.result
                if (res != null && !res.ok && bridgeNote != null) {
                    val combinedLog = listOf(bridgeNote, res.log).filter { it.isNotBlank() }.joinToString("\n")
                    emit(progress.copy(result = res.copy(log = combinedLog)))
                } else {
                    emit(progress)
                }
            }
            return@flow
        }
        PakTool.unpackPakFiles(files, outputDir, options).collect { emit(it) }
    }.flowOn(Dispatchers.IO)

    fun repackPakFlow(
        originalPaks: List<File>,
        editedDir: File,
        outputDir: File,
        indexCsvFile: File?,
        mode: PakCustomMode,
        explicitOutputFile: File? = null,
    ): Flow<TaskProgress> = flow {
        emit(TaskProgress(0, 100, "Starting", ""))
        val bridge = pyBridge()
        if (bridge != null && originalPaks.size == 1) {
            try {
                val temp = outputDir.resolve(".tmp").apply { mkdirs() }.absolutePath
                val outFile = explicitOutputFile ?: outputDir.resolve("repacked.pak")
                val idx = indexCsvFile?.absolutePath ?: ""
                val json = bridge.callAttr(
                    "repack_pak",
                    originalPaks.first().absolutePath,
                    editedDir.absolutePath,
                    outFile.absolutePath,
                    idx,
                    temp,
                ).toString()
                val parsed = parseResult(json)
                if (parsed.ok && outFile.isFile && outFile.length() > 0L) {
                    emit(TaskProgress(100, 100, "Done", outFile.name, result = parsed))
                    return@flow
                }
                android.util.Log.w("RJToolBridge", "rjcore repack unsuccessful (${parsed.message}); falling back to PakTool")
            } catch (t: Throwable) {
                android.util.Log.w("RJToolBridge", "rjcore repack error (${t.message}); falling back to PakTool")
            }
        }
        PakTool.repackPakFiles(
            originalPaks = originalPaks,
            editedDir = editedDir,
            outputDir = outputDir,
            indexCsvFile = indexCsvFile,
            mode = mode,
            explicitOutputFile = explicitOutputFile,
        ).collect { emit(it) }
    }.flowOn(Dispatchers.IO)

    // Lua decompile: use Kotlin LuaTool (LuaJ + unluac.jar), not rjcore
    fun decompileLuaFlow(
        files: List<File>,
        outputDir: File,
        tolerant: Boolean,
    ): Flow<TaskProgress> = LuaTool.decompileLuaFiles(files, outputDir, tolerant)

    // Lua compile: use Kotlin LuaTool (LuaJ), not rjcore
    fun compileLuaFlow(
        files: List<File>,
        outputDir: File,
        options: LuaCompileOptions,
    ): Flow<TaskProgress> = LuaTool.compileLuaFiles(files, outputDir, options)

    suspend fun android_unpack_pak(
        inputDir: String,
        outputDir: String,
        options: String = "{}",
    ): String = withContext(Dispatchers.IO) {
        val json = parseOptionsJson(options)
            ?: return@withContext ToolJsonResult(false, 0, "", "Invalid JSON").toJsonString()
        val opts = PakUnpackOptions.fromJson(json)
        val files = collectInputs(inputDir, ".pak")
        val final = unpackPakFlow(files, File(outputDir), opts).lastOrNull()
        final?.result?.toJsonString() ?: ToolJsonResult(false, 0, "", "No unpack result emitted").toJsonString()
    }

    suspend fun android_repack_pak(
        inputDir: String,
        editedDir: String,
        outputPak: String,
        indexCsv: String = "",
    ): String = withContext(Dispatchers.IO) {
        val origPaks = if (inputDir.isBlank()) emptyList() else collectInputs(inputDir, ".pak")
        val mode = if (indexCsv.isNotBlank()) PakCustomMode.INDEX else PakCustomMode.EDITED
        val csvFile = indexCsv.takeIf { it.isNotBlank() }?.let(::File)
        val outPath = File(outputPak)
        val hasExplicitPakName = outPath.name.lowercase().endsWith(".pak")
        val outDir = if (hasExplicitPakName) outPath.parentFile ?: File(".") else outPath
        val explicitFile = if (hasExplicitPakName) outPath else null
        val final = repackPakFlow(origPaks, File(editedDir), outDir, csvFile, mode, explicitFile).lastOrNull()
        final?.result?.toJsonString() ?: ToolJsonResult(false, 0, "", "No repack result emitted").toJsonString()
    }

    suspend fun android_decompile_lua(
        inputDir: String,
        outputDir: String,
        tolerant: Boolean = true,
    ): String = withContext(Dispatchers.IO) {
        val files = collectInputs(inputDir, ".lua")
        val final = decompileLuaFlow(files, File(outputDir), tolerant).lastOrNull()
        final?.result?.toJsonString() ?: ""
    }

    suspend fun android_compile_lua(
        inputDir: String,
        outputDir: String,
        options: String = "{}",
    ): String = withContext(Dispatchers.IO) {
        val json = parseOptionsJson(options)
            ?: return@withContext ToolJsonResult(false, 0, "", "Invalid JSON").toJsonString()
        val opts = LuaCompileOptions.fromJson(json)
        val files = collectInputs(inputDir, ".lua")
        val final = compileLuaFlow(files, File(outputDir), opts).lastOrNull()
        final?.result?.toJsonString() ?: ""
    }

    private fun parseOptionsJson(raw: String): JSONObject? =
        try {
            if (raw.isBlank()) JSONObject() else JSONObject(raw)
        } catch (_: JSONException) {
            null
        }

    private fun collectInputs(path: String, extension: String): List<File> {
        val file = File(path)
        val ext = extension.lowercase()
        return when {
            file.isFile -> listOf(file)
            file.isDirectory -> file.listFiles { f ->
                f.isFile && f.canRead() && f.name.lowercase().endsWith(ext)
            }?.sortedBy { it.name.lowercase() }.orEmpty()
            else -> emptyList()
        }
    }

    fun emptyErrorFlow(message: String): Flow<TaskProgress> = flow {
        emit(TaskProgress(0, 100, "Error", "", result = ToolJsonResult(false, 0, message, message)))
    }
}
