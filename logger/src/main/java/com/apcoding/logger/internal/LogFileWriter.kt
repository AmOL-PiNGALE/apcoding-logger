/*
 * Created by AmOL-PiNGALE on 01/12/26, 11:45 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.internal

import com.apcoding.logger.api.LogFileConfig
import com.apcoding.logger.api.LogFormat
import java.io.BufferedWriter
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.io.PrintWriter
import java.io.RandomAccessFile
import java.time.LocalDate
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.TimeUnit

internal class LogFileWriter(
    private val logDir: File,
    initialConfig: LogFileConfig,
    private val dateProvider: () -> LocalDate = { LocalDate.now() }
) {

    @Volatile
    private var config: LogFileConfig = initialConfig

    @Volatile
    private var isShutdown: Boolean = false

    private val executor: ExecutorService = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "APCodingLogger-FileWriter").apply { isDaemon = true }
    }

    private var currentFile: File? = null
    private var writer: PrintWriter? = null
    private var activeDate: LocalDate? = null
    private var activePrefix: String = initialConfig.fileNamePrefix
    private var activeFormat: LogFormat = initialConfig.format
    private var fileIndex: Int = 0

    init {
        if (!logDir.exists()) {
            logDir.mkdirs()
        }
    }

    fun updateConfig(newConfig: LogFileConfig) {
        if (isShutdown) return
        val previous = config
        config = newConfig
        val fileTargetChanged = previous.fileNamePrefix != newConfig.fileNamePrefix ||
            previous.format != newConfig.format

        try {
            executor.execute {
                if (fileTargetChanged) {
                    closeCurrentWriter()
                    activeDate = null
                    fileIndex = 0
                }
                checkFolderSizeAndPurge()
            }
        } catch (_: RejectedExecutionException) {
            // Writer was already shut down
        }
    }

    @Suppress("TooGenericExceptionCaught", "PrintStackTrace")
    fun write(formattedEntry: String) {
        if (isShutdown) return
        try {
            executor.execute {
                try {
                    val today = dateProvider()
                    val currentConfig = config
                    val target = resolveTargetFile(today, currentConfig)
                    if (currentConfig.format == LogFormat.HTML) {
                        writeHtmlEntry(target, formattedEntry)
                    } else {
                        ensureTextWriter(target)
                        writer?.print(formattedEntry)
                        writer?.flush()
                    }
                    checkFileSizeAndRotate(currentConfig)
                    checkFolderSizeAndPurge(currentConfig)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } catch (_: RejectedExecutionException) {
            // Writer was already shut down
        }
    }

    @Suppress("TooGenericExceptionCaught", "PrintStackTrace")
    fun flush() {
        if (isShutdown) return
        try {
            executor.submit {
                try {
                    writer?.flush()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }.get(FLUSH_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        } catch (_: RejectedExecutionException) {
            // Writer was already shut down
        } catch (_: Exception) {
            // Best-effort flush on timeout or interruption
        }
    }

    fun resetWriterIfMatches(target: File? = null) {
        if (isShutdown) return
        try {
            executor.submit {
                if (target == null || currentFile?.canonicalPath == target.canonicalPath) {
                    closeCurrentWriter()
                }
            }.get(FLUSH_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        } catch (_: RejectedExecutionException) {
            // Writer was already shut down
        } catch (_: Exception) {
            // Best-effort reset on timeout or interruption
        }
    }

    fun shutdown() {
        if (isShutdown) return
        isShutdown = true
        try {
            executor.execute {
                closeCurrentWriter()
            }
        } catch (_: RejectedExecutionException) {
            // Already shut down
        }
        executor.shutdown()
        try {
            executor.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        }
    }

    private fun resolveTargetFile(today: LocalDate, currentConfig: LogFileConfig): File {
        val needsNewFileResolution = activeDate != today ||
            activePrefix != currentConfig.fileNamePrefix ||
            activeFormat != currentConfig.format

        if (needsNewFileResolution) {
            closeCurrentWriter()
            activeDate = today
            activePrefix = currentConfig.fileNamePrefix
            activeFormat = currentConfig.format
            fileIndex = resolveNextFileIndex(today, currentConfig)
        }

        val activeFile = currentFile
        if (activeFile != null && activeFile.exists()) {
            return activeFile
        }

        if (!logDir.exists()) {
            logDir.mkdirs()
        }
        val fileName = LogFileNameGenerator.generateFileName(
            prefix = currentConfig.fileNamePrefix,
            format = currentConfig.format,
            date = today,
            index = fileIndex
        )
        return File(logDir, fileName).also { currentFile = it }
    }

    private fun ensureTextWriter(target: File) {
        if (writer == null) {
            writer = PrintWriter(
                BufferedWriter(
                    OutputStreamWriter(FileOutputStream(target, true), Charsets.UTF_8)
                )
            )
        }
    }

    private fun writeHtmlEntry(target: File, formattedEntry: String) {
        closeTextWriterOnly()
        val entryBytes = formattedEntry.toByteArray(Charsets.UTF_8)

        if (!target.exists() || target.length() == 0L) {
            val headerBytes = HtmlLogFormatter.buildDocumentHeader(
                subtitle = target.name
            ).toByteArray(Charsets.UTF_8)
            FileOutputStream(target, false).use { output ->
                output.write(headerBytes)
                output.write(entryBytes)
                output.write(HTML_FOOTER_BYTES)
                output.flush()
            }
            return
        }

        RandomAccessFile(target, "rw").use { raf ->
            val fileLength = raf.length()
            val footerLength = HTML_FOOTER_BYTES.size.toLong()
            if (fileLength >= footerLength) {
                val tailOffset = fileLength - footerLength
                val tailBuffer = ByteArray(HTML_FOOTER_BYTES.size)
                raf.seek(tailOffset)
                raf.readFully(tailBuffer)
                if (tailBuffer.contentEquals(HTML_FOOTER_BYTES)) {
                    raf.seek(tailOffset)
                    raf.write(entryBytes)
                    raf.write(HTML_FOOTER_BYTES)
                    return
                }
            }
            raf.seek(fileLength)
            raf.write(entryBytes)
            raf.write(HTML_FOOTER_BYTES)
        }
    }

    private fun resolveNextFileIndex(today: LocalDate, currentConfig: LogFileConfig): Int {
        val existingIndexedFiles = logDir.listFiles()
            ?.asSequence()
            ?.filter { it.isFile }
            ?.mapNotNull { file ->
                LogFileNameGenerator.extractIndex(
                    fileName = file.name,
                    prefix = currentConfig.fileNamePrefix,
                    format = currentConfig.format,
                    date = today
                )?.let { index -> index to file }
            }
            ?.toList()
            ?: emptyList()

        if (existingIndexedFiles.isEmpty()) return 0

        val (highestIndex, latestFile) = existingIndexedFiles.maxBy { it.first }
        return if (latestFile.length() < currentConfig.maxFileSizeBytes) {
            highestIndex
        } else {
            highestIndex + 1
        }
    }

    private fun checkFileSizeAndRotate(currentConfig: LogFileConfig) {
        val file = currentFile ?: return
        if (file.length() >= currentConfig.maxFileSizeBytes) {
            closeCurrentWriter()
            fileIndex++
        }
    }

    private fun checkFolderSizeAndPurge(currentConfig: LogFileConfig = config) {
        val files = logDir.listFiles()
            ?.filter { it.isFile }
            ?.sortedWith(compareBy<File> { it.lastModified() }.thenBy { it.name })
            ?: return
        var totalSize = files.sumOf { it.length() }

        if (totalSize > currentConfig.maxFolderSizeBytes) {
            for (file in files) {
                if (file != currentFile) {
                    val fileSize = file.length()
                    if (file.delete()) {
                        totalSize -= fileSize
                    }
                    if (totalSize <= currentConfig.maxFolderSizeBytes) break
                }
            }
        }
    }

    @Suppress("TooGenericExceptionCaught", "PrintStackTrace")
    private fun closeTextWriterOnly() {
        try {
            writer?.flush()
            writer?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            writer = null
        }
    }

    private fun closeCurrentWriter() {
        closeTextWriterOnly()
        currentFile = null
    }

    private companion object {
        const val FLUSH_TIMEOUT_SECONDS = 5L
        const val SHUTDOWN_TIMEOUT_SECONDS = 2L
        val HTML_FOOTER_BYTES: ByteArray = HtmlLogFormatter.FOOTER_HTML.toByteArray(Charsets.UTF_8)
    }
}
