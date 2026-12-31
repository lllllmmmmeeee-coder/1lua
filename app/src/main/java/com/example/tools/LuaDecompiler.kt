package com.example.tools

import com.example.tools.LuaBytecodeParser.LuaChunk
import com.example.tools.LuaBytecodeParser.LuaConst
import com.example.tools.LuaBytecodeParser.LuaPrototype

/**
 * Pure Kotlin Lua 5.1 / 5.2 / 5.3 / 5.4 bytecode disassembler and structured decompiler.
 *
 * Streams output directly to an [Appendable] (such as a [java.io.BufferedWriter]) and bounds
 * per-register expression strings by spilling oversized/nested expressions to temporary locals
 * (`_t<reg>`). This eliminates the exponential O(2^N) string expansion that caused
 * OutOfMemoryError on stripped or self-referencing bytecode chunks while preserving valid Lua.
 */
object LuaDecompiler {
    /**
     * Maximum character length stored inline inside a single virtual register before spilling
     * to a reusable temporary variable (`_t<reg>`). Keeps memory O(1) per register even under
     * long chains of self-referencing ADD/MUL/CONCAT instructions or large string constants.
     */
    const val MAX_REG_EXPR_CHARS = 192

    /** Default hard cap on streamed decompiler/disassembler output characters (64 Mi chars). */
    const val DEFAULT_MAX_OUTPUT_CHARS = 64L * 1024L * 1024L

    /** Hard cap for in-memory String convenience overloads (16 Mi chars). */
    const val MAX_STRING_OUTPUT_CHARS = 16L * 1024L * 1024L

    private val LUA_KEYWORDS = setOf(
        "and", "break", "do", "else", "elseif", "end", "false", "for", "function",
        "goto", "if", "in", "local", "nil", "not", "or", "repeat", "return", "then",
        "true", "until", "while",
    )

    private val OPS_51 = arrayOf(
        "MOVE", "LOADK", "LOADBOOL", "LOADNIL", "GETUPVAL", "GETGLOBAL", "GETTABLE",
        "SETGLOBAL", "SETUPVAL", "SETTABLE", "NEWTABLE", "SELF", "ADD", "SUB", "MUL",
        "DIV", "MOD", "POW", "UNM", "NOT", "LEN", "CONCAT", "JMP", "EQ", "LT", "LE",
        "TEST", "TESTSET", "CALL", "TAILCALL", "RETURN", "FORLOOP", "FORPREP", "TFORLOOP",
        "SETLIST", "CLOSE", "CLOSURE", "VARARG",
    )

    private val OPS_52 = arrayOf(
        "MOVE", "LOADK", "LOADKX", "LOADBOOL", "LOADNIL", "GETUPVAL", "GETTABUP",
        "GETTABLE", "SETTABUP", "SETUPVAL", "SETTABLE", "NEWTABLE", "SELF", "ADD", "SUB",
        "MUL", "DIV", "MOD", "POW", "UNM", "NOT", "LEN", "CONCAT", "JMP", "EQ", "LT", "LE",
        "TEST", "TESTSET", "CALL", "TAILCALL", "RETURN", "FORLOOP", "FORPREP", "TFORCALL",
        "TFORLOOP", "SETLIST", "CLOSURE", "VARARG", "EXTRAARG",
    )

    private val OPS_53 = arrayOf(
        "MOVE", "LOADK", "LOADKX", "LOADBOOL", "LOADNIL", "GETUPVAL", "GETTABUP",
        "GETTABLE", "SETTABUP", "SETUPVAL", "SETTABLE", "NEWTABLE", "SELF", "ADD", "SUB",
        "MUL", "MOD", "POW", "DIV", "IDIV", "BAND", "BOR", "BXOR", "SHL", "SHR", "UNM",
        "BNOT", "NOT", "LEN", "CONCAT", "JMP", "EQ", "LT", "LE", "TEST", "TESTSET", "CALL",
        "TAILCALL", "RETURN", "FORLOOP", "FORPREP", "TFORCALL", "TFORLOOP", "SETLIST",
        "CLOSURE", "VARARG", "EXTRAARG",
    )

