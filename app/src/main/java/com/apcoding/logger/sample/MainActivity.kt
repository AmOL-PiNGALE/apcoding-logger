/*
 * Created by AmOL-PiNGALE on 01/12/26, 8:30 pm
 *
 * Copyright (c) 2026 APCoding
 * All rights reserved.
 */

package com.apcoding.logger.sample

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.apcoding.logger.sample.ui.state.SampleUiEvent
import com.apcoding.logger.sample.ui.theme.APCodingLoggerTheme

enum class SampleScreen {
    MAIN,
    VIEW_LOGS
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            APCodingLoggerTheme {
                SampleAppNavigation(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SampleAppNavigation(viewModel: MainViewModel) {
    var currentScreen by rememberSaveable { mutableStateOf(SampleScreen.MAIN) }
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    BackHandler(enabled = currentScreen == SampleScreen.VIEW_LOGS) {
        currentScreen = SampleScreen.MAIN
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is SampleUiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                is SampleUiEvent.ShareFiles -> {
                    launchShareChooser(context, event)
                }
                is SampleUiEvent.CopyToClipboard -> {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText(event.label, event.text))
                }
            }
        }
    }

    when (currentScreen) {
        SampleScreen.MAIN -> {
            SampleAppScreen(
                state = uiState,
                snackbarHostState = snackbarHostState,
                onLogSample = viewModel::logSample,
                onGenerateAllLogs = viewModel::generateAllLogs,
                onClearConsole = viewModel::clearConsoleLogs,
                onCopyConsole = viewModel::copyConsoleLogs,
                onToggleLoggerEnabled = viewModel::toggleLoggerEnabled,
                onToggleFileLogging = viewModel::toggleFileLogging,
                onSelectLogFormat = viewModel::setLogFormat,
                onNavigateToViewLogs = {
                    viewModel.refreshLogFiles()
                    currentScreen = SampleScreen.VIEW_LOGS
                }
            )
        }
        SampleScreen.VIEW_LOGS -> {
            ViewLogFilesScreen(
                state = uiState,
                snackbarHostState = snackbarHostState,
                onBackClick = { currentScreen = SampleScreen.MAIN },
                onRefresh = viewModel::refreshLogFiles,
                onSelectSortOrder = viewModel::setSortOrder,
                onViewFile = viewModel::viewFile,
                onShareFile = viewModel::shareFile,
                onDeleteFile = viewModel::deleteFile,
                onShareAll = viewModel::shareAllFiles,
                onExportZip = viewModel::exportZip,
                onClearAll = viewModel::clearAllLogs,
                onDismissViewer = viewModel::dismissViewer,
                onCopyViewerContent = viewModel::copyViewerContent
            )
        }
    }
}

private fun launchShareChooser(
    context: Context,
    event: SampleUiEvent.ShareFiles
) {
    if (event.uris.isEmpty()) return

    val shareIntent = if (event.uris.size == 1) {
        Intent(Intent.ACTION_SEND).apply {
            type = event.mimeType
            putExtra(Intent.EXTRA_STREAM, event.uris.first())
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    } else {
        Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = event.mimeType
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(event.uris))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    context.startActivity(Intent.createChooser(shareIntent, event.chooserTitle))
}
