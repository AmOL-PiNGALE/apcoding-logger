/*
 * Created by AmOL-PiNGALE on 29/11/26
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.internal

import android.content.Context
import android.content.pm.ApplicationInfo
import com.apcoding.logger.api.LoggerConfig
import timber.log.Timber

internal class LogcatTree(
    private val context: Context,
    @Volatile var config: LoggerConfig
) : Timber.DebugTree() {

    private val isDebuggable: Boolean by lazy {
        try {
            (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        } catch (_: Exception) {
            true
        }
    }

    override fun isLoggable(tag: String?, priority: Int): Boolean {
        if (!config.isEnabled) return false
        if (!isDebuggable) return false
        return priority >= config.consoleMinLogLevel.priority
    }

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        val finalMessage = config.redactor?.redact(message) ?: message
        super.log(priority, tag, finalMessage, t)
    }
}
