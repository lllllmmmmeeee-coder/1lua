package com.example

import com.example.tools.LuaBytecodeParser
import com.example.tools.LuaCompileOptions
import com.example.tools.LuaDecompiler
import com.example.tools.LuaTool
import com.example.tools.PakCustomMode
import com.example.tools.PakTool
import com.example.tools.PakUnpackOptions
import com.example.tools.RJToolBridge
import com.example.utils.IntegrityChecker
import com.example.utils.StorageHelper
import java.io.ByteArrayInputStream
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.luaj.vm2.LoadState
import org.luaj.vm2.lib.jse.JsePlatform
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RJToolCoreTest {
    private fun pathOf(vararg segments: String): String =
        segments.joinToString(File.separator)

    private fun normalizeText(text: String): String =
        text.replace("\r\n", "\n").replace("\r", "\n").trim()

    private fun normalizePathForPak(vararg segments: String): String =
        segments.joinToString("/")

    @Test
    fun pakRepackAndStreamingUnpackRoundTrip() = runBlocking {
        val root = createTempDirectory("rjtool_pak_test").toFile()
        try {
            val edited = File(root, "EDITTED").apply { mkdirs() }
            val unpacked = File(root, "PAK_UNPACK").apply { mkdirs() }
            val outPak = File(root, pathOf("RESULT_PAK", "sample.pak"))
            File(edited, pathOf("scripts", "hello.lua")).apply {
                parentFile?.mkdirs()
                writeText("local msg = 'hello open rjtool'\nreturn msg", Charsets.UTF_8)
            }
            File(edited, pathOf("data", "cfg..v2.txt")).apply {
                parentFile?.mkdirs()
                writeText("safe_double_dot_filename", Charsets.UTF_8)
            }

            val count = PakTool.buildPakArchive(
                originalPak = null,
                editedDir = edited,
                outputPak = outPak,
                csvMap = emptyMap(),
                mode = PakCustomMode.EDITED,
                log = {},
            )
            assertEquals("Expected 2 packed entries", 2, count)
            assertTrue("Expected output PAK at ${outPak.absolutePath}", outPak.exists())

            val result = PakTool.unpackPakFiles(
                files = listOf(outPak),
                outputRootDir = unpacked,
                options = PakUnpackOptions(luaOnly = false, decompileLua = false, tolerant = true),
            ).last().result

            assertTrue("Expected unpack ok, got: $result", result?.ok == true)
            assertEquals("Expected 2 unpacked entries", 2, result?.count)
            assertEquals(
                "safe_double_dot_filename",
                normalizeText(File(unpacked, pathOf("sample", "data", "cfg..v2.txt")).readText(Charsets.UTF_8)),
            )
            assertTrue(
                "Expected extracted hello.lua",
                File(unpacked, pathOf("sample", "scripts", "hello.lua")).exists(),
            )
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun pakIndexCsvModeAndOverwriteProtection() = runBlocking {
        val root = createTempDirectory("rjtool_pak_idx").toFile()
        try {
            val edited = File(root, "EDITTED").apply { mkdirs() }
            val unpacked = File(root, "PAK_UNPACK").apply { mkdirs() }
            val indexCsv = File(root, "index.csv").apply {
                writeText(normalizePathForPak("ShadowTrackerExtra", "Content", "Lua", "weapon.lua") + "\n", Charsets.UTF_8)
            }
            File(edited, "weapon.lua").writeText("return 99", Charsets.UTF_8)

            val outPak = File(root, pathOf("RESULT_PAK", "indexed.pak"))
            val json = JSONObject(
                RJToolBridge.android_repack_pak(
                    inputDir = "",
                    editedDir = edited.absolutePath,
                    outputPak = outPak.absolutePath,
                    indexCsv = indexCsv.absolutePath,
                )
            )
            assertTrue("Expected bridge repack ok: $json", json.getBoolean("ok"))
            assertTrue("Explicit outputPak name must be honored: ${outPak.absolutePath}", outPak.exists())

            val unpackJson = JSONObject(
                RJToolBridge.android_unpack_pak(
                    inputDir = outPak.absolutePath,
                    outputDir = unpacked.absolutePath,
                    options = """{"pak_lua_only": true}""",
                )
            )
            assertTrue("Expected unpack ok: $unpackJson", unpackJson.getBoolean("ok"))
            assertTrue(
                "Expected indexed weapon.lua",
                File(unpacked, pathOf("indexed", "ShadowTrackerExtra", "Content", "Lua", "weapon.lua")).exists(),
            )

            // Overwriting original PAK must fail safely.
            val errJson = JSONObject(
                RJToolBridge.android_repack_pak(
                    inputDir = outPak.absolutePath,
                    editedDir = edited.absolutePath,
                    outputPak = outPak.absolutePath,
                    indexCsv = "",
                )
            )
            assertFalse("Expected overwrite protection to reject: $errJson", errJson.getBoolean("ok"))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun pakRejectsCorruptOrTruncatedArchives() = runBlocking {
        val root = createTempDirectory("rjtool_pak_bad").toFile()
        try {
            val tiny = File(root, "tiny.pak").apply { writeBytes(ByteArray(12)) }
            val unpacked = File(root, "out")
            val res = PakTool.unpackPakFiles(listOf(tiny), unpacked, PakUnpackOptions()).last().result
            assertFalse("Tiny PAK must fail: $res", res?.ok == true)
            assertTrue("Expected 'small' message, got: ${res?.message}", res?.message?.contains("small", ignoreCase = true) == true)

            val badMagic = File(root, "bad.pak").apply { writeBytes(ByteArray(128) { 0x11 }) }
            val res2 = PakTool.unpackPakFiles(listOf(badMagic), unpacked, PakUnpackOptions()).last().result
            assertFalse("Bad magic PAK must fail: $res2", res2?.ok == true)
            assertTrue("Expected 'magic' message, got: ${res2?.message}", res2?.message?.contains("magic", ignoreCase = true) == true)
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun luaJRealCompileExecuteAndDecompileRoundTrip() = runBlocking {
        val root = createTempDirectory("rjtool_lua_real").toFile()
        try {
            val source = normalizeText(
                """
                local function add(a, b)
                  return a + b
                end
                local result = add(19, 23)
                return result
                """.trimIndent()
            )
            val srcFile = File(root, "calc.lua").apply { writeText(source, Charsets.UTF_8) }
            val compiledOut = File(root, "compiled")
            val decompOut = File(root, "decompiled")

            val compileRes = LuaTool.compileLuaFiles(
                files = listOf(srcFile),
                outputDir = compiledOut,
                options = LuaCompileOptions(stripDebug = false, verifyBytecode = true, emitDisassembly = true),
            ).last().result
            assertTrue("Compile failed: ${compileRes?.log}", compileRes?.ok == true)

            val luacFile = File(compiledOut, "calc.lua")
            val asmFile = File(compiledOut, "calc.lasm")
            assertTrue("Missing compiled bytecode: ${luacFile.absolutePath}", luacFile.exists())
            assertTrue("Missing disassembly: ${asmFile.absolutePath}", asmFile.exists())
            val bytecode = luacFile.readBytes()
            assertTrue("Compiled file does not start with Lua bytecode signature", LuaTool.isLuaBytecode(bytecode))

            val globals = JsePlatform.standardGlobals()
            val chunk = globals.load(ByteArrayInputStream(bytecode), "@calc.lua", "b", globals)
            assertEquals("Expected LuaJ chunk execution to return 42", 42, chunk.call().toint())

            val proto = LoadState.undump(ByteArrayInputStream(bytecode), "@calc.lua")
            assertNotNull("Expected LoadState.undump to return a non-null Prototype", proto)

            val decompRes = LuaTool.decompileLuaFiles(listOf(luacFile), decompOut, tolerant = true).last().result
            assertTrue("Decompile failed: ${decompRes?.log}", decompRes?.ok == true)
            val decompFile = File(decompOut, "calc.lua")
            assertTrue("Missing decompiled output: ${decompFile.absolutePath}", decompFile.exists())

            val decompText = normalizeText(decompFile.readText(Charsets.UTF_8))
            assertTrue("Decompiled output must not be blank", decompText.isNotBlank())
            assertTrue("Expected literal '19' in decompiled output:\n$decompText", decompText.contains("19"))
            assertTrue("Expected literal '23' in decompiled output:\n$decompText", decompText.contains("23"))
            assertTrue("Expected 'return' keyword in decompiled output:\n$decompText", decompText.contains("return"))

            if (LuaTool.isUnluacAvailable()) {
                val recompiled = LuaTool.compileSingleBytes(decompText.toByteArray(Charsets.UTF_8))
                val reGlobals = JsePlatform.standardGlobals()
                val reResult = reGlobals.load(ByteArrayInputStream(recompiled), "@calc.re.lua", "b", reGlobals).call()
                assertEquals("Expected unluac round-trip execution to return 42", 42, reResult.toint())
            } else {
                assertTrue("Expected 'Lua 5.2' header in fallback output:\n$decompText", decompText.contains("Lua 5.2"))
                assertTrue("Expected 'function' declaration in fallback output:\n$decompText", decompText.contains("function"))
            }
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun luaRejectsSyntaxErrorsAndSupportsTolerantSanitization() = runBlocking {
        val root = createTempDirectory("rjtool_lua_err").toFile()
        try {
            val badSrc = File(root, "broken.lua").apply { writeText("local x = (1 + ", Charsets.UTF_8) }
            val res = LuaTool.compileLuaFiles(badSrc.let(::listOf), File(root, "out"), LuaCompileOptions()).last().result
            assertFalse("Syntax error must fail compile: $res", res?.ok == true)

            val validBytes = LuaTool.compileSingleBytes("local a = 1\nreturn a".toByteArray(Charsets.UTF_8))
            val parsed = LuaBytecodeParser.parse(validBytes, tolerant = false)
            val badCode = parsed.root.code.copyOf(parsed.root.code.size + 1)
            badCode[badCode.lastIndex] = 23 or (262143 shl 14)
            val mutated = parsed.root.copy(code = badCode)
            val (sanitized, _) = LuaBytecodeParser.sanitizeProtectedControlFlow(mutated)
            assertEquals("Expected exactly 1 sanitized out-of-range JMP", 1, sanitized)
            val decomp = normalizeText(LuaDecompiler.decompile(parsed.copy(root = mutated), "mut.lua"))
            assertTrue("Expected 'return' in sanitized decompilation:\n$decomp", decomp.contains("return"))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun decompileRealLuacFileWithPreferredEngine() {
        val root = createTempDirectory("rjtool_unluac_test").toFile()
        try {
            val source = normalizeText(
                """
                local function greet(name)
                  return "Hello, " .. name
                end
                return greet("RJTool")
                """.trimIndent()
            )
            val luacBytes = LuaTool.compileSingleBytes(
                sourceBytes = source.toByteArray(Charsets.UTF_8),
                options = LuaCompileOptions(stripDebug = false, verifyBytecode = true, emitDisassembly = false),
                chunkName = "@greet.lua",
            )
            val luacFile = File(root, "greet.luac").apply { writeBytes(luacBytes) }
            val outFile = File(root, "greet.lua")

            val outcome = LuaTool.decompileSingleFile(luacFile, outFile, tolerant = true)
            assertTrue("Expected output Lua file to exist: ${outFile.absolutePath}", outFile.exists())
            val decompiled = normalizeText(outFile.readText(Charsets.UTF_8))
            assertTrue("Output must not be blank", decompiled.isNotBlank())
            assertTrue("Expected 'Hello, ' literal in output:\n$decompiled", decompiled.contains("Hello, "))
            assertTrue("Expected 'RJTool' literal in output:\n$decompiled", decompiled.contains("RJTool"))
            assertTrue("Expected 'return' statement in output:\n$decompiled", decompiled.contains("return"))

            if (LuaTool.isUnluacAvailable()) {
                assertEquals(LuaTool.ENGINE_UNLUAC, outcome.engine)
                val recompiled = LuaTool.compileSingleBytes(decompiled.toByteArray(Charsets.UTF_8))
                val globals = JsePlatform.standardGlobals()
                val res = globals.load(ByteArrayInputStream(recompiled), "@greet.re.lua", "b", globals).call()
                assertEquals("Hello, RJTool", normalizeText(res.tojstring()))
            } else {
                assertEquals(LuaTool.ENGINE_FALLBACK, outcome.engine)
                assertEquals("5.2", outcome.version)
            }
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun bridgeValidatesMalformedJson() = runBlocking {
        val root = createTempDirectory("rjtool_bridge").toFile()
        try {
            val badUnpack = JSONObject(RJToolBridge.android_unpack_pak(root.absolutePath, root.absolutePath, "{bad json"))
            assertFalse("Malformed unpack JSON must fail: $badUnpack", badUnpack.getBoolean("ok"))
            val badCompile = JSONObject(RJToolBridge.android_compile_lua(root.absolutePath, root.absolutePath, "not-json"))
            assertFalse("Malformed compile JSON must fail: $badCompile", badCompile.getBoolean("ok"))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun storageHelperPreventsTraversalAndWritesAtomically() {
        val root = createTempDirectory("rjtool_storage").toFile()
        try {
            val base = File(root, "sandbox").apply { mkdirs() }
            val good = File(base, pathOf("sub", "a..b.lua"))
            val evil = File(base, pathOf("..", "escape.lua"))
            assertTrue("Expected valid child path to be allowed: $good", StorageHelper.isSafeChildPath(base, good))
            assertFalse("Expected traversal path to be blocked: $evil", StorageHelper.isSafeChildPath(base, evil))
            assertFalse("Expected base directory itself to be rejected", StorageHelper.isSafeChildPath(base, base))

            val target = File(base, "atomic.txt")
            val ok = StorageHelper.atomicWriteStream(target, ByteArrayInputStream("v1".toByteArray(Charsets.UTF_8)))
            assertTrue("Expected atomicWriteStream to succeed: $ok", ok.isSuccess)
            assertEquals("v1", normalizeText(target.readText(Charsets.UTF_8)))

            assertTrue(
                "Expected listing missing directory to fail",
                StorageHelper.listFilesResult(File(base, "missing"), ".pak").isFailure,
            )
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun integrityCheckerComputesConsistentSha256AndDetectsIndicators() {
        val payload = "rjtool-open-integrity".toByteArray(Charsets.UTF_8)
        val (size, hash1) = IntegrityChecker.computeSha256(ByteArrayInputStream(payload))
        val (_, hash2) = IntegrityChecker.computeSha256(ByteArrayInputStream(payload))
        assertEquals(payload.size.toLong(), size)
        assertEquals(64, hash1.length)
        assertEquals(hash1, hash2)

        val rootHits = IntegrityChecker.detectRootIndicators(
            suPaths = emptyList(),
            busyboxPaths = emptyList(),
            buildTags = "test-keys",
        )
        assertTrue("Expected build_tags:test-keys in $rootHits", rootHits.contains("build_tags:test-keys"))

        val emuHits = IntegrityChecker.detectEmulatorIndicators(
            fingerprint = "generic/sdk_gphone64/emu64a",
            model = "sdk_gphone64_x86_64",
            manufacturer = "Google",
            brand = "google",
            device = "emu64a",
            product = "sdk_gphone64_x86_64",
            hardware = "ranchu",
        )
        assertTrue("Expected emulator indicators to be detected", emuHits.isNotEmpty())
    }

    @Test
    fun luaDecompilerPreventsExponentialRegisterBlowup() {
        // Construct a stripped Lua 5.2 chunk with 40 self-referencing ADD and CONCAT instructions
        // on registers 0 and 1. Previously, inline expression trees doubled every instruction
        // (2^40 chars), causing the 230,686,728-byte (220 MiB) OutOfMemoryError.
        fun encodeABC(op: Int, a: Int, b: Int, c: Int): Int =
            (op and 0x3F) or ((a and 0xFF) shl 6) or ((c and 0x1FF) shl 14) or ((b and 0x1FF) shl 23)

        fun encodeABx(op: Int, a: Int, bx: Int): Int =
            (op and 0x3F) or ((a and 0xFF) shl 6) or ((bx and 0x3FFFF) shl 14)

        val opMove = 0
        val opLoadK = 1
        val opAdd = 13
        val opConcat = 22
        val opReturn = 31

        val codeList = ArrayList<Int>()
        codeList.add(encodeABx(opLoadK, 0, 0)) // R0 = "seed"
        codeList.add(encodeABC(opMove, 1, 0, 0)) // R1 = R0
        codeList.add(encodeABx(opLoadK, 2, 1)) // R2 = 2
        repeat(40) {
            codeList.add(encodeABC(opConcat, 0, 0, 1)) // R0 = R0 .. R1
            codeList.add(encodeABC(opMove, 1, 0, 0))   // R1 = R0
            codeList.add(encodeABC(opAdd, 2, 2, 2))    // R2 = R2 + R2
        }
        codeList.add(encodeABC(opReturn, 0, 4, 0)) // return R0, R1, R2

        val proto = LuaBytecodeParser.LuaPrototype(
            source = "",
            lineDefined = 0,
            lastLineDefined = 0,
            numParams = 0,
            isVararg = 0,
            maxStackSize = 4,
            code = codeList.toIntArray(),
            constants = listOf(
                LuaBytecodeParser.LuaConst.Str("seed"),
                LuaBytecodeParser.LuaConst.FloatNum(2.0),
            ),
            upvalues = emptyList(),
            protos = emptyList(),
            lineInfo = IntArray(0),
            locals = emptyList(), // stripped: no debug local names
            upvalueNames = emptyList(),
        )
        val header = LuaBytecodeParser.LuaHeader(
            major = 5, minor = 2, format = 0, littleEndian = true,
            intSize = 4, sizeTSize = 4, instrSize = 4, integerSize = 4, numberSize = 8, headerLength = 18,
        )
        val chunk = LuaBytecodeParser.LuaChunk(header, proto)

        val root = createTempDirectory("rjtool_lua_blowup").toFile()
        try {
            val outFile = File(root, "blowup.lua")
            val charsWritten = outFile.bufferedWriter(Charsets.UTF_8).use { writer ->
                LuaDecompiler.decompile(chunk, "blowup.lua", writer)
            }
            assertTrue("Output should stay small and bounded, got $charsWritten chars", charsWritten in 100..65_536)
            val text = normalizeText(outFile.readText(Charsets.UTF_8))
            assertTrue("Expected single temp table 'local _t = {}' in output:\n$text", text.contains("local _t = {}"))
            assertTrue("Expected spilled temp '_t[0]' in output:\n$text", text.contains("_t[0]"))
            assertTrue("Expected spilled temp '_t[2]' in output:\n$text", text.contains("_t[2]"))
            assertTrue("Expected 'seed' literal in output", text.contains("seed"))
            assertTrue("Expected 'return' statement in output", text.contains("return"))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun luaDecompilerHandlesSmallMediumAndLargeScriptsViaStreaming() = runBlocking {
        val root = createTempDirectory("rjtool_lua_sizes").toFile()
        try {
            val smallSrc = "return 12345"
            val mediumSrc = buildString {
                appendLine("local function compute(n)")
                appendLine("  local acc = 0")
                appendLine("  for i = 1, n do")
                appendLine("    acc = acc + i * 2")
                appendLine("  end")
                appendLine("  return acc")
                appendLine("end")
                appendLine("local data = { tag = 'medium_ok', value = compute(10) }")
                appendLine("return data")
            }
            val largeSrc = buildString {
                appendLine("local total = 0")
                appendLine("local marker = 'large_stream_marker'")
                for (i in 1..600) {
                    appendLine("total = total + $i")
                }
                appendLine("return marker, total")
            }

            val srcDir = File(root, "src").apply { mkdirs() }
            val compiledDir = File(root, "compiled").apply { mkdirs() }
            val outDir = File(root, "out").apply { mkdirs() }

            val cases = listOf(
                "small.lua" to smallSrc,
                "medium.lua" to mediumSrc,
                "large.lua" to largeSrc,
            )
            val srcFiles = cases.map { (name, body) ->
                File(srcDir, name).apply { writeText(body, Charsets.UTF_8) }
            }

            val compRes = LuaTool.compileLuaFiles(
                files = srcFiles,
                outputDir = compiledDir,
                options = LuaCompileOptions(stripDebug = true, verifyBytecode = true, emitDisassembly = true),
            ).last().result
            assertTrue("Compile failed: ${compRes?.log}", compRes?.ok == true)
            assertEquals(3, compRes?.count)

            val compiledFiles = cases.map { File(compiledDir, it.first) }
            val decRes = LuaTool.decompileLuaFiles(compiledFiles, outDir, tolerant = true).last().result
            assertTrue("Decompile failed: ${decRes?.log}", decRes?.ok == true)
            assertEquals(3, decRes?.count)

            assertTrue(File(outDir, "small.lua").readText(Charsets.UTF_8).contains("12345"))
            assertTrue(File(outDir, "medium.lua").readText(Charsets.UTF_8).contains("medium_ok"))
            val largeOut = File(outDir, "large.lua").readText(Charsets.UTF_8)
            assertTrue("Expected large marker in output", largeOut.contains("large_stream_marker"))
            assertTrue("Expected 'return' in large output", largeOut.contains("return"))
            val leftoverTmp = outDir.listFiles { f -> f.name.endsWith(".tmp") }.orEmpty()
            assertTrue("No temp files should remain: ${leftoverTmp.toList()}", leftoverTmp.isEmpty())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun luaStreamingParserEnforcesMemoryBudgetAndRejectsOversizedCleanly() {
        val root = createTempDirectory("rjtool_lua_budget").toFile()
        try {
            val luacBytes = LuaTool.compileSingleBytes(
                "local s = '".plus("A".repeat(2048)).plus("'\nreturn s").toByteArray(Charsets.UTF_8),
                LuaCompileOptions(stripDebug = false, verifyBytecode = true, emitDisassembly = false),
            )
            val luacFile = File(root, "big_str.lua").apply { writeBytes(luacBytes) }

            // Tight AllocationBudget must fail before allocating large string/arrays.
            var budgetErr: Throwable? = null
            try {
                LuaBytecodeParser.parseStream(
                    streamProvider = { ByteArrayInputStream(luacBytes) },
                    totalSize = luacBytes.size.toLong(),
                    tolerant = false,
                    maxBudgetBytes = 512L,
                )
            } catch (e: IllegalArgumentException) {
                budgetErr = e
            }
            assertNotNull("Expected budget rejection error", budgetErr)
            assertTrue("Expected 'memory budget' in: ${budgetErr?.message}", budgetErr?.message?.contains("memory budget", ignoreCase = true) == true)

            // Oversized bytecode rejected cleanly with NO fake/partial output file written.
            val oversizedOut = File(root, "oversized_out.lua")
            var sizeErr: Throwable? = null
            try {
                LuaTool.decompileSingleFile(
                    src = luacFile,
                    dst = oversizedOut,
                    tolerant = true,
                    maxUnluacBytes = 10L,
                    maxFallbackBytes = 10L,
                )
            } catch (e: IllegalArgumentException) {
                sizeErr = e
            }
            assertNotNull("Expected oversized file rejection", sizeErr)
            assertTrue("Expected 'too large' in: ${sizeErr?.message}", sizeErr?.message?.contains("too large", ignoreCase = true) == true)
            assertFalse("Oversized rejection must not write output file", oversizedOut.exists())

            // Plain text Lua file still stream-copies cleanly even with tiny bytecode limits.
            val textSrc = File(root, "plain.lua").apply { writeText("return 'stream_text_ok'", Charsets.UTF_8) }
            val textOut = File(root, "plain_out.lua")
            val textOutcome = LuaTool.decompileSingleFile(
                src = textSrc,
                dst = textOut,
                tolerant = true,
                maxUnluacBytes = 10L,
                maxFallbackBytes = 10L,
            )
            assertEquals(LuaTool.ENGINE_TEXT, textOutcome.engine)
            assertEquals("return 'stream_text_ok'", normalizeText(textOut.readText(Charsets.UTF_8)))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun luaBatchIsolatesCorruptAndLuaJitFilesWithoutStoppingValidFiles() = runBlocking {
        val root = createTempDirectory("rjtool_lua_batch").toFile()
        try {
            val luajit = File(root, "jit.lua").apply {
                writeBytes(byteArrayOf(0x1B, 'L'.code.toByte(), 'J'.code.toByte(), 0x02, 0x00, 0x00))
            }
            val binaryGarbage = File(root, "garbage.lua").apply {
                writeBytes(byteArrayOf(0x00, 0x01, 0x02, 0x03, 0xFF.toByte(), 0x00, 0x42))
            }
            val valid = File(root, "good.lua").apply {
                writeBytes(LuaTool.compileSingleBytes("return 'batch_survived'".toByteArray(Charsets.UTF_8)))
            }
            val outDir = File(root, "out")

            val res = LuaTool.decompileLuaFiles(
                files = listOf(luajit, binaryGarbage, valid),
                outputDir = outDir,
                tolerant = true,
            ).last().result

            assertNotNull(res)
            assertTrue("Batch should succeed partially: $res", res!!.ok)
            assertEquals("Only valid file should succeed", 1, res.count)
            assertTrue("Expected '(2 failed)' in: ${res.message}", res.message.contains("2 failed"))
            assertFalse("LuaJIT file must not produce fake output", File(outDir, "jit.lua").exists())
            assertFalse("Binary garbage must not produce fake output", File(outDir, "garbage.lua").exists())
            assertTrue("Valid file output must contain literal", File(outDir, "good.lua").readText(Charsets.UTF_8).contains("batch_survived"))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun luaCompileStripsUtf8BomAndRejectsAlreadyCompiledBytecode() = runBlocking {
        val root = createTempDirectory("rjtool_lua_bom").toFile()
        try {
            val bomBytes = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) +
                "return 77".toByteArray(Charsets.UTF_8)
            val bomSrc = File(root, "bom.lua").apply { writeBytes(bomBytes) }
            val outDir = File(root, "out")

            val res = LuaTool.compileLuaFiles(
                files = listOf(bomSrc),
                outputDir = outDir,
                options = LuaCompileOptions(stripDebug = false, verifyBytecode = true, emitDisassembly = true),
            ).last().result
            assertTrue("BOM compile failed: ${res?.log}", res?.ok == true)
            val compiled = File(outDir, "bom.lua").readBytes()
            assertTrue(LuaTool.isLuaBytecode(compiled))
            assertTrue("Expected .lasm disassembly", File(outDir, "bom.lasm").exists())

            // Re-compiling already-compiled bytecode must fail cleanly.
            val badRes = LuaTool.compileLuaFiles(
                files = listOf(File(outDir, "bom.lua")),
                outputDir = File(root, "out2"),
                options = LuaCompileOptions(),
            ).last().result
            assertFalse("Bytecode input must be rejected by compiler", badRes?.ok == true)
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun luaCompilesFunctionWithMoreThan200LocalsPreservingExactBehavior() = runBlocking {
        val root = createTempDirectory("rjtool_lua_260_locals").toFile()
        try {
            val expectedSum = (1..260).sum()
            val script = buildString {
                appendLine("local function bigFn()")
                for (i in 1..260) {
                    appendLine("  local v$i = $i")
                }
                appendLine("  local tbl = { v210 = 99 }")
                appendLine("  local shadowResult = 0")
                appendLine("  do")
                appendLine("    local v205 = 1000")
                appendLine("    shadowResult = v205")
                appendLine("  end")
                appendLine("  local function readClosure()")
                appendLine("    v250 = v250 + 5")
                appendLine("    return v250")
                appendLine("  end")
                appendLine("  local cVal = readClosure()")
                appendLine("  v250 = v250 - 5")
                val sumExpr = (1..260).joinToString(" + ") { "v$it" }
                appendLine("  local total = $sumExpr")
                appendLine("  return total + tbl.v210 + shadowResult + cVal")
                appendLine("end")
                appendLine("return bigFn()")
            }
            val srcFile = File(root, "big_locals.lua").apply { writeText(script, Charsets.UTF_8) }
            val outDir = File(root, "compiled")

            val res = LuaTool.compileLuaFiles(
                files = listOf(srcFile),
                outputDir = outDir,
                options = LuaCompileOptions(stripDebug = false, verifyBytecode = true, emitDisassembly = false),
            ).last().result

            assertTrue("Expected >200 locals script to compile cleanly: $res", res?.ok == true)
            assertTrue("Expected loweredLocals note in log:\n${res?.log}", res?.log?.contains("loweredLocals=") == true)

            val bytecode = File(outDir, "big_locals.lua").readBytes()
            val globals = JsePlatform.standardGlobals()
            val result = globals.load(ByteArrayInputStream(bytecode), "@big_locals.lua", "b", globals).call().toint()
            val expected = expectedSum + 99 + 1000 + 255
            assertEquals("Executed bytecode must return exact value", expected, result)
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun luaDecompilerKeepsMoreThan200DebugLocalsUnderLuaLimit() {
        fun encodeABx(op: Int, a: Int, bx: Int): Int =
            (op and 0x3F) or ((a and 0xFF) shl 6) or ((bx and 0x3FFFF) shl 14)

        fun encodeABC(op: Int, a: Int, b: Int, c: Int): Int =
            (op and 0x3F) or ((a and 0xFF) shl 6) or ((c and 0x1FF) shl 14) or ((b and 0x1FF) shl 23)

        val localCount = 230
        val code = IntArray(localCount + 1)
        val consts = ArrayList<LuaBytecodeParser.LuaConst>(localCount)
        val locals = ArrayList<LuaBytecodeParser.LuaLocalDesc>(localCount)
        for (i in 0 until localCount) {
            code[i] = encodeABx(1 /* LOADK */, i, i)
            consts.add(LuaBytecodeParser.LuaConst.FloatNum((i + 1).toDouble()))
            locals.add(LuaBytecodeParser.LuaLocalDesc("lv_$i", startPc = 1, endPc = localCount + 1))
        }
        code[localCount] = encodeABC(31 /* RETURN */, 0, 2, 0)

        val proto = LuaBytecodeParser.LuaPrototype(
            source = "",
            lineDefined = 1,
            lastLineDefined = 300,
            numParams = 0,
            isVararg = 0,
            maxStackSize = localCount + 2,
            code = code,
            constants = consts,
            upvalues = emptyList(),
            protos = emptyList(),
            lineInfo = IntArray(0),
            locals = locals,
            upvalueNames = emptyList(),
        )
        val header = LuaBytecodeParser.LuaHeader(
            major = 5, minor = 2, format = 0, littleEndian = true,
            intSize = 4, sizeTSize = 4, instrSize = 4, integerSize = 4, numberSize = 8, headerLength = 18,
        )
        val decompiled = normalizeText(LuaDecompiler.decompile(LuaBytecodeParser.LuaChunk(header, proto), "many.lua"))
        assertTrue("Expected overflow table 'local _L = {}' in output", decompiled.contains("local _L = {}"))
        val localDecls = decompiled.lineSequence().count { it.trimStart().startsWith("local ") }
        assertTrue("Emitted local declarations ($localDecls) must stay strictly < 200", localDecls < 200)
        // Must compile cleanly via LuaJ without hitting >200 local variables.
        val compiled = LuaTool.compileSingleBytes(decompiled.toByteArray(Charsets.UTF_8))
        assertTrue(LuaTool.isLuaBytecode(compiled))
    }

    @Test
    fun pakUnpackRejectsEmptyOnlyAndCorruptEntriesNeverReportingFalseSuccess() = runBlocking {
        val root = createTempDirectory("rjtool_pak_empty_corrupt").toFile()
        try {
            // 1. Archive containing ONLY a 0-byte file must NOT report ok=true.
            val emptyEdit = File(root, "empty_edit").apply { mkdirs() }
            File(emptyEdit, "empty.lua").writeBytes(ByteArray(0))
            val emptyPak = File(root, "only_empty.pak")
            PakTool.buildPakArchive(null, emptyEdit, emptyPak, emptyMap(), PakCustomMode.EDITED, {})

            val emptyRes = PakTool.unpackPakFiles(listOf(emptyPak), File(root, "out_empty"), PakUnpackOptions()).last().result
            assertNotNull(emptyRes)
            assertFalse("Unpacking only 0-byte entries must NOT claim ok=true: $emptyRes", emptyRes!!.ok)
            assertEquals(0, emptyRes.count)

            // 2. Archive with valid Lua + binary-garbage .lua flags invalidLua cleanly.
            val mixedEdit = File(root, "mixed_edit").apply { mkdirs() }
            File(mixedEdit, "valid.lua").writeBytes(LuaTool.compileSingleBytes("return 7".toByteArray(Charsets.UTF_8)))
            File(mixedEdit, "fake.lua").writeBytes(byteArrayOf(0x00, 0x01, 0x02, 0x03, 0xFF.toByte(), 0x7F))
            val mixedPak = File(root, "mixed.pak")
            PakTool.buildPakArchive(null, mixedEdit, mixedPak, emptyMap(), PakCustomMode.EDITED, {})

            val mixedOut = File(root, "out_mixed")
            val mixedRes = PakTool.unpackPakFiles(listOf(mixedPak), mixedOut, PakUnpackOptions(decompileLua = false)).last().result
            assertNotNull(mixedRes)
            assertTrue("Expected non-empty extraction to succeed: $mixedRes", mixedRes!!.ok)
            assertTrue("Expected invalidLua=1 diagnostic in log:\n${mixedRes.log}", mixedRes.log.contains("invalidLua=1"))
            assertTrue("Expected valid.lua non-empty", File(mixedOut, pathOf("mixed", "valid.lua")).length() > 0L)
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun fullPakToLuaModifyRecompileRepackRoundTrip() = runBlocking {
        val root = createTempDirectory("rjtool_full_integration").toFile()
        try {
            val initialSrc = "local base = 100\nlocal bonus = 23\nreturn base + bonus"
            val initialBytecode = LuaTool.compileSingleBytes(initialSrc.toByteArray(Charsets.UTF_8), chunkName = "@score.lua")

            val seedDir = File(root, "seed").apply { mkdirs() }
            File(seedDir, pathOf("scripts", "score.lua")).apply {
                parentFile?.mkdirs()
                writeBytes(initialBytecode)
            }
            File(seedDir, pathOf("meta", "info.txt")).apply {
                parentFile?.mkdirs()
                writeText("rjtool_integration_payload_".repeat(16), Charsets.UTF_8)
            }

            // 1. Pack initial real PAK.
            val origPak = File(root, "original.pak")
            val packedCount = PakTool.buildPakArchive(null, seedDir, origPak, emptyMap(), PakCustomMode.EDITED, {})
            assertEquals(2, packedCount)

            // 2. Unpack & decompile Lua.
            val unpackDir = File(root, "unpacked")
            val unpackRes = PakTool.unpackPakFiles(
                files = listOf(origPak),
                outputRootDir = unpackDir,
                options = PakUnpackOptions(luaOnly = false, decompileLua = true, tolerant = true),
            ).last().result
            assertTrue("Initial unpack failed: $unpackRes", unpackRes?.ok == true)
            assertEquals(2, unpackRes?.count)

            val extractedLua = File(unpackDir, pathOf("original", "scripts", "score.lua"))
            val extractedInfo = File(unpackDir, pathOf("original", "meta", "info.txt"))
            val decompLua = File(unpackDir, pathOf("original", "scripts", "score.decompiled.lua"))
            assertEquals("Extracted Lua size must match original", initialBytecode.size.toLong(), extractedLua.length())
            assertTrue("Extracted info must be non-empty", extractedInfo.length() > 0L)
            assertTrue("Extracted Lua must have \\x1bLua header", LuaBytecodeParser.sniffFileHeader(extractedLua).isLuaBytecode)
            assertTrue("Decompiled companion must exist", decompLua.isFile && decompLua.length() > 0L)
            val decompText = decompLua.readText(Charsets.UTF_8)
            assertTrue("Decompiled Lua should contain 100 and 23:\n$decompText", decompText.contains("100") && decompText.contains("23"))

            // 3. Modify Lua & recompile.
            val editedSrc = File(root, pathOf("edit_src", "score.lua")).apply {
                parentFile?.mkdirs()
                writeText("local base = 200\nlocal bonus = 55\nreturn base + bonus", Charsets.UTF_8)
            }
            val compiledDir = File(root, pathOf("EDITTED", "scripts"))
            val compileRes = LuaTool.compileLuaFiles(
                files = listOf(editedSrc),
                outputDir = compiledDir,
                options = LuaCompileOptions(stripDebug = false, verifyBytecode = true, emitDisassembly = false),
            ).last().result
            assertTrue("Recompile failed: ${compileRes?.log}", compileRes?.ok == true)

            // 4. Repack into modified.pak preserving meta/info.txt from original.pak.
            val modifiedPak = File(root, "modified.pak")
            val repackRes = PakTool.repackPakFiles(
                originalPaks = listOf(origPak),
                editedDir = File(root, "EDITTED"),
                outputDir = root,
                indexCsvFile = null,
                mode = PakCustomMode.EDITED,
                explicitOutputFile = modifiedPak,
            ).last().result
            assertTrue("Repack failed: $repackRes", repackRes?.ok == true)
            assertTrue(modifiedPak.isFile && modifiedPak.length() > 0L)

            // 5. Re-unpack modified.pak and verify BOTH entries + execute modified Lua bytecode.
            val verifyDir = File(root, "verify_unpack")
            val verifyRes = PakTool.unpackPakFiles(listOf(modifiedPak), verifyDir, PakUnpackOptions()).last().result
            assertTrue("Verify unpack failed: $verifyRes", verifyRes?.ok == true)
            assertEquals(2, verifyRes?.count)

            val finalLua = File(verifyDir, pathOf("modified", "scripts", "score.lua"))
            val finalInfo = File(verifyDir, pathOf("modified", "meta", "info.txt"))
            assertEquals("Preserved meta/info.txt must match exactly", extractedInfo.readText(Charsets.UTF_8), finalInfo.readText(Charsets.UTF_8))

            val globals = JsePlatform.standardGlobals()
            val retVal = globals.load(ByteArrayInputStream(finalLua.readBytes()), "@score.lua", "b", globals).call().toint()
            assertEquals("Modified Lua inside repacked PAK must return 255", 255, retVal)
        } finally {
            root.deleteRecursively()
        }
    }
}
