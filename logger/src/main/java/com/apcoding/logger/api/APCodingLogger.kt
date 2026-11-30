/*
 * Created by AmOL-PiNGALE on 29/11/26, 9:03 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.api

import android.content.Context
import com.apcoding.logger.internal.LoggerInitializer
import timber.log.Timber

/**
 * APCoding Logger primary entry point singleton implementing [Logger] interface.
 */
object APCodingLogger : Logger {

    @Volatile
    private var _isInitialized: Boolean = false

    @Volatile
    private var currentConfig: LoggerConfig = LoggerConfig()

    /**
     * Returns true if APCodingLogger has been initialized.
     */
    val isInitialized: Boolean
        get() = _isInitialized

    /**
     * Initializes the APCoding Logger with context and optional configuration.
     */
    @Synchronized
    fun initialize(context: Context, config: LoggerConfig = LoggerConfig()) {
        currentConfig = config
        LoggerInitializer.initialize(context, config)
        _isInitialized = true
    }

    /**
     * Dynamically updates the active configuration.
     */
    @Synchronized
    fun updateConfig(config: LoggerConfig) {
        currentConfig = config
        LoggerInitializer.updateConfig(config)
    }

    /**
     * Safely flushes all pending log operations.
     */
    fun flush() {
        // Will be expanded in file logging PR
    }

    /**
     * Shuts down APCodingLogger resources without removing non-APCoding Timber trees.
     */
    @Synchronized
    fun shutdown() {
        LoggerInitializer.shutdown()
        _isInitialized = false
    }

    // --- Tagged Logging Methods ---

    override fun v(tag: String, message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.tag(tag).v(redact(message))
    }

    override fun d(tag: String, message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.tag(tag).d(redact(message))
    }

    override fun i(tag: String, message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.tag(tag).i(redact(message))
    }

    override fun w(tag: String, message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.tag(tag).w(redact(message))
    }

    override fun e(tag: String, throwable: Throwable?, message: String?) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        val redactedMsg = message?.let { redact(it) }
        if (throwable != null && redactedMsg != null) {
            Timber.tag(tag).e(throwable, redactedMsg)
        } else if (throwable != null) {
            Timber.tag(tag).e(throwable)
        } else if (redactedMsg != null) {
            Timber.tag(tag).e(redactedMsg)
        }
    }

    override fun wtf(tag: String, message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.tag(tag).wtf(redact(message))
    }

    // --- Untagged Logging Methods ---

    override fun v(message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.v(redact(message))
    }

    override fun d(message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.d(redact(message))
    }

    override fun i(message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.i(redact(message))
    }

    override fun w(message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.w(redact(message))
    }

    override fun e(throwable: Throwable?, message: String?) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        val redactedMsg = message?.let { redact(it) }
        if (throwable != null && redactedMsg != null) {
            Timber.e(throwable, redactedMsg)
        } else if (throwable != null) {
            Timber.e(throwable)
        } else if (redactedMsg != null) {
            Timber.e(redactedMsg)
        }
    }

    override fun wtf(message: String) {
        if (!_isInitialized || !currentConfig.isEnabled) return
        Timber.wtf(redact(message))
    }

    // --- Private Helpers ---

    private fun redact(message: String): String {
        return currentConfig.redactor?.redact(message) ?: message
    }
}
