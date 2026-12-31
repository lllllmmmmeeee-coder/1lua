package com.example.tools

/**
 * Lexically-scoped Lua 5.1/5.2/5.3/5.4 local-variable frame lowerer.
 *
 * When a genuine Lua script (for example a large decompiled game script from `unluac.jar` or a
 * stripped chunk) has more than 200 local variables active in a single function, standard Lua / LuaJ
 * rejects it with: `function at line X has more than 200 local variables`.
 *
 * Instead of raising the compiler limit or dropping variables, this pass keeps normal locals
 * untouched up to [MAX_KEEP_REAL_LOCALS] (leaving headroom for `for` loops, parameters, and
 * compiler temporaries) and packs ONLY the overflow locals into a single function-scoped Lua
 * table (`local __rj_fN = {}`). Because the frame table is a real Lua local:
 * - Every variable, assignment order, shadowing scope, and return value is preserved exactly.
 * - Nested closures capturing `__rj_fN` preserve exact read/write upvalue mutation semantics.
 * - Table keys (`{ k = v }`), field accesses (`t.k`), method calls (`t:k()`), labels (`::k::`),
 *   `goto k`, comments, and string literals are never altered.
 * - Line breaks are preserved verbatim so compiler error line numbers remain accurate.
 */
object LuaLocalLimitLowerer {
    const val MAX_KEEP_REAL_LOCALS = 150

    data class LowerResult(
        val source: String,
        val loweredVariables: Int,
        val framesCreated: Int,
    )

    private enum class TokType {
        IDENT, KEYWORD, NUMBER, STRING, SYMBOL, EOF
    }

    private data class Token(
        val type: TokType,
        val text: String,
        val start: Int,
        val end: Int,
    )

    private val KEYWORDS = setOf(
        "and", "break", "do", "else", "elseif", "end", "false", "for", "function",
        "goto", "if", "in", "local", "nil", "not", "or", "repeat", "return", "then",
        "true", "until", "while",
    )

    private val STATEMENT_STARTERS = setOf(
        "local", "if", "while", "for", "repeat", "return", "break", "goto",
        "end", "elseif", "else", "until", "::", ";",
    )

    private val EXPR_CONT_AFTER_IDENT = setOf(
        "and", "or", "+", "-", "*", "/", "//", "%", "^", "..",
        "==", "~=", "<", "<=", ">", ">=", "&", "|", "~", "<<", ">>",
        ".", ":", "(", "[", "{", ",",
    )

    private class BlockScope(
        val kind: String,
        val func: FuncFrame,
        val isFuncRoot: Boolean = false,
        val bindings: HashMap<String, String?> = HashMap(),
        var realLocalsAdded: Int = 0,
    )

    private class FuncFrame(
        val id: Int,
        val frameName: String,
        var declInsertOffset: Int,
        var activeLocals: Int = 0,
        var nextSlotId: Int = 0,
        var needsFrameDecl: Boolean = false,
    )

    private data class Edit(val start: Int, val end: Int, val replacement: String)

    fun isLocalLimitError(message: String?): Boolean {
        if (message.isNullOrBlank()) return false
        val lower = message.lowercase()
        return lower.contains("more than 200 local variables") ||
            lower.contains("too many local variables")
    }

