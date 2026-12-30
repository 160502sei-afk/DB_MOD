package com.example.ui.webview

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.webkit.JavascriptInterface
import com.example.data.DownloadedReport
import com.example.util.DownloadHelper

class BlobDownloadBridge(
    private val context: Context,
    private val onSaved: (DownloadedReport) -> Unit,
    private val onFailed: (String) -> Unit,
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun saveBase64File(base64Payload: String, fileName: String?, mimeType: String?) {
        if (base64Payload.isBlank() || base64Payload.length > MAX_BASE64_CHARS) {
            val label = DownloadHelper.sanitizeFileName(fileName, mimeType)
            mainHandler.post { onFailed(label) }
            return
        }

        val cleanBase64 = if (base64Payload.contains(',')) {
            base64Payload.substringAfter(',')
        } else {
            base64Payload
        }

        val bytes = runCatching {
            Base64.decode(cleanBase64, Base64.DEFAULT)
        }.getOrNull()

        if (bytes == null || bytes.isEmpty()) {
            val label = DownloadHelper.sanitizeFileName(fileName, mimeType)
            mainHandler.post { onFailed(label) }
            return
        }

        val report = DownloadHelper.saveBytesToDownloads(
            context = context,
            rawFileName = fileName,
            rawMimeType = mimeType,
            bytes = bytes,
        )

        mainHandler.post {
            if (report != null) {
                onSaved(report)
            } else {
                onFailed(DownloadHelper.sanitizeFileName(fileName, mimeType))
            }
        }
    }

    companion object {
        const val INTERFACE_NAME = "DamaiDownloadBridge"
        private const val MAX_BASE64_CHARS = 34_000_000 // ~25 MB binary limit

        /**
         * Returns JS snippet to convert a blob: URL into base64 and send it to DamaiDownloadBridge.
         */
        fun buildBlobFetchScript(
            blobUrl: String,
            fileName: String,
            mimeType: String,
        ): String {
            val safeUrl = jsStringLiteral(blobUrl)
            val safeName = jsStringLiteral(fileName)
            val safeMime = jsStringLiteral(mimeType)
            return """
                (function() {
                    fetch($safeUrl)
                        .then(function(res) { return res.blob(); })
                        .then(function(blob) {
                            var reader = new FileReader();
                            reader.onloadend = function() {
                                if (window.$INTERFACE_NAME && reader.result) {
                                    window.$INTERFACE_NAME.saveBase64File(reader.result, $safeName, blob.type || $safeMime);
                                }
                            };
                            reader.readAsDataURL(blob);
                        })
                        .catch(function() {
                            if (window.$INTERFACE_NAME) {
                                window.$INTERFACE_NAME.saveBase64File('', $safeName, $safeMime);
                            }
                        });
                })();
            """.trimIndent()
        }

        /**
         * Intercepts programmatic <a download href="blob:..."> or data: clicks (e.g. SheetJS XLSX.writeFile).
         */
        val INTERCEPTOR_SCRIPT: String = """
            (function() {
                if (window.__damaiDownloadHookInstalled) return;
                window.__damaiDownloadHookInstalled = true;

                window.addEventListener('message', function(event) {
                    var msg = event && event.data;
                    if (msg && msg.type === '__damai_download__' && typeof msg.base64 === 'string') {
                        if (window.$INTERFACE_NAME) {
                            window.$INTERFACE_NAME.saveBase64File(msg.base64, msg.fileName || 'laporan_pks.xlsx', msg.mimeType || '');
                        }
                    }
                });

                var origClick = HTMLAnchorElement.prototype.click;
                HTMLAnchorElement.prototype.click = function() {
                    var href = this.getAttribute('href') || this.href || '';
                    var downloadName = this.getAttribute('download') || 'laporan_pks.xlsx';
                    if (href.indexOf('blob:') === 0 && window.$INTERFACE_NAME) {
                        fetch(href)
                            .then(function(res) { return res.blob(); })
                            .then(function(blob) {
                                var reader = new FileReader();
                                reader.onloadend = function() {
                                    if (reader.result) {
                                        window.$INTERFACE_NAME.saveBase64File(reader.result, downloadName, blob.type || '');
                                    }
                                };
                                reader.readAsDataURL(blob);
                            })
                            .catch(function() {});
                        return;
                    }
                    if (href.indexOf('data:') === 0 && this.hasAttribute('download') && window.$INTERFACE_NAME) {
                        window.$INTERFACE_NAME.saveBase64File(href, downloadName, '');
                        return;
                    }
                    return origClick.apply(this, arguments);
                };
            })();
        """.trimIndent()

        private fun jsStringLiteral(value: String): String {
            val escaped = value
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
            return "'$escaped'"
        }
    }
}
