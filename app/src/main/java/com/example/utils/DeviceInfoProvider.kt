package com.example.utils

import android.content.Context
import android.os.Build
import android.os.StatFs
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class OpenCheckReport(
    val ready: Boolean,
    val integrity: IntegrityReport,
    val indexCsvPresent: Boolean,
    val indexCsvLineCount: Int,
    val workspacePath: String,
    val usingFallbackStorage: Boolean,
    val storageGranted: Boolean,
    val deviceSummary: String,
    val supportedAbis: String,
    val freeStorageMb: Long,
)

object DeviceInfoProvider {
    private val beijingFormatter = ThreadLocal.withInitial {
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone("Asia/Shanghai")
        }
    }

    fun runOpenSelfCheck(context: Context): OpenCheckReport {
        val integrity = IntegrityChecker.runChecks(context)
        val workspace = StorageHelper.resolveWorkspace(context)
        val (indexOk, lineCount) = inspectIndexCsvAsset(context)

        val statPath = if (workspace.rootDir.exists()) workspace.rootDir.absolutePath else context.filesDir.absolutePath
        val stat = runCatching { StatFs(statPath) }.getOrNull()
            ?: runCatching { StatFs(context.filesDir.absolutePath) }.getOrNull()
        val freeMb = stat?.let { it.availableBytes / (1024L * 1024L) } ?: 0L

        return OpenCheckReport(
            ready = integrity.allAssetsPresent && indexOk,
            integrity = integrity,
            indexCsvPresent = indexOk,
            indexCsvLineCount = lineCount,
            workspacePath = workspace.rootDir.absolutePath,
            usingFallbackStorage = workspace.isFallback,
            storageGranted = workspace.hasFullAccess,
            deviceSummary = "${Build.MODEL} · Android ${Build.VERSION.RELEASE}",
            supportedAbis = Build.SUPPORTED_ABIS.joinToString(", "),
            freeStorageMb = freeMb,
        )
    }

    /** Counts lines in assets/index.csv using streaming buffered reads without loading the 16 MB file into heap. */
    private fun inspectIndexCsvAsset(context: Context): Pair<Boolean, Int> {
        return try {
            context.assets.open("index.csv").use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8), 64 * 1024).use { reader ->
                    var count = 0
                    while (true) {
                        val line = reader.readLine() ?: break
                        if (line.isNotBlank()) count++
                    }
                    (count > 0) to count
                }
            }
        } catch (_: Exception) {
            false to 0
        }
    }

    fun formatBeijingTime(): String {
        val fmt = beijingFormatter.get() ?: SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone("Asia/Shanghai")
        }
        return fmt.format(Date())
    }

    fun formatBytes(bytes: Long): String = when {
        bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
        bytes >= 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
        else -> "$bytes B"
    }
}
