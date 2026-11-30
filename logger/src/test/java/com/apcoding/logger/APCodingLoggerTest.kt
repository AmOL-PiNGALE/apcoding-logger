package com.apcoding.logger

import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ApplicationInfo
import com.apcoding.logger.api.APCodingLogger
import com.apcoding.logger.api.LogLevel
import com.apcoding.logger.api.Logger
import com.apcoding.logger.api.LoggerConfig
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class APCodingLoggerTest {

    private class FakeContext : ContextWrapper(null) {
        private val appInfo = ApplicationInfo().apply {
            flags = ApplicationInfo.FLAG_DEBUGGABLE
        }
        override fun getApplicationContext(): Context = this
        override fun getApplicationInfo(): ApplicationInfo = appInfo
    }

    private lateinit var fakeContext: Context

    @Before
    fun setUp() {
        fakeContext = FakeContext()
        APCodingLogger.shutdown()
    }

    @After
    fun tearDown() {
        APCodingLogger.shutdown()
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
    fun testLoggerInterfaceContract() {
        APCodingLogger.initialize(fakeContext)
        val loggerContract: Logger = APCodingLogger
        loggerContract.d("TAG", "Contract logging test")
        loggerContract.i("Contract untagged logging test")
    }

    @Test
    fun testUpdateConfig_updatesLoggerState() {
        APCodingLogger.initialize(fakeContext, LoggerConfig(isEnabled = true))
        assertTrue(APCodingLogger.isInitialized)

        APCodingLogger.updateConfig(LoggerConfig(isEnabled = false))
        assertTrue(APCodingLogger.isInitialized)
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
