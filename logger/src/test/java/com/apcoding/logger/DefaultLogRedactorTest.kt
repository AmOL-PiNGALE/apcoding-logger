/*
 * Created by AmOL-PiNGALE on 01/12/26, 11:47 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger

import com.apcoding.logger.security.DefaultLogRedactor
import java.util.regex.Pattern
import org.junit.Assert.assertEquals
import org.junit.Test

class DefaultLogRedactorTest {

    private val redactor = DefaultLogRedactor()

    @Test
    fun `redact replaces bearer and basic tokens`() {
        val bearerInput = "Authorization: Bearer secret_jwt_token_xyz"
        assertEquals("Authorization: Bearer [REDACTED]", redactor.redact(bearerInput))

        val basicInput = "Authorization: Basic dXNlcjpwYXNz"
        assertEquals("Authorization: Basic [REDACTED]", redactor.redact(basicInput))
    }

    @Test
    fun `redact replaces url query access_token`() {
        val input = "GET https://api.example.com/v1/me?access_token=abc123.xyz&foo=bar"
        val expected = "GET https://api.example.com/v1/me?access_token=[REDACTED]&foo=bar"
        assertEquals(expected, redactor.redact(input))
    }

    @Test
    fun `redact replaces quoted password and api key in json`() {
        val input = """{"username": "john", "password": "mySecret123", "api_key": "sk_live_999"}"""
        val expected = """{"username": "john", "password": "[REDACTED]", "api_key": "[REDACTED]"}"""
        assertEquals(expected, redactor.redact(input))
    }

    @Test
    fun `redact replaces unquoted password and api key`() {
        val input = "login attempt password=mySecret123 x-api-key: sk_test_abc123"
        val expected = "login attempt password=[REDACTED] x-api-key: [REDACTED]"
        assertEquals(expected, redactor.redact(input))
    }

    @Test
    fun `redact replaces email addresses`() {
        val input = "User email is john.doe@example.com for login"
        val expected = "User email is [REDACTED] for login"
        assertEquals(expected, redactor.redact(input))
    }

    @Test
    fun `redact replaces credit card numbers in plain and formatted forms`() {
        assertEquals("Card: [REDACTED]", redactor.redact("Card: 4111111111111111"))
        assertEquals("Card: [REDACTED]", redactor.redact("Card: 4111-1111-1111-1111"))
        assertEquals("Card: [REDACTED]", redactor.redact("Card: 5500 0000 0000 0004"))
        assertEquals("Amex: [REDACTED]", redactor.redact("Amex: 378282246310005"))
    }

    @Test
    fun `redact replaces SSNs without false positives on generic numbers`() {
        assertEquals("SSN: [REDACTED]", redactor.redact("SSN: 123-45-6789"))
        assertEquals("ssn=[REDACTED]", redactor.redact("ssn=123456789"))
        assertEquals("orderId=123456789", redactor.redact("orderId=123456789"))
    }

    @Test
    fun `redact applies custom patterns`() {
        val customRedactor = DefaultLogRedactor(
            customPatterns = listOf(Pattern.compile("SECRET-[0-9]{4}"))
        )
        assertEquals("Code: [REDACTED]", customRedactor.redact("Code: SECRET-9876"))
    }

    @Test
    fun `redact returns unchanged text if empty or no sensitive data`() {
        assertEquals("", redactor.redact(""))
        val input = "Application started successfully"
        assertEquals(input, redactor.redact(input))
    }
}