    private val OPS_54 = arrayOf(
        "MOVE", "LOADI", "LOADF", "LOADK", "LOADKX", "LOADFALSE", "LFALSESKIP", "LOADTRUE",
        "LOADNIL", "GETUPVAL", "SETUPVAL", "GETTABUP", "GETTABLE", "GETI", "GETFIELD",
        "SETTABUP", "SETTABLE", "SETI", "SETFIELD", "NEWTABLE", "SELF", "ADDI", "ADDK",
        "SUBK", "MULK", "MODK", "POWK", "DIVK", "IDIVK", "BANDK", "BORK", "BXORK", "SHRI",
        "SHLI", "ADD", "SUB", "MUL", "MOD", "POW", "DIV", "IDIV", "BAND", "BOR", "BXOR",
        "SHL", "SHR", "MMBIN", "MMBINI", "MMBINK", "UNM", "BNOT", "NOT", "LEN", "CONCAT",
        "CLOSE", "TBC", "JMP", "EQ", "LT", "LE", "EQK", "EQI", "LTI", "LEI", "GTI", "GEI",
        "TEST", "TESTSET", "CALL", "TAILCALL", "RETURN", "RETURN0", "RETURN1", "FORLOOP",
        "FORPREP", "TFORPREP", "TFORCALL", "TFORLOOP", "SETLIST", "CLOSURE", "VARARG",
        "VARARGPREP", "EXTRAARG",
    )

    private class BoundedAppendable(
        private val out: Appendable,
        private val maxChars: Long,
    ) {
        var charsWritten: Long = 0L
            private set

        private fun checkLimit(addLen: Int) {
            if (maxChars > 0L && charsWritten > maxChars - addLen) {
                throw IllegalStateException(
                    "Decompiled Lua output exceeded safety limit ($maxChars chars)"
                )
            }
            charsWritten += addLen
        }

        fun append(text: CharSequence) {
            checkLimit(text.length)
            out.append(text)
        }

        fun appendLine(line: CharSequence) {
            checkLimit(line.length + 1)
            out.append(line)
            out.append('\n')
        }

        fun appendLine() {
            checkLimit(1)
            out.append('\n')
        }
    }

    private fun opcodeTable(minor: Int): Array<String> = when (minor) {
        1 -> OPS_51
        2 -> OPS_52
        3 -> OPS_53
        4 -> OPS_54
        else -> OPS_53
    }

    private fun opcodeName(minor: Int, rawIns: Int): String {
        val opIdx = if (minor == 4) rawIns and 0x7F else rawIns and 0x3F
        val table = opcodeTable(minor)
        return if (opIdx in table.indices) table[opIdx] else "OP_$opIdx"
    }

    private fun argA(minor: Int, ins: Int): Int = if (minor == 4) (ins ushr 7) and 0xFF else (ins ushr 6) and 0xFF
    private fun argB(minor: Int, ins: Int): Int = if (minor == 4) (ins ushr 16) and 0xFF else (ins ushr 23) and 0x1FF
    private fun argC(minor: Int, ins: Int): Int = if (minor == 4) (ins ushr 24) and 0xFF else (ins ushr 14) and 0x1FF
    private fun argBx(minor: Int, ins: Int): Int = if (minor == 4) (ins ushr 15) and 0x1FFFF else (ins ushr 14) and 0x3FFFF
    private fun argSBx(minor: Int, ins: Int): Int = if (minor == 4) argBx(minor, ins) - 65535 else argBx(minor, ins) - 131071
    private fun argSJ(ins: Int): Int = ((ins ushr 7) and 0x1FFFFFF) - 16777215
    private fun argK(ins: Int): Boolean = ((ins ushr 15) and 1) == 1

    /** In-memory convenience overload for small chunks; prefer streaming [decompile] for files. */
    fun decompile(chunk: LuaChunk, sourceLabel: String): String {
        val sb = StringBuilder(4096)
        decompile(chunk, sourceLabel, sb, maxOutputChars = MAX_STRING_OUTPUT_CHARS)
        return sb.toString()
    }

