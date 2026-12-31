package com.example.utils

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.tools.FileItem
import com.example.tools.LuaSortOrder
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream

/**
 * Storage and runtime permission helper supporting:
 * - Android 11+ (API 30+) MANAGE_EXTERNAL_STORAGE via system settings intent
 * - Android 7-10 legacy READ/WRITE_EXTERNAL_STORAGE permissions
 * - Graceful fallback to app-specific getExternalFilesDir when shared storage is unavailable
 * - Safe atomic file operations and explicit SecurityException/IOException handling
 */
object StorageHelper {
    const val WORKSPACE_FOLDER_NAME = "RJTOOL"

    data class ResolvedWorkspace(
        val rootDir: File,
        val isFallback: Boolean,
        val hasFullAccess: Boolean,
    )

    fun hasAllFilesAccess(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            val readGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_EXTERNAL_STORAGE,
            ) == PackageManager.PERMISSION_GRANTED
            val writeGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
            ) == PackageManager.PERMISSION_GRANTED
            readGranted && writeGranted
        }
    }

    /** Primary shared workspace path resolved via Environment instead of hardcoded string. */
    fun primaryWorkspaceDir(): File = File(Environment.getExternalStorageDirectory(), WORKSPACE_FOLDER_NAME)

    /** App-specific external fallback directory (requires zero storage permission on API 19+). */
    fun fallbackWorkspaceDir(context: Context): File {
        val base = context.getExternalFilesDir(null) ?: context.filesDir
        return File(base, WORKSPACE_FOLDER_NAME)
    }

    /** Resolve the currently usable workspace root directory and whether fallback is active. */
    fun resolveWorkspace(context: Context): ResolvedWorkspace {
        val granted = hasAllFilesAccess(context)
        if (granted) {
            val primary = primaryWorkspaceDir()
            val writable = runCatching {
                (primary.isDirectory || primary.mkdirs()) && primary.canWrite()
            }.getOrDefault(false)
            if (writable) {
                return ResolvedWorkspace(primary, isFallback = false, hasFullAccess = true)
            }
        }
        val fallback = fallbackWorkspaceDir(context)
        runCatching { if (!fallback.isDirectory) fallback.mkdirs() }
        return ResolvedWorkspace(fallback, isFallback = true, hasFullAccess = granted)
    }

    fun buildManageAllFilesIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Intent(
                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:${context.packageName}"),
            )
        } else {
            buildAppDetailsIntent(context)
        }
    }

    fun buildAllFilesFallbackIntent(): Intent =
        Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)

    fun buildAppDetailsIntent(context: Context): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))

    /** Launch storage access settings with safe ActivityNotFoundException fallbacks for custom ROMs. */
    fun launchStorageSettings(context: Context): Result<Unit> {
        val candidates = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            listOf(
                buildManageAllFilesIntent(context),
                buildAllFilesFallbackIntent(),
                buildAppDetailsIntent(context),
            )
        } else {
            listOf(buildAppDetailsIntent(context))
        }
        var lastError: Throwable? = null
        for (intent in candidates) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return Result.success(Unit)
            } catch (e: ActivityNotFoundException) {
                lastError = e
            } catch (e: SecurityException) {
                lastError = e
            }
        }
        return Result.failure(lastError ?: IllegalStateException("No settings activity available"))
    }

    fun ensureDirectory(dir: File): Result<File> = runCatching {
        if (dir.isDirectory) return@runCatching dir
        if (dir.exists() && !dir.isDirectory) {
            throw IOException("Path exists and is not a directory: ${dir.absolutePath}")
        }
        if (!dir.mkdirs() && !dir.isDirectory) {
            throw IOException("Cannot create directory: ${dir.absolutePath}")
        }
        dir
    }

    fun safeDelete(file: File): Boolean = try {
        !file.exists() || file.delete()
    } catch (_: SecurityException) {
        false
    }

    /** Atomically replace [target] by writing stream contents to a sibling temp file first. */
    fun atomicWriteStream(
        target: File,
        input: InputStream,
        bufferSize: Int = 128 * 1024,
    ): Result<File> = atomicWriteWith(target) { out ->
        input.copyTo(out, bufferSize = bufferSize)
    }

    /**
     * Atomically replace [target] by streaming bytes directly into a sibling temp file via
     * [writeBlock], syncing to disk, and renaming into place. Any failure or [OutOfMemoryError]
     * deletes the temp file and leaves [target] untouched.
     */
    fun atomicWriteWith(
        target: File,
        writeBlock: (FileOutputStream) -> Unit,
    ): Result<File> = runCatching {
        val parent = target.parentFile ?: throw IOException("Target has no parent directory: ${target.absolutePath}")
        ensureDirectory(parent).getOrThrow()
        val temp = File(parent, ".${target.name}.${System.nanoTime()}.tmp")
        try {
            FileOutputStream(temp, false).use { out ->
                writeBlock(out)
                out.flush()
                out.fd.sync()
            }
            if (target.exists() && !safeDelete(target)) {
                throw IOException("Cannot replace existing file: ${target.absolutePath}")
            }
            if (!temp.renameTo(target)) {
                // Fallback copy only if filesystem rejected rename across boundaries.
                temp.copyTo(target, overwrite = true)
                safeDelete(temp)
            }
            target
        } catch (t: Throwable) {
            safeDelete(temp)
            throw t
        }
    }

    /** List matching files explicitly distinguishing missing/unreadable directories from empty ones. */
    fun listFilesResult(
        dir: File,
        extension: String,
        sortOrder: LuaSortOrder = LuaSortOrder.NAME_ASC,
        useLuaSort: Boolean = false,
    ): Result<List<FileItem>> = runCatching {
        if (!dir.exists()) {
            throw IOException("Directory does not exist: ${dir.absolutePath}")
        }
        if (!dir.isDirectory) {
            throw IOException("Path is not a directory: ${dir.absolutePath}")
        }
        if (!dir.canRead()) {
            throw SecurityException("Permission denied reading: ${dir.absolutePath}")
        }
        val normExt = extension.lowercase()
        val rawFiles = dir.listFiles { file ->
            file.isFile && file.canRead() && file.name.lowercase().endsWith(normExt)
        } ?: throw SecurityException("Unable to list directory contents: ${dir.absolutePath}")

        val sorted = if (useLuaSort) {
            when (sortOrder) {
                LuaSortOrder.NAME_ASC -> rawFiles.sortedBy { it.name.lowercase() }
                LuaSortOrder.MODIFIED_ASC -> rawFiles.sortedWith(compareBy({ it.lastModified() }, { it.name.lowercase() }))
                LuaSortOrder.MODIFIED_DESC -> rawFiles.sortedWith(compareByDescending<File> { it.lastModified() }.thenBy { it.name.lowercase() })
            }
        } else {
            rawFiles.sortedBy { it.name.lowercase() }
        }
        sorted.map { FileItem(it, it.name, it.length(), it.lastModified()) }
    }

    /** Validate that [candidate] resolves strictly inside [baseDir] (canonical path traversal guard). */
    fun isSafeChildPath(baseDir: File, candidate: File): Boolean = try {
        val basePath = baseDir.canonicalFile.toPath().normalize()
        val candPath = candidate.canonicalFile.toPath().normalize()
        candPath.startsWith(basePath) && candPath != basePath
    } catch (_: IOException) {
        false
    } catch (_: SecurityException) {
        false
    }
}
