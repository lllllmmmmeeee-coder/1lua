package com.example.utils

import android.content.Context
import android.os.Build
import android.os.Debug
import java.io.File
import java.io.InputStream
import java.security.DigestInputStream
import java.security.MessageDigest

data class AssetDigest(
    val name: String,
    val path: String,
    val present: Boolean,
    val sizeBytes: Long,
    val sha256Short: String,
    val sha256Full: String,
)

data class IntegrityReport(
    val assets: List<AssetDigest>,
    val allAssetsPresent: Boolean,
    val rootDetected: Boolean,
    val rootIndicators: List<String>,
    val debuggerConnected: Boolean,
    val emulatorDetected: Boolean,
    val emulatorIndicators: List<String>,
) {
    val environmentClean: Boolean
        get() = !rootDetected && !debuggerConnected
}

/**
 * Pure Kotlin integrity & environment checker replacing the native libx.so module.
 * Performs streaming SHA-256 verification of core open assets and standard runtime checks
 * (root binaries, BusyBox, attached debugger, emulator build fingerprints).
 *
 * All results are informational — this open rebuild never locks out or crashes the user.
 */
object IntegrityChecker {
    val CORE_ASSET_PATHS = listOf(
        "chaquopy/build.json",
        "chaquopy/rjloader.py",
        "chaquopy/core.py",
        "chaquopy/pak.py",
        "chaquopy/lua.py",
    )

    private val SU_PATHS = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/system/app/Superuser.apk",
        "/system/sd/xbin/su",
        "/system/bin/failsafe/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/data/local/su",
        "/su/bin/su",
    )

    private val BUSYBOX_PATHS = listOf(
        "/system/bin/busybox",
        "/system/xbin/busybox",
        "/sbin/busybox",
        "/data/local/xbin/busybox",
        "/data/local/bin/busybox",
    )

    fun runChecks(context: Context): IntegrityReport {
        val digests = CORE_ASSET_PATHS.map { path -> hashAsset(context, path) }
        val rootHits = detectRootIndicators()
        val debugger = isDebuggerAttached()
        val emuHits = detectEmulatorIndicators()
        return IntegrityReport(
            assets = digests,
            allAssetsPresent = digests.all { it.present },
            rootDetected = rootHits.isNotEmpty(),
            rootIndicators = rootHits,
            debuggerConnected = debugger,
            emulatorDetected = emuHits.isNotEmpty(),
            emulatorIndicators = emuHits,
        )
    }

    fun hashAsset(context: Context, assetPath: String): AssetDigest {
        return try {
            context.assets.open(assetPath).use { input ->
                val (size, hash) = computeSha256(input)
                AssetDigest(
                    name = assetPath.substringAfterLast('/'),
                    path = assetPath,
                    present = size > 0L,
                    sizeBytes = size,
                    sha256Short = hash.take(16),
                    sha256Full = hash,
                )
            }
        } catch (_: Exception) {
            AssetDigest(
                name = assetPath.substringAfterLast('/'),
                path = assetPath,
                present = false,
                sizeBytes = 0L,
                sha256Short = "",
                sha256Full = "",
            )
        }
    }

    fun computeSha256(stream: InputStream): Pair<Long, String> {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(16 * 1024)
        var total = 0L
        DigestInputStream(stream, digest).use { dis ->
            while (true) {
                val read = dis.read(buffer)
                if (read <= 0) break
                total += read
            }
        }
        val hex = digest.digest().joinToString("") { "%02x".format(it) }
        return total to hex
    }

    fun computeFileSha256(file: File): Result<String> = runCatching {
        file.inputStream().use { computeSha256(it).second }
    }

    fun isDebuggerAttached(): Boolean = try {
        Debug.isDebuggerConnected() || Debug.waitingForDebugger()
    } catch (_: Throwable) {
        false
    }

    fun detectRootIndicators(
        suPaths: List<String> = SU_PATHS,
        busyboxPaths: List<String> = BUSYBOX_PATHS,
        buildTags: String? = Build.TAGS,
    ): List<String> {
        val hits = mutableListOf<String>()
        if (buildTags?.contains("test-keys", ignoreCase = true) == true) {
            hits.add("build_tags:test-keys")
        }
        for (path in suPaths) {
            if (safeExists(path)) {
                hits.add("su:$path")
                break
            }
        }
        for (path in busyboxPaths) {
            if (safeExists(path)) {
                hits.add("busybox:$path")
                break
            }
        }
        return hits
    }

    fun detectEmulatorIndicators(
        fingerprint: String = Build.FINGERPRINT.orEmpty(),
        model: String = Build.MODEL.orEmpty(),
        manufacturer: String = Build.MANUFACTURER.orEmpty(),
        brand: String = Build.BRAND.orEmpty(),
        device: String = Build.DEVICE.orEmpty(),
        product: String = Build.PRODUCT.orEmpty(),
        hardware: String = Build.HARDWARE.orEmpty(),
    ): List<String> {
        val hits = mutableListOf<String>()
        val fp = fingerprint.lowercase()
        val m = model.lowercase()
        val mfg = manufacturer.lowercase()
        val hw = hardware.lowercase()
        val prod = product.lowercase()
        if (fp.startsWith("generic") || fp.startsWith("unknown") || fp.contains("emulator") || fp.contains("vbox")) {
            hits.add("fingerprint")
        }
        if (m.contains("google_sdk") || m.contains("emulator") || m.contains("android sdk built for")) {
            hits.add("model")
        }
        if (mfg.contains("genymotion")) {
            hits.add("manufacturer")
        }
        if (brand.startsWith("generic", ignoreCase = true) && device.startsWith("generic", ignoreCase = true)) {
            hits.add("brand_device")
        }
        if (prod == "google_sdk" || prod.contains("sdk_gphone") || prod.contains("vbox86p")) {
            hits.add("product")
        }
        if (hw.contains("goldfish") || hw.contains("ranchu")) {
            hits.add("hardware")
        }
        return hits
    }

    private fun safeExists(path: String): Boolean = try {
        File(path).exists()
    } catch (_: SecurityException) {
        false
    }
}
