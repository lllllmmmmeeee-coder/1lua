package com.example.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.tools.FileItem
import com.example.tools.LuaCompileOptions
import com.example.tools.LuaSortOrder
import com.example.tools.PakCustomMode
import com.example.tools.ToolMode
import java.io.File
import java.io.IOException

/**
 * Manages the RJTOOL workspace hierarchy ({PAK_ORIGINAL, PAK_UNPACK, EDITTED, LUA_ORIGINAL, LUA_UNPACK, RESULT_PAK}),
 * index.csv extraction, and persisted user preferences.
 */
object WorkspaceManager {
    const val PREFS_NAME = "rjtool_preferences"
    val SUB_DIRS = listOf(
        "PAK_ORIGINAL",
        "PAK_UNPACK",
        "LUA_ORIGINAL",
        "LUA_UNPACK",
        "EDITTED",
        "RESULT_PAK",
    )

    /** Resolves primary workspace path dynamically via Environment.getExternalStorageDirectory(). */
    val ROOT_DIR: File
        get() = StorageHelper.primaryWorkspaceDir()

    fun activeRootDir(context: Context): File = StorageHelper.resolveWorkspace(context).rootDir

    fun subDir(name: String): File = File(ROOT_DIR, name)

    fun subDir(rootDir: File, name: String): File = File(rootDir, name)

    fun hasStorageAccess(context: Context): Boolean = StorageHelper.hasAllFilesAccess(context)

    fun ensureWorkspaceDirectories(rootDir: File = ROOT_DIR): Result<File> = runCatching {
        StorageHelper.ensureDirectory(rootDir).getOrThrow()

        // Migrate legacy LUA_EDIT folder if present and EDITTED does not exist yet.
        val legacyEdit = File(rootDir, "LUA_EDIT")
        val edited = File(rootDir, "EDITTED")
        if (legacyEdit.isDirectory && !edited.exists()) {
            if (!legacyEdit.renameTo(edited)) {
                throw IOException("Failed to migrate legacy LUA_EDIT folder to EDITTED")
            }
        }

        SUB_DIRS.forEach { name ->
            StorageHelper.ensureDirectory(File(rootDir, name)).getOrThrow()
        }
        rootDir
    }

    /** Atomically extracts bundled index.csv into [rootDir] with explicit permission/IO validation. */
    fun ensureIndexCsv(context: Context, rootDir: File = activeRootDir(context)): Result<File> = runCatching {
        ensureWorkspaceDirectories(rootDir).getOrThrow()
        val target = File(rootDir, "index.csv")
        if (target.isFile && target.length() > 0L && target.canRead()) {
            return@runCatching target
        }
        context.assets.open("index.csv").use { input ->
            StorageHelper.atomicWriteStream(target, input, bufferSize = 256 * 1024).getOrThrow()
        }
        if (!target.isFile || target.length() <= 0L) {
            throw IOException("Extracted index.csv is empty or missing")
        }
        target
    }

    fun listInputFilesResult(
        rootDir: File,
        mode: ToolMode,
        sortOrder: LuaSortOrder,
    ): Result<List<FileItem>> {
        val dir = File(rootDir, mode.inputFolder)
        return StorageHelper.listFilesResult(
            dir = dir,
            extension = mode.fileExtension,
            sortOrder = sortOrder,
            useLuaSort = (mode == ToolMode.LUA_DECOMPILE || mode == ToolMode.LUA_COMPILE),
        )
    }

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun readCompileOptions(prefs: SharedPreferences): LuaCompileOptions = LuaCompileOptions(
        stripDebug = prefs.getBoolean("lua_strip_debug", false),
        verifyBytecode = prefs.getBoolean("lua_verify_bytecode", true),
        emitDisassembly = prefs.getBoolean("lua_emit_disassembly", false),
    )

    fun writeCompileOptions(prefs: SharedPreferences, options: LuaCompileOptions) {
        prefs.edit()
            .putBoolean("lua_strip_debug", options.stripDebug)
            .putBoolean("lua_verify_bytecode", options.verifyBytecode)
            .putBoolean("lua_emit_disassembly", options.emitDisassembly)
            .apply()
    }

    fun readCustomMode(prefs: SharedPreferences): PakCustomMode =
        PakCustomMode.fromKey(prefs.getString("pak_custom_mode", PakCustomMode.INDEX.key))
}
