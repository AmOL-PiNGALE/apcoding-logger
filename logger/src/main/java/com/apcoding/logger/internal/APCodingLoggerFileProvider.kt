/*
 * Created by AmOL-PiNGALE on 02/12/26, 9:31 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.internal

import androidx.core.content.FileProvider

/**
 * Dedicated [FileProvider] subclass for APCoding Logger so its manifest declaration
 * and authority never collide with a host application's own [FileProvider].
 */
class APCodingLoggerFileProvider : FileProvider()
