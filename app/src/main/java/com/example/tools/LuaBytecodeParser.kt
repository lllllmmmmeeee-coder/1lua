package com.example.tools

import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Complete pure Kotlin binary chunk parser for Lua 5.1, 5.2, 5.3, and 5.4 bytecode.
 * Handles endianness, integer/size_t/instruction/number widths, Lua 5.3/5.4 LUAC_DATA checks,
 * Lua 5.4 variable-length unsigned integers, and full recursive prototype parsing.
 */
object LuaBytecodeParser {
    val LUA_SIGNATURE = byteArrayOf(0x1B, 'L'.code.toByte(), 'u'.code.toByte(), 'a'.code.toByte())
    private val LUAJIT_SIGNATURE = byteArrayOf(0x1B, 'L'.code.toByte(), 'J'.code.toByte())
    private val LUAC_DATA = byteArrayOf(0x19, 0x93.toByte(), 0x0D, 0x0A, 0x1A, 0x0A)
    private const val LUAC_INT_EXPECTED = 0x5678L
    private const val LUAC_NUM_EXPECTED = 370.5
    private const val MAX_COUNT = 2_000_000
    private const val MAX_STRING_BYTES = 16 * 1024 * 1024
    private const val MAX_NESTING_DEPTH = 64

    sealed class LuaConst {
        data object Nil : LuaConst()
        data class Bool(val value: Boolean) : LuaConst()
        data class IntNum(val value: Long) : LuaConst()
        data class FloatNum(val value: Double) : LuaConst()
        data class Str(val value: String) : LuaConst()

        fun toLuaLiteral(): String = when (this) {
            Nil -> "nil"
            is Bool -> value.toString()
            is IntNum -> value.toString()
            is FloatNum -> {
                if (value.isNaN()) "(0/0)"
                else if (value.isInfinite()) if (value > 0) "math.huge" else "-math.huge"
                else if (value % 1.0 == 0.0 && value >= Long.MIN_VALUE / 2 && value <= Long.MAX_VALUE / 2) value.toLong().toString()
                else value.toString()
            }
            is Str -> escapeLuaString(value)
        }
    }

    data class LuaUpvalueDesc(val inStack: Boolean, val idx: Int, val kind: Int = 0)
    data class LuaLocalDesc(val name: String, val startPc: Int, val endPc: Int)

    data class LuaPrototype(
        val source: String,
        val lineDefined: Int,
        val lastLineDefined: Int,
        val numParams: Int,
        val isVararg: Int,
        val maxStackSize: Int,
        val code: IntArray,
        val constants: List<LuaConst>,
        val upvalues: List<LuaUpvalueDesc>,
        val protos: List<LuaPrototype>,
        val lineInfo: IntArray,
        val locals: List<LuaLocalDesc>,
        val upvalueNames: List<String>,
    )

    data class LuaHeader(
        val major: Int,
        val minor: Int,
        val format: Int,
        val littleEndian: Boolean,
        val intSize: Int,
        val sizeTSize: Int,
        val instrSize: Int,
        val integerSize: Int,
        val numberSize: Int,
        val headerLength: Int,
    ) {
        val versionString: String get() = "$major.$minor"
    }

    data class LuaChunk(
        val header: LuaHeader,
        val root: LuaPrototype,
    )

    fun hasSignature(data: ByteArray): Boolean =
        data.size >= 4 &&
            data[0] == LUA_SIGNATURE[0] &&
            data[1] == LUA_SIGNATURE[1] &&
            data[2] == LUA_SIGNATURE[2] &&
            data[3] == LUA_SIGNATURE[3]

    fun isLuaJitBytecode(data: ByteArray): Boolean =
        data.size >= 3 &&
            data[0] == LUAJIT_SIGNATURE[0] &&
            data[1] == LUAJIT_SIGNATURE[1] &&
            data[2] == LUAJIT_SIGNATURE[2]

