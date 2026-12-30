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
}
