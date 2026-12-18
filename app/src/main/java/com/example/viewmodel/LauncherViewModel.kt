package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.view.KeyEvent
import android.view.View
import android.view.Window
import androidx.compose.ui.geometry.Rect
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LauncherPreferences
import com.example.data.StoredLauncherPrefs
import com.example.data.SystemControlRepository
import com.example.model.AnimationConfig
import com.example.model.AnimationPreset
import com.example.model.AppCategory
import com.example.model.AppItem
import com.example.model.AppLaunchTransition
import com.example.model.LauncherOverlay
import com.example.model.LauncherThemePreset
import com.example.model.LauncherUiState
import com.example.model.WallpaperChoice
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = LauncherPreferences(application)
    val systemRepo = SystemControlRepository(application)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private var latestStoredPrefs = StoredLauncherPrefs()

    init {
        observePreferences()
        refreshInstalledApps()
        refreshSystemStatus()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            prefs.prefsFlow.collectLatest { stored ->
                latestStoredPrefs = stored
                _uiState.update { state ->
                    val resolved = resolveAppCollections(state.allApps, stored)
                    state.copy(
                        threeButtonNavEnabled = stored.threeButtonNavEnabled,
                        swapBackAndRecents = stored.swapBackAndRecents,
                        gridColumns = stored.gridColumns,
                        themePreset = stored.themePreset,
                        wallpaperChoice = stored.wallpaperChoice,
                        customWallpaperUri = stored.customWallpaperUri,
                        animationConfig = stored.animationConfig,
                        homeApps = resolved.home,
                        dockApps = resolved.dock,
                        recentApps = resolved.recent
                    )
                }
            }
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            val apps = systemRepo.loadInstalledApps()
            val launchers = systemRepo.loadAvailableLaunchers()
            val (isDefault, defaultName) = systemRepo.getDefaultLauncherInfo()

            if (!latestStoredPrefs.hasInitializedDefaults && apps.isNotEmpty()) {
                val defaultDock = pickSmartDockApps(apps).map { it.packageName }
                val remaining = apps.filterNot { it.packageName in defaultDock }
                val defaultHome = remaining.take(12).map { it.packageName }
                prefs.saveHomeAndDock(defaultHome, defaultDock)
            }

            _uiState.update { state ->
                val resolved = resolveAppCollections(apps, latestStoredPrefs)
                state.copy(
                    isLoadingApps = false,
                    allApps = apps,
                    homeApps = resolved.home,
                    dockApps = resolved.dock,
                    recentApps = resolved.recent,
                    availableLaunchers = launchers,
                    isDefaultLauncher = isDefault,
                    currentDefaultLauncherName = defaultName
                )
            }
        }
    }

    fun refreshSystemStatus() {
        val (isDefault, defaultName) = systemRepo.getDefaultLauncherInfo()
        val cc = systemRepo.readControlCenterState(_uiState.value.controlCenter.brightness)
        _uiState.update {
            it.copy(
                isDefaultLauncher = isDefault,
                currentDefaultLauncherName = defaultName,
                controlCenter = cc
            )
        }
    }

    private data class ResolvedCollections(
        val home: List<AppItem>,
        val dock: List<AppItem>,
        val recent: List<AppItem>
    )

    private fun resolveAppCollections(
        allApps: List<AppItem>,
        stored: StoredLauncherPrefs
    ): ResolvedCollections {
        if (allApps.isEmpty()) return ResolvedCollections(emptyList(), emptyList(), emptyList())
        val map = allApps.associateBy { it.packageName }

        val dock = if (stored.hasInitializedDefaults) {
            stored.dockPackages.mapNotNull { map[it] }.take(5)
        } else {
            pickSmartDockApps(allApps)
        }

        val home = if (stored.hasInitializedDefaults) {
            stored.homePackages.mapNotNull { map[it] }
        } else {
            val dockPkgs = dock.map { it.packageName }.toSet()
            allApps.filterNot { it.packageName in dockPkgs }.take(12)
        }

        val recent = stored.recentPackages.mapNotNull { map[it] }
        return ResolvedCollections(home, dock, recent)
    }

    private fun pickSmartDockApps(apps: List<AppItem>): List<AppItem> {
        val keywords = listOf("dialer", "phone", "messaging", "sms", "chrome", "browser", "camera", "settings")
        val picked = mutableListOf<AppItem>()
        for (kw in keywords) {
            val match = apps.firstOrNull { app ->
                app !in picked && (app.packageName.contains(kw, true) || app.label.contains(kw, true))
            }
            if (match != null) picked.add(match)
            if (picked.size == 4) break
        }
        if (picked.size < 4) {
            for (app in apps) {
                if (app !in picked) picked.add(app)
                if (picked.size == 4) break
            }
        }
        return picked
    }

    /**
     * Launches an app with a physical icon-to-window morph animation before firing
     * the OS Activity transition, and keeps transition state so returning triggers
     * the matching close-back-into-icon animation.
     */
    fun launchApp(app: AppItem, originBounds: Rect, sourceView: View? = null) {
        val speed = _uiState.value.animationConfig.appOpenCloseSpeed.coerceIn(0.5f, 1.6f)
        val preLaunchDelayMs = (165f / speed).toLong().coerceIn(90L, 260L)

        _uiState.update {
            it.copy(
                appTransition = AppLaunchTransition(
                    app = app,
                    originBounds = originBounds,
                    isOpening = true
                )
            )
        }

        viewModelScope.launch {
            delay(preLaunchDelayMs)
            val launched = systemRepo.launchApp(app, sourceView)
            if (launched) {
                val updated = (listOf(app.packageName) + latestStoredPrefs.recentPackages)
                    .distinct()
                    .take(12)
                prefs.saveRecentPackages(updated)
                setOverlay(LauncherOverlay.NONE)
            } else {
                _uiState.update { it.copy(appTransition = null) }
                showStatus("Unable to open ${app.label}")
            }
        }
    }

    /**
     * Plays the closing spring shrink animation when the user returns to Haseeb Launcher.
     */
    fun onReturnToLauncher() {
        val active = _uiState.value.appTransition ?: return
        if (active.isOpening) {
            _uiState.update {
                it.copy(appTransition = active.copy(isOpening = false))
            }
        }
    }

    fun clearAppTransition() {
        val closedPkg = _uiState.value.appTransition?.app?.packageName
        _uiState.update {
            it.copy(
                appTransition = null,
                lastClosedPackageName = closedPkg,
                lastClosedToken = System.nanoTime()
            )
        }
    }

    fun setOverlay(overlay: LauncherOverlay) {
        if (overlay == LauncherOverlay.CONTROL_CENTER || overlay == LauncherOverlay.LAUNCHER_SETTINGS) {
            refreshSystemStatus()
        }
        _uiState.update {
            it.copy(
                activeOverlay = overlay,
                selectedAppForMenu = null,
                searchQuery = if (overlay != LauncherOverlay.APP_DRAWER) "" else it.searchQuery
            )
        }
    }

    fun onHomeButtonPressed() {
        onReturnToLauncher()
        _uiState.update {
            it.copy(
                activeOverlay = LauncherOverlay.NONE,
                currentPage = 0,
                selectedAppForMenu = null,
                searchQuery = ""
            )
        }
    }

    fun onBackButtonPressed(): Boolean {
        val current = _uiState.value
        return when {
            current.selectedAppForMenu != null -> {
                _uiState.update { it.copy(selectedAppForMenu = null) }
                true
            }
            current.activeOverlay != LauncherOverlay.NONE -> {
                setOverlay(LauncherOverlay.NONE)
                true
            }
            current.currentPage != 0 -> {
                _uiState.update { it.copy(currentPage = 0) }
                true
            }
            else -> false
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: AppCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun setCurrentPage(page: Int) {
        _uiState.update { it.copy(currentPage = page) }
    }

    // 3-Button Navigation Switch (located in Settings & Control Center)
    fun toggleThreeButtonNav(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setThreeButtonNavEnabled(enabled)
        }
    }

    fun toggleSwapBackAndRecents(swap: Boolean) {
        viewModelScope.launch {
            prefs.setSwapBackAndRecents(swap)
        }
    }

    fun setGridColumns(columns: Int) {
        viewModelScope.launch {
            prefs.setGridColumns(columns)
        }
    }

    // Themes
    fun selectThemePreset(theme: LauncherThemePreset) {
        viewModelScope.launch {
            prefs.saveThemePreset(theme)
        }
    }

    // Animation Manager Controls
    fun applyAnimationPreset(preset: AnimationPreset) {
        viewModelScope.launch {
            prefs.saveAnimationConfig(preset.config)
        }
    }

    fun updateAnimationConfig(transform: (AnimationConfig) -> AnimationConfig) {
        val updated = transform(_uiState.value.animationConfig).copy(presetId = "custom")
        _uiState.update { it.copy(animationConfig = updated) }
        viewModelScope.launch {
            prefs.saveAnimationConfig(updated)
        }
    }

    // Wallpaper Controls
    fun selectWallpaper(choice: WallpaperChoice, customUri: String? = null) {
        viewModelScope.launch {
            prefs.saveWallpaper(choice, customUri)
        }
    }

    // Pin / Unpin Management
    fun openAppMenu(app: AppItem) {
        _uiState.update { it.copy(selectedAppForMenu = app) }
    }

    fun dismissAppMenu() {
        _uiState.update { it.copy(selectedAppForMenu = null) }
    }

    fun togglePinToHome(app: AppItem) {
        viewModelScope.launch {
            val currentHome = latestStoredPrefs.homePackages.toMutableList()
            if (app.packageName in currentHome) {
                currentHome.remove(app.packageName)
                showStatus("Removed ${app.label} from Home")
            } else {
                currentHome.add(app.packageName)
                showStatus("Pinned ${app.label} to Home")
            }
            prefs.saveHomeAndDock(currentHome, latestStoredPrefs.dockPackages)
            dismissAppMenu()
        }
    }

    fun togglePinToDock(app: AppItem) {
        viewModelScope.launch {
            val currentDock = latestStoredPrefs.dockPackages.toMutableList()
            if (app.packageName in currentDock) {
                currentDock.remove(app.packageName)
                showStatus("Removed ${app.label} from Dock")
            } else {
                if (currentDock.size >= 5) {
                    currentDock.removeAt(currentDock.lastIndex)
                }
                currentDock.add(app.packageName)
                showStatus("Added ${app.label} to Dock")
            }
            prefs.saveHomeAndDock(latestStoredPrefs.homePackages, currentDock)
            dismissAppMenu()
        }
    }

    fun removeFromRecents(app: AppItem) {
        viewModelScope.launch {
            val updated = latestStoredPrefs.recentPackages.filterNot { it == app.packageName }
            prefs.saveRecentPackages(updated)
        }
    }

    fun clearAllRecents() {
        viewModelScope.launch {
            prefs.saveRecentPackages(emptyList())
        }
    }

    // Control Center Actions
    fun toggleFlashlight() {
        val ok = systemRepo.toggleFlashlight()
        if (!ok) {
            showStatus("Flashlight not available on this device")
        }
        refreshSystemStatus()
    }

    fun updateBrightness(window: Window?, fraction: Float) {
        systemRepo.applyWindowBrightness(window, fraction)
        _uiState.update {
            it.copy(controlCenter = it.controlCenter.copy(brightness = fraction.coerceIn(0.05f, 1f)))
        }
    }

    fun updateVolume(fraction: Float) {
        systemRepo.setMediaVolume(fraction)
        _uiState.update {
            it.copy(controlCenter = it.controlCenter.copy(volume = fraction.coerceIn(0f, 1f)))
        }
    }

    fun cycleRingerMode() {
        val mode = systemRepo.cycleRingerMode()
        _uiState.update {
            it.copy(controlCenter = it.controlCenter.copy(ringerMode = mode))
        }
    }

    fun toggleFocusMode() {
        _uiState.update {
            val next = !it.controlCenter.focusModeOn
            it.copy(controlCenter = it.controlCenter.copy(focusModeOn = next))
        }
    }

    fun toggleMediaPlayPause() {
        systemRepo.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        _uiState.update {
            it.copy(
                controlCenter = it.controlCenter.copy(
                    isMediaPlaying = !it.controlCenter.isMediaPlaying,
                    mediaTitle = if (!it.controlCenter.isMediaPlaying) "Playing Media" else "Paused"
                )
            )
        }
    }

    fun mediaNext() {
        systemRepo.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
        _uiState.update {
            it.copy(controlCenter = it.controlCenter.copy(mediaTitle = "Next Track"))
        }
    }

    fun mediaPrevious() {
        systemRepo.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        _uiState.update {
            it.copy(controlCenter = it.controlCenter.copy(mediaTitle = "Previous Track"))
        }
    }

    fun createSwitchLauncherIntent(): Intent = systemRepo.createSwitchLauncherIntent()

    fun switchToInstalledLauncher(launcher: AppItem) {
        if (launcher.packageName == getApplication<Application>().packageName) {
            setOverlay(LauncherOverlay.NONE)
            return
        }
        val ok = systemRepo.switchToLauncherHome(launcher)
        if (!ok) {
            showStatus("Use Default Launcher Switcher below")
        }
    }

    fun showStatus(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    fun clearStatus() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
