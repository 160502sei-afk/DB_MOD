package com.example.util

import android.app.DownloadManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.webkit.CookieManager
import android.webkit.MimeTypeMap
import android.webkit.URLUtil
import com.example.data.DownloadedReport
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object DownloadHelper {

    private const val MAX_FILE_NAME_LENGTH = 100

    fun sanitizeFileName(rawName: String?, fallbackMimeType: String?): String {
        val cleaned = rawName
            ?.substringAfterLast('/')
            ?.substringAfterLast('\\')
            ?.replace(Regex("[\\r\\n\\t:*?\"<>|]"), "_")
            ?.trim()
            ?.trimStart('.')
            .orEmpty()

        val baseName = if (cleaned.isNotEmpty()) {
            cleaned.take(MAX_FILE_NAME_LENGTH)
        } else {
            val ext = resolveExtension(fallbackMimeType)
            "Damai_PKS_Report_${System.currentTimeMillis()}.$ext"
        }

        return if (baseName.contains('.')) {
            baseName
        } else {
            val ext = resolveExtension(fallbackMimeType)
            "$baseName.$ext"
        }
    }

    private fun resolveExtension(mimeType: String?): String {
        if (mimeType.isNullOrBlank()) return "xlsx"
        return when {
            mimeType.contains("spreadsheetml", ignoreCase = true) -> "xlsx"
            mimeType.contains("ms-excel", ignoreCase = true) -> "xls"
            mimeType.contains("csv", ignoreCase = true) -> "csv"
            mimeType.contains("pdf", ignoreCase = true) -> "pdf"
            else -> MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType) ?: "bin"
        }
    }

    fun resolveMimeType(fileName: String, rawMimeType: String?): String {
        if (!rawMimeType.isNullOrBlank() && rawMimeType != "application/octet-stream") {
            return rawMimeType.substringBefore(';').trim()
        }
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        return when (ext) {
            "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            "xls" -> "application/vnd.ms-excel"
            "csv" -> "text/csv"
            "pdf" -> "application/pdf"
            "json" -> "application/json"
            "png" -> "image/png"
            "jpg", "jpeg" -> "image/jpeg"
            else -> MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
                ?: "application/octet-stream"
        }
    }

    fun saveBytesToDownloads(
        context: Context,
        rawFileName: String?,
        rawMimeType: String?,
        bytes: ByteArray,
    ): DownloadedReport? {
        if (bytes.isEmpty()) return null
        val fileName = sanitizeFileName(rawFileName, rawMimeType)
        val mimeType = resolveMimeType(fileName, rawMimeType)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveViaMediaStore(context, fileName, mimeType, bytes)
        } else {
            saveToAppDownloads(context, fileName, mimeType, bytes)
        }
    }

    private fun saveViaMediaStore(
        context: Context,
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
    ): DownloadedReport? {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, mimeType)
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }

        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
        return runCatching {
            resolver.openOutputStream(uri)?.use { stream ->
                stream.write(bytes)
                stream.flush()
            } ?: error("Unable to open output stream")

            val finalizeValues = ContentValues().apply {
                put(MediaStore.Downloads.IS_PENDING, 0)
            }
            resolver.update(uri, finalizeValues, null, null)

            DownloadedReport(
                id = UUID.randomUUID().toString(),
                fileName = fileName,
                uri = uri,
                mimeType = mimeType,
                sizeBytes = bytes.size.toLong(),
                savedAtMillis = System.currentTimeMillis(),
            )
        }.onFailure {
            runCatching { resolver.delete(uri, null, null) }
        }.getOrNull()
    }

    private fun saveToAppDownloads(
        context: Context,
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
    ): DownloadedReport? {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
        if (!dir.exists()) dir.mkdirs()
        val targetFile = File(dir, fileName)
        return runCatching {
            FileOutputStream(targetFile).use { stream ->
                stream.write(bytes)
                stream.flush()
            }
            val contentUri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                targetFile,
            )
            DownloadedReport(
                id = UUID.randomUUID().toString(),
                fileName = fileName,
                uri = contentUri,
                mimeType = mimeType,
                sizeBytes = bytes.size.toLong(),
                savedAtMillis = System.currentTimeMillis(),
            )
        }.getOrNull()
    }

    fun enqueueHttpDownload(
        context: Context,
        url: String,
        userAgent: String,
        contentDisposition: String?,
        mimeType: String?,
    ): String? {
        if (!url.startsWith("https://", ignoreCase = true)) return null
        val guessedName = URLUtil.guessFileName(url, contentDisposition, mimeType)
        val fileName = sanitizeFileName(guessedName, mimeType)
        val resolvedMime = resolveMimeType(fileName, mimeType)

        return runCatching {
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setTitle(fileName)
                setMimeType(resolvedMime)
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                val cookies = CookieManager.getInstance().getCookie(url)
                if (!cookies.isNullOrBlank()) {
                    addRequestHeader("Cookie", cookies)
                }
                addRequestHeader("User-Agent", userAgent)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            }
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)
            fileName
        }.getOrNull()
    }

    fun openReport(context: Context, report: DownloadedReport): Boolean {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(report.uri, report.mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024L -> "$bytes B"
            bytes < 1024L * 1024L -> String.format(Locale.getDefault(), "%.1f KB", bytes / 1024f)
            else -> String.format(Locale.getDefault(), "%.2f MB", bytes / (1024f * 1024f))
        }
    }

    fun formatTimestamp(millis: Long): String {
        val formatter = SimpleDateFormat("HH:mm • dd MMM", Locale.getDefault())
        return formatter.format(Date(millis))
    }
}
