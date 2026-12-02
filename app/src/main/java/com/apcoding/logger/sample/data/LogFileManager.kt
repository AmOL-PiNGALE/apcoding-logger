/*
 * Created by AmOL-PiNGALE on 01/12/26, 9:43 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.sample.data

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.apcoding.logger.api.LogFormat
import com.apcoding.logger.sample.ui.components.shortCode
import com.apcoding.logger.sample.model.ConsoleLogItem
import com.apcoding.logger.sample.model.LogFileInfo
import com.apcoding.logger.sample.model.LogSortOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class ReadLogResult(
    val content: String,
    val isTruncated: Boolean
)

class LogFileManager(private val context: Context) {

    private val logsDirectory: File
        get() = File(context.filesDir, LOGS_DIR_NAME).apply { if (!exists()) mkdirs() }

    private val exportsDirectory: File
        get() = File(context.cacheDir, EXPORTS_DIR_NAME).apply { if (!exists()) mkdirs() }

    private val fileDateFormatter = DateTimeFormatter.ofPattern("dd_MMM_yyyy", Locale.ENGLISH)
    private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
    private val shortDateFormatter = DateTimeFormatter.ofPattern("dd MMM", Locale.getDefault())
    private val zipTimestampFormatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.US)

    suspend fun appendLog(item: ConsoleLogItem, format: LogFormat) = withContext(Dispatchers.IO) {
        val today = LocalDate.now()
        val fileName = "APCodingLogger_${today.format(fileDateFormatter)}.${format.fileExtension}"
        val targetFile = File(logsDirectory, fileName)

        when (format) {
            LogFormat.TXT -> {
                val line = "[${item.timestamp}] [${item.level.shortCode()}/${item.tag}] ${item.message}\n"
                targetFile.appendText(line)
            }
            LogFormat.HTML -> {
                appendHtmlEntry(targetFile, item)
            }
        }
    }

    suspend fun loadLogFiles(sortOrder: LogSortOrder = LogSortOrder.NEWEST_FIRST): List<LogFileInfo> =
        withContext(Dispatchers.IO) {
            val dir = logsDirectory
            if (!dir.exists()) return@withContext emptyList()

            val today = LocalDate.now()
            val yesterday = today.minusDays(1)
            val zoneId = ZoneId.systemDefault()

            val files = dir.listFiles()
                ?.filter { file ->
                    file.isFile && (file.extension.equals("txt", ignoreCase = true) ||
                        file.extension.equals("html", ignoreCase = true))
                }
                ?.map { file ->
                    val modifiedMillis = file.lastModified()
                    val modifiedDateTime = LocalDateTime.ofInstant(
                        Instant.ofEpochMilli(modifiedMillis),
                        zoneId
                    )
                    val datePrefix = when (modifiedDateTime.toLocalDate()) {
                        today -> "Today"
                        yesterday -> "Yesterday"
                        else -> modifiedDateTime.format(shortDateFormatter)
                    }
                    val formattedTime = modifiedDateTime.format(timeFormatter)
                    val format = if (file.extension.equals("html", ignoreCase = true)) {
                        LogFormat.HTML
                    } else {
                        LogFormat.TXT
                    }

                    LogFileInfo(
                        name = file.name,
                        dateText = "$datePrefix • $formattedTime",
                        sizeText = formatFileSize(file.length()),
                        format = format,
                        lastModifiedMillis = modifiedMillis,
                        file = file
                    )
                }
                ?: emptyList()

            when (sortOrder) {
                LogSortOrder.NEWEST_FIRST -> files.sortedByDescending { it.lastModifiedMillis }
                LogSortOrder.NAME_ASC -> files.sortedBy { it.name.lowercase(Locale.getDefault()) }
            }
        }

    suspend fun readLogFile(file: File): ReadLogResult = withContext(Dispatchers.IO) {
        if (!file.exists() || !file.isFile) {
            return@withContext ReadLogResult(content = "", isTruncated = false)
        }
        val length = file.length()
        if (length <= MAX_PREVIEW_BYTES) {
            ReadLogResult(content = file.readText(), isTruncated = false)
        } else {
            val buffer = ByteArray(MAX_PREVIEW_BYTES.toInt())
            FileInputStream(file).use { input ->
                val skipBytes = length - MAX_PREVIEW_BYTES
                var remainingToSkip = skipBytes
                while (remainingToSkip > 0) {
                    val skipped = input.skip(remainingToSkip)
                    if (skipped <= 0) break
                    remainingToSkip -= skipped
                }
                val bytesRead = input.read(buffer)
                val text = if (bytesRead > 0) String(buffer, 0, bytesRead) else ""
                ReadLogResult(content = text, isTruncated = true)
            }
        }
    }

    suspend fun deleteLogFile(file: File): Boolean = withContext(Dispatchers.IO) {
        file.exists() && file.delete()
    }

    suspend fun clearAllLogs(): Int = withContext(Dispatchers.IO) {
        val dir = logsDirectory
        if (!dir.exists()) return@withContext 0
        var deletedCount = 0
        dir.listFiles()?.forEach { file ->
            if (file.isFile && file.delete()) {
                deletedCount++
            }
        }
        deletedCount
    }

    suspend fun exportZip(files: List<LogFileInfo>): File? = withContext(Dispatchers.IO) {
        val validFiles = files.mapNotNull { it.file }.filter { it.exists() && it.isFile }
        if (validFiles.isEmpty()) return@withContext null

        // Clean up older exported ZIP files to keep cache tidy
        exportsDirectory.listFiles()?.forEach { oldFile ->
            if (oldFile.isFile && oldFile.extension.equals("zip", ignoreCase = true)) {
                oldFile.delete()
            }
        }

        val timestamp = LocalDateTime.now().format(zipTimestampFormatter)
        val zipFile = File(exportsDirectory, "APCodingLogger_Logs_$timestamp.zip")

        ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile))).use { zipOut ->
            val buffer = ByteArray(ZIP_BUFFER_SIZE)
            validFiles.forEach { file ->
                val entry = ZipEntry(file.name)
                zipOut.putNextEntry(entry)
                BufferedInputStream(FileInputStream(file), ZIP_BUFFER_SIZE).use { input ->
                    var count = input.read(buffer)
                    while (count != -1) {
                        zipOut.write(buffer, 0, count)
                        count = input.read(buffer)
                    }
                }
                zipOut.closeEntry()
            }
        }
        zipFile
    }

    fun getShareUri(file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    private fun appendHtmlEntry(targetFile: File, item: ConsoleLogItem) {
        val escapedTag = escapeHtml(item.tag)
        val escapedMessage = escapeHtml(item.message)
        val levelCode = item.level.shortCode()
        val levelClass = item.level.name.lowercase(Locale.US)
        val rowHtml =
            """<tr class="lvl-$levelClass"><td class="ts">${escapeHtml(item.timestamp)}</td>""" +
                """<td class="lvl">$levelCode/$escapedTag</td>""" +
                """<td class="msg">$escapedMessage</td></tr>""" +
                "\n"

        if (!targetFile.exists() || targetFile.length() == 0L) {
            val initialHtml = buildString {
                appendLine("<!DOCTYPE html>")
                appendLine("<html lang=\"en\">")
                appendLine("<head>")
                appendLine("<meta charset=\"UTF-8\">")
                appendLine("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">")
                appendLine("<title>APCodingLogger Report</title>")
                appendLine("<style>")
                appendLine("body{font-family:monospace;background:#181825;color:#cdd6f4;margin:16px;}")
                appendLine("h2{color:#cba6f7;font-family:sans-serif;}")
                appendLine("table{width:100%;border-collapse:collapse;font-size:13px;}")
                appendLine("td{padding:6px 8px;border-bottom:1px solid #313244;vertical-align:top;}")
                appendLine(".ts{color:#9399b2;white-space:nowrap;width:1%;}")
                appendLine(".lvl{font-weight:bold;white-space:nowrap;width:1%;}")
                appendLine(".lvl-verbose .lvl{color:#94A3B8;}")
                appendLine(".lvl-debug .lvl{color:#86EFAC;}")
                appendLine(".lvl-info .lvl{color:#67E8F9;}")
                appendLine(".lvl-warn .lvl{color:#FCD34D;}")
                appendLine(".lvl-error .lvl{color:#FCA5A5;}")
                appendLine(".lvl-assert .lvl{color:#D8B4FE;}")
                appendLine("</style>")
                appendLine("</head>")
                appendLine("<body>")
                appendLine("<h2>APCodingLogger Logs</h2>")
                appendLine("<table><tbody>")
                append(rowHtml)
                append(HTML_FOOTER)
            }
            targetFile.writeText(initialHtml)
        } else {
            val existing = targetFile.readText()
            val footerIndex = existing.lastIndexOf(HTML_FOOTER)
            if (footerIndex >= 0) {
                val updated = existing.substring(0, footerIndex) + rowHtml + HTML_FOOTER
                targetFile.writeText(updated)
            } else {
                targetFile.appendText(rowHtml)
            }
        }
    }

    private fun escapeHtml(input: String): String {
        return buildString(input.length) {
            for (ch in input) {
                when (ch) {
                    '<' -> append("&lt;")
                    '>' -> append("&gt;")
                    '&' -> append("&amp;")
                    '"' -> append("&quot;")
                    '\'' -> append("&#39;")
                    else -> append(ch)
                }
            }
        }
    }

    private fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024L -> "$bytes B"
            bytes < 1024L * 1024L -> {
                val kb = (bytes / 1024.0)
                if (kb < 10.0) String.format(Locale.getDefault(), "%.1f KB", kb)
                else "${bytes / 1024L} KB"
            }
            else -> String.format(Locale.getDefault(), "%.2f MB", bytes / (1024.0 * 1024.0))
        }
    }

    private companion object {
        const val LOGS_DIR_NAME = "apcoding_logs"
        const val EXPORTS_DIR_NAME = "exports"
        const val MAX_PREVIEW_BYTES = 256 * 1024L
        const val ZIP_BUFFER_SIZE = 4096
        const val HTML_FOOTER = "</tbody></table></body></html>"
    }
}
