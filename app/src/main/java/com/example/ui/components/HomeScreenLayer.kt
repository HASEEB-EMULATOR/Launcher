package com.example.ui.components

import android.net.Uri
import android.view.View
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppItem
import com.example.model.LauncherOverlay
import com.example.model.LauncherUiState
import com.example.model.WallpaperChoice
import com.example.physics.SpringPhysics
import com.example.ui.theme.LiquidMint
import com.example.ui.theme.LocalHaseebThemeColors
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.adaptiveBackdropBlur
import com.example.ui.theme.liquidGlassSurface
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreenLayer(
    uiState: LauncherUiState,
    onPageChanged: (Int) -> Unit,
    onOpenOverlay: (LauncherOverlay) -> Unit,
    onLaunchApp: (AppItem, Rect, View) -> Unit,
    onLongPressApp: (AppItem) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val themeColors = LocalHaseebThemeColors.current
    val hasOverlay = uiState.activeOverlay != LauncherOverlay.NONE
    val isAppOpening = uiState.appTransition?.isOpening == true

    val backdropBlur by animateDpAsState(
        targetValue = when {
            isAppOpening -> (uiState.animationConfig.blurRadiusDp * 0.7f).dp
            hasOverlay -> uiState.animationConfig.blurRadiusDp.dp
            else -> 0.dp
        },
        animationSpec = SpringPhysics.motionSpring(
            uiState.animationConfig,
            stiffnessScale = if (isAppOpening) uiState.animationConfig.appOpenCloseSpeed else 1f
        ),
        label = "home_backdrop_blur"
    )
    val backdropScale by animateFloatAsState(
        targetValue = when {
            isAppOpening -> 0.89f
            hasOverlay -> 0.94f
            else -> 1f
        },
        animationSpec = SpringPhysics.motionSpring(
            uiState.animationConfig,
            stiffnessScale = if (isAppOpening) uiState.animationConfig.appOpenCloseSpeed else 1f
        ),
        label = "home_backdrop_scale"
    )

    val pageCount = remember(uiState.homeApps.size, uiState.gridColumns) {
        val perPage = uiState.gridColumns * 3
        ((uiState.homeApps.size + perPage - 1) / perPage).coerceAtLeast(1)
    }
    val pagerState = rememberPagerState(
        initialPage = uiState.currentPage.coerceIn(0, pageCount - 1),
        pageCount = { pageCount }
    )

    LaunchedEffect(uiState.currentPage) {
        if (uiState.currentPage in 0 until pageCount && pagerState.currentPage != uiState.currentPage) {
            pagerState.animateScrollToPage(
                page = uiState.currentPage,
                animationSpec = SpringPhysics.motionSpring(uiState.animationConfig)
            )
        }
    }
    LaunchedEffect(pagerState.currentPage) {
        onPageChanged(pagerState.currentPage)
    }

    var dragDeltaY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragDeltaY = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        dragDeltaY += dragAmount
                    },
                    onDragEnd = {
                        when {
                            dragDeltaY > 95f -> {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenOverlay(LauncherOverlay.CONTROL_CENTER)
                            }
                            dragDeltaY < -95f -> {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenOverlay(LauncherOverlay.APP_DRAWER)
                            }
                        }
                        dragDeltaY = 0f
                    },
                    onDragCancel = { dragDeltaY = 0f }
                )
            }
    ) {
        // Wallpaper Background with Parallax + Depth Blur + App Launch Scale-Down
        val parallaxOffset = (pagerState.currentPage + pagerState.currentPageOffsetFraction) *
            -42f * uiState.animationConfig.wallpaperParallax

        Box(
            modifier = Modifier
                .fillMaxSize()
                .adaptiveBackdropBlur(backdropBlur)
                .graphicsLayer {
                    scaleX = 1.08f * backdropScale
                    scaleY = 1.08f * backdropScale
                    translationX = parallaxOffset
                }
        ) {
            when {
                uiState.wallpaperChoice == WallpaperChoice.CUSTOM_PHOTO &&
                    !uiState.customWallpaperUri.isNullOrBlank() -> {
                    AsyncImage(
                        model = Uri.parse(uiState.customWallpaperUri),
                        contentDescription = "Custom wallpaper",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                uiState.wallpaperChoice == WallpaperChoice.OBSIDIAN_WAVE -> {
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_obsidian_wave),
                        contentDescription = "Obsidian Wave wallpaper",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                uiState.wallpaperChoice == WallpaperChoice.THEME_GLOW -> {
                    ThemeLiquidMeshBackdrop(
                        top = themeColors.backdropTop,
                        bottom = themeColors.backdropBottom,
                        accent = themeColors.accent,
                        secondary = themeColors.secondary,
                        tertiary = themeColors.tertiary
                    )
                }
                else -> {
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_aurora_glass),
                        contentDescription = "Aurora Glass wallpaper",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Atmospheric theme tint + legibility scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                themeColors.backdropTop.copy(alpha = 0.34f),
                                themeColors.accent.copy(alpha = 0.08f),
                                themeColors.backdropBottom.copy(alpha = 0.48f)
                            )
                        )
                    )
            )
        }

        // Foreground Home Desktop Content (also scales physically on App Open/Close!)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = backdropScale
                    scaleY = backdropScale
                    alpha = if (isAppOpening) 0.55f else 1f
                }
                .statusBarsPadding()
                .then(
                    if (uiState.threeButtonNavEnabled) Modifier.padding(bottom = 78.dp)
                    else Modifier.navigationBarsPadding()
                )
        ) {
            // Top Status Bar + Prominent Switch Launcher & Control Center Pills
            TopLauncherBar(
                batteryLevel = uiState.controlCenter.batteryLevel,
                isCharging = uiState.controlCenter.isCharging,
                wifiEnabled = uiState.controlCenter.wifiEnabled,
                onOpenControlCenter = { onOpenOverlay(LauncherOverlay.CONTROL_CENTER) },
                onOpenLauncherSettings = { onOpenOverlay(LauncherOverlay.LAUNCHER_SETTINGS) }
            )

            // Horizontal Paged Home Workspace
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) { page ->
                val perPage = uiState.gridColumns * 3
                val startIndex = page * perPage
                val pageApps = uiState.homeApps.drop(startIndex).take(perPage)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (page == 0) {
                        HaseebClockHeroWidget(
                            themeTitle = uiState.themePreset.title,
                            onOpenControlCenter = { onOpenOverlay(LauncherOverlay.CONTROL_CENTER) },
                            onOpenAnimationManager = { onOpenOverlay(LauncherOverlay.ANIMATION_MANAGER) },
                            onOpenSettings = { onOpenOverlay(LauncherOverlay.LAUNCHER_SETTINGS) }
                        )
                    }

                    if (uiState.isLoadingApps) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            Text(
                                text = "Loading installed apps...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(uiState.gridColumns),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("home_apps_grid_$page")
                        ) {
                            items(
                                items = pageApps,
                                key = { it.packageName }
                            ) { app ->
                                AppIconTile(
                                    app = app,
                                    animationConfig = uiState.animationConfig,
                                    landingBounceToken = if (app.packageName == uiState.lastClosedPackageName) uiState.lastClosedToken else 0L,
                                    onLaunch = onLaunchApp,
                                    onLongPress = onLongPressApp
                                )
                            }
                        }
                    }
                }
            }

            // Clean Page Indicator Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                repeat(pageCount) { index ->
                    val active = index == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (active) 22.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) themeColors.accent else Color.White.copy(alpha = 0.35f)
                            )
                    )
                }
            }

            // Liquid Glass Floating Dock
            LiquidGlassDock(
                dockApps = uiState.dockApps,
                animationConfig = uiState.animationConfig,
                lastClosedPackageName = uiState.lastClosedPackageName,
                lastClosedToken = uiState.lastClosedToken,
                onLaunchApp = onLaunchApp,
                onLongPressApp = onLongPressApp,
                onOpenAppDrawer = { onOpenOverlay(LauncherOverlay.APP_DRAWER) },
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun ThemeLiquidMeshBackdrop(
    top: Color,
    bottom: Color,
    accent: Color,
    secondary: Color,
    tertiary: Color
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(listOf(top, bottom))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.55f), Color.Transparent),
                center = Offset(size.width * 0.2f, size.height * 0.24f),
                radius = size.width * 0.85f
            ),
            radius = size.width * 0.85f,
            center = Offset(size.width * 0.2f, size.height * 0.24f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondary.copy(alpha = 0.50f), Color.Transparent),
                center = Offset(size.width * 0.86f, size.height * 0.52f),
                radius = size.width * 0.80f
            ),
            radius = size.width * 0.80f,
            center = Offset(size.width * 0.86f, size.height * 0.52f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tertiary.copy(alpha = 0.36f), Color.Transparent),
                center = Offset(size.width * 0.35f, size.height * 0.86f),
                radius = size.width * 0.72f
            ),
            radius = size.width * 0.72f,
            center = Offset(size.width * 0.35f, size.height * 0.86f)
        )
    }
}

