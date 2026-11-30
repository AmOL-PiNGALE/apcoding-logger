/*
 * Created by AmOL-PiNGALE on 29/11/26
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.security

/**
 * Interface for redacting sensitive content (credentials, tokens, keys) from log messages.
 */
fun interface LogRedactor {
    fun redact(message: String): String
}
