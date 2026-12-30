package com.example.data

import android.net.Uri

data class DownloadedReport(
    val id: String,
    val fileName: String,
    val uri: Uri,
    val mimeType: String,
    val sizeBytes: Long,
    val savedAtMillis: Long,
)
