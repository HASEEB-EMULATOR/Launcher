package com.example.ui.components

import android.app.Activity
import android.media.AudioManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.AnimationConfig
import com.example.model.ControlCenterState
import com.example.physics.SpringPhysics
import com.example.ui.theme.LiquidAmber
import com.example.ui.theme.LiquidCobalt
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.LiquidMint
import com.example.ui.theme.LiquidViolet
import com.example.ui.theme.LocalHaseebThemeColors
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.liquidGlassSurface
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ControlCenterOverlay(
    state: ControlCenterState,
    animationConfig: AnimationConfig,
    isDefaultLauncher: Boolean,
    themeTitle: String,
    onWifiClick: () -> Unit,
    onCellularClick: () -> Unit,
    onBluetoothClick: () -> Unit,
    onAirplaneClick: () -> Unit,
    onFlashlightClick: () -> Unit,
    onRingerClick: () -> Unit,
    onDisplayClick: () -> Unit,
    onFocusClick: () -> Unit,
    onBrightnessChange: (android.view.Window?, Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaPrevious: () -> Unit,
    onCameraClick: () -> Unit,
    onCalculatorClick: () -> Unit,
    onOpenAnimationManager: () -> Unit,
    onOpenLauncherSwitcher: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val window = (context as? Activity)?.window
    val haptic = LocalHapticFeedback.current
    val themeColors = LocalHaseebThemeColors.current
    val scope = rememberCoroutineScope()

    val dragOffsetY = remember { Animatable(0f) }
    val entranceProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        entranceProgress.animateTo(
            targetValue = 1f,
            animationSpec = SpringPhysics.motionSpring(animationConfig, stiffnessScale = 1.05f)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xB8050914),
                        Color(0xCC091022),
                        Color(0xB8050914)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .pointerInput(animationConfig) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->
                        scope.launch {
                            val next = (dragOffsetY.value + dragAmount).coerceAtMost(80f)
                            dragOffsetY.snapTo(
                                if (next > 0f) SpringPhysics.rubberBand(next, 60f) else next
                            )
                        }
                    },
                    onDragEnd = {
                        scope.launch {
                            if (dragOffsetY.value < -160f) {
                                onDismiss()
                            } else {
                                dragOffsetY.animateTo(
                                    0f,
                                    SpringPhysics.motionSpring(animationConfig)
                                )
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            dragOffsetY.animateTo(0f, SpringPhysics.motionSpring(animationConfig))
                        }
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .offset { IntOffset(0, dragOffsetY.value.roundToInt()) }
                .graphicsLayer {
                    val p = entranceProgress.value
                    alpha = p.coerceIn(0f, 1f)
                    scaleX = 0.92f + 0.08f * p
                    scaleY = 0.92f + 0.08f * p
                    translationY = (1f - p) * -90f
                }
                .verticalScroll(rememberScrollState())
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {} // absorb taps inside panel
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Status Header (Battery + Title + Close)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .liquidGlassSurface(shape = CircleShape, fillAlpha = 0.34f)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = if (state.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = "Battery",
                        tint = if (state.isCharging) LiquidMint else LiquidCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${state.batteryLevel}%",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "• Control Center",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .liquidGlassSurface(shape = CircleShape, fillAlpha = 0.36f)
                        .testTag("close_control_center_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Control Center",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Row 1: iOS 2x2 Connectivity Cluster + Now Playing Liquid Glass Card
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            ) {
                // 2x2 Connectivity Cluster
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .liquidGlassSurface(shape = RoundedCornerShape(30.dp), fillAlpha = 0.38f)
                        .padding(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ConnectivityOrb(
                            icon = Icons.Rounded.AirplanemodeActive,
                            label = "Airplane",
                            active = state.airplaneMode,
                            activeColor = LiquidAmber,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAirplaneClick()
                            },
                            testTag = "cc_airplane"
                        )
                        ConnectivityOrb(
                            icon = Icons.Rounded.CellTower,
                            label = "Data",
                            active = state.mobileDataEnabled && !state.airplaneMode,
                            activeColor = LiquidMint,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onCellularClick()
                            },
                            testTag = "cc_cellular"
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ConnectivityOrb(
                            icon = Icons.Rounded.Wifi,
                            label = "Wi-Fi",
                            active = state.wifiEnabled,
                            activeColor = LiquidCobalt,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onWifiClick()
                            },
                            testTag = "cc_wifi"
                        )
                        ConnectivityOrb(
                            icon = Icons.Rounded.Bluetooth,
                            label = "Bluetooth",
                            active = state.bluetoothEnabled,
                            activeColor = LiquidCyan,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onBluetoothClick()
                            },
                            testTag = "cc_bluetooth"
                        )
                    }
                }

                // Now Playing Media Module
                NowPlayingGlassCard(
                    state = state,
                    onPlayPause = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onMediaPlayPause()
                    },
                    onNext = onMediaNext,
                    onPrevious = onMediaPrevious,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            // Row 2: 2x2 Quick Toggles (Torch, Sound, Rotate, Focus) + Dual iOS Vertical Sliders
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            ) {
                // Left 2x2 Quick Action Tiles
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        QuickToggleGlassTile(
                            icon = Icons.Rounded.FlashlightOn,
                            label = if (state.flashlightOn) "Torch On" else "Torch",
                            active = state.flashlightOn,
                            activeColor = LiquidAmber,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onFlashlightClick()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("cc_flashlight")
                        )
                        val ringerIcon = when (state.ringerMode) {
                            AudioManager.RINGER_MODE_SILENT -> Icons.Rounded.NotificationsOff
                            AudioManager.RINGER_MODE_VIBRATE -> Icons.Rounded.Vibration
                            else -> Icons.Rounded.NotificationsActive
                        }
                        val ringerLabel = when (state.ringerMode) {
                            AudioManager.RINGER_MODE_SILENT -> "Silent"
                            AudioManager.RINGER_MODE_VIBRATE -> "Vibrate"
                            else -> "Ring"
                        }
                        QuickToggleGlassTile(
                            icon = ringerIcon,
                            label = ringerLabel,
                            active = state.ringerMode == AudioManager.RINGER_MODE_NORMAL,
                            activeColor = LiquidCyan,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onRingerClick()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("cc_ringer")
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        QuickToggleGlassTile(
                            icon = Icons.Rounded.ScreenRotation,
                            label = if (state.autoRotateEnabled) "Rotate" else "Locked",
                            active = state.autoRotateEnabled,
                            activeColor = LiquidViolet,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDisplayClick()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("cc_rotate")
                        )
                        QuickToggleGlassTile(
                            icon = Icons.Rounded.DoNotDisturbOn,
                            label = if (state.focusModeOn) "Focus On" else "Focus",
                            active = state.focusModeOn,
                            activeColor = LiquidViolet,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onFocusClick()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("cc_focus")
                        )
                    }
                }

                // Right: iPhone-style Vertical Brightness & Volume Liquid Sliders
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    LiquidVerticalSlider(
                        value = state.brightness,
                        icon = Icons.Rounded.BrightnessHigh,
                        accentColor = LiquidAmber,
                        contentDescription = "Screen Brightness",
                        onValueChange = { onBrightnessChange(window, it) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("cc_brightness_slider")
                    )
                    LiquidVerticalSlider(
                        value = state.volume,
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        accentColor = LiquidCyan,
                        contentDescription = "Media Volume",
                        onValueChange = onVolumeChange,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("cc_volume_slider")
                    )
                }
            }

            // Row 3: Prominent Switch Launcher & Themes Quick Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(
                        shape = RoundedCornerShape(24.dp),
                        fillAlpha = 0.40f,
                        activeAccent = themeColors.accent
                    )
                    .clickable(onClick = onOpenLauncherSwitcher)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("cc_launcher_switcher_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(themeColors.accent.copy(alpha = 0.20f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = "Launcher Switcher & Themes",
                            tint = themeColors.accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isDefaultLauncher) "Switch Launcher • $themeTitle"
                            else "Set Haseeb Default • $themeTitle",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Switch Home app, themes & 3-button settings",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Row 4: Shortcuts Row (Camera, Calculator, Animation Manager, Switch Launcher)
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                UtilityGlassShortcut(
                    icon = Icons.Rounded.CameraAlt,
                    label = "Camera",
                    tint = TextPrimary,
                    onClick = onCameraClick,
                    modifier = Modifier.weight(1f)
                )
                UtilityGlassShortcut(
                    icon = Icons.Rounded.Calculate,
                    label = "Calc",
                    tint = TextPrimary,
                    onClick = onCalculatorClick,
                    modifier = Modifier.weight(1f)
                )
                UtilityGlassShortcut(
                    icon = Icons.Rounded.Animation,
                    label = "Physics",
                    tint = LiquidCyan,
                    onClick = onOpenAnimationManager,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cc_open_animation_manager")
                )
                UtilityGlassShortcut(
                    icon = Icons.Rounded.SwapHoriz,
                    label = "Launcher",
                    tint = LiquidMint,
                    onClick = onOpenLauncherSwitcher,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cc_open_launcher_switcher")
                )
            }

            // Drag-up handle indicator
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.42f))
                )
            }
        }
    }
}