    /**
     * Distinguishes plain UTF-8 Lua source text from unrecognized binary blobs (e.g. encrypted
     * payloads, archives, or non-Lua bytecode) so the decompiler rejects binary garbage instead of
     * copying it through as "plain text Lua source".
     */
    fun isLikelyBinaryNonLua(data: ByteArray): Boolean {
        if (data.isEmpty()) return false
        if (hasSignature(data) || isLuaJitBytecode(data)) return true
        // UTF-16 BOM text is still text, not binary garbage.
        if (data.size >= 2) {
            val b0 = data[0].toInt() and 0xFF
            val b1 = data[1].toInt() and 0xFF
            if ((b0 == 0xFF && b1 == 0xFE) || (b0 == 0xFE && b1 == 0xFF)) return false
        }
        val sampleLen = data.size.coerceAtMost(4096)
        var controlCount = 0
        for (i in 0 until sampleLen) {
            val b = data[i].toInt() and 0xFF
            if (b == 0) return true
            if (b < 0x09 || (b in 0x0E..0x1F && b != 0x1B)) controlCount++
        }
        return data[0] == 0x1B.toByte() || (controlCount * 10 > sampleLen)
    }

    fun parse(raw: ByteArray, tolerant: Boolean = false): LuaChunk {
        if (isLuaJitBytecode(raw)) {
            throw UnsupportedOperationException("LuaJIT bytecode (\\x1bLJ) is not supported (supported: Lua 5.1, 5.2, 5.3, 5.4)")
        }
        if (!hasSignature(raw)) {
            throw IllegalArgumentException("Not a valid Lua binary chunk (missing \\x1bLua signature)")
        }
        if (raw.size < 12) {
            throw IllegalArgumentException("Lua binary chunk is truncated (${raw.size} bytes)")
        }
        val ver = raw[4].toInt() and 0xFF
        val major = (ver shr 4) and 0x0F
        val minor = ver and 0x0F
        if (major != 5 || minor !in 1..4) {
            throw UnsupportedOperationException("Unsupported Lua bytecode version $major.$minor (supported: 5.1, 5.2, 5.3, 5.4)")
        }
        val fmt = raw[5].toInt() and 0xFF
        if (fmt != 0 && !tolerant) {
            throw UnsupportedOperationException("Non-standard Lua bytecode format: $fmt")
        }

        val reader = ChunkReader(raw)
        reader.pos = 6
        val header = parseHeader(reader, major, minor, fmt, tolerant)
        reader.littleEndian = header.littleEndian
        reader.intSize = header.intSize
        reader.sizeTSize = header.sizeTSize
        reader.instrSize = header.instrSize
        reader.integerSize = header.integerSize
        reader.numberSize = header.numberSize
        reader.headerVersion = header.versionString

        val expectedUpvalues = if (minor >= 3) reader.readU8() else -1
        val bodyStart = reader.pos
        val root = if (minor == 3 && tolerant) {
            try {
                parseProto(reader, minor, depth = 0, tolerant = false, compact53 = false)
            } catch (stdErr: Exception) {
                // Retry non-standard Lua 5.3 compact debug lines (1-byte deltas + abslineinfo) only if strict parse fails.
                try {
                    reader.pos = bodyStart
                    parseProto(reader, minor, depth = 0, tolerant = true, compact53 = true)
                } catch (_: Exception) {
                    reader.pos = bodyStart
                    try {
                        parseProto(reader, minor, depth = 0, tolerant = true, compact53 = false)
                    } catch (_: Exception) {
                        throw stdErr
                    }
                }
            }
        } else {
            parseProto(reader, minor, depth = 0, tolerant = tolerant, compact53 = false)
        }

        if (expectedUpvalues >= 0 && root.upvalues.size != expectedUpvalues && !tolerant) {
            throw IllegalStateException("Main chunk upvalue mismatch: got ${root.upvalues.size}, expected $expectedUpvalues")
        }
        return LuaChunk(header, root)
    }

