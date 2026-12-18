package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AnimationConfig
import com.example.model.DefaultAnimationPresets
import com.example.model.LauncherThemePreset
import com.example.model.WallpaperChoice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "haseeb_launcher_prefs"
)

data class StoredLauncherPrefs(
    val threeButtonNavEnabled: Boolean = true,
    val swapBackAndRecents: Boolean = false,
    val gridColumns: Int = 4,
    val themePreset: LauncherThemePreset = LauncherThemePreset.LIQUID_CYAN,
    val wallpaperChoice: WallpaperChoice = WallpaperChoice.AURORA_GLASS,
    val customWallpaperUri: String? = null,
    val animationConfig: AnimationConfig = DefaultAnimationPresets.first().config,
    val homePackages: List<String> = emptyList(),
    val dockPackages: List<String> = emptyList(),
    val recentPackages: List<String> = emptyList(),
    val hasInitializedDefaults: Boolean = false
)

class LauncherPreferences(private val context: Context) {

    private object Keys {
        val THREE_BUTTON_NAV = booleanPreferencesKey("three_button_nav_enabled")
        val SWAP_BACK_RECENTS = booleanPreferencesKey("swap_back_recents")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val THEME_PRESET = stringPreferencesKey("theme_preset_id")
        val WALLPAPER_CHOICE = stringPreferencesKey("wallpaper_choice")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")

        val PRESET_ID = stringPreferencesKey("anim_preset_id")
        val DAMPING_RATIO = floatPreferencesKey("anim_damping_ratio")
        val STIFFNESS = floatPreferencesKey("anim_stiffness")
        val BLUR_RADIUS = floatPreferencesKey("anim_blur_radius")
        val ICON_PRESS_SCALE = floatPreferencesKey("anim_icon_press_scale")
        val WALLPAPER_PARALLAX = floatPreferencesKey("anim_wallpaper_parallax")
        val ICON_CORNER_RADIUS = floatPreferencesKey("anim_icon_corner_radius")
        val APP_OPEN_CLOSE_SPEED = floatPreferencesKey("anim_open_close_speed")

        val HOME_PACKAGES = stringPreferencesKey("home_packages")
        val DOCK_PACKAGES = stringPreferencesKey("dock_packages")
        val RECENT_PACKAGES = stringPreferencesKey("recent_packages")
        val INITIALIZED_DEFAULTS = booleanPreferencesKey("initialized_defaults")
    }

    val prefsFlow: Flow<StoredLauncherPrefs> = context.launcherDataStore.data.map { prefs ->
        val defaultAnim = DefaultAnimationPresets.first().config
        StoredLauncherPrefs(
            threeButtonNavEnabled = prefs[Keys.THREE_BUTTON_NAV] ?: true,
            swapBackAndRecents = prefs[Keys.SWAP_BACK_RECENTS] ?: false,
            gridColumns = prefs[Keys.GRID_COLUMNS] ?: 4,
            themePreset = LauncherThemePreset.entries.find {
                it.id == prefs[Keys.THEME_PRESET]
            } ?: LauncherThemePreset.LIQUID_CYAN,
            wallpaperChoice = WallpaperChoice.entries.find {
                it.id == prefs[Keys.WALLPAPER_CHOICE]
            } ?: WallpaperChoice.AURORA_GLASS,
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            animationConfig = AnimationConfig(
                presetId = prefs[Keys.PRESET_ID] ?: defaultAnim.presetId,
                dampingRatio = prefs[Keys.DAMPING_RATIO] ?: defaultAnim.dampingRatio,
                stiffness = prefs[Keys.STIFFNESS] ?: defaultAnim.stiffness,
                blurRadiusDp = prefs[Keys.BLUR_RADIUS] ?: defaultAnim.blurRadiusDp,
                iconPressScale = prefs[Keys.ICON_PRESS_SCALE] ?: defaultAnim.iconPressScale,
                wallpaperParallax = prefs[Keys.WALLPAPER_PARALLAX] ?: defaultAnim.wallpaperParallax,
                iconCornerRadiusDp = prefs[Keys.ICON_CORNER_RADIUS] ?: defaultAnim.iconCornerRadiusDp,
                appOpenCloseSpeed = prefs[Keys.APP_OPEN_CLOSE_SPEED] ?: defaultAnim.appOpenCloseSpeed
            ),
            homePackages = decodeList(prefs[Keys.HOME_PACKAGES]),
            dockPackages = decodeList(prefs[Keys.DOCK_PACKAGES]),
            recentPackages = decodeList(prefs[Keys.RECENT_PACKAGES]),
            hasInitializedDefaults = prefs[Keys.INITIALIZED_DEFAULTS] ?: false
        )
    }

    suspend fun setThreeButtonNavEnabled(enabled: Boolean) {
        context.launcherDataStore.edit { it[Keys.THREE_BUTTON_NAV] = enabled }
    }

    suspend fun setSwapBackAndRecents(swap: Boolean) {
        context.launcherDataStore.edit { it[Keys.SWAP_BACK_RECENTS] = swap }
    }

    suspend fun setGridColumns(columns: Int) {
        context.launcherDataStore.edit { it[Keys.GRID_COLUMNS] = columns.coerceIn(4, 5) }
    }

    suspend fun saveThemePreset(theme: LauncherThemePreset) {
        context.launcherDataStore.edit { it[Keys.THEME_PRESET] = theme.id }
    }

    suspend fun saveAnimationConfig(config: AnimationConfig) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.PRESET_ID] = config.presetId
            prefs[Keys.DAMPING_RATIO] = config.dampingRatio
            prefs[Keys.STIFFNESS] = config.stiffness
            prefs[Keys.BLUR_RADIUS] = config.blurRadiusDp
            prefs[Keys.ICON_PRESS_SCALE] = config.iconPressScale
            prefs[Keys.WALLPAPER_PARALLAX] = config.wallpaperParallax
            prefs[Keys.ICON_CORNER_RADIUS] = config.iconCornerRadiusDp
            prefs[Keys.APP_OPEN_CLOSE_SPEED] = config.appOpenCloseSpeed
        }
    }

    suspend fun saveWallpaper(choice: WallpaperChoice, customUri: String? = null) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER_CHOICE] = choice.id
            if (customUri != null) {
                prefs[Keys.CUSTOM_WALLPAPER_URI] = customUri
            }
        }
    }

    suspend fun saveHomeAndDock(homePackages: List<String>, dockPackages: List<String>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.HOME_PACKAGES] = encodeList(homePackages)
            prefs[Keys.DOCK_PACKAGES] = encodeList(dockPackages)
            prefs[Keys.INITIALIZED_DEFAULTS] = true
        }
    }

    suspend fun saveRecentPackages(recentPackages: List<String>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.RECENT_PACKAGES] = encodeList(recentPackages.take(12))
        }
    }

    private fun encodeList(items: List<String>): String = items.joinToString("|")

    private fun decodeList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split("|").filter { it.isNotBlank() }
    }
}