    fun lower(source: String, maxRealLocals: Int = MAX_KEEP_REAL_LOCALS): LowerResult {
        val tokens = tokenize(source)
        if (tokens.size <= 1) return LowerResult(source, 0, 0)

        // Pick a frame prefix guaranteed not to collide with any identifier in source.
        val usedIdents = HashSet<String>(tokens.size / 4)
        for (t in tokens) {
            if (t.type == TokType.IDENT) usedIdents.add(t.text)
        }
        var prefix = "__rj_f"
        while (usedIdents.any { it.startsWith(prefix) }) {
            prefix += "_"
        }

        val edits = ArrayList<Edit>()
        val allFrames = ArrayList<FuncFrame>()
        val scopeStack = ArrayList<BlockScope>()
        var nextFrameId = 1

        fun pushFunc(declInsertOffset: Int, kind: String): FuncFrame {
            val frame = FuncFrame(id = nextFrameId++, frameName = "$prefix${nextFrameId - 1}", declInsertOffset = declInsertOffset)
            allFrames.add(frame)
            scopeStack.add(BlockScope(kind = kind, func = frame, isFuncRoot = true))
            return frame
        }

        fun currentScope(): BlockScope = scopeStack.last()

        fun pushBlock(kind: String): BlockScope {
            val b = BlockScope(kind = kind, func = currentScope().func)
            scopeStack.add(b)
            return b
        }

        fun popScope() {
            if (scopeStack.size <= 1) return
            val popped = scopeStack.removeAt(scopeStack.lastIndex)
            popped.func.activeLocals = (popped.func.activeLocals - popped.realLocalsAdded).coerceAtLeast(0)
        }

        fun addRealLocal(scope: BlockScope, name: String, count: Int = 1) {
            scope.bindings[name] = null // shadows any outer overflow binding
            scope.realLocalsAdded += count
            scope.func.activeLocals += count
        }

        fun addOverflowLocal(scope: BlockScope, name: String): String {
            val func = scope.func
            func.needsFrameDecl = true
            val slot = ++func.nextSlotId
            val expr = "${func.frameName}[$slot]"
            scope.bindings[name] = expr
            return expr
        }

        fun resolveBinding(name: String): String? {
            for (i in scopeStack.lastIndex downTo 0) {
                val scope = scopeStack[i]
                if (scope.bindings.containsKey(name)) {
                    return scope.bindings[name]
                }
            }
            return null
        }

        fun rewriteRange(fromIdx: Int, toIdxExclusive: Int) {
            // Note: recursive helper only used for RHS expression rewriting when needed.
            val braceIsTable = ArrayList<Boolean>()
            var j = fromIdx
            while (j < toIdxExclusive) {
                val tok = tokens[j]
                if (tok.text == "{") {
                    braceIsTable.add(true)
                } else if (tok.text == "}" && braceIsTable.isNotEmpty()) {
                    braceIsTable.removeAt(braceIsTable.lastIndex)
                } else if (tok.type == TokType.IDENT) {
                    val prev = if (j > 0) tokens[j - 1] else null
                    val next = if (j + 1 < tokens.size) tokens[j + 1] else null
                    val isField = prev?.text == "." || prev?.text == ":"
                    val isLabel = prev?.text == "::" || prev?.text == "goto"
                    val isTableKey = braceIsTable.isNotEmpty() &&
                        (prev?.text == "{" || prev?.text == "," || prev?.text == ";") &&
                        next?.text == "="
                    if (!isField && !isLabel && !isTableKey) {
                        val mapped = resolveBinding(tok.text)
                        if (mapped != null) {
                            edits.add(Edit(tok.start, tok.end, mapped))
                        }
                    }
                }
                j++
            }
        }

        // Deferred binding activations keyed by token index where the local's RHS finishes.
        val pendingActivations = HashMap<Int, MutableList<() -> Unit>>()

        // Top-level chunk function frame; frame table injected at offset 0 if needed.
        pushFunc(declInsertOffset = 0, kind = "chunk")

        val braceStack = ArrayList<Boolean>() // true when inside `{ ... }` table literal
        var pendingRepeatUntilClose = false
        var loweredCount = 0

        var i = 0
        val lastIdx = tokens.lastIndex
        while (i <= lastIdx) {
            pendingActivations.remove(i)?.forEach { activate -> activate() }
            if (i >= lastIdx) break
            val tok = tokens[i]
            val prev = if (i > 0) tokens[i - 1] else null
            val next = if (i + 1 < tokens.size) tokens[i + 1] else null

            // Close repeat..until block once the `until` condition expression ends.
            if (pendingRepeatUntilClose && braceStack.isEmpty()) {
                val isBoundary = tok.text in STATEMENT_STARTERS ||
                    (tok.type == TokType.IDENT && prev?.text !in EXPR_CONT_AFTER_IDENT && prev?.text != "until" && tok.text !in EXPR_CONT_AFTER_IDENT)
                if (isBoundary && prev?.text !in EXPR_CONT_AFTER_IDENT && prev?.text != "until") {
                    pendingRepeatUntilClose = false
                    popScope()
                }
            }

            // Track table constructor braces so `{ key = val }` keys are never rewritten.
            if (tok.text == "{") {
                braceStack.add(true)
                i++
                continue
            }
            if (tok.text == "}") {
                if (braceStack.isNotEmpty()) braceStack.removeAt(braceStack.lastIndex)
                i++
                continue
            }

            // Handle `local function name(...)`
            if (tok.text == "local" && next?.text == "function" && i + 2 < lastIdx && tokens[i + 2].type == TokType.IDENT) {
                val nameTok = tokens[i + 2]
                val scope = currentScope()
                val func = scope.func
                val willOverflow = func.activeLocals >= maxRealLocals
                if (willOverflow) {
                    val expr = addOverflowLocal(scope, nameTok.text)
                    loweredCount++
                    // Rewrite `local function name` -> `__rj_fN[slot] = function`
                    edits.add(Edit(tok.start, nameTok.end, "$expr = function"))
                } else {
                    addRealLocal(scope, nameTok.text, 1)
                }

                // Move past `local function name` and parse parameter list `(...)`
                var p = i + 3
                if (p < lastIdx && tokens[p].text == "(") {
                    val closeParen = findMatchingParen(tokens, p)
                    if (closeParen > p) {
                        val afterParenOffset = tokens[closeParen].end
                        val childFrame = pushFunc(afterParenOffset, kind = "function")
                        val childScope = currentScope()
                        var k = p + 1
                        while (k < closeParen) {
                            val pt = tokens[k]
                            if (pt.type == TokType.IDENT) {
                                addRealLocal(childScope, pt.text, 1)
                            }
                            k++
                        }
                        if (childFrame.activeLocals < 0) childFrame.activeLocals = 0
                        i = closeParen + 1
                        continue
                    }
                }
                i += 3
                continue
            }

            // Handle `local a, b, c [= expr1, expr2, ...]`
            if (tok.text == "local" && next != null && next.type == TokType.IDENT) {
                val names = ArrayList<Token>()
                var p = i + 1
                while (p < lastIdx && tokens[p].type == TokType.IDENT) {
                    names.add(tokens[p])
                    p++
                    if (p < lastIdx && tokens[p].text == ",") {
                        p++
                    } else {
                        break
                    }
                }
                if (names.isNotEmpty()) {
                    val hasEquals = p < lastIdx && tokens[p].text == "="
                    val scope = currentScope()
                    val func = scope.func
                    val willOverflow = func.activeLocals + names.size > maxRealLocals
                    val rhsEnd = if (hasEquals) findLocalRhsEnd(tokens, p + 1, lastIdx) else p

                    if (willOverflow) {
                        val preAllocated = names.map { nt ->
                            loweredCount++
                            func.needsFrameDecl = true
                            val slot = ++func.nextSlotId
                            nt.text to "${func.frameName}[$slot]"
                        }
                        val lhsReplacement = preAllocated.joinToString(", ") { it.second }
                        if (hasEquals) {
                            edits.add(Edit(tok.start, names.last().end, lhsReplacement))
                            pendingActivations.getOrPut(rhsEnd) { ArrayList() }.add {
                                for ((name, expr) in preAllocated) {
                                    scope.bindings[name] = expr
                                }
                            }
                            i = p + 1
                        } else {
                            // Initialize explicitly to nil so shadowing an outer local/global stays exact.
                            edits.add(Edit(tok.start, names.last().end, "$lhsReplacement = nil"))
                            for ((name, expr) in preAllocated) {
                                scope.bindings[name] = expr
                            }
                            i = p
                        }
                    } else {
                        if (hasEquals) {
                            val nameList = names.map { it.text }
                            pendingActivations.getOrPut(rhsEnd) { ArrayList() }.add {
                                for (name in nameList) {
                                    addRealLocal(scope, name, 1)
                                }
                            }
                            i = p + 1
                        } else {
                            for (nt in names) {
                                addRealLocal(scope, nt.text, 1)
                            }
                            i = p
                        }
                    }
                    continue
                }
            }

            // Handle `function [name(.name|:name)*] (params...)`
            if (tok.text == "function") {
                var p = i + 1
                var hasColonMethod = false
                while (p < lastIdx && (tokens[p].type == TokType.IDENT || tokens[p].text == "." || tokens[p].text == ":")) {
                    if (tokens[p].text == ":") hasColonMethod = true
                    if (tokens[p].type == TokType.IDENT) {
                        val pr = if (p > 0) tokens[p - 1] else null
                        if (pr?.text != "." && pr?.text != ":") {
                            val mapped = resolveBinding(tokens[p].text)
                            if (mapped != null) edits.add(Edit(tokens[p].start, tokens[p].end, mapped))
                        }
                    }
                    p++
                }
                if (p < lastIdx && tokens[p].text == "(") {
                    val closeParen = findMatchingParen(tokens, p)
                    if (closeParen > p) {
                        pushFunc(tokens[closeParen].end, kind = "function")
                        val childScope = currentScope()
                        if (hasColonMethod) {
                            addRealLocal(childScope, "self", 1)
                        }
                        var k = p + 1
                        while (k < closeParen) {
                            val pt = tokens[k]
                            if (pt.type == TokType.IDENT) {
                                addRealLocal(childScope, pt.text, 1)
                            }
                            k++
                        }
                        i = closeParen + 1
                        continue
                    }
                }
                i++
                continue
            }

            // Handle `for` loops: keep control vars real and reserve Lua's internal hidden loop slots.
            if (tok.text == "for") {
                val loopVars = ArrayList<String>()
                var p = i + 1
                var isNumeric = false
                while (p < lastIdx && tokens[p].type == TokType.IDENT) {
                    loopVars.add(tokens[p].text)
                    p++
                    if (p < lastIdx && tokens[p].text == ",") {
                        p++
                    } else if (p < lastIdx && tokens[p].text == "=") {
                        isNumeric = true
                        p++
                        break
                    } else if (p < lastIdx && tokens[p].text == "in") {
                        p++
                        break
                    } else {
                        break
                    }
                }
                val doIdx = findKeywordAtDepth(tokens, p, lastIdx, "do")
                if (doIdx in p until lastIdx) {
                    // Rewrite loop header expressions in the OUTER scope before pushing loop locals.
                    rewriteRange(p, doIdx)
                    val loopScope = pushBlock("for")
                    val hiddenSlots = 3
                    loopScope.realLocalsAdded += hiddenSlots
                    loopScope.func.activeLocals += hiddenSlots
                    for (v in loopVars) {
                        addRealLocal(loopScope, v, 1)
                    }
                    if (!isNumeric && loopVars.isEmpty()) {
                        loopScope.func.activeLocals += 1
                        loopScope.realLocalsAdded += 1
                    }
                    i = doIdx + 1
                    continue
                }
            }

            when (tok.text) {
                "do" -> {
                    // `while`/`for` push their own block right on `do` (for already handled above).
                    pushBlock("do")
                    i++
                    continue
                }
                "then" -> {
                    pushBlock("then")
                    i++
                    continue
                }
                "else" -> {
                    if (scopeStack.size > 1 && currentScope().kind == "then") {
                        popScope()
                    }
                    pushBlock("else")
                    i++
                    continue
                }
                "elseif" -> {
                    if (scopeStack.size > 1 && currentScope().kind == "then") {
                        popScope()
                    }
                    i++
                    continue
                }
                "repeat" -> {
                    pushBlock("repeat")
                    i++
                    continue
                }
                "until" -> {
                    pendingRepeatUntilClose = true
                    i++
                    continue
                }
                "end" -> {
                    if (scopeStack.size > 1) {
                        popScope()
                    }
                    i++
                    continue
                }
            }

            // Regular identifier reference check.
            if (tok.type == TokType.IDENT) {
                val isField = prev?.text == "." || prev?.text == ":"
                val isLabel = prev?.text == "::" || prev?.text == "goto"
                val isTableKey = braceStack.isNotEmpty() &&
                    (prev?.text == "{" || prev?.text == "," || prev?.text == ";") &&
                    next?.text == "="
                if (!isField && !isLabel && !isTableKey) {
                    val mapped = resolveBinding(tok.text)
                    if (mapped != null) {
                        edits.add(Edit(tok.start, tok.end, mapped))
                    }
                }
            }

            i++
        }

        val framesNeeded = allFrames.filter { it.needsFrameDecl }
        if (framesNeeded.isEmpty() || loweredCount == 0) {
            return LowerResult(source, 0, 0)
        }

        for (f in framesNeeded) {
            val decl = if (f.declInsertOffset == 0) {
                "local ${f.frameName} = {}; "
            } else {
                " local ${f.frameName} = {};"
            }
            edits.add(Edit(f.declInsertOffset, f.declInsertOffset, decl))
        }

        val out = applyEdits(source, edits)
        return LowerResult(out, loweredCount, framesNeeded.size)
    }

