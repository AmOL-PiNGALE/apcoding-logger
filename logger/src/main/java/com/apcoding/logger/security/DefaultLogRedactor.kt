/*
 * Created by AmOL-PiNGALE on 01/12/26, 11:45 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.security

import java.util.regex.Pattern

/**
 * Default implementation of [LogRedactor] using regex patterns to redact
 * common sensitive tokens such as Bearer/Basic auth tokens, passwords, API keys,
 * emails, credit card numbers, and Social Security numbers (SSNs).
 *
 * @property customPatterns Optional user-supplied regex patterns whose full match
 * will be replaced with `[REDACTED]`.
 */
class DefaultLogRedactor(
    private val customPatterns: List<Pattern> = emptyList()
) : LogRedactor {

    private data class RedactionRule(
        val pattern: Pattern,
        val replacement: String
    )

    private val defaultRules = listOf(
        // Bearer / Basic authorization headers & URL/query auth tokens
        RedactionRule(
            pattern = Pattern.compile(
                "(?i)\\b(bearer\\s+|basic\\s+|(?:auth_token|access_token|refresh_token|id_token)\\s*[:=]\\s*)(?!\\[REDACTED])([A-Za-z0-9._~+/-]+=*)"
            ),
            replacement = "$1$REDACTED"
        ),
        // Quoted JSON / header / key-value secrets (passwords, API keys, tokens, SSNs)
        RedactionRule(
            pattern = Pattern.compile(
                "(?i)(\"?(?:password|passwd|pwd|pass|secret|api_key|apikey|api-key|x-api-key|client_secret|private_key|auth_token|access_token|refresh_token|id_token|ssn)\"?\\s*[:=]\\s*[\"'])(?!\\[REDACTED][\"'])([^\"']+)([\"'])"
            ),
            replacement = "$1$REDACTED$3"
        ),
        // Unquoted key=value or key: value secrets (query strings, headers, plain logs)
        RedactionRule(
            pattern = Pattern.compile(
                "(?i)\\b((?:password|passwd|pwd|pass|secret|api_key|apikey|api-key|x-api-key|client_secret|private_key|auth_token|access_token|refresh_token|id_token|ssn)\\s*[:=]\\s*)(?!\\[REDACTED])([^\\s,;\"'&\\]})]+)"
            ),
            replacement = "$1$REDACTED"
        ),
        // Social Security Numbers (AAA-GG-SSSS)
        RedactionRule(
            pattern = Pattern.compile(
                "\\b(?!000|666|9\\d{2})\\d{3}-(?!00)\\d{2}-(?!0000)\\d{4}\\b"
            ),
            replacement = REDACTED
        ),
        // Credit Card Numbers (Visa, MasterCard, Amex, Discover; unformatted or space/dash-grouped)
        RedactionRule(
            pattern = Pattern.compile(
                "\\b(?:(?:4[0-9]{3}|5[1-5][0-9]{2}|6(?:011|5[0-9]{2}))(?:[- ]?[0-9]{4}){3}|4[0-9]{12}|3[47][0-9]{2}[- ]?[0-9]{6}[- ]?[0-9]{5})\\b"
            ),
            replacement = REDACTED
        ),
        // Email addresses
        RedactionRule(
            pattern = Pattern.compile(
                "(?i)\\b[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}\\b"
            ),
            replacement = REDACTED
        )
    )

    override fun redact(message: String): String {
        if (message.isEmpty()) return message

        var redacted = message

        for (rule in defaultRules) {
            redacted = rule.pattern.matcher(redacted).replaceAll(rule.replacement)
        }

        for (pattern in customPatterns) {
            redacted = pattern.matcher(redacted).replaceAll(REDACTED)
        }

        return redacted
    }

    private companion object {
        const val REDACTED = "[REDACTED]"
    }
}
