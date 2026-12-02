/*
 * Created by AmOL-PiNGALE on 01/12/26, 11:44 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.internal

import com.apcoding.logger.api.LogFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

internal object LogFileNameGenerator {

    private val dateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd_MMM_yyyy", Locale.US)

    fun generateFileName(
        prefix: String,
        format: LogFormat,
        date: LocalDate = LocalDate.now(),
        index: Int = 0
    ): String {
        val datePart = date.format(dateFormatter)
        val ext = format.fileExtension
        return if (index == 0) {
            "${prefix}_${datePart}.$ext"
        } else {
            "${prefix}_${datePart}_$index.$ext"
        }
    }

    fun extractIndex(
        fileName: String,
        prefix: String,
        format: LogFormat,
        date: LocalDate = LocalDate.now()
    ): Int? {
        val datePart = date.format(dateFormatter)
        val ext = format.fileExtension
        val base = "${prefix}_${datePart}"

        if (fileName == "$base.$ext") return 0

        val indexedPrefix = "${base}_"
        val indexedSuffix = ".$ext"
        if (fileName.startsWith(indexedPrefix) && fileName.endsWith(indexedSuffix)) {
            val indexPart = fileName.removePrefix(indexedPrefix).removeSuffix(indexedSuffix)
            return indexPart.toIntOrNull()?.takeIf { it > 0 }
        }

        return null
    }
}
