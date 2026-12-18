package com.example.model

import android.graphics.drawable.Drawable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color

@Immutable
data class AppItem(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: Drawable?,
    val isSystemApp: Boolean,
    val category: AppCategory = AppCategory.OTHER
)

enum class AppCategory(val label: String) {
    ALL("All"),
    RECENT("Recent"),
    COMMUNICATION("Social"),
    MEDIA("Media"),
    TOOLS("Tools"),
    OTHER("Apps")
}

enum class LauncherOverlay {
    NONE,
    APP_DRAWER,
    CONTROL_CENTER,
    ANIMATION_MANAGER,
    LAUNCHER_SETTINGS,
    RECENTS
}

enum class LauncherThemePreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val accentHex: Long,
    val secondaryHex: Long,
    val tertiaryHex: Long,
    val glassTintHex: Long,
    val backdropTopHex: Long,
    val backdropBottomHex: Long
) {
    LIQUID_CYAN(
        id = "liquid_cyan",
        title = "Liquid Cyan",
        subtitle = "Sapphire frost & electric cyan",
        accentHex = 0xFF47D7FF,
        secondaryHex = 0xFF3E7BFA,
        tertiaryHex = 0xFF34E8B6,
        glassTintHex = 0xFF15223B,
        backdropTopHex = 0xFF071126,
        backdropBottomHex = 0xFF0A1D3B
    ),
    ROSE_QUARTZ(
        id = "rose_quartz",
        title = "Rose Quartz",
        subtitle = "Velvet plum & rose gold glass",
        accentHex = 0xFFFF6BA9,
        secondaryHex = 0xFFFFB56B,
        tertiaryHex = 0xFFE58CFF,
        glassTintHex = 0xFF2B1629,
        backdropTopHex = 0xFF1A091B,
        backdropBottomHex = 0xFF33112B
    ),
    EMERALD_AURORA(
        id = "emerald_aurora",
        title = "Emerald Aurora",
        subtitle = "Northern mint & deep jade",
        accentHex = 0xFF34E8B6,
        secondaryHex = 0xFF1EA896,
        tertiaryHex = 0xFF7AF5FF,
        glassTintHex = 0xFF102826,
        backdropTopHex = 0xFF061614,
        backdropBottomHex = 0xFF0D2E28
    ),
    SUNSET_EMBER(
        id = "sunset_ember",
        title = "Sunset Ember",
        subtitle = "Molten amber & warm coral",
        accentHex = 0xFFFFAE42,
        secondaryHex = 0xFFFF6363,
        tertiaryHex = 0xFFFFD580,
        glassTintHex = 0xFF2C1B16,
        backdropTopHex = 0xFF1A0D0A,
        backdropBottomHex = 0xFF331810
    ),
    ROYAL_VIOLET(
        id = "royal_violet",
        title = "Royal Violet",
        subtitle = "Cosmic indigo & amethyst glow",
        accentHex = 0xFFA67CFF,
        secondaryHex = 0xFF637BFF,
        tertiaryHex = 0xFFFF88E8,
        glassTintHex = 0xFF1E1736,
        backdropTopHex = 0xFF0D091F,
        backdropBottomHex = 0xFF1E1442
    );

    val accentColor: Color get() = Color(accentHex)
    val secondaryColor: Color get() = Color(secondaryHex)
    val tertiaryColor: Color get() = Color(tertiaryHex)
    val glassTintColor: Color get() = Color(glassTintHex)
    val backdropTopColor: Color get() = Color(backdropTopHex)
    val backdropBottomColor: Color get() = Color(backdropBottomHex)
}

@Immutable
data class AnimationConfig(
    val presetId: String = "ios_liquid",
    val dampingRatio: Float = 0.76f,
    val stiffness: Float = 450f,
    val blurRadiusDp: Float = 26f,
    val iconPressScale: Float = 0.88f,
    val wallpaperParallax: Float = 1.0f,
    val iconCornerRadiusDp: Float = 20f,
    val appOpenCloseSpeed: Float = 1.0f
)

@Immutable
data class AnimationPreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val config: AnimationConfig
)

