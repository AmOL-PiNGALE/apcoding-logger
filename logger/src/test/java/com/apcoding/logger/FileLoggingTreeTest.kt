/*
 * Created by AmOL-PiNGALE on 01/12/26, 11:47 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger

import com.apcoding.logger.api.LogFileConfig
import com.apcoding.logger.api.LogLevel
import com.apcoding.logger.api.LoggerConfig
import com.apcoding.logger.internal.FileLoggingTree
import com.apcoding.logger.security.DefaultLogRedactor
import java.io.File
import java.time.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FileLoggingTreeTest {

    private lateinit var logDir: File

    @Before
    fun setUp() {
        logDir = File(
            System.getProperty("java.io.tmpdir"),
            "apcoding_test_logs_${System.nanoTime()}"
        ).apply { mkdirs() }
    }

    @After
    fun tearDown() {
        logDir.deleteRecursively()
    }

    @Test
    fun `fileLoggingTree creates file and writes formatted entry`() {
        val config = LoggerConfig(
            isEnabled = true,
            isFileLoggingEnabled = true,
            fileMinLogLevel = LogLevel.VERBOSE,
            fileConfig = LogFileConfig(fileNamePrefix = "TestLog"),
            redactor = DefaultLogRedactor()
        )

        val tree = FileLoggingTree(logDir, config)
        tree.log(LogLevel.INFO.priority, "TestTag", "Hello file logger!", null)
        tree.flush()
        tree.shutdown()

        val files = logDir.listFiles()
        assertTrue("Log directory should contain a log file", files != null && files.size == 1)
        val logContent = files!!.first().readText()
        assertTrue("Log file should contain INFO level", logContent.contains("[INFO]"))
        assertTrue("Log file should contain tag", logContent.contains("[TestTag]:"))
        assertTrue("Log file should contain message", logContent.contains("Hello file logger!"))
    }

    @Test
    fun `fileLoggingTree redacts message and short throwable with cause when redactor is configured`() {
        val config = LoggerConfig(
            isEnabled = true,
            isFileLoggingEnabled = true,
            fileMinLogLevel = LogLevel.VERBOSE,
            redactor = DefaultLogRedactor()
        )

        val tree = FileLoggingTree(logDir, config)
        val rootCause = IllegalStateException("DB failed for ssn=123-45-6789")
        val exception = RuntimeException("Auth failed for user@example.com with Bearer tok123", rootCause).apply {
            stackTrace = Array(10) { idx ->
                StackTraceElement("com.apcoding.TestClass", "method$idx", "TestClass.kt", idx + 1)
            }
        }
        tree.log(LogLevel.ERROR.priority, "Auth", "password=secret", exception)
        tree.flush()
        tree.shutdown()

        val logContent = logDir.listFiles()!!.first().readText()
        assertTrue(logContent.contains("[ERROR]"))
        assertTrue(logContent.contains("password=[REDACTED]"))
        assertTrue(logContent.contains("java.lang.RuntimeException: Auth failed for [REDACTED] with Bearer [REDACTED]"))
        assertTrue(logContent.contains("Caused by: java.lang.IllegalStateException: DB failed for ssn=[REDACTED]"))
        assertTrue("Expected truncated stack trace indicator", logContent.contains("... 5 more"))
        assertFalse(logContent.contains("method5"))
        assertFalse(logContent.contains("user@example.com"))
        assertFalse(logContent.contains("tok123"))
        assertFalse(logContent.contains("123-45-6789"))
    }

    @Test
    fun `fileLoggingTree skips redaction when redactor is null`() {
        val config = LoggerConfig(
            isEnabled = true,
            isFileLoggingEnabled = true,
            fileMinLogLevel = LogLevel.VERBOSE,
            redactor = null
        )

        val tree = FileLoggingTree(logDir, config)
        tree.log(LogLevel.DEBUG.priority, "Auth", "user@example.com", null)
        tree.flush()
        tree.shutdown()

        val logContent = logDir.listFiles()!!.first().readText()
        assertTrue(logContent.contains("user@example.com"))
    }

    @Test
    fun `fileLoggingTree respects fileMinLogLevel`() {
        val config = LoggerConfig(
            isEnabled = true,
            isFileLoggingEnabled = true,
            fileMinLogLevel = LogLevel.WARN
        )
        val tree = FileLoggingTree(logDir, config)

        assertFalse(tree.isLoggable("Tag", LogLevel.DEBUG.priority))
        assertFalse(tree.isLoggable("Tag", LogLevel.INFO.priority))
        assertTrue(tree.isLoggable("Tag", LogLevel.WARN.priority))
        assertTrue(tree.isLoggable("Tag", LogLevel.ERROR.priority))
        tree.shutdown()
    }

    @Test
    fun `fileLoggingTree rotates files when maxFileSizeBytes exceeded and purges oldest`() {
        val fixedDate = LocalDate.of(2026, 12, 2)
        val config = LoggerConfig(
            isEnabled = true,
            isFileLoggingEnabled = true,
            fileMinLogLevel = LogLevel.VERBOSE,
            fileConfig = LogFileConfig(
                fileNamePrefix = "RotateTest",
                maxFileSizeBytes = 100L,
                maxFolderSizeBytes = 350L
            ),
            redactor = null
        )

        val tree = FileLoggingTree(logDir, config) { fixedDate }
        repeat(6) { idx ->
            tree.log(
                LogLevel.INFO.priority,
                "Rotate",
                "Entry $idx: payload long enough to exceed 100 bytes per line.",
                null
            )
            tree.flush()
            Thread.sleep(15)
        }
        tree.shutdown()

        val files = logDir.listFiles()?.filter { it.isFile } ?: emptyList()
        val fileNames = files.map { it.name }.toSet()
        assertTrue("Expected at least 2 rotated files remaining, got $fileNames", files.size >= 2)
        assertFalse("Oldest file should have been purged: $fileNames", fileNames.contains("RotateTest_02_Dec_2026.txt"))
        val totalSize = files.sumOf { it.length() }
        assertTrue("Total folder size ($totalSize) should be <= 350L", totalSize <= 350L)
    }

    @Test
    fun `fileLoggingTree rolls over to new file when date changes and resumes index on restart`() {
        var currentDate = LocalDate.of(2026, 12, 2)
        val config = LoggerConfig(
            isEnabled = true,
            isFileLoggingEnabled = true,
            fileMinLogLevel = LogLevel.VERBOSE,
            fileConfig = LogFileConfig(
                fileNamePrefix = "DateTest",
                maxFileSizeBytes = 60L
            ),
            redactor = null
        )

        val tree1 = FileLoggingTree(logDir, config) { currentDate }
        tree1.log(LogLevel.INFO.priority, "Day1", "First message of day 1 exceeding sixty bytes easily!", null)
        tree1.flush()
        tree1.shutdown()

        // Simulate app restart on same date when index 0 is already >= maxFileSizeBytes
        val tree2 = FileLoggingTree(logDir, config) { currentDate }
        tree2.log(LogLevel.INFO.priority, "Day1", "Second session message", null)
        tree2.flush()

        // Advance date to next day
        currentDate = LocalDate.of(2026, 12, 3)
        tree2.log(LogLevel.INFO.priority, "Day2", "Message on day 2", null)
        tree2.flush()
        tree2.shutdown()

        val fileNames = logDir.listFiles()?.map { it.name }?.toSet() ?: emptySet()
        assertEquals(
            setOf(
                "DateTest_02_Dec_2026.txt",
                "DateTest_02_Dec_2026_1.txt",
                "DateTest_03_Dec_2026.txt"
            ),
            fileNames
        )
    }

    @Test
    fun `fileLoggingTree updateConfig dynamically applies new level and redactor`() {
        val initialConfig = LoggerConfig(
            isEnabled = true,
            isFileLoggingEnabled = true,
            fileMinLogLevel = LogLevel.ERROR,
            redactor = null
        )
        val tree = FileLoggingTree(logDir, initialConfig)
        assertFalse(tree.isLoggable("Tag", LogLevel.INFO.priority))

        val updatedConfig = initialConfig.copy(
            fileMinLogLevel = LogLevel.INFO,
            redactor = DefaultLogRedactor()
        )
        tree.updateConfig(updatedConfig)

        assertTrue(tree.isLoggable("Tag", LogLevel.INFO.priority))
        tree.log(LogLevel.INFO.priority, "Tag", "Email: test@example.com", null)
        tree.flush()
        tree.shutdown()

        val content = logDir.listFiles()!!.first().readText()
        assertTrue(content.contains("Email: [REDACTED]"))
    }
}
