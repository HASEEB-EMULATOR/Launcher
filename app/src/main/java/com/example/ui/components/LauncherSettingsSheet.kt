package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AnimationConfig
import com.example.model.AppItem
import com.example.model.LauncherThemePreset
import com.example.model.WallpaperChoice
import com.example.physics.SpringPhysics
import com.example.ui.theme.LiquidMint
import com.example.ui.theme.LiquidObsidian
import com.example.ui.theme.LocalHaseebThemeColors
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.liquidGlassSurface

@Composable
fun LauncherSettingsSheet(
    isDefaultLauncher: Boolean,
    currentDefaultLauncherName: String,
    availableLaunchers: List<AppItem>,
    threeButtonNavEnabled: Boolean,
    swapBackAndRecents: Boolean,
    gridColumns: Int,
    themePreset: LauncherThemePreset,
    wallpaperChoice: WallpaperChoice,
    animationConfig: AnimationConfig,
    onSwitchLauncherClick: () -> Unit,
    onSelectInstalledLauncher: (AppItem) -> Unit,
    onToggleThreeButtonNav: (Boolean) -> Unit,
    onToggleSwapBackAndRecents: (Boolean) -> Unit,
    onGridColumnsChange: (Int) -> Unit,
    onSelectThemePreset: (LauncherThemePreset) -> Unit,
    onSelectWallpaper: (WallpaperChoice, String?) -> Unit,
    onOpenAnimationManager: () -> Unit,
    onDismiss: () -> Unit
) {
    val themeColors = LocalHaseebThemeColors.current
    val entrance = remember { Animatable(0f) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onSelectWallpaper(WallpaperChoice.CUSTOM_PHOTO, uri.toString())
        }
    }

    LaunchedEffect(Unit) {
        entrance.animateTo(1f, SpringPhysics.motionSpring(animationConfig))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC2060B17))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 580.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(
                    start = 18.dp,
                    end = 18.dp,
                    top = 10.dp,
                    bottom = if (threeButtonNavEnabled) 76.dp else 14.dp
                )
                .graphicsLayer {
                    val p = entrance.value
                    alpha = p.coerceIn(0f, 1f)
                    translationY = (1f - p) * 110f
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "HASEEB SETTINGS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Launcher Switcher, Themes, 3-Button Nav & Physics",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .liquidGlassSurface(shape = CircleShape, fillAlpha = 0.38f)
                        .testTag("close_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Settings",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // 1. Launcher Switcher Card (Mandatory Prominent Switcher)
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(
                        shape = RoundedCornerShape(28.dp),
                        fillAlpha = 0.44f,
                        activeAccent = if (isDefaultLauncher) LiquidMint else themeColors.accent
                    )
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(themeColors.accent.copy(alpha = 0.20f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = "Launcher Switcher",
                            tint = if (isDefaultLauncher) LiquidMint else themeColors.accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isDefaultLauncher) "Default: HASEEB LAUNCHER"
                            else "Default: $currentDefaultLauncherName",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Tap any launcher below to switch immediately or change system default.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                // Installed Launchers quick-switch chips
                if (availableLaunchers.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        availableLaunchers.forEach { launcher ->
                            val isUs = launcher.packageName == "com.haseeb.launcher"
                            val isActive = (isUs && isDefaultLauncher) ||
                                (!isUs && currentDefaultLauncherName.equals(launcher.label, ignoreCase = true))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (isActive) themeColors.accent.copy(alpha = 0.26f)
                                        else Color.White.copy(alpha = 0.11f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isActive) themeColors.accent else Color.White.copy(alpha = 0.18f),
                                        shape = CircleShape
                                    )
                                    .clickable { onSelectInstalledLauncher(launcher) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag("launcher_chip_${launcher.packageName}")
                            ) {
                                if (isActive) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = LiquidMint,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(
                                    text = launcher.label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onSwitchLauncherClick,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = themeColors.accent,
                        contentColor = LiquidObsidian
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("switch_launcher_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isDefaultLauncher) "Switch Default Home App"
                        else "Set Haseeb as Default Launcher",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // 2. Beautiful Themes Picker
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(shape = RoundedCornerShape(28.dp), fillAlpha = 0.36f)
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = "Launcher Themes",
                        tint = themeColors.accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Beautiful Liquid Glass Themes",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    LauncherThemePreset.entries.forEach { preset ->
                        val selected = preset == themePreset
                        Column(
                            modifier = Modifier
                                .width(126.dp)
                                .liquidGlassSurface(
                                    shape = RoundedCornerShape(22.dp),
                                    tintColor = preset.glassTintColor,
                                    fillAlpha = if (selected) 0.62f else 0.36f,
                                    activeAccent = if (selected) preset.accentColor else null
                                )
                                .clickable { onSelectThemePreset(preset) }
                                .padding(12.dp)
                                .testTag("theme_card_${preset.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                preset.accentColor,
                                                preset.secondaryColor,
                                                preset.tertiaryColor
                                            )
                                        )
                                    )
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected theme",
                                        tint = Color.White,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = preset.title,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = preset.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 3. 3-Button Navigation Switch inside Settings (POCO Style)
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(shape = RoundedCornerShape(28.dp), fillAlpha = 0.36f)
                    .padding(18.dp)
            ) {
                Text(
                    text = "3-Button Navigation (POCO Style)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )

                SettingsToggleRow(
                    title = "3-Button Navigation Bar",
                    subtitle = "Turn ON or OFF the Back, Home & Recents glass buttons",
                    checked = threeButtonNavEnabled,
                    onCheckedChange = onToggleThreeButtonNav,
                    testTag = "settings_three_button_toggle"
                )

                SettingsToggleRow(
                    title = "Mirror Buttons (Back • Home • Recents)",
                    subtitle = "Swap Back and Recents order like POCO / MIUI",
                    checked = swapBackAndRecents,
                    onCheckedChange = onToggleSwapBackAndRecents,
                    testTag = "settings_swap_buttons_toggle"
                )
            }

            // 4. Animation Manager (Open/Close & Physics) + Grid Size
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .weight(1f)
                        .height(106.dp)
                        .liquidGlassSurface(
                            shape = RoundedCornerShape(24.dp),
                            fillAlpha = 0.36f,
                            activeAccent = themeColors.accent
                        )
                        .clickable(onClick = onOpenAnimationManager)
                        .padding(14.dp)
                        .testTag("settings_open_animation_manager")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Animation,
                        contentDescription = "Animation Manager",
                        tint = themeColors.accent,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "Animation Studio",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "App open/close & springs",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .weight(1f)
                        .height(106.dp)
                        .liquidGlassSurface(shape = RoundedCornerShape(24.dp), fillAlpha = 0.36f)
                        .clickable { onGridColumnsChange(if (gridColumns == 4) 5 else 4) }
                        .padding(14.dp)
                        .testTag("settings_grid_columns_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = "Grid Columns",
                        tint = themeColors.tertiary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "Grid: $gridColumns Columns",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Tap to switch 4 / 5 cols",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // 5. Wallpapers
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(shape = RoundedCornerShape(28.dp), fillAlpha = 0.36f)
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wallpaper,
                        contentDescription = "Wallpapers",
                        tint = themeColors.accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Wallpapers",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    WallpaperPreviewCard(
                        title = "Aurora",
                        drawableRes = R.drawable.img_wallpaper_aurora_glass,
                        selected = wallpaperChoice == WallpaperChoice.AURORA_GLASS,
                        onClick = { onSelectWallpaper(WallpaperChoice.AURORA_GLASS, null) },
                        modifier = Modifier.weight(1f)
                    )
                    WallpaperPreviewCard(
                        title = "Obsidian",
                        drawableRes = R.drawable.img_wallpaper_obsidian_wave,
                        selected = wallpaperChoice == WallpaperChoice.OBSIDIAN_WAVE,
                        onClick = { onSelectWallpaper(WallpaperChoice.OBSIDIAN_WAVE, null) },
                        modifier = Modifier.weight(1f)
                    )
                    // Dynamic Theme Mesh Wallpaper
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(104.dp)
                            .liquidGlassSurface(
                                shape = RoundedCornerShape(20.dp),
                                fillAlpha = 0.25f,
                                activeAccent = if (wallpaperChoice == WallpaperChoice.THEME_GLOW) themeColors.accent else null
                            )
                            .clickable { onSelectWallpaper(WallpaperChoice.THEME_GLOW, null) }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(themeColors.backdropTop, themeColors.secondary, themeColors.backdropBottom)
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Color(0x88060B17))
                                .padding(vertical = 4.dp, horizontal = 6.dp)
                        ) {
                            Text(
                                text = "Theme",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                    // Gallery Photo Picker
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(104.dp)
                            .liquidGlassSurface(
                                shape = RoundedCornerShape(20.dp),
                                fillAlpha = 0.30f,
                                activeAccent = if (wallpaperChoice == WallpaperChoice.CUSTOM_PHOTO) themeColors.accent else null
                            )
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .padding(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = "Pick Gallery Photo",
                            tint = themeColors.accent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Gallery",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val themeColors = LocalHaseebThemeColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = themeColors.accent,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = Color.White.copy(alpha = 0.14f)
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun WallpaperPreviewCard(
    title: String,
    drawableRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeColors = LocalHaseebThemeColors.current
    Box(
        modifier = modifier
            .height(104.dp)
            .liquidGlassSurface(
                shape = RoundedCornerShape(20.dp),
                fillAlpha = 0.2f,
                activeAccent = if (selected) themeColors.accent else null
            )
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0x88060B17))
                .padding(vertical = 4.dp, horizontal = 6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
