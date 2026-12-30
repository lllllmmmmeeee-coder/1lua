package com.example.tools

import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.lastOrNull
import org.json.JSONException
import org.json.JSONObject

/**
 * Unified open bridge implementing the exact RJTool API contract:
 * - android_unpack_pak(inputDir, outputDir, options) -> JSON
 * - android_repack_pak(inputDir, editedDir, outputPak, indexCsv) -> JSON
 * - android_decompile_lua(inputDir, outputDir, tolerant) -> JSON
 * - android_compile_lua(inputDir, outputDir, options) -> JSON
 *
 * Also exposes streaming Flow helpers consumed directly by RJToolViewModel so every UI action
 * flows through one verified execution layer with zero dead code.
 */
object RJToolBridge {
    fun unpackPakFlow(
        files: List<File>,
        outputDir: File,
        options: PakUnpackOptions,
    ): Flow<TaskProgress> = PakTool.unpackPakFiles(files, outputDir, options)

    fun repackPakFlow(
        originalPaks: List<File>,
        editedDir: File,
        outputDir: File,
        indexCsvFile: File?,
        mode: PakCustomMode,
        explicitOutputFile: File? = null,
    ): Flow<TaskProgress> = PakTool.repackPakFiles(
        originalPaks = originalPaks,
        editedDir = editedDir,
        outputDir = outputDir,
        indexCsvFile = indexCsvFile,
        mode = mode,
        explicitOutputFile = explicitOutputFile,
    )

    fun decompileLuaFlow(
        files: List<File>,
        outputDir: File,
        tolerant: Boolean,
    ): Flow<TaskProgress> = LuaTool.decompileLuaFiles(files, outputDir, tolerant)

    fun compileLuaFlow(
        files: List<File>,
        outputDir: File,
        options: LuaCompileOptions,
    ): Flow<TaskProgress> = LuaTool.compileLuaFiles(files, outputDir, options)

    suspend fun android_unpack_pak(
        inputDir: String,
        outputDir: String,
        options: String = "{}",
    ): String {
        val json = parseOptionsJson(options)
            ?: return ToolJsonResult(false, 0, "", "Invalid JSON options passed to android_unpack_pak").toJsonString()
        val opts = PakUnpackOptions.fromJson(json)
        val files = collectInputs(inputDir, ".pak")
        val final = unpackPakFlow(files, File(outputDir), opts).lastOrNull()
        return (final?.result ?: ToolJsonResult(false, 0, "", "No result emitted")).toJsonString()
    }

    suspend fun android_repack_pak(
        inputDir: String,
        editedDir: String,
        outputPak: String,
        indexCsv: String = "",
    ): String {
        val origPaks = if (inputDir.isBlank()) emptyList() else collectInputs(inputDir, ".pak")
        val mode = if (indexCsv.isNotBlank()) PakCustomMode.INDEX else PakCustomMode.EDITED
        val csvFile = indexCsv.takeIf { it.isNotBlank() }?.let(::File)
        val outPath = File(outputPak)
        val hasExplicitPakName = outPath.name.lowercase().endsWith(".pak")
        val outDir = if (hasExplicitPakName) outPath.parentFile ?: File(".") else outPath
        val explicitFile = if (hasExplicitPakName) outPath else null
        val final = repackPakFlow(origPaks, File(editedDir), outDir, csvFile, mode, explicitFile).lastOrNull()
        return (final?.result ?: ToolJsonResult(false, 0, "", "No result emitted")).toJsonString()
    }

    suspend fun android_decompile_lua(
        inputDir: String,
        outputDir: String,
        tolerant: Boolean = true,
    ): String {
        val files = collectInputs(inputDir, ".lua")
        val final = decompileLuaFlow(files, File(outputDir), tolerant).lastOrNull()
        return (final?.result ?: ToolJsonResult(false, 0, "", "No result emitted")).toJsonString()
    }

    suspend fun android_compile_lua(
        inputDir: String,
        outputDir: String,
        options: String = "{}",
    ): String {
        val json = parseOptionsJson(options)
            ?: return ToolJsonResult(false, 0, "", "Invalid JSON options passed to android_compile_lua").toJsonString()
        val opts = LuaCompileOptions.fromJson(json)
        val files = collectInputs(inputDir, ".lua")
        val final = compileLuaFlow(files, File(outputDir), opts).lastOrNull()
        return (final?.result ?: ToolJsonResult(false, 0, "", "No result emitted")).toJsonString()
    }

    private fun parseOptionsJson(raw: String): JSONObject? {
        if (raw.isBlank()) return JSONObject()
        return try {
            JSONObject(raw)
        } catch (_: JSONException) {
            null
        }
    }

    private fun collectInputs(path: String, extension: String): List<File> {
        val file = File(path)
        val normExt = extension.lowercase()
        return when {
            file.isFile -> listOf(file)
            file.isDirectory -> file.listFiles { f ->
                f.isFile && f.canRead() && f.name.lowercase().endsWith(normExt)
            }?.sortedBy { it.name.lowercase() }.orEmpty()
            else -> emptyList()
        }
    }

    fun emptyErrorFlow(message: String): Flow<TaskProgress> = flowOf(
        TaskProgress(
            current = 0,
            total = 100,
            stage = "Error",
            fileName = "",
            result = ToolJsonResult(ok = false, count = 0, log = message, message = message),
        )
    )
}
