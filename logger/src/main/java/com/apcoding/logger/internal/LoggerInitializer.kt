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
import java.io.File

internal object LoggerInitializer {

    @SuppressLint("StaticFieldLeak")
    @Volatile
    private var logcatTree: LogcatTree? = null

    @Volatile
    private var fileLoggingTree: FileLoggingTree? = null

    @Synchronized
    fun initialize(context: Context, config: LoggerConfig): LogcatTree {
        val appContext = context.applicationContext

        val currentLogcat = logcatTree
        if (currentLogcat != null) {
            currentLogcat.config = config
            updateFileTree(appContext, config)
            return currentLogcat
        }

        val newLogcatTree = LogcatTree(appContext, config)
        Timber.plant(newLogcatTree)
        logcatTree = newLogcatTree

        updateFileTree(appContext, config)

        return newLogcatTree
    }

    @Synchronized
    fun updateConfig(context: Context?, config: LoggerConfig) {
        logcatTree?.config = config
        context?.applicationContext?.let { appContext ->
            updateFileTree(appContext, config)
        }
    }

    @Synchronized
    fun flush() {
        fileLoggingTree?.flush()
    }

    @Synchronized
    fun resetFileWriter(target: File? = null) {
        fileLoggingTree?.resetWriterIfMatches(target)
    }

    @Synchronized
    fun shutdown() {
        logcatTree?.let { tree ->
            Timber.uproot(tree)
            logcatTree = null
        }
        fileLoggingTree?.let { tree ->
            tree.shutdown()
            Timber.uproot(tree)
            fileLoggingTree = null
        }
    }

    private fun updateFileTree(context: Context, config: LoggerConfig) {
        if (config.isFileLoggingEnabled) {
            val targetDir = File(context.filesDir, config.fileConfig.directoryName)
            val currentTree = fileLoggingTree
            if (currentTree == null) {
                val tree = FileLoggingTree(targetDir, config)
                Timber.plant(tree)
                fileLoggingTree = tree
            } else if (currentTree.logDir != targetDir) {
                currentTree.shutdown()
                Timber.uproot(currentTree)
                val tree = FileLoggingTree(targetDir, config)
                Timber.plant(tree)
                fileLoggingTree = tree
            } else {
                currentTree.updateConfig(config)
            }
        } else {
            fileLoggingTree?.let { tree ->
                tree.shutdown()
                Timber.uproot(tree)
                fileLoggingTree = null
            }
        }
    }
}