    private fun parseHeader(
        r: ChunkReader,
        major: Int,
        minor: Int,
        fmt: Int,
        tolerant: Boolean,
    ): LuaHeader {
        return when (minor) {
            1, 2 -> {
                val endianByte = r.readU8()
                if (endianByte != 0 && endianByte != 1) {
                    throw IllegalArgumentException(
                        "Invalid Lua $major.$minor endianness byte: $endianByte (0x${endianByte.toString(16)}; expected 0=BE or 1=LE)"
                    )
                }
                val le = endianByte == 1
                val intSize = r.readU8().also { validateSize("intSize", it, intArrayOf(2, 4, 8)) }
                val sizeTSize = r.readU8().also { validateSize("sizeTSize", it, intArrayOf(4, 8)) }
                val instrSize = r.readU8().also { validateSize("instrSize", it, intArrayOf(4, 8)) }
                val numSize = r.readU8().also { validateSize("numSize", it, intArrayOf(4, 8)) }
                val integralFlag = r.readU8()
                if (integralFlag != 0 && integralFlag != 1 && !tolerant) {
                    throw IllegalArgumentException(
                        "Invalid Lua $major.$minor integral flag: $integralFlag (expected 0 or 1)"
                    )
                }
                if (minor == 2) {
                    val tail = r.readBytes(6)
                    if (!tail.contentEquals(LUAC_DATA) && !tolerant) {
                        throw IllegalArgumentException("Corrupt Lua 5.2 LUAC_TAIL header marker")
                    }
                }
                LuaHeader(major, minor, fmt, le, intSize, sizeTSize, instrSize, intSize, numSize, r.pos)
            }
            3 -> {
                val data = r.readBytes(6)
                if (!data.contentEquals(LUAC_DATA) && !tolerant) {
                    throw IllegalArgumentException("Corrupt Lua 5.3 LUAC_DATA header marker")
                }
                val intSize = r.readU8().also { validateSize("intSize", it, intArrayOf(2, 4, 8)) }
                val sizeTSize = r.readU8().also { validateSize("sizeTSize", it, intArrayOf(4, 8)) }
                val instrSize = r.readU8().also { validateSize("instrSize", it, intArrayOf(4, 8)) }
                val luaIntSize = r.readU8().also { validateSize("luaIntSize", it, intArrayOf(4, 8)) }
                val luaNumSize = r.readU8().also { validateSize("luaNumSize", it, intArrayOf(4, 8)) }
                val luacIntBytes = r.readBytes(luaIntSize)
                val luacNumBytes = r.readBytes(luaNumSize)
                val le = detectEndiannessFromLuacInt(luacIntBytes, "5.3", tolerant)
                validateLuacNum(luacNumBytes, le, "5.3", tolerant)
                LuaHeader(major, minor, fmt, le, intSize, sizeTSize, instrSize, luaIntSize, luaNumSize, r.pos)
            }
            4 -> {
                val data = r.readBytes(6)
                if (!data.contentEquals(LUAC_DATA) && !tolerant) {
                    throw IllegalArgumentException("Corrupt Lua 5.4 LUAC_DATA header marker")
                }
                val instrSize = r.readU8().also { validateSize("instrSize", it, intArrayOf(4, 8)) }
                val luaIntSize = r.readU8().also { validateSize("luaIntSize", it, intArrayOf(4, 8)) }
                val luaNumSize = r.readU8().also { validateSize("luaNumSize", it, intArrayOf(4, 8)) }
                val luacIntBytes = r.readBytes(luaIntSize)
                val luacNumBytes = r.readBytes(luaNumSize)
                val le = detectEndiannessFromLuacInt(luacIntBytes, "5.4", tolerant)
                validateLuacNum(luacNumBytes, le, "5.4", tolerant)
                LuaHeader(major, minor, fmt, le, 4, 8, instrSize, luaIntSize, luaNumSize, r.pos)
            }
            else -> throw UnsupportedOperationException("Unsupported Lua minor version $minor")
        }
    }

    private fun parseProto(
        r: ChunkReader,
        minor: Int,
        depth: Int,
        tolerant: Boolean,
        compact53: Boolean,
    ): LuaPrototype {
        if (depth > MAX_NESTING_DEPTH) {
            throw IllegalArgumentException("Lua prototype nesting exceeds limit ($MAX_NESTING_DEPTH)")
        }
        return when (minor) {
            1 -> parseProto51(r, depth, tolerant)
            2 -> parseProto52(r, depth, tolerant)
            3 -> parseProto53(r, depth, tolerant, compact53)
            4 -> parseProto54(r, depth, tolerant)
            else -> throw UnsupportedOperationException("Unsupported Lua minor version: $minor")
        }
    }

