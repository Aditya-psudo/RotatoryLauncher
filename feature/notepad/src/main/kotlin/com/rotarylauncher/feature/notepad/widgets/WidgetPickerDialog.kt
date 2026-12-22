package com.rotarylauncher.feature.notepad.widgets

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.rotarylauncher.core.ui.theme.RotaryTheme

@Composable
fun WidgetPickerDialog(
    groups: List<WidgetAppGroup>,
    isLoading: Boolean,
    onSelect: (WidgetProviderEntry) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val skin = RotaryTheme.skin

    val filteredGroups = remember(groups, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            groups
        } else {
            groups.mapNotNull { group ->
                val appMatches = group.appLabel.lowercase().contains(q)
                val matchingWidgets = if (appMatches) {
                    group.widgets
                } else {
                    group.widgets.filter { it.widgetLabel.lowercase().contains(q) }
                }
                if (matchingWidgets.isEmpty()) null else group.copy(widgets = matchingWidgets)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.82f)
                .testTag("widget_picker_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = skin.plateBase,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Add Widget",
                        style = MaterialTheme.typography.titleMedium,
                        color = skin.numeralColor,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.semantics { contentDescription = "Close widget picker" }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close widget picker",
                            tint = skin.numeralColor
                        )
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search widgets or apps…") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null)
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .testTag("widget_picker_search")
                )

                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = skin.numeralColor)
                        }
                    }

                    filteredGroups.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No matching widgets found",
                                style = MaterialTheme.typography.bodyMedium,
                                color = skin.notepadHint
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(
                                items = filteredGroups,
                                key = { "${it.appPackage}_${it.userSerial}" }
                            ) { group ->
                                WidgetAppGroupCard(
                                    group = group,
                                    onSelect = onSelect
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = skin.numeralColor)
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetAppGroupCard(
    group: WidgetAppGroup,
    onSelect: (WidgetProviderEntry) -> Unit
) {
    val skin = RotaryTheme.skin
    val appIconBitmap = remember(group.appPackage, group.userSerial, group.appIcon) {
        group.appIcon?.toSafeBitmap(sizePx = 64)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = skin.notepadSurface
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (appIconBitmap != null) {
                    Image(
                        bitmap = appIconBitmap,
                        contentDescription = null,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Widgets,
                        contentDescription = null,
                        tint = skin.numeralColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (group.userSerial != 0L) "${group.appLabel} (Work)" else group.appLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = skin.numeralColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            group.widgets.forEachIndexed { index, entry ->
                if (index > 0) {
                    HorizontalDivider(
                        color = skin.notepadHint.copy(alpha = 0.2f),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                WidgetProviderRow(entry = entry, onClick = { onSelect(entry) })
            }
        }
    }
}

@Composable
private fun WidgetProviderRow(
    entry: WidgetProviderEntry,
    onClick: () -> Unit
) {
    val skin = RotaryTheme.skin
    val previewBitmap = remember(entry.providerInfo.provider, entry.userSerial, entry.previewDrawable) {
        entry.previewDrawable?.toSafeBitmap(sizePx = 192)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag("widget_picker_item_${entry.providerInfo.provider.flattenToShortString()}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.widgetLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = skin.notepadText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${entry.constraints.defaultWidthCells} × ${entry.constraints.defaultHeightCells} cells",
                style = MaterialTheme.typography.labelSmall,
                color = skin.notepadHint
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .size(width = 76.dp, height = 56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(skin.plateBase.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            if (previewBitmap != null) {
                Image(
                    bitmap = previewBitmap,
                    contentDescription = "${entry.widgetLabel} preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.padding(4.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Widgets,
                    contentDescription = null,
                    tint = skin.notepadHint
                )
            }
        }
    }
}

private fun Drawable.toSafeBitmap(sizePx: Int): ImageBitmap? = runCatching {
    val w = intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(sizePx * 2) ?: sizePx
    val h = intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(sizePx * 2) ?: sizePx
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    bmp.asImageBitmap()
}.getOrNull()
