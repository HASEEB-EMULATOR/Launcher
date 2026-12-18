package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.PanoramaFishEye
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.AnimationConfig
import com.example.physics.SpringPhysics
import com.example.ui.theme.LocalHaseebThemeColors
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.liquidGlassSurface

/**
 * Classic POCO / Android 3-Button Navigation Bar (Back, Home, Recents)
 * rendered inside a Liquid Glass floating bar with spring tap recoil.
 * Controlled via the 3-Button Navigation switch inside Settings (or Control Center).
 */
@Composable
fun ThreeButtonNavBar(
    visible: Boolean,
    swapBackAndRecents: Boolean,
    animationConfig: AnimationConfig,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onRecentsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = SpringPhysics.motionSpring(animationConfig)
        ) + fadeIn(),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = SpringPhysics.motionSpring(animationConfig)
        ) + fadeOut(),
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .height(54.dp)
                    .liquidGlassSurface(
                        shape = RoundedCornerShape(28.dp),
                        fillAlpha = 0.46f
                    )
                    .padding(horizontal = 12.dp)
                    .testTag("three_button_nav_bar")
            ) {
                if (swapBackAndRecents) {
                    NavActionButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        label = "Back",
                        animationConfig = animationConfig,
                        onClick = onBackClick,
                        testTag = "nav_btn_back"
                    )
                    NavActionButton(
                        icon = Icons.Rounded.PanoramaFishEye,
                        label = "Home",
                        animationConfig = animationConfig,
                        onClick = onHomeClick,
                        isPrimary = true,
                        testTag = "nav_btn_home"
                    )
                    NavActionButton(
                        icon = Icons.Rounded.CropSquare,
                        label = "Recents",
                        animationConfig = animationConfig,
                        onClick = onRecentsClick,
                        testTag = "nav_btn_recents"
                    )
                } else {
                    NavActionButton(
                        icon = Icons.Rounded.CropSquare,
                        label = "Recents",
                        animationConfig = animationConfig,
                        onClick = onRecentsClick,
                        testTag = "nav_btn_recents"
                    )
                    NavActionButton(
                        icon = Icons.Rounded.PanoramaFishEye,
                        label = "Home",
                        animationConfig = animationConfig,
                        onClick = onHomeClick,
                        isPrimary = true,
                        testTag = "nav_btn_home"
                    )
                    NavActionButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        label = "Back",
                        animationConfig = animationConfig,
                        onClick = onBackClick,
                        testTag = "nav_btn_back"
                    )
                }
            }
        }
    }
}

@Composable
private fun NavActionButton(
    icon: ImageVector,
    label: String,
    animationConfig: AnimationConfig,
    isPrimary: Boolean = false,
    onClick: () -> Unit,
    testTag: String
) {
    val themeColors = LocalHaseebThemeColors.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.80f else 1f,
        animationSpec = SpringPhysics.motionSpring(animationConfig, stiffnessScale = 1.5f),
        label = "nav_btn_scale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(width = 78.dp, height = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isPrimary) themeColors.accent else TextPrimary,
            modifier = Modifier.size(if (isPrimary) 24.dp else 21.dp)
        )
    }
}