    private fun parseProto51(r: ChunkReader, depth: Int, tolerant: Boolean): LuaPrototype {
        val source = r.readString51()
        val lineDefined = r.readInt()
        val lastLineDefined = r.readInt()
        val numUpvalues = r.readU8()
        val numParams = r.readU8()
        val isVararg = r.readU8()
        val maxStack = r.readU8()
        val code = r.readCodeArray(r.readCount("code", r.instrSize))
        val constCount = r.readCount("constants", 1)
        val constants = List(constCount) { readConstant5152(r) }
        val protoCount = r.readCount("protos", 1)
        val protos = List(protoCount) { parseProto51(r, depth + 1, tolerant) }
        val lineInfo = r.readIntArray(r.readCount("lineInfo", r.intSize))
        val locCount = r.readCount("locals", r.sizeTSize + r.intSize * 2)
        val locals = List(locCount) { LuaLocalDesc(r.readString51(), r.readInt(), r.readInt()) }
        val upNameCount = r.readCount("upvalueNames", r.sizeTSize)
        val upNames = List(upNameCount) { r.readString51() }
        val upvalues = List(numUpvalues) { i -> LuaUpvalueDesc(true, i) }
        return LuaPrototype(source, lineDefined, lastLineDefined, numParams, isVararg, maxStack, code, constants, upvalues, protos, lineInfo, locals, upNames)
    }

    private fun parseProto52(r: ChunkReader, depth: Int, tolerant: Boolean): LuaPrototype {
        val lineDefined = r.readInt()
        val lastLineDefined = r.readInt()
        val numParams = r.readU8()
        val isVararg = r.readU8()
        val maxStack = r.readU8()
        val code = r.readCodeArray(r.readCount("code", r.instrSize))
        val constCount = r.readCount("constants", 1)
        val constants = List(constCount) { readConstant5152(r) }
        val protoCount = r.readCount("protos", 1)
        val protos = List(protoCount) { parseProto52(r, depth + 1, tolerant) }
        val upCount = r.readCount("upvalues", 2)
        val upvalues = List(upCount) { LuaUpvalueDesc(r.readU8() != 0, r.readU8()) }
        val source = r.readString51()
        val lineInfo = r.readIntArray(r.readCount("lineInfo", r.intSize))
        val locCount = r.readCount("locals", r.sizeTSize + r.intSize * 2)
        val locals = List(locCount) { LuaLocalDesc(r.readString51(), r.readInt(), r.readInt()) }
        val upNameCount = r.readCount("upvalueNames", r.sizeTSize)
        val upNames = List(upNameCount) { r.readString51() }
        return LuaPrototype(source, lineDefined, lastLineDefined, numParams, isVararg, maxStack, code, constants, upvalues, protos, lineInfo, locals, upNames)
    }

    private fun parseProto53(
        r: ChunkReader,
        depth: Int,
        tolerant: Boolean,
        compact53: Boolean,
    ): LuaPrototype {
        val source = r.readString53()
        val lineDefined = r.readInt()
        val lastLineDefined = r.readInt()
        val numParams = r.readU8()
        val isVararg = r.readU8()
        val maxStack = r.readU8()
        val code = r.readCodeArray(r.readCount("code", r.instrSize))
        val constCount = r.readCount("constants", 1)
        val constants = List(constCount) {
            when (val tag = r.readU8()) {
                0x00 -> LuaConst.Nil
                0x01 -> LuaConst.Bool(r.readU8() != 0)
                0x03 -> LuaConst.FloatNum(r.readNumber())
                0x13 -> LuaConst.IntNum(r.readLuaInt())
                0x04, 0x14 -> LuaConst.Str(r.readString53())
                else -> if (tolerant) LuaConst.Nil else throw IllegalArgumentException("Unknown Lua 5.3 constant tag: $tag")
            }
        }
        val upCount = r.readCount("upvalues", 2)
        val upvalues = List(upCount) { LuaUpvalueDesc(r.readU8() != 0, r.readU8()) }
        val protoCount = r.readCount("protos", 1)
        val protos = List(protoCount) { parseProto53(r, depth + 1, tolerant, compact53) }
        val lineInfo = if (compact53) {
            val deltaCount = r.readCount("lineInfo", 1)
            val deltas = IntArray(deltaCount) { r.readU8().toByte().toInt() }
            val absCount = r.readCount("absLineInfo", r.intSize * 2)
            val absMap = HashMap<Int, Int>(absCount)
            repeat(absCount) {
                val pc = r.readInt()
                val line = r.readInt()
                absMap[pc] = line
            }
            val resolved = IntArray(deltaCount)
            var curLine = lineDefined
            for (i in 0 until deltaCount) {
                curLine = absMap[i] ?: (curLine + deltas[i])
                resolved[i] = curLine
            }
            resolved
        } else {
            r.readIntArray(r.readCount("lineInfo", r.intSize))
        }
        val locCount = r.readCount("locals", 1 + r.intSize * 2)
        val locals = List(locCount) { LuaLocalDesc(r.readString53(), r.readInt(), r.readInt()) }
        val upNameCount = r.readCount("upvalueNames", 1)
        val upNames = List(upNameCount) { r.readString53() }
        return LuaPrototype(source, lineDefined, lastLineDefined, numParams, isVararg, maxStack, code, constants, upvalues, protos, lineInfo, locals, upNames)
    }

