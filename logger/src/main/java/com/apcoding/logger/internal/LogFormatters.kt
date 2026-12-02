/*
 * Created by AmOL-PiNGALE on 01/12/26, 11:44 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.internal

import com.apcoding.logger.api.LogLevel
import com.apcoding.logger.security.LogRedactor
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Collections
import java.util.IdentityHashMap
import java.util.Locale

internal object LogFormatters {

    private const val DEFAULT_MAX_STACK_FRAMES = 5
    private const val CAUSE_MAX_STACK_FRAMES = 3
    private const val MAX_CAUSE_DEPTH = 3

    private val timestampFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)

    fun formatLine(
        priority: Int,
        tag: String?,
        message: String,
        throwable: Throwable?,
        redactor: LogRedactor? = null,
        timestamp: LocalDateTime = LocalDateTime.now()
    ): String {
        val formattedTimestamp = timestamp.format(timestampFormatter)
        val levelLabel = formatLevel(priority)
        val threadName = Thread.currentThread().name
        val safeTag = tag ?: "Global"

        val sb = StringBuilder()
        sb.append('[').append(formattedTimestamp).append("] ")
            .append('[').append(levelLabel).append("] ")
            .append('[').append(threadName).append("] ")
            .append('[').append(safeTag).append("]: ")
            .append(message)

        if (throwable != null && !message.contains(throwable::class.java.name)) {
            val shortTrace = formatShortThrowable(throwable, redactor)
            if (shortTrace.isNotEmpty()) {
                sb.append('\n').append(shortTrace)
            }
        }

        sb.append('\n')
        return sb.toString()
    }

    fun formatShortThrowable(
        throwable: Throwable,
        redactor: LogRedactor? = null,
        maxFrames: Int = DEFAULT_MAX_STACK_FRAMES
    ): String {
        val sb = StringBuilder()
        val visited = Collections.newSetFromMap(IdentityHashMap<Throwable, Boolean>())
        visited.add(throwable)

        appendThrowableSummary(sb, throwable, redactor, maxFrames, prefix = "")

        var cause = throwable.cause
        var depth = 0
        while (cause != null && depth < MAX_CAUSE_DEPTH && visited.add(cause)) {
            sb.append('\n')
            appendThrowableSummary(sb, cause, redactor, CAUSE_MAX_STACK_FRAMES, prefix = "Caused by: ")
            cause = cause.cause
            depth++
        }
        return sb.toString()
    }

    private fun appendThrowableSummary(
        sb: StringBuilder,
        throwable: Throwable,
        redactor: LogRedactor?,
        maxFrames: Int,
        prefix: String
    ) {
        val className = throwable::class.java.name
        val safeMessage = throwable.message?.let { redactor?.redact(it) ?: it }
        sb.append(prefix).append(className)
        if (!safeMessage.isNullOrBlank()) {
            sb.append(": ").append(safeMessage)
        }

        val frames = throwable.stackTrace
        val limit = minOf(frames.size, maxFrames)
        for (i in 0 until limit) {
            sb.append("\n\tat ").append(frames[i])
        }
        val remaining = frames.size - limit
        if (remaining > 0) {
            sb.append("\n\t... ").append(remaining).append(" more")
        }
    }

    private fun formatLevel(priority: Int): String = when (LogLevel.fromPriority(priority)) {
        LogLevel.VERBOSE -> "VERBOSE"
        LogLevel.DEBUG -> "DEBUG"
        LogLevel.INFO -> "INFO"
        LogLevel.WARN -> "WARN"
        LogLevel.ERROR -> "ERROR"
        LogLevel.ASSERT -> "WTF"
    }
}