    private fun applyEdits(source: String, edits: List<Edit>): String {
        if (edits.isEmpty()) return source
        val sorted = edits.sortedWith(compareBy<Edit>({ it.start }, { it.end }))
        val sb = StringBuilder(source.length + edits.size * 12)
        var cursor = 0
        for (edit in sorted) {
            if (edit.start < cursor) continue // skip overlapping duplicate edit safely
            sb.append(source, cursor, edit.start)
            sb.append(edit.replacement)
            cursor = edit.end
        }
        sb.append(source, cursor, source.length)
        return sb.toString()
    }

    private fun findMatchingParen(tokens: List<Token>, openIdx: Int): Int {
        var depth = 0
        for (i in openIdx until tokens.size) {
            val t = tokens[i].text
            if (t == "(") depth++
            else if (t == ")") {
                depth--
                if (depth == 0) return i
            }
        }
        return -1
    }

    private fun findKeywordAtDepth(tokens: List<Token>, startIdx: Int, endIdx: Int, keyword: String): Int {
        var paren = 0
        var brace = 0
        var bracket = 0
        for (i in startIdx until endIdx) {
            val t = tokens[i].text
            when (t) {
                "(" -> paren++
                ")" -> paren = (paren - 1).coerceAtLeast(0)
                "{" -> brace++
                "}" -> brace = (brace - 1).coerceAtLeast(0)
                "[" -> bracket++
                "]" -> bracket = (bracket - 1).coerceAtLeast(0)
                keyword -> if (paren == 0 && brace == 0 && bracket == 0) return i
            }
        }
        return -1
    }