    /** Streams decompiled Lua source directly into [out] without holding the full file in RAM. */
    fun decompile(
        chunk: LuaChunk,
        sourceLabel: String,
        out: Appendable,
        maxOutputChars: Long = DEFAULT_MAX_OUTPUT_CHARS,
    ): Long {
        val writer = BoundedAppendable(out, maxOutputChars)
        writer.appendLine("-- Decompiled by RJTool Open Lua Decompiler (Lua ${chunk.header.versionString})")
        writer.appendLine(
            "-- Source: $sourceLabel | Prototypes: ${LuaBytecodeParser.countProtos(chunk.root)} | " +
                "Instructions: ${LuaBytecodeParser.countInstructions(chunk.root)}"
        )
        writer.appendLine()
        emitProto(writer, chunk.root, chunk.header.minor, indent = 0)
        return writer.charsWritten
    }

    /** In-memory convenience overload for small chunks; prefer streaming [disassemble] for files. */
    fun disassemble(chunk: LuaChunk, sourceLabel: String): String {
        val sb = StringBuilder(4096)
        disassemble(chunk, sourceLabel, sb, maxOutputChars = MAX_STRING_OUTPUT_CHARS)
        return sb.toString()
    }

    /** Streams disassembly text directly into [out] without holding the full listing in RAM. */
    fun disassemble(
        chunk: LuaChunk,
        sourceLabel: String,
        out: Appendable,
        maxOutputChars: Long = DEFAULT_MAX_OUTPUT_CHARS,
    ): Long {
        val writer = BoundedAppendable(out, maxOutputChars)
        writer.appendLine("; RJTool Open Lua Disassembly — $sourceLabel (Lua ${chunk.header.versionString})")
        writer.appendLine(
            "; Endian: ${if (chunk.header.littleEndian) "little" else "big"} | " +
                "instr=${chunk.header.instrSize}B | int=${chunk.header.integerSize}B | num=${chunk.header.numberSize}B"
        )
        writer.appendLine()
        emitDisassembly(writer, chunk.root, chunk.header.minor, name = "main")
        return writer.charsWritten
    }

    private fun emitDisassembly(
        out: BoundedAppendable,
        proto: LuaPrototype,
        minor: Int,
        name: String,
    ) {
        out.appendLine(
            ".function $name (params=${proto.numParams}, vararg=${proto.isVararg}, " +
                "maxstack=${proto.maxStackSize}, code=${proto.code.size}, consts=${proto.constants.size})"
        )
        proto.constants.forEachIndexed { idx, c ->
            out.append("  .const [")
            out.append(idx.toString())
            out.append("] ")
            out.appendLine(c.toLuaLiteral())
        }
        val lineBuf = StringBuilder(96)
        proto.code.forEachIndexed { pc, ins ->
            val op = opcodeName(minor, ins)
            val a = argA(minor, ins)
            val b = argB(minor, ins)
            val c = argC(minor, ins)
            val bx = argBx(minor, ins)
            lineBuf.setLength(0)
            lineBuf.append("  [")
            appendPaddedInt(lineBuf, pc + 1, 4)
            lineBuf.append("] ")
            lineBuf.append(op)
            var pad = 11 - op.length
            while (pad-- > 0) lineBuf.append(' ')
            when (op) {
                "LOADK", "CLOSURE", "GETGLOBAL", "SETGLOBAL" -> {
                    lineBuf.append("A=").append(a).append(" Bx=").append(bx)
                }
                "JMP" -> {
                    lineBuf.append("off=").append(if (minor == 4) argSJ(ins) else argSBx(minor, ins))
                }
                "LOADI", "LOADF", "FORLOOP", "FORPREP", "TFORPREP", "TFORLOOP" -> {
                    lineBuf.append("A=").append(a).append(" sBx=").append(argSBx(minor, ins))
                }
                else -> {
                    lineBuf.append("A=").append(a).append(" B=").append(b).append(" C=").append(c)
                }
            }
            if (pc < proto.lineInfo.size) {
                lineBuf.append(" ; L").append(proto.lineInfo[pc])
            }
            out.appendLine(lineBuf)
        }
        out.appendLine()
        proto.protos.forEachIndexed { idx, child ->
            emitDisassembly(out, child, minor, "$name.sub$idx")
        }
    }