    private fun parseProto54(r: ChunkReader, depth: Int, tolerant: Boolean): LuaPrototype {
        val source = r.readString54()
        val lineDefined = r.readVarInt("lineDefined")
        val lastLineDefined = r.readVarInt("lastLineDefined")
        val numParams = r.readU8()
        val isVararg = r.readU8()
        val maxStack = r.readU8()
        val code = r.readCodeArray(r.readVarInt("code"))
        val constCount = r.readVarInt("constants")
        val constants = List(constCount) {
            when (val tag = r.readU8()) {
                0x00 -> LuaConst.Nil
                0x01 -> LuaConst.Bool(false)
                0x11 -> LuaConst.Bool(true)
                0x03 -> LuaConst.IntNum(r.readLuaInt())
                0x13 -> LuaConst.FloatNum(r.readNumber())
                0x04, 0x14 -> LuaConst.Str(r.readString54())
                else -> if (tolerant) LuaConst.Nil else throw IllegalArgumentException("Unknown Lua 5.4 constant tag: $tag")
            }
        }
        val upCount = r.readVarInt("upvalues")
        val upvalues = List(upCount) { LuaUpvalueDesc(r.readU8() != 0, r.readU8(), r.readU8()) }
        val protoCount = r.readVarInt("protos")
        val protos = List(protoCount) { parseProto54(r, depth + 1, tolerant) }
        val lineInfoCount = r.readVarInt("lineInfo")
        val lineDeltas = IntArray(lineInfoCount) { r.readU8().toByte().toInt() }
        val absCount = r.readVarInt("absLineInfo")
        val absMap = HashMap<Int, Int>(absCount)
        repeat(absCount) {
            val pc = r.readVarInt("absLinePc")
            val line = r.readVarInt("absLine")
            absMap[pc] = line
        }
        val resolvedLines = IntArray(lineInfoCount)
        var curLine = lineDefined
        for (i in 0 until lineInfoCount) {
            curLine = absMap[i] ?: (curLine + lineDeltas[i])
            resolvedLines[i] = curLine
        }
        val locCount = r.readVarInt("locals")
        val locals = List(locCount) {
            LuaLocalDesc(r.readString54(), r.readVarInt("startPc"), r.readVarInt("endPc"))
        }
        val upNameCount = r.readVarInt("upvalueNames")
        val upNames = List(upNameCount) { r.readString54() }
        return LuaPrototype(source, lineDefined, lastLineDefined, numParams, isVararg, maxStack, code, constants, upvalues, protos, resolvedLines, locals, upNames)
    }

    private fun readConstant5152(r: ChunkReader): LuaConst = when (val tag = r.readU8()) {
        0 -> LuaConst.Nil
        1 -> LuaConst.Bool(r.readU8() != 0)
        3 -> LuaConst.FloatNum(r.readNumber())
        4 -> LuaConst.Str(r.readString51())
        else -> throw IllegalArgumentException("Unknown Lua 5.1/5.2 constant tag: $tag")
    }