val DefaultAnimationPresets = listOf(
    AnimationPreset(
        id = "ios_liquid",
        name = "iOS Liquid",
        subtitle = "Silky spring deceleration & deep glass blur",
        config = AnimationConfig(
            presetId = "ios_liquid",
            dampingRatio = 0.78f,
            stiffness = 440f,
            blurRadiusDp = 28f,
            iconPressScale = 0.88f,
            wallpaperParallax = 1.0f,
            iconCornerRadiusDp = 20f,
            appOpenCloseSpeed = 1.0f
        )
    ),
    AnimationPreset(
        id = "hyperos_snappy",
        name = "HyperOS Snappy",
        subtitle = "Fast POCO-grade snap with crisp tactile recoil",
        config = AnimationConfig(
            presetId = "hyperos_snappy",
            dampingRatio = 0.86f,
            stiffness = 780f,
            blurRadiusDp = 22f,
            iconPressScale = 0.90f,
            wallpaperParallax = 0.85f,
            iconCornerRadiusDp = 18f,
            appOpenCloseSpeed = 1.25f
        )
    ),
    AnimationPreset(
        id = "liquid_bounce",
        name = "Liquid Bounce",
        subtitle = "Expressive elastic spring overshoot on every swipe",
        config = AnimationConfig(
            presetId = "liquid_bounce",
            dampingRatio = 0.58f,
            stiffness = 390f,
            blurRadiusDp = 30f,
            iconPressScale = 0.84f,
            wallpaperParallax = 1.25f,
            iconCornerRadiusDp = 22f,
            appOpenCloseSpeed = 0.92f
        )
    ),
    AnimationPreset(
        id = "feather_silk",
        name = "Feather Silk",
        subtitle = "Ultra-gentle critically damped motion",
        config = AnimationConfig(
            presetId = "feather_silk",
            dampingRatio = 0.96f,
            stiffness = 310f,
            blurRadiusDp = 24f,
            iconPressScale = 0.92f,
            wallpaperParallax = 0.7f,
            iconCornerRadiusDp = 16f,
            appOpenCloseSpeed = 0.82f
        )
    )
)

@Immutable
data class AppLaunchTransition(
    val app: AppItem,
    val originBounds: Rect,
    val isOpening: Boolean = true,
    val token: Long = System.nanoTime()
)

enum class WallpaperChoice(
    val id: String,
    val title: String,
    val subtitle: String
) {
    AURORA_GLASS("aurora_glass", "Aurora Glass", "Translucent sapphire ribbons"),
    OBSIDIAN_WAVE("obsidian_wave", "Obsidian Wave", "Liquid mercury & amber gold"),
    THEME_GLOW("theme_glow", "Theme Glass", "Dynamic mesh matching theme"),
    CUSTOM_PHOTO("custom_photo", "Custom Photo", "Your gallery photo")
}

@Immutable
data class ControlCenterState(
    val wifiEnabled: Boolean = true,
    val wifiName: String = "Wi-Fi",
    val mobileDataEnabled: Boolean = true,
    val bluetoothEnabled: Boolean = false,
    val airplaneMode: Boolean = false,
    val flashlightOn: Boolean = false,
    val hasFlashlight: Boolean = true,
    val ringerMode: Int = 2,
    val autoRotateEnabled: Boolean = false,
    val focusModeOn: Boolean = false,
    val brightness: Float = 0.72f,
    val volume: Float = 0.60f,
    val isMediaPlaying: Boolean = false,
    val mediaTitle: String = "Liquid Audio",
    val mediaArtist: String = "Tap play to control device media",
    val batteryLevel: Int = 88,
    val isCharging: Boolean = false
)

@Immutable
data class LauncherUiState(
    val isLoadingApps: Boolean = true,
    val allApps: List<AppItem> = emptyList(),
    val homeApps: List<AppItem> = emptyList(),
    val dockApps: List<AppItem> = emptyList(),
    val recentApps: List<AppItem> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: AppCategory = AppCategory.ALL,
    val activeOverlay: LauncherOverlay = LauncherOverlay.NONE,
    val currentPage: Int = 0,
    val gridColumns: Int = 4,
    val threeButtonNavEnabled: Boolean = true,
    val swapBackAndRecents: Boolean = false,
    val themePreset: LauncherThemePreset = LauncherThemePreset.LIQUID_CYAN,
    val animationConfig: AnimationConfig = DefaultAnimationPresets.first().config,
    val wallpaperChoice: WallpaperChoice = WallpaperChoice.AURORA_GLASS,
    val customWallpaperUri: String? = null,
    val isDefaultLauncher: Boolean = false,
    val currentDefaultLauncherName: String = "System Launcher",
    val availableLaunchers: List<AppItem> = emptyList(),
    val controlCenter: ControlCenterState = ControlCenterState(),
    val selectedAppForMenu: AppItem? = null,
    val appTransition: AppLaunchTransition? = null,
    val lastClosedPackageName: String? = null,
    val lastClosedToken: Long = 0L,
    val statusMessage: String? = null
)
