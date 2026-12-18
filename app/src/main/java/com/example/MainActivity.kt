package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.LauncherOverlay
import com.example.physics.SpringPhysics
import com.example.ui.components.AnimationManagerSheet
import com.example.ui.components.AppContextMenuDialog
import com.example.ui.components.AppDrawerOverlay
import com.example.ui.components.AppLaunchTransitionOverlay
import com.example.ui.components.ControlCenterOverlay
import com.example.ui.components.HomeScreenLayer
import com.example.ui.components.LauncherSettingsSheet
import com.example.ui.components.RecentsCarouselOverlay
import com.example.ui.components.ThreeButtonNavBar
import com.example.ui.theme.HaseebLauncherTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.liquidGlassSurface
import com.example.viewmodel.LauncherViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            HaseebLauncherTheme(themePreset = uiState.themePreset) {
                HaseebLauncherRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            viewModel.onHomeButtonPressed()
        } else {
            viewModel.onReturnToLauncher()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSystemStatus()
        viewModel.onReturnToLauncher()
    }
}

@Composable
private fun HaseebLauncherRoot(viewModel: LauncherViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val launcherSwitcherLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshSystemStatus()
    }

    BackHandler(
        enabled = uiState.activeOverlay != LauncherOverlay.NONE ||
            uiState.selectedAppForMenu != null ||
            uiState.currentPage != 0
    ) {
        viewModel.onBackButtonPressed()
    }

    LaunchedEffect(uiState.statusMessage) {
        if (uiState.statusMessage != null) {
            delay(2200L)
            viewModel.clearStatus()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Base Home Screen Layer (Wallpaper + Clock + Home Grid + Dock)
        HomeScreenLayer(
            uiState = uiState,
            onPageChanged = viewModel::setCurrentPage,
            onOpenOverlay = viewModel::setOverlay,
            onLaunchApp = { app, bounds, view -> viewModel.launchApp(app, bounds, view) },
            onLongPressApp = viewModel::openAppMenu
        )

        // Overlay 1: App Drawer
        AnimatedVisibility(
            visible = uiState.activeOverlay == LauncherOverlay.APP_DRAWER,
            enter = fadeIn(SpringPhysics.motionSpring(uiState.animationConfig)),
            exit = fadeOut(SpringPhysics.motionSpring(uiState.animationConfig))
        ) {
            AppDrawerOverlay(
                allApps = uiState.allApps,
                recentApps = uiState.recentApps,
                searchQuery = uiState.searchQuery,
                selectedCategory = uiState.selectedCategory,
                gridColumns = uiState.gridColumns,
                animationConfig = uiState.animationConfig,
                threeButtonNavEnabled = uiState.threeButtonNavEnabled,
                onSearchQueryChange = viewModel::updateSearchQuery,
                onSelectCategory = viewModel::selectCategory,
                onLaunchApp = { app, bounds, view -> viewModel.launchApp(app, bounds, view) },
                onLongPressApp = viewModel::openAppMenu,
                onDismiss = { viewModel.setOverlay(LauncherOverlay.NONE) }
            )
        }

        // Overlay 2: iPhone-Style Liquid Glass Control Center
        AnimatedVisibility(
            visible = uiState.activeOverlay == LauncherOverlay.CONTROL_CENTER,
            enter = fadeIn(SpringPhysics.motionSpring(uiState.animationConfig)),
            exit = fadeOut(SpringPhysics.motionSpring(uiState.animationConfig))
        ) {
            ControlCenterOverlay(
                state = uiState.controlCenter,
                animationConfig = uiState.animationConfig,
                isDefaultLauncher = uiState.isDefaultLauncher,
                themeTitle = uiState.themePreset.title,
                onWifiClick = { viewModel.systemRepo.openWifiPanel() },
                onCellularClick = { viewModel.systemRepo.openInternetPanel() },
                onBluetoothClick = { viewModel.systemRepo.openBluetoothSettings() },
                onAirplaneClick = { viewModel.systemRepo.openAirplaneSettings() },
                onFlashlightClick = viewModel::toggleFlashlight,
                onRingerClick = viewModel::cycleRingerMode,
                onDisplayClick = { viewModel.systemRepo.openDisplaySettings() },
                onFocusClick = viewModel::toggleFocusMode,
                onBrightnessChange = viewModel::updateBrightness,
                onVolumeChange = viewModel::updateVolume,
                onMediaPlayPause = viewModel::toggleMediaPlayPause,
                onMediaNext = viewModel::mediaNext,
                onMediaPrevious = viewModel::mediaPrevious,
                onCameraClick = { viewModel.systemRepo.openCamera() },
                onCalculatorClick = { viewModel.systemRepo.openCalculator() },
                onOpenAnimationManager = { viewModel.setOverlay(LauncherOverlay.ANIMATION_MANAGER) },
                onOpenLauncherSwitcher = { viewModel.setOverlay(LauncherOverlay.LAUNCHER_SETTINGS) },
                onDismiss = { viewModel.setOverlay(LauncherOverlay.NONE) }
            )
        }

        // Overlay 3: Animation Manager (Real Spring Physics Tuning)
        AnimatedVisibility(
            visible = uiState.activeOverlay == LauncherOverlay.ANIMATION_MANAGER,
            enter = fadeIn(SpringPhysics.motionSpring(uiState.animationConfig)),
            exit = fadeOut(SpringPhysics.motionSpring(uiState.animationConfig))
        ) {
            AnimationManagerSheet(
                config = uiState.animationConfig,
                threeButtonNavEnabled = uiState.threeButtonNavEnabled,
                onSelectPreset = viewModel::applyAnimationPreset,
                onUpdateConfig = viewModel::updateAnimationConfig,
                onDismiss = { viewModel.setOverlay(LauncherOverlay.NONE) }
            )
        }

        // Overlay 4: Launcher Settings, Switcher, Themes & 3-Button Toggle
        AnimatedVisibility(
            visible = uiState.activeOverlay == LauncherOverlay.LAUNCHER_SETTINGS,
            enter = fadeIn(SpringPhysics.motionSpring(uiState.animationConfig)),
            exit = fadeOut(SpringPhysics.motionSpring(uiState.animationConfig))
        ) {
            LauncherSettingsSheet(
                isDefaultLauncher = uiState.isDefaultLauncher,
                currentDefaultLauncherName = uiState.currentDefaultLauncherName,
                availableLaunchers = uiState.availableLaunchers,
                threeButtonNavEnabled = uiState.threeButtonNavEnabled,
                swapBackAndRecents = uiState.swapBackAndRecents,
                gridColumns = uiState.gridColumns,
                themePreset = uiState.themePreset,
                wallpaperChoice = uiState.wallpaperChoice,
                animationConfig = uiState.animationConfig,
                onSwitchLauncherClick = {
                    runCatching {
                        launcherSwitcherLauncher.launch(viewModel.createSwitchLauncherIntent())
                    }.onFailure {
                        viewModel.systemRepo.openSystemSettings()
                    }
                },
                onSelectInstalledLauncher = viewModel::switchToInstalledLauncher,
                onToggleThreeButtonNav = viewModel::toggleThreeButtonNav,
                onToggleSwapBackAndRecents = viewModel::toggleSwapBackAndRecents,
                onGridColumnsChange = viewModel::setGridColumns,
                onSelectThemePreset = viewModel::selectThemePreset,
                onSelectWallpaper = viewModel::selectWallpaper,
                onOpenAnimationManager = { viewModel.setOverlay(LauncherOverlay.ANIMATION_MANAGER) },
                onDismiss = { viewModel.setOverlay(LauncherOverlay.NONE) }
            )
        }

        // Overlay 5: Recents App Switcher Carousel (from 3-Button Recents key)
        AnimatedVisibility(
            visible = uiState.activeOverlay == LauncherOverlay.RECENTS,
            enter = fadeIn(SpringPhysics.motionSpring(uiState.animationConfig)),
            exit = fadeOut(SpringPhysics.motionSpring(uiState.animationConfig))
        ) {
            RecentsCarouselOverlay(
                recentApps = uiState.recentApps,
                animationConfig = uiState.animationConfig,
                threeButtonNavEnabled = uiState.threeButtonNavEnabled,
                onLaunchApp = { app, bounds, view -> viewModel.launchApp(app, bounds, view) },
                onRemoveRecent = viewModel::removeFromRecents,
                onClearAll = viewModel::clearAllRecents,
                onDismiss = { viewModel.setOverlay(LauncherOverlay.NONE) }
            )
        }

        // Persistent Liquid Glass 3-Button Navigation Bar (Toggleable ON/OFF in Settings)
        ThreeButtonNavBar(
            visible = uiState.threeButtonNavEnabled,
            swapBackAndRecents = uiState.swapBackAndRecents,
            animationConfig = uiState.animationConfig,
            onBackClick = {
                if (!viewModel.onBackButtonPressed()) {
                    viewModel.showStatus("At Home screen")
                }
            },
            onHomeClick = viewModel::onHomeButtonPressed,
            onRecentsClick = {
                val target = if (uiState.activeOverlay == LauncherOverlay.RECENTS) {
                    LauncherOverlay.NONE
                } else {
                    LauncherOverlay.RECENTS
                }
                viewModel.setOverlay(target)
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        // Real Physical App Open & Close Morph Overlay
        val transition = uiState.appTransition
        if (transition != null) {
            AppLaunchTransitionOverlay(
                transition = transition,
                animationConfig = uiState.animationConfig,
                onCloseAnimationComplete = viewModel::clearAppTransition
            )
        }

        // Long-press App Context Menu
        val selectedApp = uiState.selectedAppForMenu
        if (selectedApp != null) {
            AppContextMenuDialog(
                app = selectedApp,
                isPinnedHome = uiState.homeApps.any { it.packageName == selectedApp.packageName },
                isPinnedDock = uiState.dockApps.any { it.packageName == selectedApp.packageName },
                onDismiss = viewModel::dismissAppMenu,
                onToggleHome = { viewModel.togglePinToHome(selectedApp) },
                onToggleDock = { viewModel.togglePinToDock(selectedApp) },
                onOpenAppInfo = { viewModel.systemRepo.openAppInfo(selectedApp.packageName) }
            )
        }

        // Floating Liquid Glass Status Pill
        AnimatedVisibility(
            visible = uiState.statusMessage != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 54.dp)
        ) {
            Box(
                modifier = Modifier
                    .liquidGlassSurface(shape = CircleShape, fillAlpha = 0.65f)
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = uiState.statusMessage.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )
            }
        }
    }
}
