package com.example

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import com.example.ui.AppScreen
import com.example.ui.CheckScreen
import com.example.ui.HomeScreen
import com.example.ui.RJToolUiState
import com.example.ui.RJToolViewModel
import com.example.ui.RJTopBar
import com.example.ui.SettingsScreen
import com.example.ui.ToolScreen
import com.example.ui.theme.RJToolTheme
import com.example.utils.StorageHelper

class MainActivity : ComponentActivity() {
    private val viewModel: RJToolViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appContext = applicationContext
        if (!Python.isStarted()) {
            Python.start(AndroidPlatform(applicationContext))
        }
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            RJToolTheme(isRtl = state.strings.isRtl) {
                RJToolApp(
                    state = state,
                    viewModel = viewModel,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshStorageStatus()
    }

    companion object {
        lateinit var appContext: Context
            private set
    }
}

@Composable
private fun RJToolApp(
    state: RJToolUiState,
    viewModel: RJToolViewModel,
) {
    val context = LocalContext.current
    val version = stringResource(id = R.string.app_version)

    val legacyPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        viewModel.refreshStorageStatus()
    }

    val requestStorage: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val launched = StorageHelper.launchStorageSettings(context)
            if (launched.isFailure) {
                viewModel.reportStorageSettingsError(state.strings.settingsUnavailable)
            }
        } else {
            legacyPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                ),
            )
        }
    }

    BackHandler(
        enabled = state.screen == AppScreen.SETTINGS ||
            state.screen == AppScreen.TOOL ||
            state.inspectedModuleName != null ||
            state.showFilePicker,
    ) {
        viewModel.navigateBack()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
        ) {
            RJTopBar(
                version = version,
                subtitle = state.strings.appSubtitle,
                showSettingsButton = state.screen != AppScreen.CHECK,
                settingsContentDescription = state.strings.settingsTitle,
                onSettingsClick = viewModel::openSettings,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter,
            ) {
                AnimatedContent(
                    targetState = state.screen,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                    },
                    label = "screen_transition",
                    modifier = Modifier.widthIn(max = 760.dp),
                ) { screen ->
                    when (screen) {
                        AppScreen.CHECK -> CheckScreen(
                            state = state,
                            onRecheck = viewModel::runSelfCheck,
                            onEnterToolkit = viewModel::enterHome,
                            onInspectModule = viewModel::inspectCoreModule,
                            onDismissPreview = viewModel::closeCorePreview,
                        )
                        AppScreen.HOME -> HomeScreen(
                            state = state,
                            onGrantStorage = requestStorage,
                            onToolSelected = viewModel::openTool,
                        )
                        AppScreen.SETTINGS -> SettingsScreen(
                            state = state,
                            onLanguageSelected = viewModel::setLanguage,
                            onSortOrderSelected = viewModel::setLuaSortOrder,
                            onTolerantChanged = viewModel::setLuaDecompileTolerant,
                            onBackToTools = viewModel::enterHome,
                        )
                        AppScreen.TOOL -> ToolScreen(
                            state = state,
                            onBack = viewModel::enterHome,
                            onChooseFiles = viewModel::openFilePicker,
                            onDismissPicker = viewModel::dismissFilePicker,
                            onConfirmFiles = viewModel::confirmSelectedFiles,
                            onPakLuaOnlyChanged = viewModel::setPakLuaOnly,
                            onPakDecompileChanged = viewModel::setPakDecompileLua,
                            onPakCustomEnabledChanged = viewModel::setPakCustomEnabled,
                            onPakCustomModeChanged = viewModel::setPakCustomMode,
                            onUpdateCompileOptions = viewModel::updateCompileOptions,
                            onRunTool = viewModel::runActiveTool,
                            onCancelTask = viewModel::cancelActiveTask,
                            onClearLog = viewModel::clearLog,
                        )
                    }
                }
            }
        }
    }
}
