/*
 * Created by AmOL-PiNGALE on 02/12/26, 9:31 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.internal

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.util.Locale

internal object LogSharing {

    private const val MIME_TYPE_ANY = "*" + "/" + "*"

    fun getFileProviderAuthority(context: Context): String = "${context.packageName}.apcodinglogger.fileprovider"

    fun resolveMimeType(file: File): String = when (file.extension.lowercase(Locale.US)) {
        "txt" -> "text/plain"
        "html", "htm" -> "text/html"
        "zip" -> "application/zip"
        else -> MIME_TYPE_ANY
    }

    fun isShareableFile(
        context: Context,
        file: File,
        directoryName: String = LogFileManager.DEFAULT_LOGS_DIR_NAME
    ): Boolean {
        if (!file.exists() || !file.isFile) return false
        val fileCanonical = runCatching { file.canonicalPath }.getOrNull() ?: return false
        val allowedRoots = listOf(
            LogFileManager.getLogDirectory(context, directoryName),
            LogFileManager.getExportsDirectory(context)
        ).mapNotNull { root ->
            runCatching { root.canonicalPath }.getOrNull()
        }
        return allowedRoots.any { rootPath ->
            fileCanonical.startsWith("$rootPath${File.separator}")
        }
    }

    fun getShareUri(context: Context, file: File): Uri = FileProvider.getUriForFile(
        context,
        getFileProviderAuthority(context),
        file
    )

    fun createSingleShareIntent(context: Context, uri: Uri, mimeType: String, chooserTitle: String): Intent {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, chooserTitle).apply {
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    fun createMultipleShareIntent(
        context: Context,
        uris: List<Uri>,
        mimeType: String = MIME_TYPE_ANY,
        chooserTitle: String
    ): Intent {
        val sendIntent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = mimeType
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, chooserTitle).apply {
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    fun shareLogFile(
        context: Context,
        file: File,
        directoryName: String = LogFileManager.DEFAULT_LOGS_DIR_NAME,
        chooserTitle: String = "Share ${file.name}"
    ): Boolean {
        if (!isShareableFile(context, file, directoryName)) return false
        val uri = getShareUri(context, file)
        val intent = createSingleShareIntent(
            context = context,
            uri = uri,
            mimeType = resolveMimeType(file),
            chooserTitle = chooserTitle
        )
        context.startActivity(intent)
        return true
    }

    fun shareAllLogFiles(
        context: Context,
        directoryName: String = LogFileManager.DEFAULT_LOGS_DIR_NAME,
        chooserTitle: String = "Share Log Files"
    ): Boolean {
        val files = LogFileManager.getLogFiles(context, directoryName)
        if (files.isEmpty()) return false

        if (files.size == 1) {
            return shareLogFile(context, files.first(), directoryName, chooserTitle)
        }

        val uris = files.map { getShareUri(context, it) }
        val mimeTypes = files.map { resolveMimeType(it) }.distinct()
        val combinedMime = if (mimeTypes.size == 1) mimeTypes.first() else MIME_TYPE_ANY

        val intent = createMultipleShareIntent(
            context = context,
            uris = uris,
            mimeType = combinedMime,
            chooserTitle = chooserTitle
        )
        context.startActivity(intent)
        return true
    }

    fun openLogFile(
        context: Context,
        file: File,
        directoryName: String = LogFileManager.DEFAULT_LOGS_DIR_NAME
    ): Boolean {
        if (!isShareableFile(context, file, directoryName)) return false
        val uri = getShareUri(context, file)
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, resolveMimeType(file))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        return try {
            context.startActivity(viewIntent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