    private fun appendPaddedInt(sb: StringBuilder, value: Int, width: Int) {
        val text = value.toString()
        var zeros = width - text.length
        while (zeros-- > 0) sb.append('0')
        sb.append(text)
    }

    private fun emitProto(
        out: BoundedAppendable,
        proto: LuaPrototype,
        minor: Int,
        indent: Int,
    ) {
        val pad = "  ".repeat(indent.coerceAtMost(32))
        val regCount = proto.maxStackSize.coerceAtLeast(16)
        val regs = arrayOfNulls<String>(regCount)
        val declaredLocals = BooleanArray(regCount)
        val declaredLocalNames = arrayOfNulls<String>(regCount)
        val declaredLocalEndPc = IntArray(regCount) { -1 }
        var tempTableDeclared = false
        var overflowTableDeclared = false
        var emittedRealLocals = proto.numParams.coerceAtLeast(0)
        val maxRealLocals = 170

        // Precompute estimated register slots once per prototype (O(N) instead of O(N^2)).
        val localCount = proto.locals.size
        val localRegs = IntArray(localCount) { idx ->
            val target = proto.locals[idx]
            var active = 0
            for (j in 0 until idx) {
                val other = proto.locals[j]
                if (other.startPc <= target.startPc && other.endPc >= target.startPc) active++
            }
            active
        }
        // Stable mapping from local descriptor index -> emitted identifier (real or _L[idx]).
        val localBindingName = HashMap<Int, String>()

        fun findLocalIndex(reg: Int, pc: Int): Int {
            if (localCount == 0) return -1
            for (i in 0 until localCount) {
                if (localRegs[i] == reg) {
                    val loc = proto.locals[i]
                    val start = (loc.startPc - 1).coerceAtLeast(0)
                    if (pc in start..loc.endPc) return i
                }
            }
            return -1
        }

        fun localName(reg: Int, pc: Int): String? {
            val idx = findLocalIndex(reg, pc)
            if (idx < 0) return null
            return localBindingName[idx] ?: proto.locals[idx].name
        }

        fun slotName(reg: Int): String = "r$reg"
        fun varName(reg: Int, pc: Int): String {
            if (reg < proto.numParams) {
                return proto.locals.getOrNull(reg)?.name ?: "arg${reg + 1}"
            }
            return localName(reg, pc) ?: slotName(reg)
        }

        fun readReg(reg: Int, pc: Int): String {
            if (reg in regs.indices) {
                val cached = regs[reg]
                if (cached != null) return cached
            }
            return varName(reg, pc)
        }

        fun rk(idx: Int, pc: Int): String {
            return if (minor < 4 && (idx and 0x100) != 0) {
                val kIdx = idx and 0xFF
                proto.constants.getOrNull(kIdx)?.toLuaLiteral() ?: "K($kIdx)"
            } else if (minor == 4 && idx < proto.constants.size && (idx and 0x100) != 0) {
                proto.constants[idx].toLuaLiteral()
            } else {
                readReg(idx, pc)
            }
        }

        fun kLiteral(kIdx: Int): String = proto.constants.getOrNull(kIdx)?.toLuaLiteral() ?: "nil"
        fun kRawString(kIdx: Int): String? = (proto.constants.getOrNull(kIdx) as? LuaConst.Str)?.value
        fun upvalName(idx: Int): String =
            proto.upvalueNames.getOrNull(idx)?.takeIf { it.isNotBlank() }
                ?: if (idx == 0 && minor >= 2) "_ENV" else "upval_$idx"

        // Pick non-colliding table names for spilled temporaries (_t) and overflow locals (_L).
        val allLocalNames = proto.locals.mapTo(HashSet()) { it.name }
        var tempTableName = "_t"
        while (tempTableName in allLocalNames) tempTableName += "_"
        var overflowTableName = "_L"
        while (overflowTableName in allLocalNames || overflowTableName == tempTableName) overflowTableName += "_"

        fun ensureTempTable() {
            if (!tempTableDeclared) {
                out.append(pad)
                out.append("local ")
                out.append(tempTableName)
                out.appendLine(" = {}")
                tempTableDeclared = true
                emittedRealLocals++
            }
        }

        fun ensureOverflowTable() {
            if (!overflowTableDeclared) {
                out.append(pad)
                out.append("local ")
                out.append(overflowTableName)
                out.appendLine(" = {}")
                overflowTableDeclared = true
                emittedRealLocals++
            }
        }

        fun assignReg(reg: Int, expr: String, pc: Int) {
            if (reg !in regs.indices) return
            val locIdx = if (reg >= proto.numParams) findLocalIndex(reg, pc) else -1
            if (locIdx >= 0) {
                val locDesc = proto.locals[locIdx]
                val existingBinding = localBindingName[locIdx]
                if (existingBinding != null) {
                    out.append(pad)
                    out.append(existingBinding)
                    out.append(" = ")
                    out.appendLine(expr)
                    regs[reg] = existingBinding
                } else if (declaredLocals[reg] && declaredLocalEndPc[reg] in 0 until pc) {
                    // Safely reuse the dead local slot belonging to the same register instead of
                    // emitting a brand-new `local` declaration that wastes one of Lua's 200 slots.
                    val reused = declaredLocalNames[reg]!!
                    localBindingName[locIdx] = reused
                    declaredLocalEndPc[reg] = locDesc.endPc
                    out.append(pad)
                    out.append(reused)
                    out.append(" = ")
                    out.appendLine(expr)
                    regs[reg] = reused
                } else if (emittedRealLocals >= maxRealLocals) {
                    // Overflow beyond Lua's safe active-local budget: pack into a single shared
                    // function-scoped table (`local _L = {}`) preserving exact closure semantics.
                    ensureOverflowTable()
                    val overflowExpr = "$overflowTableName[$locIdx]"
                    localBindingName[locIdx] = overflowExpr
                    out.append(pad)
                    out.append(overflowExpr)
                    out.append(" = ")
                    out.appendLine(expr)
                    regs[reg] = overflowExpr
                } else {
                    val targetName = locDesc.name
                    localBindingName[locIdx] = targetName
                    declaredLocals[reg] = true
                    declaredLocalNames[reg] = targetName
                    declaredLocalEndPc[reg] = locDesc.endPc
                    emittedRealLocals++
                    out.append(pad)
                    out.append("local ")
                    out.append(targetName)
                    out.append(" = ")
                    out.appendLine(expr)
                    regs[reg] = targetName
                }
            } else if (expr.length > MAX_REG_EXPR_CHARS) {
                // Spill large/nested expressions into a SINGLE reusable temp table (`local _t = {}`)
                // so register strings stay O(1) AND spilling consumes at most 1 of Lua's 200 local slots.
                ensureTempTable()
                val tempExpr = "$tempTableName[$reg]"
                out.append(pad)
                out.append(tempExpr)
                out.append(" = ")
                out.appendLine(expr)
                regs[reg] = tempExpr
            } else {
                regs[reg] = expr
            }
        }

        fun formatIndex(base: String, keyExpr: String): String {
            return if (keyExpr.length >= 2 && keyExpr[0] == '"' && keyExpr[keyExpr.length - 1] == '"') {
                val raw = keyExpr.substring(1, keyExpr.length - 1)
                if (isLuaIdentifier(raw)) "$base.$raw" else "$base[$keyExpr]"
            } else {
                "$base[$keyExpr]"
            }
        }

        val lastPc = proto.code.lastIndex
        var pc = 0
        while (pc <= lastPc) {
            val ins = proto.code[pc]
            val op = opcodeName(minor, ins)
            val a = argA(minor, ins)
            val b = argB(minor, ins)
            val c = argC(minor, ins)
            val bx = argBx(minor, ins)
            val sBx = argSBx(minor, ins)

            when (op) {
                "VARARGPREP" -> { /* Lua 5.4 vararg prologue */ }
                "MOVE" -> assignReg(a, readReg(b, pc), pc)
                "LOADI" -> assignReg(a, sBx.toString(), pc)
                "LOADF" -> assignReg(a, sBx.toDouble().toString(), pc)
                "LOADK" -> assignReg(a, kLiteral(bx), pc)
                "LOADKX" -> {
                    val next = proto.code.getOrNull(pc + 1) ?: 0
                    val ax = if (minor == 4) (next ushr 7) and 0x1FFFFFF else (next ushr 6) and 0x3FFFFFF
                    assignReg(a, kLiteral(ax), pc)
                    pc++
                }
                "LOADBOOL" -> {
                    assignReg(a, (b != 0).toString(), pc)
                    if (c != 0) pc++
                }
                "LOADFALSE" -> assignReg(a, "false", pc)
                "LFALSESKIP" -> {
                    assignReg(a, "false", pc)
                    pc++
                }
                "LOADTRUE" -> assignReg(a, "true", pc)
                "LOADNIL" -> {
                    val endReg = if (minor == 1) b else a + b
                    val safeEnd = endReg.coerceAtMost(regs.lastIndex)
                    for (r in a.coerceAtLeast(0)..safeEnd) assignReg(r, "nil", pc)
                }
                "GETUPVAL" -> assignReg(a, upvalName(b), pc)
                "SETUPVAL" -> out.appendLine("$pad${upvalName(b)} = ${readReg(a, pc)}")
                "GETGLOBAL" -> {
                    val name = kRawString(bx) ?: "_G[${kLiteral(bx)}]"
                    assignReg(a, name, pc)
                }
                "SETGLOBAL" -> {
                    val name = kRawString(bx) ?: "_G[${kLiteral(bx)}]"
                    out.appendLine("$pad$name = ${readReg(a, pc)}")
                }
                "GETTABUP" -> {
                    val up = upvalName(b)
                    val key = if (minor == 4) kLiteral(c) else rk(c, pc)
                    val expr = if (up == "_ENV") {
                        kRawString(if (minor == 4) c else c and 0xFF)
                            ?.takeIf { (minor == 4 || (c and 0x100) != 0) && isLuaIdentifier(it) }
                            ?: formatIndex("_ENV", key)
                    } else {
                        formatIndex(up, key)
                    }
                    assignReg(a, expr, pc)
                }
                "SETTABUP" -> {
                    val up = upvalName(a)
                    val key = if (minor == 4) kLiteral(b) else rk(b, pc)
                    val valExpr = if (minor == 4) {
                        if (argK(ins)) kLiteral(c) else readReg(c, pc)
                    } else {
                        rk(c, pc)
                    }
                    val target = if (up == "_ENV") {
                        kRawString(if (minor == 4) b else b and 0xFF)
                            ?.takeIf { (minor == 4 || (b and 0x100) != 0) && isLuaIdentifier(it) }
                            ?: formatIndex("_ENV", key)
                    } else {
                        formatIndex(up, key)
                    }
                    out.appendLine("$pad$target = $valExpr")
                }
                "GETTABLE" -> assignReg(a, formatIndex(readReg(b, pc), if (minor == 4) readReg(c, pc) else rk(c, pc)), pc)
                "GETI" -> assignReg(a, "${readReg(b, pc)}[$c]", pc)
                "GETFIELD" -> assignReg(a, formatIndex(readReg(b, pc), kLiteral(c)), pc)
                "SETTABLE" -> {
                    val kExpr = if (minor == 4) readReg(b, pc) else rk(b, pc)
                    val vExpr = if (minor == 4 && argK(ins)) kLiteral(c) else rk(c, pc)
                    out.appendLine("$pad${formatIndex(readReg(a, pc), kExpr)} = $vExpr")
                }
                "SETI" -> {
                    val vExpr = if (argK(ins)) kLiteral(c) else readReg(c, pc)
                    out.appendLine("$pad${readReg(a, pc)}[$b] = $vExpr")
                }
                "SETFIELD" -> {
                    val vExpr = if (argK(ins)) kLiteral(c) else readReg(c, pc)
                    out.appendLine("$pad${formatIndex(readReg(a, pc), kLiteral(b))} = $vExpr")
                }
                "NEWTABLE" -> assignReg(a, "{}", pc)
                "SETLIST" -> {
                    val tableExpr = readReg(a, pc)
                    val count = if (b == 0) (proto.maxStackSize - a - 1).coerceAtLeast(0) else b
                    val batch = if (c == 0 && minor >= 2 && pc + 1 <= lastPc) {
                        pc++
                        val next = proto.code[pc]
                        if (minor == 4) (next ushr 7) and 0x1FFFFFF else (next ushr 6) and 0x3FFFFFF
                    } else {
                        c
                    }
                    val baseIdx = if (batch > 0) (batch - 1) * 50 else 0
                    for (i in 1..count) {
                        out.appendLine("$pad$tableExpr[${baseIdx + i}] = ${readReg(a + i, pc)}")
                    }
                }
                "SELF" -> {
                    val obj = readReg(b, pc)
                    val key = if (minor == 4 && argK(ins)) kLiteral(c) else if (minor == 4) readReg(c, pc) else rk(c, pc)
                    val method = if (key.length >= 2 && key[0] == '"' && key[key.length - 1] == '"' &&
                        isLuaIdentifier(key.substring(1, key.length - 1))
                    ) {
                        "$obj:${key.substring(1, key.length - 1)}"
                    } else {
                        "$obj[$key]"
                    }
                    if (a + 1 in regs.indices) regs[a + 1] = obj
                    if (a in regs.indices) {
                        if (method.length > MAX_REG_EXPR_CHARS) {
                            assignReg(a, method, pc)
                        } else {
                            regs[a] = method
                        }
                    }
                }
                "ADD", "SUB", "MUL", "DIV", "IDIV", "MOD", "POW", "BAND", "BOR", "BXOR", "SHL", "SHR" -> {
                    val sym = binOpSymbol(op)
                    val lhs = if (minor == 4) readReg(b, pc) else rk(b, pc)
                    val rhs = if (minor == 4) readReg(c, pc) else rk(c, pc)
                    assignReg(a, "($lhs $sym $rhs)", pc)
                }
                "ADDK", "SUBK", "MULK", "DIVK", "IDIVK", "MODK", "POWK", "BANDK", "BORK", "BXORK" -> {
                    val sym = binOpSymbol(op.removeSuffix("K"))
                    assignReg(a, "(${readReg(b, pc)} $sym ${kLiteral(c)})", pc)
                }
                "ADDI" -> assignReg(a, "(${readReg(b, pc)} + ${c - 127})", pc)
                "SHRI" -> assignReg(a, "(${readReg(b, pc)} >> ${c - 127})", pc)
                "SHLI" -> assignReg(a, "(${c - 127} << ${readReg(b, pc)})", pc)
                "UNM" -> assignReg(a, "(-${readReg(b, pc)})", pc)
                "BNOT" -> assignReg(a, "(~${readReg(b, pc)})", pc)
                "NOT" -> assignReg(a, "(not ${readReg(b, pc)})", pc)
                "LEN" -> assignReg(a, "(#${readReg(b, pc)})", pc)
                "CONCAT" -> {
                    val startR = if (minor == 4) a else b
                    val endR = if (minor == 4) (a + b - 1) else c
                    val sb = StringBuilder()
                    val safeEnd = endR.coerceAtMost(startR + 255)
                    for (r in startR..safeEnd) {
                        if (r > startR) sb.append(" .. ")
                        sb.append(readReg(r, pc))
                    }
                    assignReg(a, sb.toString(), pc)
                }
                "CLOSURE" -> {
                    val child = proto.protos.getOrNull(bx)
                    if (child != null) {
                        val params = (0 until child.numParams).map { p ->
                            child.locals.getOrNull(p)?.name ?: "arg${p + 1}"
                        }.toMutableList()
                        if (child.isVararg != 0) params.add("...")
                        val fnName = localName(a, pc) ?: slotName(a)
                        out.appendLine("${pad}local function $fnName(${params.joinToString(", ")})")
                        emitProto(out, child, minor, indent + 1)
                        out.appendLine("${pad}end")
                        if (a in regs.indices) {
                            regs[a] = fnName
                            declaredLocals[a] = true
                        }
                    } else {
                        assignReg(a, "function() end", pc)
                    }
                }
                "CALL", "TAILCALL" -> {
                    val fnExpr = readReg(a, pc)
                    val isMethodCall = fnExpr.contains(':')
                    val startArg = if (isMethodCall) 2 else 1
                    val sb = StringBuilder()
                    sb.append(fnExpr).append('(')
                    if (b == 0) {
                        if (!isMethodCall) sb.append("...")
                    } else {
                        var first = true
                        for (i in startArg until b) {
                            if (!first) sb.append(", ")
                            sb.append(readReg(a + i, pc))
                            first = false
                        }
                    }
                    sb.append(')')
                    val callExpr = sb.toString()
                    if (op == "TAILCALL") {
                        out.appendLine("${pad}return $callExpr")
                    } else if (c == 1) {
                        out.appendLine("$pad$callExpr")
                    } else if (c == 2) {
                        assignReg(a, callExpr, pc)
                    } else {
                        out.appendLine("$pad$callExpr")
                        if (c > 2) {
                            for (r in a until (a + c - 1).coerceAtMost(regs.size)) {
                                if (r in regs.indices) regs[r] = varName(r, pc)
                            }
                        }
                    }
                }
                "RETURN0" -> out.appendLine("${pad}return")
                "RETURN1" -> out.appendLine("${pad}return ${readReg(a, pc)}")
                "RETURN" -> {
                    val count = b - 1
                    when {
                        count == 0 -> {
                            // Omit redundant trailing empty return at end of chunk.
                            if (pc < lastPc) out.appendLine("${pad}return")
                        }
                        count > 0 -> {
                            val sb = StringBuilder()
                            sb.append(pad).append("return ")
                            for (i in 0 until count.coerceAtMost(255)) {
                                if (i > 0) sb.append(", ")
                                sb.append(readReg(a + i, pc))
                            }
                            out.appendLine(sb)
                        }
                        else -> out.appendLine("${pad}return ${readReg(a, pc)}")
                    }
                }
                "EQ", "LT", "LE" -> {
                    val sym = when (op) {
                        "EQ" -> if (a != 0) "~=" else "=="
                        "LT" -> if (a != 0) ">=" else "<"
                        else -> if (a != 0) ">" else "<="
                    }
                    val lhs = if (minor == 4) readReg(b, pc) else rk(b, pc)
                    val rhs = if (minor == 4) readReg(c, pc) else rk(c, pc)
                    out.appendLine("$pad-- if ($lhs $sym $rhs) then branch")
                }
                "TEST" -> out.appendLine("$pad-- test ${readReg(a, pc)} == ${c != 0}")
                "TESTSET" -> out.appendLine("$pad-- testset r$a = ${readReg(b, pc)} (cond=${c != 0})")
                "FORPREP" -> out.appendLine("$pad-- for ${varName(a + 3, pc)} = ${readReg(a, pc)}, ${readReg(a + 1, pc)}, ${readReg(a + 2, pc)} do")
                "FORLOOP" -> out.appendLine("$pad-- end for (jump $sBx)")
                "TFORCALL" -> out.appendLine("$pad-- generic for call (${readReg(a, pc)})")
                "TFORLOOP" -> out.appendLine("$pad-- end generic for")
                "JMP" -> {
                    val off = if (minor == 4) argSJ(ins) else sBx
                    out.appendLine("$pad-- goto pc_${(pc + 2 + off).coerceAtLeast(1)}")
                }
                "VARARG" -> assignReg(a, "...", pc)
                "MMBIN", "MMBINI", "MMBINK", "CLOSE", "TBC", "EXTRAARG" -> { /* metadata/runtime ops */ }
                else -> out.appendLine("$pad-- $op A=$a B=$b C=$c")
            }
            pc++
        }
    }

    private fun binOpSymbol(op: String): String = when (op) {
        "ADD" -> "+"
        "SUB" -> "-"
        "MUL" -> "*"
        "DIV" -> "/"
        "IDIV" -> "//"
        "MOD" -> "%"
        "POW" -> "^"
        "BAND" -> "&"
        "BOR" -> "|"
        "BXOR" -> "~"
        "SHL" -> "<<"
        "SHR" -> ">>"
        else -> op
    }

    private fun isLuaIdentifier(text: String): Boolean {
        if (text.isEmpty() || text in LUA_KEYWORDS) return false
        val first = text[0]
        if (!first.isLetter() && first != '_') return false
        for (i in 1 until text.length) {
            val ch = text[i]
            if (!ch.isLetterOrDigit() && ch != '_') return false
        }
        return true
    }
}
