/*
 * Created by AmOL-PiNGALE on 02/12/26, 9:31 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.internal

import android.content.Context
import com.apcoding.logger.api.LogFormat
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

internal object LogFileManager {

    internal const val DEFAULT_LOGS_DIR_NAME = "apcoding_logs"
    internal const val EXPORTS_DIR_NAME = "apcoding_exports"
    private const val ZIP_BUFFER_SIZE = 4096

    private val zipTimestampFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.US)

    private val supportedExtensions = LogFormat.entries.map { it.fileExtension.lowercase(Locale.US) }.toSet()

    fun getLogDirectory(context: Context, directoryName: String = DEFAULT_LOGS_DIR_NAME): File {
        return File(context.filesDir, directoryName)
    }

    fun getExportsDirectory(context: Context): File {
        return File(context.cacheDir, EXPORTS_DIR_NAME)
    }

    fun getLogFiles(context: Context, directoryName: String = DEFAULT_LOGS_DIR_NAME): List<File> {
        val dir = getLogDirectory(context, directoryName)
        if (!dir.exists() || !dir.isDirectory) return emptyList()

        return dir.listFiles()
            ?.asSequence()
            ?.filter { file ->
                file.isFile && file.extension.lowercase(Locale.US) in supportedExtensions
            }
            ?.sortedWith(compareByDescending<File> { it.lastModified() }.thenBy { it.name })
            ?.toList()
            ?: emptyList()
    }

    fun getLogDirectorySize(context: Context, directoryName: String = DEFAULT_LOGS_DIR_NAME): Long {
        return getLogFiles(context, directoryName).sumOf { it.length() }
    }

    fun deleteLogFile(file: File): Boolean {
        if (!file.exists() || !file.isFile) return false
        return file.delete()
    }

    fun clearAllLogFiles(context: Context, directoryName: String = DEFAULT_LOGS_DIR_NAME): Boolean {
        val dir = getLogDirectory(context, directoryName)
        if (!dir.exists() || !dir.isDirectory) return true

        val files = dir.listFiles()?.filter { it.isFile } ?: return true
        var allDeleted = true
        for (file in files) {
            if (!file.delete()) {
                allDeleted = false
            }
        }
        return allDeleted
    }

    fun exportLogsAsZip(
        context: Context,
        directoryName: String = DEFAULT_LOGS_DIR_NAME,
        now: LocalDateTime = LocalDateTime.now()
    ): File? {
        val files = getLogFiles(context, directoryName)
        if (files.isEmpty()) return null

        val exportsDir = getExportsDirectory(context)
        if (!exportsDir.exists() && !exportsDir.mkdirs()) {
            return null
        }

        // Remove stale export archives from cache so storage stays bounded
        exportsDir.listFiles()?.forEach { existing ->
            if (existing.isFile && existing.extension.equals("zip", ignoreCase = true)) {
                existing.delete()
            }
        }

        val timestamp = now.format(zipTimestampFormatter)
        val zipFile = File(exportsDir, "APCodingLogger_Export_$timestamp.zip")

        ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile))).use { zipOut ->
            val buffer = ByteArray(ZIP_BUFFER_SIZE)
            for (file in files) {
                zipOut.putNextEntry(ZipEntry(file.name))
                BufferedInputStream(FileInputStream(file), ZIP_BUFFER_SIZE).use { input ->
                    var bytesRead = input.read(buffer)
                    while (bytesRead != -1) {
                        zipOut.write(buffer, 0, bytesRead)
                        bytesRead = input.read(buffer)
                    }
                }
                zipOut.closeEntry()
            }
        }

        return zipFile
    }
}
