/*
 * Created by AmOL-PiNGALE on 04/12/26, 7:49 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.internal

import com.apcoding.logger.api.LogLevel
import com.apcoding.logger.security.LogRedactor
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

internal object HtmlLogFormatter {

    const val ENTRIES_START_MARKER = HtmlReportTemplate.ENTRIES_START_MARKER
    const val FOOTER_HTML = HtmlReportTemplate.FOOTER_HTML

    private val timeOnlyFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("HH:mm:ss.SSS", Locale.US)

    private val fullTimestampFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)

    fun buildDocumentHeader(title: String = "APCodingLogger", subtitle: String = "View Logs"): String {
        val safeTitle = escapeHtml(title)
        val safeSubtitle = escapeHtml(subtitle)
        return buildString {
            appendLine("<!DOCTYPE html>")
            appendLine("<html lang=\"en\" data-theme=\"light\">")
            appendLine("<head>")
            appendLine("  <meta charset=\"UTF-8\">")
            appendLine("  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">")
            appendLine("  <title>$safeTitle</title>")
            appendLine("  <style>")
            appendLine(HtmlReportTemplate.STYLESHEET)
            appendLine("  </style>")
            appendLine("</head>")
            appendLine("<body>")
            appendLine("  <main class=\"card\">")
            appendLine(HtmlReportTemplate.buildReportHeader(safeTitle, safeSubtitle))
            appendLine(HtmlReportTemplate.TOOLBAR_HTML)
            appendLine("    <div class=\"log-list\" id=\"log-list\">")
            appendLine(HtmlReportTemplate.COLUMNS_HEADER_HTML)
            appendLine("      <div class=\"empty-state\" id=\"empty-state\">No matching logs found.</div>")
            appendLine(ENTRIES_START_MARKER)
        }
    }

    fun formatEntry(
        priority: Int,
        tag: String?,
        message: String,
        throwable: Throwable?,
        redactor: LogRedactor? = null,
        timestamp: LocalDateTime = LocalDateTime.now()
    ): String {
        val level = levelBadge(LogLevel.fromPriority(priority))
        val shortTime = escapeHtml(timestamp.format(timeOnlyFormatter))
        val fullTime = escapeHtml(timestamp.format(fullTimestampFormatter))
        val safeTag = escapeHtml(tag ?: "Global")
        val safeThread = escapeHtml(Thread.currentThread().name)
        val (displayMessage, traceText) = extractMessageAndTrace(message, throwable, redactor)

        return buildString {
            append("<div class=\"row\" data-l=\"$level\">")
            append("<span class=\"badge\">$level</span>")
            append("<time class=\"ts\" title=\"$fullTime\">$shortTime</time>")
            append("<span class=\"tag\">$safeTag</span>")
            append("<span class=\"thread\">$safeThread</span>")
            append("<div class=\"msg\">")
            if (displayMessage.isNotEmpty()) {
                append("<div class=\"txt\">${escapeHtml(displayMessage)}</div>")
            }
            if (traceText.isNotEmpty()) {
                append("<pre class=\"trace\">${escapeHtml(traceText)}</pre>")
            }
            append("</div></div>\n")
        }
    }

    private fun extractMessageAndTrace(
        message: String,
        throwable: Throwable?,
        redactor: LogRedactor?
    ): Pair<String, String> {
        if (throwable != null) {
            val shortTrace = LogFormatters.formatShortThrowable(throwable, redactor)
            val className = throwable::class.java.name
            val markerIndex = message.indexOf(className)
            val cleanMessage = if (markerIndex >= 0) {
                message.substring(0, markerIndex).trimEnd()
            } else {
                message
            }
            return cleanMessage to shortTrace
        }

        val lines = message.split('\n')
        val stackLineIndex = lines.indexOfFirst { line ->
            line.startsWith("\tat ") || line.startsWith("    at ") || line.startsWith("\t... ")
        }
        if (stackLineIndex <= 0) {
            return message to ""
        }

        val candidateHeader = lines[stackLineIndex - 1]
        val hasExceptionHeader = candidateHeader.isNotBlank() &&
            !candidateHeader.startsWith(" ") &&
            !candidateHeader.startsWith("\t") &&
            candidateHeader.substringBefore(':').contains('.')
        val traceStartIndex = if (hasExceptionHeader) stackLineIndex - 1 else stackLineIndex

        val cleanMessage = lines.subList(0, traceStartIndex).joinToString("\n").trimEnd()
        val embeddedTrace = lines.subList(traceStartIndex, lines.size).joinToString("\n")
        return cleanMessage to embeddedTrace
    }

    private fun levelBadge(level: LogLevel): String = when (level) {
        LogLevel.VERBOSE -> "V"
        LogLevel.DEBUG -> "D"
        LogLevel.INFO -> "I"
        LogLevel.WARN -> "W"
        LogLevel.ERROR -> "E"
        LogLevel.ASSERT -> "WTF"
    }

    private fun escapeHtml(input: String): String = buildString(input.length) {
        for (ch in input) {
            when (ch) {
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '&' -> append("&amp;")
                '"' -> append("&quot;")
                '\'' -> append("&#39;")
                else -> append(ch)
            }
        }
    }
}
