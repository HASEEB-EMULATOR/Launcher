package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Applies a multi-layered iOS-inspired Liquid Glass surface themed by the active LauncherThemePreset:
 * - Translucent frosted tint with subtle top-to-bottom depth gradient
 * - Specular top-left crystalline rim border + soft refraction bottom-right rim
 * - Optional active accent glow
 */
fun Modifier.liquidGlassSurface(
    shape: Shape = RoundedCornerShape(26.dp),
    tintColor: Color? = null,
    fillAlpha: Float = 0.42f,
    borderAlpha: Float = 0.48f,
    activeAccent: Color? = null
): Modifier = composed {
    val themeColors = LocalHaseebThemeColors.current
    val resolvedTint = tintColor ?: themeColors.glassTint

    val backgroundBrush = if (activeAccent != null) {
        Brush.linearGradient(
            colors = listOf(
                activeAccent.copy(alpha = 0.38f),
                activeAccent.copy(alpha = 0.18f),
                resolvedTint.copy(alpha = fillAlpha)
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.22f),
                resolvedTint.copy(alpha = fillAlpha),
                resolvedTint.copy(alpha = (fillAlpha + 0.14f).coerceAtMost(0.85f))
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    }

    val specularBorder = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = borderAlpha),
            Color.White.copy(alpha = borderAlpha * 0.25f),
            (activeAccent ?: themeColors.accent).copy(alpha = 0.24f),
            Color.White.copy(alpha = borderAlpha * 0.52f)
        ),
        start = Offset(0f, 0f),
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )

    this
        .clip(shape)
        .background(brush = backgroundBrush, shape = shape)
        .border(width = 1.dp, brush = specularBorder, shape = shape)
        .drawWithContent {
            drawContent()
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.38f
                )
            )
        }
}

/**
 * Applies hardware-accelerated blur on Android 12+ (API 31+) when overlays open,
 * while gracefully falling back on older APIs.
 */
@Composable
fun Modifier.adaptiveBackdropBlur(radius: Dp): Modifier {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && radius > 0.dp) {
        this.blur(radius = radius, edgeTreatment = BlurredEdgeTreatment.Rectangle)
    } else {
        this
    }
}
