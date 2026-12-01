/*
 * Created by AmOL-PiNGALE on 01/12/26, 8:30 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.apcoding.logger.sample.ui.theme.APCodingLoggerTheme

enum class SampleScreen {
    MAIN,
    VIEW_LOGS
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            APCodingLoggerTheme {
                SampleAppNavigation(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SampleAppNavigation(viewModel: MainViewModel) {
    var currentScreen by remember { mutableStateOf(SampleScreen.MAIN) }
    val uiState by viewModel.uiState.collectAsState()

    when (currentScreen) {
        SampleScreen.MAIN -> {
            SampleAppScreen(
                state = uiState,
                viewModel = viewModel,
                onNavigateToViewLogs = { currentScreen = SampleScreen.VIEW_LOGS }
            )
        }
        SampleScreen.VIEW_LOGS -> {
            ViewLogFilesScreen(
                state = uiState,
                viewModel = viewModel,
                onBackClick = { currentScreen = SampleScreen.MAIN }
            )
        }
    }
}
