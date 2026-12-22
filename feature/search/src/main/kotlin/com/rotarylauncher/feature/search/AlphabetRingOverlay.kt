package com.rotarylauncher.feature.search

import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rotarylauncher.core.ui.haptics.rememberHapticEngine
import com.rotarylauncher.core.ui.theme.RotaryTheme
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun AlphabetRingOverlay(
    dialCenterInRoot: Offset?,
    dialRadiusPx: Float,
    dragOffsetFromCenter: Offset?,
    onSelectBucket: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val skin = RotaryTheme.skin
    val hapticEngine = rememberHapticEngine()
    val view = LocalView.current
    val context = LocalContext.current
    val density = LocalDensity.current

    val isScreenReaderActive = remember(context) {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        am?.isEnabled == true && am.isTouchExplorationEnabled
    }

    val buckets = uiState.bucketOrder
    val nonEmptyBuckets = remember(uiState.buckets) {
        uiState.buckets.filterValues { it.isNotEmpty() }.keys
    }
    val ringScaleSetting = uiState.settings.alphabetRingScale

    val alphaAnim by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 160),
        label = "ring_fade"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = alphaAnim }
            .background(Color.Black.copy(alpha = 0.70f))
            .pointerInput(Unit) {
                detectTapGestures { onDismiss() }
            }
            .testTag("alphabet_ring_overlay")
    ) {
        if (isScreenReaderActive) {
            AccessibleLetterListFallback(
                buckets = buckets.filter { it in nonEmptyBuckets },
                onSelectBucket = {
                    hapticEngine.confirm(uiState.settings.hapticProfile, view)
                    onSelectBucket(it)
                },
                onDismiss = onDismiss
            )
            return@BoxWithConstraints
        }

        val fullWidthPx = with(density) { maxWidth.toPx() }
        val fullHeightPx = with(density) { maxHeight.toPx() }
        val center = dialCenterInRoot ?: Offset(fullWidthPx / 2f, fullHeightPx * 0.68f)

        val radii = AlphabetRingMath.computeRadii(
            dialRadiusPx = dialRadiusPx,
            fullWidthPx = fullWidthPx,
            density = density.density,
            ringScaleSetting = ringScaleSetting
        )
        val ringRadiusPx = radii.ringRadiusPx
        val innerRingRadiusPx = radii.innerRingRadiusPx
        val innerCancelRadiusPx = radii.innerCancelRadiusPx
        val outerCancelRadiusPx = radii.outerCancelRadiusPx
        val midRingSplitPx = radii.midRingSplitPx

        val positions = remember(buckets) { AlphabetRingMath.layoutBuckets(buckets) }
        val hasTwoRings = buckets.size > AlphabetRingMath.ADAPTIVE_OUTER_RING_THRESHOLD

        val hoveredBucket = remember(dragOffsetFromCenter, buckets, nonEmptyBuckets, ringRadiusPx) {
            dragOffsetFromCenter?.let { d ->
                AlphabetRingMath.hitTestBucket(
                    dx = d.x,
                    dy = d.y,
                    innerCancelRadiusPx = innerCancelRadiusPx,
                    midRingSplitPx = midRingSplitPx,
                    outerCancelRadiusPx = outerCancelRadiusPx,
                    buckets = buckets,
                    nonEmptyBuckets = nonEmptyBuckets
                )
            }
        }

        var lastHovered by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(hoveredBucket) {
            if (hoveredBucket != null && hoveredBucket != lastHovered) {
                hapticEngine.tick(uiState.settings.hapticProfile, view)
            }
            lastHovered = hoveredBucket
        }

        // Visual ring tracks
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = skin.centerCapRing.copy(alpha = 0.25f),
                radius = ringRadiusPx,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
            if (hasTwoRings) {
                drawCircle(
                    color = skin.centerCapRing.copy(alpha = 0.20f),
                    radius = innerRingRadiusPx,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
            // Cancel center ring
            drawCircle(
                color = skin.centerCapBase.copy(alpha = 0.85f),
                radius = innerCancelRadiusPx,
                center = center
            )
            drawCircle(
                color = skin.centerCapRing.copy(alpha = 0.6f),
                radius = innerCancelRadiusPx,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        // Magnified floating preview bubble above center when a bucket is highlighted
        if (hoveredBucket != null) {
            val badgeSizePx = with(density) { 56.dp.toPx() }
            Surface(
                shape = CircleShape,
                color = skin.centerCapRing,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (center.x - badgeSizePx / 2f).roundToInt(),
                            y = (center.y - ringRadiusPx - badgeSizePx - 24f).coerceAtLeast(16f).roundToInt()
                        )
                    }
                    .size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = hoveredBucket,
                        color = skin.centerCapBase,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Render each letter around the ring
        val itemSizeDp = if (hasTwoRings) 28.dp else 32.dp
        val itemSizePx = with(density) { itemSizeDp.toPx() }

        for (item in positions) {
            val isEnabled = item.label in nonEmptyBuckets
            val isSelected = item.label == hoveredBucket
            val r = if (hasTwoRings && !item.isOuterRing) innerRingRadiusPx else ringRadiusPx
            val lx = center.x + (r * cos(item.angleRad)).toFloat()
            val ly = center.y + (r * sin(item.angleRad)).toFloat()

            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.48f else 1f,
                animationSpec = tween(durationMillis = 80),
                label = "letter_scale_${item.label}"
            )

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (lx - itemSizePx / 2f).roundToInt(),
                            y = (ly - itemSizePx / 2f).roundToInt()
                        )
                    }
                    .size(itemSizeDp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(CircleShape)
                    .background(
                        when {
                            isSelected -> skin.numeralGlowColor
                            isEnabled -> skin.plateBase.copy(alpha = 0.85f)
                            else -> skin.plateBase.copy(alpha = 0.35f)
                        }
                    )
                    .clickable(enabled = isEnabled) {
                        hapticEngine.confirm(uiState.settings.hapticProfile, view)
                        onSelectBucket(item.label)
                    }
                    .testTag("ring_letter_${item.label}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.label,
                    color = when {
                        isSelected -> skin.centerCapBase
                        isEnabled -> skin.numeralColor
                        else -> skin.numeralGhostColor.copy(alpha = 0.30f)
                    },
                    fontSize = if (hasTwoRings) 11.sp else 13.sp,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AccessibleLetterListFallback(
    buckets: List<String>,
    onSelectBucket: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag("accessible_letter_list"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Select Letter",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 56.dp),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(buckets) { letter ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .size(56.dp)
                            .clickable { onSelectBucket(letter) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Close",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onDismiss() }
                    .padding(12.dp),
                textAlign = TextAlign.End
            )
        }
    }
}
