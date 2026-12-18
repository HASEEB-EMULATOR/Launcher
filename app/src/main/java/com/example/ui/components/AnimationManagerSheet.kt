package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.AnimationConfig
import com.example.model.AnimationPreset
import com.example.model.DefaultAnimationPresets
import com.example.physics.SpringPhysics
import com.example.ui.theme.LiquidCobalt
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.LiquidMint
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.liquidGlassSurface
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AnimationManagerSheet(
    config: AnimationConfig,
    threeButtonNavEnabled: Boolean,
    onSelectPreset: (AnimationPreset) -> Unit,
    onUpdateConfig: ((AnimationConfig) -> AnimationConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val entrance = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        entrance.animateTo(1f, SpringPhysics.motionSpring(config))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC0060B17))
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
                        text = "Animation Manager",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Real spring inertia & liquid glass optics",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .liquidGlassSurface(shape = CircleShape, fillAlpha = 0.38f)
                        .testTag("close_animation_manager_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Animation Manager",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Live Interactive Spring Physics Playground + Waveform
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
            ) {
                // Drag & Flick Playground Orb
                val orbOffset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .liquidGlassSurface(
                            shape = RoundedCornerShape(26.dp),
                            fillAlpha = 0.36f,
                            activeAccent = LiquidCobalt
                        )
                        .pointerInput(config) {
                            detectDragGestures(
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    scope.launch {
                                        val next = orbOffset.value + dragAmount
                                        orbOffset.snapTo(
                                            Offset(
                                                x = next.x.coerceIn(-75f, 75f),
                                                y = next.y.coerceIn(-45f, 45f)
                                            )
                                        )
                                    }
                                },
                                onDragEnd = {
                                    scope.launch {
                                        orbOffset.animateTo(
                                            Offset.Zero,
                                            SpringPhysics.motionSpring(config)
                                        )
                                    }
                                },
                                onDragCancel = {
                                    scope.launch {
                                        orbOffset.animateTo(
                                            Offset.Zero,
                                            SpringPhysics.motionSpring(config)
                                        )
                                    }
                                }
                            )
                        }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    orbOffset.value.x.roundToInt(),
                                    orbOffset.value.y.roundToInt()
                                )
                            }
                            .size(58.dp)
                            .clip(RoundedCornerShape(config.iconCornerRadiusDp.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(LiquidCyan, LiquidCobalt)
                                )
                            )
                            .clickable {
                                scope.launch {
                                    orbOffset.snapTo(Offset(0f, -44f))
                                    orbOffset.animateTo(
                                        Offset.Zero,
                                        SpringPhysics.motionSpring(config)
                                    )
                                }
                            }
                            .testTag("physics_playground_orb")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = "Drag or tap to test spring physics",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Text(
                        text = "Drag or tap orb",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                    )
                }

                // Live Spring Step-Response Graph
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .liquidGlassSurface(shape = RoundedCornerShape(26.dp), fillAlpha = 0.34f)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "SPRING CURVE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = LiquidCyan
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 6.dp)
                    ) {
                        val targetY = size.height * 0.38f
                        drawLine(
                            color = Color.White.copy(alpha = 0.18f),
                            start = Offset(0f, targetY),
                            end = Offset(size.width, targetY),
                            strokeWidth = 1.5f
                        )
                        val path = Path()
                        val steps = 64
                        for (i in 0..steps) {
                            val t = (i / steps.toFloat()) * 0.75f
                            val yNorm = SpringPhysics.evaluateStepResponse(
                                tSeconds = t,
                                dampingRatio = config.dampingRatio,
                                stiffness = config.stiffness
                            )
                            val x = (i / steps.toFloat()) * size.width
                            val y = size.height - (yNorm * (size.height - targetY))
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(
                            path = path,
                            color = LiquidCyan,
                            style = Stroke(width = 4f, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "ζ=${"%.2f".format(config.dampingRatio)}  k=${config.stiffness.roundToInt()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            // Presets
            Text(
                text = "Physics Presets",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DefaultAnimationPresets.chunked(2).forEach { rowPresets ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowPresets.forEach { preset ->
                            val isSelected = config.presetId == preset.id
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .liquidGlassSurface(
                                        shape = RoundedCornerShape(22.dp),
                                        fillAlpha = if (isSelected) 0.50f else 0.30f,
                                        activeAccent = if (isSelected) LiquidCyan else null
                                    )
                                    .clickable { onSelectPreset(preset) }
                                    .padding(14.dp)
                                    .testTag("preset_${preset.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (isSelected) LiquidMint else LiquidCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = preset.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = preset.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }

            // Fine-Tune Sliders
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(shape = RoundedCornerShape(26.dp), fillAlpha = 0.36f)
                    .padding(16.dp)
            ) {
                PhysicsSliderRow(
                    title = "Spring Speed (Stiffness)",
                    valueText = "${config.stiffness.roundToInt()}",
                    value = config.stiffness,
                    range = 180f..1100f,
                    onValueChange = { v -> onUpdateConfig { it.copy(stiffness = v) } }
                )
                PhysicsSliderRow(
                    title = "Spring Bounce (Damping)",
                    valueText = "%.2f".format(config.dampingRatio),
                    value = config.dampingRatio,
                    range = 0.48f..1.0f,
                    onValueChange = { v -> onUpdateConfig { it.copy(dampingRatio = v) } }
                )
                PhysicsSliderRow(
                    title = "Liquid Glass Blur",
                    valueText = "${config.blurRadiusDp.roundToInt()} dp",
                    value = config.blurRadiusDp,
                    range = 0f..40f,
                    onValueChange = { v -> onUpdateConfig { it.copy(blurRadiusDp = v) } }
                )
                PhysicsSliderRow(
                    title = "Icon Tap Recoil",
                    valueText = "${(config.iconPressScale * 100).roundToInt()}%",
                    value = config.iconPressScale,
                    range = 0.78f..0.96f,
                    onValueChange = { v -> onUpdateConfig { it.copy(iconPressScale = v) } }
                )
                PhysicsSliderRow(
                    title = "Wallpaper Parallax",
                    valueText = "%.2fx".format(config.wallpaperParallax),
                    value = config.wallpaperParallax,
                    range = 0f..1.5f,
                    onValueChange = { v -> onUpdateConfig { it.copy(wallpaperParallax = v) } }
                )
                PhysicsSliderRow(
                    title = "App Open & Close Speed",
                    valueText = "%.2fx".format(config.appOpenCloseSpeed),
                    value = config.appOpenCloseSpeed,
                    range = 0.6f..1.5f,
                    onValueChange = { v -> onUpdateConfig { it.copy(appOpenCloseSpeed = v) } }
                )
                PhysicsSliderRow(
                    title = "Icon Squircle Radius",
                    valueText = "${config.iconCornerRadiusDp.roundToInt()} dp",
                    value = config.iconCornerRadiusDp,
                    range = 10f..28f,
                    onValueChange = { v -> onUpdateConfig { it.copy(iconCornerRadiusDp = v) } }
                )
            }
        }
    }
}

@Composable
private fun PhysicsSliderRow(
    title: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = LiquidCyan
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = LiquidCyan,
                inactiveTrackColor = Color.White.copy(alpha = 0.16f)
            )
        )
    }
}
