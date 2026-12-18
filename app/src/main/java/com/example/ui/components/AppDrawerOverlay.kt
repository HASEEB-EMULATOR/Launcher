package com.example.ui.components

import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.AnimationConfig
import com.example.model.AppCategory
import com.example.model.AppItem
import com.example.physics.SpringPhysics
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.liquidGlassSurface
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AppDrawerOverlay(
    allApps: List<AppItem>,
    recentApps: List<AppItem>,
    searchQuery: String,
    selectedCategory: AppCategory,
    gridColumns: Int,
    animationConfig: AnimationConfig,
    threeButtonNavEnabled: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (AppCategory) -> Unit,
    onLaunchApp: (AppItem, androidx.compose.ui.geometry.Rect, View) -> Unit,
    onLongPressApp: (AppItem) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val entranceProgress = remember { Animatable(0f) }
    val dragOffsetY = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        entranceProgress.animateTo(
            targetValue = 1f,
            animationSpec = SpringPhysics.motionSpring(animationConfig)
        )
    }

    val filteredApps = remember(allApps, recentApps, searchQuery, selectedCategory) {
        val base = when (selectedCategory) {
            AppCategory.ALL -> allApps
            AppCategory.RECENT -> recentApps
            else -> allApps.filter { it.category == selectedCategory }
        }
        if (searchQuery.isBlank()) base
        else base.filter { it.label.contains(searchQuery.trim(), ignoreCase = true) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xC2070C1A),
                        Color(0xD80A1224)
                    )
                )
            )
            .pointerInput(animationConfig) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->
                        scope.launch {
                            val next = dragOffsetY.value + dragAmount
                            if (next > 0f) {
                                dragOffsetY.snapTo(next)
                            } else {
                                dragOffsetY.snapTo(SpringPhysics.rubberBand(next, 90f))
                            }
                        }
                    },
                    onDragEnd = {
                        scope.launch {
                            if (dragOffsetY.value > 180f) {
                                onDismiss()
                            } else {
                                dragOffsetY.animateTo(0f, SpringPhysics.motionSpring(animationConfig))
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
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(bottom = if (threeButtonNavEnabled) 66.dp else 8.dp)
                .offset { IntOffset(0, dragOffsetY.value.roundToInt()) }
                .graphicsLayer {
                    val p = entranceProgress.value
                    alpha = p.coerceIn(0f, 1f)
                    translationY = (1f - p) * 140f
                    scaleX = 0.96f + 0.04f * p
                    scaleY = 0.96f + 0.04f * p
                }
        ) {
            // Drag Handle + Header
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.36f))
                )
            }

            // Liquid Glass Search Bar + Close Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .liquidGlassSurface(shape = CircleShape, fillAlpha = 0.38f)
                        .padding(horizontal = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search apps",
                        tint = LiquidCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search ${allApps.size} apps...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextMuted
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
                            cursorBrush = SolidColor(LiquidCyan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("drawer_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .liquidGlassSurface(shape = CircleShape, fillAlpha = 0.38f)
                        .testTag("close_drawer_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close App Drawer",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Category Filter Pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                AppCategory.entries.forEach { category ->
                    val selected = category == selectedCategory
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(36.dp)
                            .liquidGlassSurface(
                                shape = CircleShape,
                                fillAlpha = if (selected) 0.52f else 0.24f,
                                activeAccent = if (selected) LiquidCyan else null
                            )
                            .clickable { onSelectCategory(category) }
                            .padding(horizontal = 16.dp)
                            .testTag("drawer_category_${category.name}")
                    ) {
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) Color.White else TextSecondary
                        )
                    }
                }
            }

            if (filteredApps.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp)
                ) {
                    Text(
                        text = if (selectedCategory == AppCategory.RECENT) {
                            "No recent apps yet. Tap any app to launch it."
                        } else {
                            "No matching apps found."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(gridColumns),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("app_drawer_grid")
                ) {
                    items(
                        items = filteredApps,
                        key = { it.packageName }
                    ) { app ->
                        AppIconTile(
                            app = app,
                            animationConfig = animationConfig,
                            onLaunch = onLaunchApp,
                            onLongPress = onLongPressApp
                        )
                    }
                }
            }
        }
    }
}