    /**
     * Neutralizes out-of-range JMP instructions (mirrors original RJTool LuaToolchain.sanitizeProtectedControlFlow)
     * and counts sanitized jumps and RJTOOL_VM_DECOY_ markers.
     */
    fun sanitizeProtectedControlFlow(proto: LuaPrototype): Pair<Int, Int> {
        var sanitizedJumps = 0
        var decoys = proto.constants.count { it is LuaConst.Str && it.value.startsWith("RJTOOL_VM_DECOY_") }
        for (i in proto.code.indices) {
            val ins = proto.code[i]
            val op = ins and 0x3F
            if (op == 23 || op == 30) { // JMP opcode in 5.2/5.3
                val sBx = ((ins ushr 14) and 0x3FFFF) - 131071
                val target = i + 1L + sBx.toLong()
                if (target < 0L || target > proto.code.size.toLong()) {
                    proto.code[i] = 0 // replace with harmless MOVE R0, R0
                    sanitizedJumps++
                }
            }
        }
        for (child in proto.protos) {
            val (cj, cd) = sanitizeProtectedControlFlow(child)
            sanitizedJumps += cj
            decoys += cd
        }
        return sanitizedJumps to decoys
    }

    fun countProtos(proto: LuaPrototype): Int = 1 + proto.protos.sumOf { countProtos(it) }
    fun countInstructions(proto: LuaPrototype): Int = proto.code.size + proto.protos.sumOf { countInstructions(it) }

    private fun validateSize(label: String, value: Int, allowed: IntArray) {
        if (value !in allowed) {
            throw IllegalArgumentException(
                "Invalid Lua header $label: $value (expected one of ${allowed.joinToString("/")})"
            )
        }
    }

    private fun detectEndiannessFromLuacInt(
        bytes: ByteArray,
        version: String,
        tolerant: Boolean,
    ): Boolean {
        var leVal = 0L
        var beVal = 0L
        for (i in bytes.indices) {
            val b = bytes[i].toLong() and 0xFFL
            leVal = leVal or (b shl (8 * i))
            beVal = (beVal shl 8) or b
        }
        return when {
            leVal == LUAC_INT_EXPECTED -> true
            beVal == LUAC_INT_EXPECTED -> false
            tolerant -> true
            else -> {
                val hex = bytes.joinToString(" ") { "%02X".format(it) }
                throw IllegalArgumentException(
                    "Invalid Lua $version LUAC_INT endianness marker [$hex] (expected 0x5678 in LE or BE)"
                )
            }
        }
    }

    private fun validateLuacNum(
        bytes: ByteArray,
        littleEndian: Boolean,
        version: String,
        tolerant: Boolean,
    ) {
        if (tolerant) return
        val order = if (littleEndian) ByteOrder.LITTLE_ENDIAN else ByteOrder.BIG_ENDIAN
        val buf = ByteBuffer.wrap(bytes).order(order)
        val decoded = when (bytes.size) {
            4 -> buf.float.toDouble()
            8 -> buf.double
            else -> throw IllegalArgumentException("Unsupported Lua $version LUAC_NUM size: ${bytes.size}")
        }
        if (decoded != LUAC_NUM_EXPECTED) {
            throw IllegalArgumentException(
                "Invalid Lua $version LUAC_NUM check value: got $decoded (expected $LUAC_NUM_EXPECTED, endian=${if (littleEndian) "LE" else "BE"})"
            )
        }
    }

