package com.example.tools

import java.io.File
import org.json.JSONObject

enum class ToolMode(
    val id: Int,
    val inputFolder: String,
    val outputFolder: String,
    val usesEditedFolder: Boolean,
    val fileExtension: String,
) {
    PAK_UNPACK(1, "PAK_ORIGINAL", "PAK_UNPACK", false, ".pak"),
    PAK_REPACK(2, "PAK_ORIGINAL", "RESULT_PAK", true, ".pak"),
    LUA_DECOMPILE(3, "LUA_ORIGINAL", "LUA_UNPACK", false, ".lua"),
    LUA_COMPILE(4, "LUA_UNPACK", "EDITTED", true, ".lua"),
}

enum class LuaSortOrder(val key: String) {
    MODIFIED_DESC("modified_desc"),
    NAME_ASC("name_asc"),
    MODIFIED_ASC("modified_asc");

    companion object {
        fun fromKey(key: String?): LuaSortOrder =
            entries.firstOrNull { it.key == key } ?: MODIFIED_DESC
    }
}

enum class PakCustomMode(val key: String) {
    INDEX("index"),
    EDITED("edited");

    companion object {
        fun fromKey(key: String?): PakCustomMode =
            if (key == EDITED.key) EDITED else INDEX
    }
}

/**
 * Real LuaJ compilation options — every flag maps directly to a concrete compiler action:
 * - [stripDebug]: passed to LuaJ DumpState.dump(..., strip) to omit source/local/line debug info.
 * - [verifyBytecode]: re-loads emitted bytecode via LoadState.undump to confirm validity.
 * - [emitDisassembly]: writes a companion `.lasm` disassembly listing alongside the compiled `.lua`.
 */
data class LuaCompileOptions(
    val stripDebug: Boolean = false,
    val verifyBytecode: Boolean = true,
    val emitDisassembly: Boolean = false,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("strip_debug", stripDebug)
        put("verify_bytecode", verifyBytecode)
        put("emit_disassembly", emitDisassembly)
    }

    companion object {
        fun fromJson(json: JSONObject): LuaCompileOptions = LuaCompileOptions(
            stripDebug = json.optBoolean("strip_debug", false),
            verifyBytecode = json.optBoolean("verify_bytecode", true),
            emitDisassembly = json.optBoolean("emit_disassembly", false),
        )
    }
}

data class PakUnpackOptions(
    val luaOnly: Boolean = false,
    val decompileLua: Boolean = false,
    val tolerant: Boolean = true,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("pak_lua_only", luaOnly)
        put("pak_decompile_lua", decompileLua)
        put("lua_decompile_tolerant", tolerant)
    }

    companion object {
        fun fromJson(json: JSONObject): PakUnpackOptions = PakUnpackOptions(
            luaOnly = json.optBoolean("pak_lua_only", false),
            decompileLua = json.optBoolean("pak_decompile_lua", false),
            tolerant = json.optBoolean("lua_decompile_tolerant", true),
        )
    }
}

data class ToolJsonResult(
    val ok: Boolean,
    val count: Int,
    val log: String,
    val message: String,
) {
    fun toJsonString(): String = JSONObject().apply {
        put("ok", ok)
        put("count", count)
        put("log", log)
        put("message", message)
    }.toString()
}

data class TaskProgress(
    val current: Int,
    val total: Int,
    val stage: String,
    val fileName: String,
    val logLine: String? = null,
    val elapsedSeconds: Double = 0.0,
    val result: ToolJsonResult? = null,
) {
    val fraction: Float
        get() = if (total > 0) (current.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
}

data class FileItem(
    val file: File,
    val name: String,
    val sizeBytes: Long,
    val lastModified: Long,
)