    private fun findLocalRhsEnd(tokens: List<Token>, startIdx: Int, endIdx: Int): Int {
        var paren = 0
        var brace = 0
        var bracket = 0
        var nestedBlocks = 0
        var i = startIdx
        while (i < endIdx) {
            val tok = tokens[i]
            val t = tok.text
            when (t) {
                "(" -> paren++
                ")" -> paren = (paren - 1).coerceAtLeast(0)
                "{" -> brace++
                "}" -> brace = (brace - 1).coerceAtLeast(0)
                "[" -> bracket++
                "]" -> bracket = (bracket - 1).coerceAtLeast(0)
                "function", "if", "for", "while", "repeat" -> {
                    if (paren == 0 && brace == 0 && bracket == 0 && t == "function") {
                        nestedBlocks++
                    } else if (nestedBlocks > 0 && t in setOf("if", "for", "while", "repeat")) {
                        nestedBlocks++
                    } else if (paren == 0 && brace == 0 && bracket == 0 && nestedBlocks == 0 && i > startIdx) {
                        return i
                    }
                }
                "do" -> {
                    if (nestedBlocks > 0) nestedBlocks++
                    else if (paren == 0 && brace == 0 && bracket == 0 && i > startIdx) return i
                }
                "end", "until" -> {
                    if (nestedBlocks > 0) {
                        nestedBlocks--
                    } else if (paren == 0 && brace == 0 && bracket == 0) {
                        return i
                    }
                }
                ";", "local", "return", "break", "goto", "elseif", "else", "::" -> {
                    if (paren == 0 && brace == 0 && bracket == 0 && nestedBlocks == 0) {
                        return i
                    }
                }
                else -> {
                    if (paren == 0 && brace == 0 && bracket == 0 && nestedBlocks == 0 && i > startIdx) {
                        val prev = tokens[i - 1]
                        if (prev.text !in EXPR_CONT_AFTER_IDENT &&
                            prev.text != "not" &&
                            prev.text != "return" &&
                            t !in EXPR_CONT_AFTER_IDENT
                        ) {
                            return i
                        }
                    }
                }
            }
            i++
        }
        return endIdx
    }

