package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AppDestination
import com.example.ui.PowerMenuViewModel
import com.example.ui.components.BackgroundLayer
import com.example.ui.screens.PowerMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.PowerMenuTheme

class MainActivity : ComponentActivity() {

    private val viewModel: PowerMenuViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            PowerMenuTheme(settings = uiState.settings) {
                PowerMenuApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun PowerMenuApp(viewModel: PowerMenuViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Shared full-bleed background stays smoothly mounted across PowerMenu and Settings.
        BackgroundLayer(settings = uiState.settings)

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            },
        ) { innerPadding ->
            AnimatedContent(
                targetState = uiState.currentDestination,
                transitionSpec = {
                    if (targetState == AppDestination.SETTINGS) {
                        (slideInHorizontally { it / 5 } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 5 } + fadeOut())
                    } else {
                        (slideInHorizontally { -it / 5 } + fadeIn()) togetherWith
                            (slideOutHorizontally { it / 5 } + fadeOut())
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                label = "screen_transition",
            ) { destination ->
                when (destination) {
                    AppDestination.POWER_MENU -> PowerMenuScreen(
                        uiState = uiState,
                        onActionClick = viewModel::onActionSelected,
                        onConfirmAction = viewModel::confirmAndExecutePending,
                        onDismissConfirm = viewModel::dismissConfirmDialog,
                        onOpenSettings = { viewModel.navigateTo(AppDestination.SETTINGS) },
                        onRefreshRoot = { viewModel.refreshRootStatus(announce = true) },
                    )

                    AppDestination.SETTINGS -> SettingsScreen(
                        uiState = uiState,
                        onBack = { viewModel.navigateTo(AppDestination.POWER_MENU) },
                        onBaseThemeChange = viewModel::setBaseTheme,
                        onAccentColorChange = viewModel::setAccentColor,
                        onBackgroundPresetChange = viewModel::setBackgroundPreset,
                        onPickCustomBackground = viewModel::importCustomBackground,
                        onRemoveCustomBackground = viewModel::removeCustomBackground,
                        onCardOpacityChange = viewModel::setCardOpacity,
                        onBgDimAlphaChange = viewModel::setBgDimAlpha,
                        onActionVisibleChange = viewModel::setActionVisible,
                        onShowAllActions = viewModel::showAllActions,
                        onApplyMinimalActions = viewModel::applyMinimalActions,
                        onConfirmBeforeActionChange = viewModel::setConfirmBeforeAction,
                        onShowCommandPreviewChange = viewModel::setShowCommandPreview,
                        onShowClockHeaderChange = viewModel::setShowClockHeader,
                        onRefreshRoot = { viewModel.refreshRootStatus(announce = true) },
                        onRequestReset = viewModel::requestResetDialog,
                        onConfirmReset = viewModel::confirmResetDefaults,
                        onDismissReset = viewModel::dismissResetDialog,
                    )
                }
            }
        }
    }
}
