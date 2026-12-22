package com.rotarylauncher.core.ui.icons

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rotarylauncher.core.model.AppEntry
import com.rotarylauncher.core.model.IconShapeConfig
import com.rotarylauncher.core.model.IconShapeId
import com.rotarylauncher.core.ui.theme.RotaryColors

@Composable
fun ShapedAppIcon(
    entry: AppEntry,
    shapeConfig: IconShapeConfig,
    loadIcon: suspend (AppEntry, IconShapeConfig, Int) -> Bitmap?,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    val sizePx = with(LocalDensity.current) { size.roundToPx().coerceAtLeast(1) }
    val bitmapState = produceState<Bitmap?>(
        initialValue = null,
        key1 = entry.packageName,
        key2 = entry.activityName,
        key3 = Triple(entry.userSerial, shapeConfig, sizePx)
    ) {
        value = loadIcon(entry, shapeConfig, sizePx)
    }

    val bitmap = bitmapState.value
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }
            Image(
                bitmap = imageBitmap,
                contentDescription = entry.label,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(RotaryColors.CastIronElevated)
            )
        }
    }
}

/**
 * M1 debug grid showing every installed app rendered in Circle, Square, and Squircle shapes.
 */
@Composable
fun AppIconDebugGrid(
    apps: List<AppEntry>,
    loadIcon: suspend (AppEntry, IconShapeConfig, Int) -> Bitmap?,
    modifier: Modifier = Modifier
) {
    val circleConfig = remember { IconShapeConfig(shapeId = IconShapeId.Circle) }
    val squareConfig = remember { IconShapeConfig(shapeId = IconShapeId.Square, squareCornerPercent = 0.10f) }
    val squircleConfig = remember { IconShapeConfig(shapeId = IconShapeId.Squircle, squircleExponent = 4.5f) }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("icon_debug_grid"),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Apps (${apps.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Circle · Square · Squircle",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = apps,
                    key = { "${it.userSerial}:${it.packageName}:${it.activityName}" }
                ) { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.label,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (entry.isWorkProfile) {
                                Text(
                                    text = "Work",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        ShapedAppIcon(entry = entry, shapeConfig = circleConfig, loadIcon = loadIcon, size = 40.dp)
                        ShapedAppIcon(entry = entry, shapeConfig = squareConfig, loadIcon = loadIcon, size = 40.dp)
                        ShapedAppIcon(entry = entry, shapeConfig = squircleConfig, loadIcon = loadIcon, size = 40.dp)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        }
    }
}
