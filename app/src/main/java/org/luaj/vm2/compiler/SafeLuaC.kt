package org.luaj.vm2.compiler

import java.io.IOException
import java.io.InputStream
import org.luaj.vm2.LuaValue
import org.luaj.vm2.Prototype

/**
 * Root-cause fix for LuaJ 3.0.1's `FuncState.errorlimit` NullPointerException:
 *
 * In upstream `org.luaj:luaj-jse:3.0.1`, `LexState.open_func(FuncState, BlockCnt)` assigns
 * `fs.prev` and `fs.ls`, but omits `fs.L = this.L`. Whenever compilation hits a Lua limit
 * (e.g. >200 local variables, >60 upvalues, >250 registers, or deep nesting),
 * `FuncState.errorlimit` calls `this.L.pushfstring(...)` and crashes with a
 * `NullPointerException` instead of throwing a proper `LuaError`.
 *
 * Subclassing `LexState` within package `org.luaj.vm2.compiler` initializes `fs.L` for the
 * main chunk and every nested function prototype without duplicating any LuaJ class.
 */
object SafeLuaC {
    @Throws(IOException::class)
    fun compile(stream: InputStream, chunkName: String): Prototype {
        val state = LuaC.CompileState()
        val lexState = SafeLexState(state, stream)
        val funcState = FuncState()
        funcState.L = state
        lexState.fs = funcState
        val firstChar = stream.read()
        val source = LuaValue.valueOf(chunkName)
        lexState.setinput(state, firstChar, stream, source)
        val prototype = Prototype()
        prototype.source = source
        funcState.f = prototype
        lexState.mainfunc(funcState)
        LuaC._assert(funcState.prev == null)
        val dyd = lexState.dyd
        LuaC._assert(dyd == null || (dyd.n_actvar == 0 && dyd.n_gt == 0 && dyd.n_label == 0))
        return funcState.f
    }

    private class SafeLexState(
        compileState: LuaC.CompileState,
        stream: InputStream,
    ) : LexState(compileState, stream) {
        override fun open_func(fs: FuncState, bl: FuncState.BlockCnt) {
            fs.L = this.L
            super.open_func(fs, bl)
        }
    }
}