@Composable
private fun TopLauncherBar(
    batteryLevel: Int,
    isCharging: Boolean,
    wifiEnabled: Boolean,
    onOpenControlCenter: () -> Unit,
    onOpenLauncherSettings: () -> Unit
) {
    val themeColors = LocalHaseebThemeColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) {
        // Left: Prominent Switch Launcher / Settings Chip
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .height(36.dp)
                .liquidGlassSurface(shape = CircleShape, fillAlpha = 0.34f)
                .clickable(onClick = onOpenLauncherSettings)
                .padding(horizontal = 12.dp)
                .testTag("top_launcher_studio_chip")
        ) {
            Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = "Launcher Switcher & Settings",
                tint = themeColors.accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Switch / Settings",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }

        // Right: iPhone-style Control Center Trigger Pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .height(36.dp)
                .liquidGlassSurface(shape = CircleShape, fillAlpha = 0.36f)
                .clickable(onClick = onOpenControlCenter)
                .padding(horizontal = 12.dp)
                .testTag("top_control_center_pill")
        ) {
            Icon(
                imageVector = Icons.Rounded.Wifi,
                contentDescription = "Wi-Fi status",
                tint = if (wifiEnabled) themeColors.accent else TextSecondary,
                modifier = Modifier.size(15.dp)
            )
            Icon(
                imageVector = if (isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                contentDescription = "Battery $batteryLevel%",
                tint = if (isCharging) LiquidMint else TextPrimary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "$batteryLevel%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary
            )
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = "Open Control Center",
                tint = themeColors.accent,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun HaseebClockHeroWidget(
    themeTitle: String,
    onOpenControlCenter: () -> Unit,
    onOpenAnimationManager: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val themeColors = LocalHaseebThemeColors.current
    var timeStr by remember { mutableStateOf("") }
    var dateStr by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val dateFmt = SimpleDateFormat("EEEE, d MMM", Locale.getDefault())
        while (true) {
            val now = Date()
            timeStr = timeFmt.format(now)
            dateStr = dateFmt.format(now)
            delay(15_000L)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(30.dp), fillAlpha = 0.30f)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = timeStr.ifEmpty { "09:41" },
                    style = MaterialTheme.typography.displayLarge,
                    color = TextPrimary
                )
                Text(
                    text = dateStr.ifEmpty { "Haseeb Liquid Glass" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(themeColors.accent.copy(alpha = 0.20f))
                        .clickable(onClick = onOpenAnimationManager)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("hero_animation_manager_pill")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Animation,
                        contentDescription = "Animation Manager",
                        tint = themeColors.accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Physics",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = themeColors.accent
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(themeColors.tertiary.copy(alpha = 0.18f))
                        .clickable(onClick = onOpenSettings)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("hero_themes_pill")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = "Themes & Launcher Switcher",
                        tint = themeColors.tertiary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = themeTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = themeColors.tertiary
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable(onClick = onOpenControlCenter)
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "↓ Swipe down: Control Center",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable(onClick = onOpenSettings)
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "⚙ Themes & Switcher",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun LiquidGlassDock(
    dockApps: List<AppItem>,
    animationConfig: com.example.model.AnimationConfig,
    lastClosedPackageName: String?,
    lastClosedToken: Long,
    onLaunchApp: (AppItem, Rect, View) -> Unit,
    onLongPressApp: (AppItem) -> Unit,
    onOpenAppDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeColors = LocalHaseebThemeColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = modifier
            .liquidGlassSurface(shape = RoundedCornerShape(30.dp), fillAlpha = 0.42f)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("liquid_glass_dock")
    ) {
        dockApps.take(4).forEach { app ->
            AppIconTile(
                app = app,
                animationConfig = animationConfig,
                iconSize = 52.dp,
                showLabel = false,
                landingBounceToken = if (app.packageName == lastClosedPackageName) lastClosedToken else 0L,
                onLaunch = onLaunchApp,
                onLongPress = onLongPressApp,
                modifier = Modifier.weight(1f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onOpenAppDrawer)
                .padding(vertical = 6.dp)
                .testTag("dock_app_drawer_button")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(52.dp)
                    .liquidGlassSurface(
                        shape = RoundedCornerShape(animationConfig.iconCornerRadiusDp.dp),
                        fillAlpha = 0.45f,
                        activeAccent = themeColors.accent
                    )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = "Open App Drawer",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}
