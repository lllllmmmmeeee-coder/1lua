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

    private fun normalizeResult(json: String): String = try {
        val o = JSONObject(json)
        JSONObject().apply {
            put("ok", o.optBoolean("ok", false))
            put("count", o.optInt("count", 0))
            put("log", o.optString("log", ""))
            put("message", o.optString("message", ""))
        }.toString()
    } catch (_: Throwable) {
        JSONObject().apply {
            put("ok", false)
            put("count", 0)
            put("log", "")
            put("message", "Invalid JSON")
        }.toString()
    }

    fun unpackPakFlow(
        files: List<File>,
        outputDir: File,
        options: PakUnpackOptions,
    ): Flow<TaskProgress> = flow {
        emit(TaskProgress(0, 100, "Starting", files.firstOrNull()?.name ?: "", null))
        val bridge = pyBridge()
        if (bridge != null && files.isNotEmpty()) {
            try {
                val temp = outputDir.resolve(".tmp").apply { mkdirs() }.absolutePath
                val json = bridge.callAttr(
                    "unpack_pak",
                    files.first().absolutePath,
                    outputDir.absolutePath,
                    temp,
                ).toString()
                emit(TaskProgress(100, 100, "Done", files.first().name, normalizeResult(json)))
                return@flow
            } catch (_: Throwable) {
            }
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
        emit(TaskProgress(0, 100, "Starting", "", null))
        val bridge = pyBridge()
        if (bridge != null && originalPaks.isNotEmpty()) {
            try {
                val temp = outputDir.resolve(".tmp").apply { mkdirs() }.absolutePath
                val out = (explicitOutputFile ?: outputDir.resolve("repacked.pak")).absolutePath
                val idx = indexCsvFile?.absolutePath ?: ""
                val json = bridge.callAttr(
                    "repack_pak",
                    originalPaks.first().absolutePath,
                    editedDir.absolutePath,
                    out,
                    idx,
                    temp,
                ).toString()
                emit(TaskProgress(100, 100, "Done", "", normalizeResult(json)))
                return@flow
            } catch (_: Throwable) {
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

    fun decompileLuaFlow(
        files: List<File>,
        outputDir: File,
        tolerant: Boolean,
    ): Flow<TaskProgress> = flow {
        emit(TaskProgress(0, 100, "Starting", files.firstOrNull()?.name ?: "", null))
        val bridge = pyBridge()
        if (bridge != null && files.isNotEmpty()) {
            try {
                val temp = outputDir.resolve(".tmp").apply { mkdirs() }.absolutePath
                val json = bridge.callAttr(
                    "decompile_lua",
                    files.first().absolutePath,
                    outputDir.absolutePath,
                    temp,
                    tolerant,
                ).toString()
                emit(TaskProgress(100, 100, "Done", files.first().name, normalizeResult(json)))
                return@flow
            } catch (_: Throwable) {
            }
        }
        LuaTool.decompileLuaFiles(files, outputDir, tolerant).collect { emit(it) }
    }.flowOn(Dispatchers.IO)

    fun compileLuaFlow(
        files: List<File>,
        outputDir: File,
        options: LuaCompileOptions,
    ): Flow<TaskProgress> = flow {
        emit(TaskProgress(0, 100, "Starting", files.firstOrNull()?.name ?: "", null))
        val bridge = pyBridge()
        if (bridge != null && files.isNotEmpty()) {
            try {
                val temp = outputDir.resolve(".tmp").apply { mkdirs() }.absolutePath
                val json = bridge.callAttr(
                    "compile_lua",
                    files.first().absolutePath,
                    outputDir.absolutePath,
                    temp,
                    "MEDIUM",
                    options.toString(),
                ).toString()
                emit(TaskProgress(100, 100, "Done", files.first().name, normalizeResult(json)))
                return@flow
            } catch (_: Throwable) {
            }
        }
        LuaTool.compileLuaFiles(files, outputDir, options).collect { emit(it) }
    }.flowOn(Dispatchers.IO)

    suspend fun android_unpack_pak(
        inputDir: String,
        outputDir: String,
        options: String = "{}",
    ): String = withContext(Dispatchers.IO) {
        val bridge = pyBridge()
        if (bridge != null) {
            try {
                val temp = File(outputDir, ".tmp").apply { mkdirs() }.absolutePath
                return@withContext normalizeResult(
                    bridge.callAttr("unpack_pak", inputDir, outputDir, temp).toString()
                )
            } catch (_: Throwable) {
            }
        }
        val json = parseOptionsJson(options)
            ?: return@withContext errorJson("Invalid JSON")
        val opts = PakUnpackOptions.fromJson(json)
        val files = collectInputs(inputDir, ".pak")
        val final = unpackPakFlow(files, File(outputDir), opts).lastOrNull()
        final?.result ?: errorJson("No result")
    }

    suspend fun android_repack_pak(
        inputDir: String,
        editedDir: String,
        outputPak: String,
        indexCsv: String = "",
    ): String = withContext(Dispatchers.IO) {
        val bridge = pyBridge()
        if (bridge != null) {
            try {
                val temp = File(outputPak).parentFile?.resolve(".tmp")?.apply { mkdirs() }?.absolutePath ?: "/tmp"
                return@withContext normalizeResult(
                    bridge.callAttr("repack_pak", inputDir, editedDir, outputPak, indexCsv, temp).toString()
                )
            } catch (_: Throwable) {
            }
        }
        val origPaks = if (inputDir.isBlank()) emptyList() else collectInputs(inputDir, ".pak")
        val mode = if (indexCsv.isNotBlank()) PakCustomMode.INDEX else PakCustomMode.EDITED
        val csvFile = indexCsv.takeIf { it.isNotBlank() }?.let(::File)
        val outPath = File(outputPak)
        val hasExplicitPakName = outPath.name.lowercase().endsWith(".pak")
        val outDir = if (hasExplicitPakName) outPath.parentFile ?: File(".") else outPath
        val explicitFile = if (hasExplicitPakName) outPath else null
        val final = repackPakFlow(origPaks, File(editedDir), outDir, csvFile, mode, explicitFile).lastOrNull()
        final?.result ?: errorJson("No result")
    }

    suspend fun android_decompile_lua(
        inputDir: String,
        outputDir: String,
        tolerant: Boolean = true,
    ): String = withContext(Dispatchers.IO) {
        val bridge = pyBridge()
        if (bridge != null) {
            try {
                val temp = File(outputDir, ".tmp").apply { mkdirs() }.absolutePath
                return@withContext normalizeResult(
                    bridge.callAttr("decompile_lua", inputDir, outputDir, temp, tolerant).toString()
                )
            } catch (_: Throwable) {
            }
        }
        val files = collectInputs(inputDir, ".lua")
        val final = decompileLuaFlow(files, File(outputDir), tolerant).lastOrNull()
        final?.result ?: errorJson("No result")
    }

    suspend fun android_compile_lua(
        inputDir: String,
        outputDir: String,
        options: String = "{}",
    ): String = withContext(Dispatchers.IO) {
        val bridge = pyBridge()
        if (bridge != null) {
            try {
                val temp = File(outputDir, ".tmp").apply { mkdirs() }.absolutePath
                return@withContext normalizeResult(
                    bridge.callAttr("compile_lua", inputDir, outputDir, temp, "MEDIUM", options).toString()
                )
            } catch (_: Throwable) {
            }
        }
        val json = parseOptionsJson(options)
            ?: return@withContext errorJson("Invalid JSON")
        val opts = LuaCompileOptions.fromJson(json)
        val files = collectInputs(inputDir, ".lua")
        val final = compileLuaFlow(files, File(outputDir), opts).lastOrNull()
        final?.result ?: errorJson("No result")
    }

    private fun errorJson(msg: String): String = JSONObject().apply {
        put("ok", false)
        put("count", 0)
        put("log", msg)
        put("message", msg)
    }.toString()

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
        emit(TaskProgress(0, 100, "Error", "", errorJson(message)))
    }
}