@Composable
private fun ConnectivityOrb(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val scale by animateFloatAsState(
        targetValue = if (active) 1.04f else 1f,
        animationSpec = SpringPhysics.motionSpring(
            com.example.model.AnimationConfig(dampingRatio = 0.65f, stiffness = 520f)
        ),
        label = "orb_scale"
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape)
                .background(
                    if (active) activeColor.copy(alpha = 0.90f)
                    else Color.White.copy(alpha = 0.14f)
                )
                .clickable(onClick = onClick)
                .testTag(testTag)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color.White else TextSecondary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun NowPlayingGlassCard(
    state: ControlCenterState,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "media_bars")
    val barPulse by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar_pulse"
    )

    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .liquidGlassSurface(
                shape = RoundedCornerShape(30.dp),
                fillAlpha = 0.38f,
                activeAccent = if (state.isMediaPlaying) LiquidCobalt else null
            )
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (state.isMediaPlaying) "NOW PLAYING" else "MEDIA",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = LiquidCyan
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.height(14.dp)
            ) {
                listOf(0.6f, 1.0f, 0.75f).forEachIndexed { idx, base ->
                    val h = if (state.isMediaPlaying) {
                        ((base * barPulse) + (idx * 0.12f)).coerceIn(0.25f, 1f)
                    } else 0.3f
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .fillMaxHeight(h)
                            .clip(CircleShape)
                            .background(LiquidCyan)
                    )
                }
            }
        }

        Column {
            Text(
                text = state.mediaTitle,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = state.mediaArtist,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onPrevious) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous track",
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
            ) {
                Icon(
                    imageVector = if (state.isMediaPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (state.isMediaPlaying) "Pause" else "Play",
                    tint = TextPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            IconButton(onClick = onNext) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next track",
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickToggleGlassTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .liquidGlassSurface(
                shape = RoundedCornerShape(24.dp),
                fillAlpha = 0.36f,
                activeAccent = if (active) activeColor else null
            )
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) Color.White else TextSecondary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) Color.White else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LiquidVerticalSlider(
    value: Float,
    icon: ImageVector,
    accentColor: Color,
    contentDescription: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var heightPx by remember { mutableFloatStateOf(1f) }

    Box(
        modifier = modifier
            .liquidGlassSurface(
                shape = RoundedCornerShape(28.dp),
                fillAlpha = 0.32f
            )
            .onSizeChanged { heightPx = it.height.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, dragAmount ->
                    change.consume()
                    val delta = -dragAmount / heightPx
                    onValueChange((value + delta).coerceIn(0.05f, 1f))
                }
            }
    ) {
        // Liquid Fill Level
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(value.coerceIn(0.06f, 1f))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.92f),
                            accentColor.copy(alpha = 0.82f)
                        )
                    )
                )
        )
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (value > 0.25f) Color(0xFF0A1128) else TextPrimary,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
                .size(24.dp)
        )
    }
}

@Composable
private fun UtilityGlassShortcut(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .height(74.dp)
            .liquidGlassSurface(
                shape = RoundedCornerShape(22.dp),
                fillAlpha = 0.34f
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