    private fun tokenize(src: String): List<Token> {
        val out = ArrayList<Token>((src.length / 6).coerceAtLeast(16))
        val n = src.length
        var i = 0

        fun longBracketLevel(pos: Int): Int {
            if (pos >= n || src[pos] != '[') return -1
            var j = pos + 1
            while (j < n && src[j] == '=') j++
            return if (j < n && src[j] == '[') (j - pos - 1) else -1
        }

        fun skipLongBracket(pos: Int, level: Int): Int {
            var j = pos + 2 + level
            while (j < n) {
                if (src[j] == ']') {
                    var k = j + 1
                    var eq = 0
                    while (k < n && src[k] == '=' && eq < level) {
                        k++
                        eq++
                    }
                    if (eq == level && k < n && src[k] == ']') {
                        return k + 1
                    }
                }
                j++
            }
            return n
        }

        while (i < n) {
            val ch = src[i]
            if (ch.isWhitespace()) {
                i++
                continue
            }
            // Comments: -- or --[=[ ... ]=]
            if (ch == '-' && i + 1 < n && src[i + 1] == '-') {
                val lvl = longBracketLevel(i + 2)
                if (lvl >= 0) {
                    i = skipLongBracket(i + 2, lvl)
                } else {
                    i += 2
                    while (i < n && src[i] != '\n') i++
                }
                continue
            }
            // Long string literal: [=[ ... ]=]
            if (ch == '[') {
                val lvl = longBracketLevel(i)
                if (lvl >= 0) {
                    val end = skipLongBracket(i, lvl)
                    out.add(Token(TokType.STRING, src.substring(i, end), i, end))
                    i = end
                    continue
                }
            }
            // Quoted string literal
            if (ch == '"' || ch == '\'') {
                val start = i
                i++
                while (i < n) {
                    val c = src[i]
                    if (c == '\\') {
                        i += 2
                    } else if (c == ch) {
                        i++
                        break
                    } else {
                        i++
                    }
                }
                val end = i.coerceAtMost(n)
                out.add(Token(TokType.STRING, src.substring(start, end), start, end))
                continue
            }
            // Identifier or keyword
            if (ch.isLetter() || ch == '_') {
                val start = i
                i++
                while (i < n && (src[i].isLetterOrDigit() || src[i] == '_')) i++
                val text = src.substring(start, i)
                val type = if (text in KEYWORDS) TokType.KEYWORD else TokType.IDENT
                out.add(Token(type, text, start, i))
                continue
            }
            // Numbers (hex or decimal, with optional exponent)
            if (ch.isDigit()) {
                val start = i
                if (ch == '0' && i + 1 < n && (src[i + 1] == 'x' || src[i + 1] == 'X')) {
                    i += 2
                    while (i < n && (src[i].isDigit() || src[i] in 'a'..'f' || src[i] in 'A'..'F' || src[i] == '.')) i++
                    if (i < n && (src[i] == 'p' || src[i] == 'P')) {
                        i++
                        if (i < n && (src[i] == '+' || src[i] == '-')) i++
                        while (i < n && src[i].isDigit()) i++
                    }
                } else {
                    while (i < n && (src[i].isDigit() || src[i] == '.')) i++
                    if (i < n && (src[i] == 'e' || src[i] == 'E')) {
                        i++
                        if (i < n && (src[i] == '+' || src[i] == '-')) i++
                        while (i < n && src[i].isDigit()) i++
                    }
                }
                out.add(Token(TokType.NUMBER, src.substring(start, i), start, i))
                continue
            }
            // Multi-char symbols
            val two = if (i + 1 < n) src.substring(i, i + 2) else ""
            val three = if (i + 2 < n) src.substring(i, i + 3) else ""
            when {
                three == "..." -> {
                    out.add(Token(TokType.SYMBOL, three, i, i + 3))
                    i += 3
                }
                two in setOf("..", "==", "~=", "<=", ">=", "::", "//", "<<", ">>") -> {
                    out.add(Token(TokType.SYMBOL, two, i, i + 2))
                    i += 2
                }
                else -> {
                    out.add(Token(TokType.SYMBOL, ch.toString(), i, i + 1))
                    i++
                }
            }
        }
        out.add(Token(TokType.EOF, "", n, n))
        return out
    }
}
