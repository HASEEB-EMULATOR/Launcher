package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.model.AnimationConfig
import com.example.model.AppLaunchTransition
import com.example.physics.SpringPhysics
import com.example.ui.theme.LocalHaseebThemeColors
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * HyperOS / iOS-grade Nonlinear Parallel App Open & Close Morph Overlay:
 * - Parallel independent springs for position, window expansion, and corner radius
 *   create organic nonlinear motion rather than stiff linear scaling.
 * - Curved arc offset bends the travel trajectory naturally toward screen center.
 * - On Close (returning to launcher), shrinks back into the exact origin icon bounds
 *   and triggers a physical landing recoil on the target icon.
 */
@Composable
fun AppLaunchTransitionOverlay(
    transition: AppLaunchTransition,
    animationConfig: AnimationConfig,
    onCloseAnimationComplete: () -> Unit
) {
    val density = LocalDensity.current
    val themeColors = LocalHaseebThemeColors.current

    val initialValue = if (transition.isOpening) 0f else 1f
    val posProgress = remember(transition.token) { Animatable(initialValue) }
    val sizeProgress = remember(transition.token) { Animatable(initialValue) }
    val cornerProgress = remember(transition.token) { Animatable(initialValue) }
    val bitmap = rememberAppIconBitmap(transition.app.icon, transition.app.packageName)

    LaunchedEffect(transition.token, transition.isOpening) {
        val speed = animationConfig.appOpenCloseSpeed.coerceIn(0.6f, 1.5f)
        val target = if (transition.isOpening) 1f else 0f

        val posSpring = SpringPhysics.motionSpring<Float>(
            config = animationConfig,
            stiffnessScale = 1.18f * speed
        )
        val sizeSpring = SpringPhysics.motionSpring<Float>(
            config = animationConfig,
            stiffnessScale = 0.90f * speed,
            dampingOffset = -0.05f
        )
        val cornerSpring = SpringPhysics.motionSpring<Float>(
            config = animationConfig,
            stiffnessScale = 1.32f * speed
        )

        val posJob = launch { posProgress.animateTo(target, posSpring) }
        val cornerJob = launch { cornerProgress.animateTo(target, cornerSpring) }
        val sizeJob = launch { sizeProgress.animateTo(target, sizeSpring) }

        posJob.join()
        cornerJob.join()
        sizeJob.join()

        if (!transition.isOpening) {
            onCloseAnimationComplete()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val rootWidthPx = with(density) { maxWidth.toPx() }
        val rootHeightPx = with(density) { maxHeight.toPx() }

        val origin = transition.originBounds
        val startW = if (origin.width > 10f) origin.width else with(density) { 64.dp.toPx() }
        val startH = if (origin.height > 10f) origin.height else with(density) { 64.dp.toPx() }
        val startX = if (origin.width > 10f) origin.left else (rootWidthPx - startW) / 2f
        val startY = if (origin.height > 10f) origin.top else (rootHeightPx - startH) / 2f

        val pPos = posProgress.value.coerceIn(0f, 1.06f)
        val pSize = sizeProgress.value.coerceIn(0f, 1.06f)
        val pCorner = cornerProgress.value.coerceIn(0f, 1f)
        val clampedSize = pSize.coerceIn(0f, 1f)

        // Nonlinear curved arc (icon swings gently inward rather than sliding in a straight line)
        val arcIntensity = sin(pPos.coerceIn(0f, 1f) * Math.PI.toFloat())
        val horizontalDirection = if (startX + startW / 2f < rootWidthPx / 2f) 1f else -1f
        val arcOffsetX = arcIntensity * with(density) { 26.dp.toPx() } * horizontalDirection
        val arcOffsetY = -arcIntensity * with(density) { 18.dp.toPx() }

        val currentW = lerp(startW, rootWidthPx, pSize).coerceAtLeast(1f)
        val currentH = lerp(startH, rootHeightPx, pSize).coerceAtLeast(1f)

        // Anchor center interpolation so parallel size & position never drift awkwardly
        val startCenterX = startX + startW / 2f
        val startCenterY = startY + startH / 2f
        val targetCenterX = rootWidthPx / 2f
        val targetCenterY = rootHeightPx / 2f

        val currentCenterX = lerp(startCenterX, targetCenterX, pPos) + arcOffsetX
        val currentCenterY = lerp(startCenterY, targetCenterY, pPos) + arcOffsetY

        val currentX = currentCenterX - currentW / 2f
        val currentY = currentCenterY - currentH / 2f

        val cornerDp = lerp(animationConfig.iconCornerRadiusDp, 0f, pCorner).coerceAtLeast(0f).dp
        val iconSizeDp = lerp(54f, 92f, clampedSize).dp
        val shape = RoundedCornerShape(cornerDp)

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .offset { IntOffset(currentX.roundToInt(), currentY.roundToInt()) }
                .size(
                    width = with(density) { currentW.toDp() },
                    height = with(density) { currentH.toDp() }
                )
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            themeColors.backdropTop.copy(alpha = 0.72f + 0.28f * clampedSize),
                            themeColors.glassTint.copy(alpha = 0.85f + 0.15f * clampedSize),
                            themeColors.backdropBottom.copy(alpha = 0.78f + 0.22f * clampedSize)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = (1f - pCorner) * 0.60f),
                            themeColors.accent.copy(alpha = (1f - pCorner) * 0.42f)
                        )
                    ),
                    shape = shape
                )
        ) {
            // Subtle liquid glass radial glow inside opening window
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                themeColors.accent.copy(alpha = 0.22f * clampedSize),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    val iconScale = 0.96f + 0.08f * sin(clampedSize * Math.PI.toFloat())
                    scaleX = iconScale
                    scaleY = iconScale
                    alpha = if (clampedSize > 0.04f) 1f else clampedSize * 25f
                }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(iconSizeDp)
                        .clip(RoundedCornerShape(animationConfig.iconCornerRadiusDp.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = transition.app.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = transition.app.label,
                            tint = themeColors.accent,
                            modifier = Modifier.size(iconSizeDp * 0.55f)
                        )
                    }
                }
                if (clampedSize > 0.22f) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = transition.app.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.graphicsLayer {
                            alpha = ((clampedSize - 0.22f) / 0.45f).coerceIn(0f, 1f)
                        }
                    )
                }
            }
        }
    }
}
