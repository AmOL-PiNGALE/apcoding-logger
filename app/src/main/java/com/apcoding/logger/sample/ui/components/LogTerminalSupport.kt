/*
 * Created by AmOL-PiNGALE on 01/12/26, 10:04 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.sample.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.apcoding.logger.api.LogFormat
import com.apcoding.logger.api.LogLevel
import com.apcoding.logger.sample.ui.theme.LevelDebug
import com.apcoding.logger.sample.ui.theme.LevelError
import com.apcoding.logger.sample.ui.theme.LevelInfo
import com.apcoding.logger.sample.ui.theme.LevelVerbose
import com.apcoding.logger.sample.ui.theme.LevelWarn
import com.apcoding.logger.sample.ui.theme.LevelWtf
import com.apcoding.logger.sample.ui.theme.TerminalDebug
import com.apcoding.logger.sample.ui.theme.TerminalError
import com.apcoding.logger.sample.ui.theme.TerminalInfo
import com.apcoding.logger.sample.ui.theme.TerminalVerbose
import com.apcoding.logger.sample.ui.theme.TerminalWarn
import com.apcoding.logger.sample.ui.theme.TerminalWtf
import java.util.Locale

private val DefaultTerminalTextColor = Color(0xFFCDD6F4)

private val HtmlRowRegex = Regex(
    """<tr class="lvl-(\w+)"><td class="ts">(.*?)</td><td class="lvl">(.*?)</td><td class="msg">(.*?)</td></tr>"""
)

private const val HTML_GROUP_LEVEL = 1
private const val HTML_GROUP_TIMESTAMP = 2
private const val HTML_GROUP_LEVEL_TAG = 3
private const val HTML_GROUP_MESSAGE = 4

private val TxtLevelTokenRegex = Regex("""\[(VERBOSE|DEBUG|INFO|WARN|ERROR|WTF)]|\[(WTF|V|D|I|W|E)/.+?]""")

data class ParsedLogLine(val id: Int, val text: String, val level: LogLevel?)

fun LogLevel.shortCode(): String = when (this) {
    LogLevel.VERBOSE -> "V"
    LogLevel.DEBUG -> "D"
    LogLevel.INFO -> "I"
    LogLevel.WARN -> "W"
    LogLevel.ERROR -> "E"
    LogLevel.ASSERT -> "WTF"
}

fun LogLevel.levelColor(): Color = when (this) {
    LogLevel.VERBOSE -> LevelVerbose
    LogLevel.DEBUG -> LevelDebug
    LogLevel.INFO -> LevelInfo
    LogLevel.WARN -> LevelWarn
    LogLevel.ERROR -> LevelError
    LogLevel.ASSERT -> LevelWtf
}

fun LogLevel.terminalColor(): Color = when (this) {
    LogLevel.VERBOSE -> TerminalVerbose
    LogLevel.DEBUG -> TerminalDebug
    LogLevel.INFO -> TerminalInfo
    LogLevel.WARN -> TerminalWarn
    LogLevel.ERROR -> TerminalError
    LogLevel.ASSERT -> TerminalWtf
}

@Composable
fun TerminalLogLineText(text: String, level: LogLevel?, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(
            fontFamily = FontFamily.Monospace,
            color = level?.terminalColor() ?: DefaultTerminalTextColor,
            fontSize = 11.sp,
            lineHeight = 16.sp
        ),
        modifier = modifier
    )
}

fun parseLogContent(content: String, format: LogFormat): List<ParsedLogLine> {
    if (content.isBlank()) return emptyList()

    if (format == LogFormat.HTML) {
        val htmlMatches = HtmlRowRegex.findAll(content).toList()
        if (htmlMatches.isNotEmpty()) {
            return htmlMatches.mapIndexed { index, match ->
                val levelClass = match.groupValues[HTML_GROUP_LEVEL].lowercase(Locale.US)
                val timestamp = unescapeHtml(match.groupValues[HTML_GROUP_TIMESTAMP])
                val levelAndTag = unescapeHtml(match.groupValues[HTML_GROUP_LEVEL_TAG])
                val message = unescapeHtml(match.groupValues[HTML_GROUP_MESSAGE])
                val level = when (levelClass) {
                    "verbose" -> LogLevel.VERBOSE
                    "debug" -> LogLevel.DEBUG
                    "info" -> LogLevel.INFO
                    "warn" -> LogLevel.WARN
                    "error" -> LogLevel.ERROR
                    "assert" -> LogLevel.ASSERT
                    else -> null
                }
                ParsedLogLine(
                    id = index,
                    text = "[$timestamp] [$levelAndTag] $message",
                    level = level
                )
            }
        }
    }

    return content.lineSequence()
        .filter { it.isNotEmpty() }
        .mapIndexed { index, line ->
            ParsedLogLine(
                id = index,
                text = line,
                level = detectTxtLogLevel(line)
            )
        }
        .toList()
}

private fun detectTxtLogLevel(line: String): LogLevel? {
    val match = TxtLevelTokenRegex.find(line) ?: return null
    val token = match.groupValues[1].ifEmpty { match.groupValues[2] }
    return when (token) {
        "V", "VERBOSE" -> LogLevel.VERBOSE
        "D", "DEBUG" -> LogLevel.DEBUG
        "I", "INFO" -> LogLevel.INFO
        "W", "WARN" -> LogLevel.WARN
        "E", "ERROR" -> LogLevel.ERROR
        "WTF" -> LogLevel.ASSERT
        else -> null
    }
}

private fun unescapeHtml(input: String): String = input
    .replace("&lt;", "<")
    .replace("&gt;", ">")
    .replace("&quot;", "\"")
    .replace("&#39;", "'")
    .replace("&amp;", "&")