    fun escapeLuaString(value: String): String = buildString {
        append('"')
        for (ch in value) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                '\u0000' -> append("\\0")
                else -> append(ch)
            }
        }
        append('"')
    }

    private class ChunkReader(private val data: ByteArray) {
        var pos: Int = 0
        var littleEndian: Boolean = true
        var intSize: Int = 4
        var sizeTSize: Int = 4
        var instrSize: Int = 4
        var integerSize: Int = 8
        var numberSize: Int = 8
        var headerVersion: String = "unknown"

        private fun require(n: Int) {
            if (n < 0 || n > data.size - pos) {
                throw IllegalArgumentException(
                    "Unexpected end of Lua $headerVersion bytecode at offset $pos " +
                        "(need $n bytes, remaining=${data.size - pos}, size=${data.size}, endian=${if (littleEndian) "LE" else "BE"})"
                )
            }
        }

        fun skip(n: Int) {
            require(n)
            pos += n
        }

        fun readU8(): Int {
            require(1)
            return data[pos++].toInt() and 0xFF
        }

        fun readBytes(n: Int): ByteArray {
            require(n)
            return data.copyOfRange(pos, pos + n).also { pos += n }
        }

        fun readInt(): Int = readSizedLong(intSize).toInt()

        fun readCount(label: String, itemSize: Int = 0): Int {
            val fieldOffset = pos
            val rawVal = readSizedLong(intSize)
            val remaining = (data.size - pos).toLong()
            val exceedsFile = itemSize > 0 && rawVal > 0L && rawVal > (remaining / itemSize.toLong())
            if (rawVal < 0L || rawVal > MAX_COUNT || exceedsFile) {
                val hex = java.lang.Long.toUnsignedString(rawVal, 16).uppercase()
                throw IllegalArgumentException(
                    "Invalid Lua $label count: $rawVal (0x$hex) at offset $fieldOffset " +
                        "[Lua $headerVersion, endian=${if (littleEndian) "LE" else "BE"}, " +
                        "int=${intSize}B, size_t=${sizeTSize}B, instr=${instrSize}B, " +
                        "remaining=${remaining}B, fileSize=${data.size}B]"
                )
            }
            return rawVal.toInt()
        }

        fun readSizeT(): Long = readSizedLong(sizeTSize)

        fun readLuaInt(): Long = readSizedLong(integerSize)

        private fun readSizedLong(size: Int): Long {
            require(size)
            var result = 0L
            if (littleEndian) {
                for (i in 0 until size) {
                    result = result or ((data[pos + i].toLong() and 0xFFL) shl (8 * i))
                }
            } else {
                for (i in 0 until size) {
                    result = (result shl 8) or (data[pos + i].toLong() and 0xFFL)
                }
            }
            pos += size
            return if (size == 4) result.toInt().toLong() else result
        }

        fun readNumber(): Double {
            require(numberSize)
            val order = if (littleEndian) ByteOrder.LITTLE_ENDIAN else ByteOrder.BIG_ENDIAN
            val buf = ByteBuffer.wrap(data, pos, numberSize).order(order)
            pos += numberSize
            return when (numberSize) {
                4 -> buf.float.toDouble()
                8 -> buf.double
                else -> throw IllegalArgumentException("Unsupported Lua number size: $numberSize")
            }
        }

        fun readVarInt(label: String): Int {
            var x = 0L
            var b: Int
            var guard = 0
            do {
                b = readU8()
                x = (x shl 7) or (b and 0x7F).toLong()
                if (++guard > 10) throw IllegalArgumentException("VarInt overflow reading $label")
            } while ((b and 0x80) == 0)
            if (x < 0 || x > MAX_COUNT) {
                throw IllegalArgumentException("Invalid Lua 5.4 $label value: $x")
            }
            return x.toInt()
        }

        fun readCodeArray(count: Int): IntArray = IntArray(count) { readSizedLong(instrSize).toInt() }

        fun readIntArray(count: Int): IntArray = IntArray(count) { readInt() }

        fun readString51(): String {
            val size = readSizeT()
            if (size == 0L) return ""
            if (size < 0L || size > MAX_STRING_BYTES) throw IllegalArgumentException("Invalid Lua string length: $size")
            val bytes = readBytes(size.toInt())
            val end = if (bytes.isNotEmpty() && bytes.last() == 0.toByte()) bytes.size - 1 else bytes.size
            return String(bytes, 0, end, Charsets.UTF_8)
        }

        fun readString53(): String {
            var size = readU8().toLong()
            if (size == 0xFFL) size = readSizeT()
            if (size == 0L) return ""
            val payloadLen = size - 1L
            if (payloadLen < 0L || payloadLen > MAX_STRING_BYTES) {
                throw IllegalArgumentException("Invalid Lua 5.3 string length: $payloadLen")
            }
            return String(readBytes(payloadLen.toInt()), Charsets.UTF_8)
        }

        fun readString54(): String {
            val size = readVarInt("stringLength")
            if (size == 0) return ""
            val payloadLen = size - 1
            if (payloadLen > MAX_STRING_BYTES) {
                throw IllegalArgumentException("Invalid Lua 5.4 string length: $payloadLen")
            }
            return String(readBytes(payloadLen), Charsets.UTF_8)
        }
    }
}
