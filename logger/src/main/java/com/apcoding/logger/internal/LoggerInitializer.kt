/*
 * Created by AmOL-PiNGALE on 29/11/26
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.internal

import android.annotation.SuppressLint
import android.content.Context
import com.apcoding.logger.api.LoggerConfig
import timber.log.Timber

internal object LoggerInitializer {

    @SuppressLint("StaticFieldLeak")
    @Volatile
    private var logcatTree: LogcatTree? = null

    @Synchronized
    fun initialize(context: Context, config: LoggerConfig): LogcatTree {
        val appContext = context.applicationContext

        val currentLogcat = logcatTree
        if (currentLogcat != null) {
            currentLogcat.config = config
            return currentLogcat
        }

        val newLogcatTree = LogcatTree(appContext, config)
        Timber.plant(newLogcatTree)
        logcatTree = newLogcatTree
        return newLogcatTree
    }

    @Synchronized
    fun updateConfig(config: LoggerConfig) {
        logcatTree?.config = config
    }

    @Synchronized
    fun shutdown() {
        logcatTree?.let { tree ->
            Timber.uproot(tree)
            logcatTree = null
        }
    }
}
