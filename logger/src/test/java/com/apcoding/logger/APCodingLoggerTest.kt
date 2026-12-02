package com.apcoding.logger

import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ApplicationInfo
import com.apcoding.logger.api.APCodingLogger
import com.apcoding.logger.api.LogFileConfig
import com.apcoding.logger.api.LogLevel
import com.apcoding.logger.api.Logger
import com.apcoding.logger.api.LoggerConfig
import com.apcoding.logger.security.DefaultLogRedactor
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

class APCodingLoggerTest {

    private class FakeContext(private val rootFilesDir: File) : ContextWrapper(null) {
        private val appInfo = ApplicationInfo().apply {
            flags = ApplicationInfo.FLAG_DEBUGGABLE
        }
        override fun getApplicationContext(): Context = this
        override fun getApplicationInfo(): ApplicationInfo = appInfo
        override fun getFilesDir(): File = rootFilesDir
    }

    private lateinit var tempFilesDir: File
    private lateinit var fakeContext: Context

    @Before
    fun setUp() {
        tempFilesDir = File(
            System.getProperty("java.io.tmpdir"),
            "apcoding_logger_ctx_${System.nanoTime()}"
        ).apply { mkdirs() }
        fakeContext = FakeContext(tempFilesDir)
        APCodingLogger.shutdown()
    }

    @After
    fun tearDown() {
        APCodingLogger.shutdown()
        tempFilesDir.deleteRecursively()
    }

    @Test
    fun testPreInitialization_doesNotCrash() {
        assertFalse(APCodingLogger.isInitialized)
        APCodingLogger.d("Test tag", "Test message before init")
        APCodingLogger.d("Untagged message")
    }

    @Test
    fun testInitialization_setsIsInitializedTrue() {
        APCodingLogger.initialize(fakeContext)
        assertTrue(APCodingLogger.isInitialized)
    }

    @Test
    fun testDefaultConfig_usesDefaultLogRedactorAndCanBeDisabled() {
        val defaultConfig = LoggerConfig()
        assertTrue(defaultConfig.redactor is DefaultLogRedactor)

        val disabledRedactorConfig = LoggerConfig(redactor = null)
        assertNull(disabledRedactorConfig.redactor)
    }

    @Test
    fun testLoggerInterfaceContract() {
        APCodingLogger.initialize(fakeContext)
        val loggerContract: Logger = APCodingLogger
        loggerContract.d("TAG", "Contract logging test")
        loggerContract.i("Contract untagged logging test")
    }

    @Test
    fun testUpdateConfig_propagatesFileLoggingSettings() {
        APCodingLogger.initialize(
            fakeContext,
            LoggerConfig(
                isEnabled = true,
                isFileLoggingEnabled = true,
                fileMinLogLevel = LogLevel.ERROR,
                fileConfig = LogFileConfig(directoryName = "custom_logs", fileNamePrefix = "App")
            )
        )

        // Should be filtered out while fileMinLogLevel is ERROR
        APCodingLogger.i("API", "Bearer secret_before_update")
        APCodingLogger.flush()

        val logDir = File(tempFilesDir, "custom_logs")
        assertTrue(logDir.listFiles().isNullOrEmpty())

        // Dynamically lower fileMinLogLevel and verify redaction is active
        APCodingLogger.updateConfig(
            LoggerConfig(
                isEnabled = true,
                isFileLoggingEnabled = true,
                fileMinLogLevel = LogLevel.INFO,
                fileConfig = LogFileConfig(directoryName = "custom_logs", fileNamePrefix = "App")
            )
        )
        APCodingLogger.i("API", "Bearer secret_after_update")
        APCodingLogger.flush()

        val files = logDir.listFiles()
        assertTrue(files != null && files.isNotEmpty())
        val content = files!!.first().readText()
        assertTrue(content.contains("Bearer [REDACTED]"))
        assertFalse(content.contains("secret_after_update"))

        // Dynamically disable redactor
        APCodingLogger.updateConfig(
            LoggerConfig(
                isEnabled = true,
                isFileLoggingEnabled = true,
                fileMinLogLevel = LogLevel.INFO,
                fileConfig = LogFileConfig(directoryName = "custom_logs", fileNamePrefix = "App"),
                redactor = null
            )
        )
        APCodingLogger.i("API", "Bearer unredacted_token")
        APCodingLogger.flush()

        val updatedContent = files.first().readText()
        assertTrue(updatedContent.contains("Bearer unredacted_token"))
    }

    @Test
    fun testErrorWithThrowable_writesSingleShortRedactedTrace() {
        APCodingLogger.initialize(
            fakeContext,
            LoggerConfig(
                isEnabled = true,
                isFileLoggingEnabled = true,
                fileMinLogLevel = LogLevel.ERROR,
                fileConfig = LogFileConfig(directoryName = "err_logs", fileNamePrefix = "Err")
            )
        )

        val exception = IllegalArgumentException("Failed for john@example.com").apply {
            stackTrace = Array(8) { idx ->
                StackTraceElement("com.apcoding.Sample", "step$idx", "Sample.kt", idx + 10)
            }
        }
        APCodingLogger.e("Network", exception, "Request failed with api_key=secret123")
        APCodingLogger.flush()

        val logFile = File(tempFilesDir, "err_logs").listFiles()!!.first()
        val content = logFile.readText()
        assertTrue(content.contains("Request failed with api_key=[REDACTED]"))
        assertTrue(content.contains("java.lang.IllegalArgumentException: Failed for [REDACTED]"))
        assertTrue(content.contains("... 3 more"))
        assertFalse(content.contains("step5"))
        assertFalse(content.contains("john@example.com"))
        assertFalse(content.contains("secret123"))
        assertEquals(
            "Throwable class name should appear exactly once (no duplicate Timber trace)",
            1,
            Regex("IllegalArgumentException").findAll(content).count()
        )
    }

    @Test
    fun testShutdown_resetsIsInitialized() {
        APCodingLogger.initialize(fakeContext)
        assertTrue(APCodingLogger.isInitialized)

        APCodingLogger.shutdown()
        assertFalse(APCodingLogger.isInitialized)
    }

    @Test
    fun testLogLevelMapping() {
        assertEquals(LogLevel.VERBOSE, LogLevel.fromPriority(2))
        assertEquals(LogLevel.DEBUG, LogLevel.fromPriority(3))
        assertEquals(LogLevel.INFO, LogLevel.fromPriority(4))
        assertEquals(LogLevel.WARN, LogLevel.fromPriority(5))
        assertEquals(LogLevel.ERROR, LogLevel.fromPriority(6))
        assertEquals(LogLevel.ASSERT, LogLevel.fromPriority(7))
    }
}
