package com.rotarylauncher.feature.notepad.widgets

import android.appwidget.AppWidgetHostView
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.rotarylauncher.core.model.WidgetGridMath
import com.rotarylauncher.core.model.WidgetPlacement
import com.rotarylauncher.core.model.WidgetSizeConstraints
import com.rotarylauncher.core.ui.theme.RotaryTheme
import kotlin.math.roundToInt

@Composable
fun WidgetsPageContent(
    widgets: List<WidgetPlacement>,
    hostController: WidgetHostController,
    providerChangeTick: Int,
    editingWidgetId: Int?,
    onEditingWidgetChange: (Int?) -> Unit,
    statusMessage: String?,
    onDismissStatusMessage: () -> Unit,
    onAddWidgetClick: () -> Unit,
    onRebindWidgetClick: (WidgetPlacement) -> Unit,
    onRemoveWidget: (WidgetPlacement) -> Unit,
    onMoveWidget: (appWidgetId: Int, targetCol: Int, targetRow: Int) -> Unit,
    onResizeWidget: (
        appWidgetId: Int,
        targetWidthCells: Int,
        targetHeightCells: Int,
        constraints: WidgetSizeConstraints
    ) -> Unit,
    scrollState: ScrollState,
    modifier: Modifier = Modifier
) {
    val skin = RotaryTheme.skin
    var activeGestureWidgetId by remember { mutableStateOf<Int?>(null) }

    BackHandler(enabled = editingWidgetId != null) {
        onEditingWidgetChange(null)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = "Widgets page" }
            .testTag("widgets_page_root")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 4.dp)
        ) {
            if (widgets.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Widgets,
                        contentDescription = null,
                        tint = skin.notepadHint,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Add home-screen widgets here",
                        style = MaterialTheme.typography.bodyMedium,
                        color = skin.notepadHint,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onAddWidgetClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = skin.numeralColor,
                            contentColor = skin.plateBase
                        ),
                        modifier = Modifier
                            .semantics { contentDescription = "Add widget" }
                            .testTag("widgets_empty_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add widget")
                    }
                }
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val cellGapDp = 6.dp
                    val cellWidthDp = ((maxWidth - cellGapDp * (WidgetGridMath.GRID_COLUMNS - 1)) /
                        WidgetGridMath.GRID_COLUMNS).coerceAtLeast(36.dp)
                    val cellHeightDp = cellWidthDp.coerceIn(56.dp, 84.dp)
                    val totalRows = WidgetGridMath.totalRows(widgets, minRows = 3) +
                        if (editingWidgetId != null) 1 else 0
                    val gridTotalHeightDp = cellHeightDp * totalRows +
                        cellGapDp * (totalRows - 1).coerceAtLeast(0)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState, enabled = activeGestureWidgetId == null)
                            .testTag("widgets_grid_scroll")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(gridTotalHeightDp)
                                .let { base ->
                                    if (editingWidgetId != null) {
                                        base.pointerInput(editingWidgetId) {
                                            detectTapGestures(onTap = { onEditingWidgetChange(null) })
                                        }
                                    } else {
                                        base
                                    }
                                }
                                .testTag("widgets_grid_canvas")
                        ) {
                            widgets.forEach { placement ->
                                WidgetGridTile(
                                    placement = placement,
                                    allWidgets = widgets,
                                    cellWidthDp = cellWidthDp,
                                    cellHeightDp = cellHeightDp,
                                    cellGapDp = cellGapDp,
                                    hostController = hostController,
                                    providerChangeTick = providerChangeTick,
                                    isEditing = editingWidgetId == placement.appWidgetId,
                                    onEnterEditMode = { onEditingWidgetChange(placement.appWidgetId) },
                                    onExitEditMode = { onEditingWidgetChange(null) },
                                    onActiveGestureChange = { active ->
                                        activeGestureWidgetId = if (active) placement.appWidgetId else null
                                    },
                                    onRebindClick = { onRebindWidgetClick(placement) },
                                    onRemoveClick = { onRemoveWidget(placement) },
                                    onMoveCommit = { col, row ->
                                        onMoveWidget(placement.appWidgetId, col, row)
                                    },
                                    onResizeCommit = { w, h, constraints ->
                                        onResizeWidget(placement.appWidgetId, w, h, constraints)
                                    }
                                )
                            }
                        }
                    }

                    // Small '+' corner button when non-empty
                    FilledIconButton(
                        onClick = onAddWidgetClick,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = skin.numeralColor.copy(alpha = 0.9f),
                            contentColor = skin.plateBase
                        ),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                            .size(34.dp)
                            .semantics { contentDescription = "Add widget" }
                            .testTag("widgets_corner_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add widget",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (statusMessage != null) {
                Surface(
                    color = skin.plateBase,
                    shape = RoundedCornerShape(10.dp),
                    tonalElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .testTag("widgets_status_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = skin.numeralColor,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onDismissStatusMessage) {
                            Text("OK", color = skin.numeralColor)
                        }
                    }
                }
            }
        }

        // Dedicated 24dp edge strips outside widget touch areas so horizontal pager swipe always works
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(24.dp)
                .fillMaxHeight()
                .testTag("widgets_left_edge_strip")
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(24.dp)
                .fillMaxHeight()
                .testTag("widgets_right_edge_strip")
        )
    }
}

@Composable
private fun WidgetGridTile(
    placement: WidgetPlacement,
    allWidgets: List<WidgetPlacement>,
    cellWidthDp: Dp,
    cellHeightDp: Dp,
    cellGapDp: Dp,
    hostController: WidgetHostController,
    providerChangeTick: Int,
    isEditing: Boolean,
    onEnterEditMode: () -> Unit,
    onExitEditMode: () -> Unit,
    onActiveGestureChange: (Boolean) -> Unit,
    onRebindClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onMoveCommit: (col: Int, row: Int) -> Unit,
    onResizeCommit: (widthCells: Int, heightCells: Int, constraints: WidgetSizeConstraints) -> Unit
) {
    val skin = RotaryTheme.skin
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current

    val cellStepX = with(density) { (cellWidthDp + cellGapDp).toPx() }.coerceAtLeast(1f)
    val cellStepY = with(density) { (cellHeightDp + cellGapDp).toPx() }.coerceAtLeast(1f)

    val providerInfo = remember(
        placement.appWidgetId,
        placement.providerPackage,
        placement.providerClass,
        placement.userSerial,
        placement.needsRebind,
        providerChangeTick
    ) {
        if (placement.needsRebind) {
            null
        } else {
            hostController.getAppWidgetInfo(placement.appWidgetId)
                ?: hostController.findProviderInfo(
                    placement.providerPackage,
                    placement.providerClass,
                    placement.userSerial
                )
        }
    }

    val constraints = remember(providerInfo, placement.widthCells, placement.heightCells) {
        if (providerInfo != null) {
            hostController.getSizeConstraints(providerInfo)
        } else {
            WidgetSizeConstraints(
                minWidthCells = 1,
                maxWidthCells = WidgetGridMath.GRID_COLUMNS,
                minHeightCells = 1,
                maxHeightCells = WidgetGridMath.MAX_HEIGHT_CELLS,
                defaultWidthCells = placement.widthCells,
                defaultHeightCells = placement.heightCells
            )
        }
    }

    var dragOffsetX by remember(placement) { mutableFloatStateOf(0f) }
    var dragOffsetY by remember(placement) { mutableFloatStateOf(0f) }
    var resizeOffsetX by remember(placement) { mutableFloatStateOf(0f) }
    var resizeOffsetY by remember(placement) { mutableFloatStateOf(0f) }
    var isDraggingMove by remember(placement) { mutableStateOf(false) }
    var isDraggingResize by remember(placement) { mutableStateOf(false) }
    var showAdjustMenu by remember(placement.appWidgetId, isEditing) { mutableStateOf(false) }

    val previewCol = if (isDraggingMove) {
        (placement.col + (dragOffsetX / cellStepX).roundToInt())
            .coerceIn(0, (WidgetGridMath.GRID_COLUMNS - placement.widthCells).coerceAtLeast(0))
    } else {
        placement.col
    }
    val previewRow = if (isDraggingMove) {
        (placement.row + (dragOffsetY / cellStepY).roundToInt()).coerceAtLeast(0)
    } else {
        placement.row
    }
    val previewW = if (isDraggingResize) {
        (placement.widthCells + (resizeOffsetX / cellStepX).roundToInt())
            .coerceIn(constraints.minWidthCells, constraints.maxWidthCells)
            .coerceIn(1, WidgetGridMath.GRID_COLUMNS - placement.col)
    } else {
        placement.widthCells
    }
    val previewH = if (isDraggingResize) {
        (placement.heightCells + (resizeOffsetY / cellStepY).roundToInt())
            .coerceIn(constraints.minHeightCells, constraints.maxHeightCells)
            .coerceAtLeast(1)
    } else {
        placement.heightCells
    }

    val previewValid = WidgetGridMath.canPlace(
        col = previewCol,
        row = previewRow,
        widthCells = previewW,
        heightCells = previewH,
        existing = allWidgets,
        ignoreWidgetId = placement.appWidgetId
    )

    val displayCol = if (isDraggingMove && previewValid) previewCol else placement.col
    val displayRow = if (isDraggingMove && previewValid) previewRow else placement.row
    val displayW = if (isDraggingResize && previewValid) previewW else placement.widthCells
    val displayH = if (isDraggingResize && previewValid) previewH else placement.heightCells

    val xDp = (cellWidthDp + cellGapDp) * displayCol
    val yDp = (cellHeightDp + cellGapDp) * displayRow
    val tileWidthDp = cellWidthDp * displayW + cellGapDp * (displayW - 1)
    val tileHeightDp = cellHeightDp * displayH + cellGapDp * (displayH - 1)

    Box(
        modifier = Modifier
            .offset(x = xDp, y = yDp)
            .size(width = tileWidthDp, height = tileHeightDp)
            .testTag("widget_tile_${placement.appWidgetId}")
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (!isEditing) {
                        Modifier.pointerInput(placement.appWidgetId, isEditing) {
                            val longPressTimeoutMs = viewConfiguration.longPressTimeoutMillis
                            val slop = viewConfiguration.touchSlop
                            awaitEachGesture {
                                val down = awaitFirstDown(
                                    requireUnconsumed = false,
                                    pass = PointerEventPass.Initial
                                )
                                val downPos = down.position
                                val downId = down.id
                                var moved = false
                                val completedBeforeTimeout = withTimeoutOrNull(longPressTimeoutMs) {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        val change = event.changes.firstOrNull { it.id == downId }
                                        if (change == null || !change.pressed) {
                                            return@withTimeoutOrNull true
                                        }
                                        if ((change.position - downPos).getDistance() > slop) {
                                            moved = true
                                            return@withTimeoutOrNull true
                                        }
                                    }
                                    @Suppress("UNREACHABLE_CODE")
                                    true
                                } == true
                                if (!completedBeforeTimeout && !moved) {
                                    onEnterEditMode()
                                    // Consume up event so AndroidView doesn't also fire click on finger release
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        event.changes.forEach { it.consume() }
                                        if (event.changes.none { it.pressed }) break
                                    }
                                }
                            }
                        }
                    } else {
                        Modifier
                    }
                ),
            shape = RoundedCornerShape(12.dp),
            color = skin.plateBase.copy(alpha = 0.55f)
        ) {
            when {
                placement.needsRebind -> {
                    WidgetRebindCard(
                        className = placement.providerClass.substringAfterLast('.'),
                        onRebindClick = onRebindClick,
                        onRemoveClick = onRemoveClick
                    )
                }

                providerInfo == null -> {
                    WidgetUnavailableCard(
                        appWidgetId = placement.appWidgetId,
                        onRemoveClick = onRemoveClick
                    )
                }

                else -> {
                    var hostViewRef by remember { mutableStateOf<AppWidgetHostView?>(null) }
                    LaunchedEffect(hostViewRef, tileWidthDp, tileHeightDp, configuration.orientation) {
                        val view = hostViewRef ?: return@LaunchedEffect
                        hostController.updateWidgetSize(
                            view = view,
                            widthDp = tileWidthDp.value.roundToInt(),
                            heightDp = tileHeightDp.value.roundToInt()
                        )
                    }
                    AndroidView(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                            .testTag("widget_host_view_${placement.appWidgetId}"),
                        factory = { ctx ->
                            hostController.createHostView(ctx, placement.appWidgetId, providerInfo)
                                .also { created ->
                                    hostViewRef = created
                                    hostController.updateWidgetSize(
                                        created,
                                        tileWidthDp.value.roundToInt(),
                                        tileHeightDp.value.roundToInt()
                                    )
                                }
                        },
                        update = { view ->
                            hostViewRef = view
                            hostController.updateWidgetSize(
                                view,
                                tileWidthDp.value.roundToInt(),
                                tileHeightDp.value.roundToInt()
                            )
                        }
                    )
                }
            }
        }

        if (isEditing) {
            val borderColor = if ((isDraggingMove || isDraggingResize) && !previewValid) {
                MaterialTheme.colorScheme.error
            } else {
                skin.numeralColor
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(skin.plateBase.copy(alpha = 0.25f))
                    .border(2.dp, borderColor, RoundedCornerShape(12.dp))
                    .pointerInput(placement) {
                        detectDragGestures(
                            onDragStart = {
                                isDraggingMove = true
                                dragOffsetX = 0f
                                dragOffsetY = 0f
                                onActiveGestureChange(true)
                            },
                            onDragEnd = {
                                val targetCol = (placement.col + (dragOffsetX / cellStepX).roundToInt())
                                    .coerceIn(0, (WidgetGridMath.GRID_COLUMNS - placement.widthCells).coerceAtLeast(0))
                                val targetRow = (placement.row + (dragOffsetY / cellStepY).roundToInt())
                                    .coerceAtLeast(0)
                                isDraggingMove = false
                                dragOffsetX = 0f
                                dragOffsetY = 0f
                                onActiveGestureChange(false)
                                onMoveCommit(targetCol, targetRow)
                            },
                            onDragCancel = {
                                isDraggingMove = false
                                dragOffsetX = 0f
                                dragOffsetY = 0f
                                onActiveGestureChange(false)
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragOffsetX += dragAmount.x
                                dragOffsetY += dragAmount.y
                            }
                        )
                    }
                    .testTag("widget_edit_overlay_${placement.appWidgetId}")
            ) {
                // Remove (X) button
                FilledIconButton(
                    onClick = onRemoveClick,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(28.dp)
                        .semantics { contentDescription = "Remove widget" }
                        .testTag("widget_remove_${placement.appWidgetId}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove widget",
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Non-drag Move / Resize Accessibility Menu
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                ) {
                    FilledIconButton(
                        onClick = { showAdjustMenu = true },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = skin.plateBase,
                            contentColor = skin.numeralColor
                        ),
                        modifier = Modifier
                            .size(28.dp)
                            .semantics { contentDescription = "Move or resize widget" }
                            .testTag("widget_adjust_${placement.appWidgetId}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenWith,
                            contentDescription = "Move or resize widget",
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showAdjustMenu,
                        onDismissRequest = { showAdjustMenu = false }
                    ) {
                        val canLeft = WidgetGridMath.tryMove(allWidgets, placement.appWidgetId, placement.col - 1, placement.row) != null
                        val canRight = WidgetGridMath.tryMove(allWidgets, placement.appWidgetId, placement.col + 1, placement.row) != null
                        val canUp = WidgetGridMath.tryMove(allWidgets, placement.appWidgetId, placement.col, placement.row - 1) != null
                        val canDown = WidgetGridMath.tryMove(allWidgets, placement.appWidgetId, placement.col, placement.row + 1) != null

                        val canWider = WidgetGridMath.tryResize(allWidgets, placement.appWidgetId, placement.widthCells + 1, placement.heightCells, constraints) != null &&
                            placement.widthCells < constraints.maxWidthCells
                        val canNarrower = WidgetGridMath.tryResize(allWidgets, placement.appWidgetId, placement.widthCells - 1, placement.heightCells, constraints) != null &&
                            placement.widthCells > constraints.minWidthCells
                        val canTaller = WidgetGridMath.tryResize(allWidgets, placement.appWidgetId, placement.widthCells, placement.heightCells + 1, constraints) != null &&
                            placement.heightCells < constraints.maxHeightCells
                        val canShorter = WidgetGridMath.tryResize(allWidgets, placement.appWidgetId, placement.widthCells, placement.heightCells - 1, constraints) != null &&
                            placement.heightCells > constraints.minHeightCells

                        DropdownMenuItem(
                            text = { Text("Move left") },
                            enabled = canLeft,
                            onClick = {
                                onMoveCommit(placement.col - 1, placement.row)
                                showAdjustMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Move right") },
                            enabled = canRight,
                            onClick = {
                                onMoveCommit(placement.col + 1, placement.row)
                                showAdjustMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Move up") },
                            enabled = canUp,
                            onClick = {
                                onMoveCommit(placement.col, placement.row - 1)
                                showAdjustMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Move down") },
                            enabled = canDown,
                            onClick = {
                                onMoveCommit(placement.col, placement.row + 1)
                                showAdjustMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Wider (+1 col)") },
                            enabled = canWider,
                            onClick = {
                                onResizeCommit(placement.widthCells + 1, placement.heightCells, constraints)
                                showAdjustMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Narrower (-1 col)") },
                            enabled = canNarrower,
                            onClick = {
                                onResizeCommit(placement.widthCells - 1, placement.heightCells, constraints)
                                showAdjustMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Taller (+1 row)") },
                            enabled = canTaller,
                            onClick = {
                                onResizeCommit(placement.widthCells, placement.heightCells + 1, constraints)
                                showAdjustMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Shorter (-1 row)") },
                            enabled = canShorter,
                            onClick = {
                                onResizeCommit(placement.widthCells, placement.heightCells - 1, constraints)
                                showAdjustMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Done editing") },
                            onClick = {
                                showAdjustMenu = false
                                onExitEditMode()
                            }
                        )
                    }
                }

                // Bottom-left visual corner marker
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(skin.numeralColor.copy(alpha = 0.7f))
                )

                // Bottom-right interactive corner resize handle
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(26.dp)
                        .semantics { contentDescription = "Resize widget handle" }
                        .pointerInput(placement, constraints) {
                            detectDragGestures(
                                onDragStart = {
                                    isDraggingResize = true
                                    resizeOffsetX = 0f
                                    resizeOffsetY = 0f
                                    onActiveGestureChange(true)
                                },
                                onDragEnd = {
                                    val targetW = (placement.widthCells + (resizeOffsetX / cellStepX).roundToInt())
                                        .coerceIn(constraints.minWidthCells, constraints.maxWidthCells)
                                    val targetH = (placement.heightCells + (resizeOffsetY / cellStepY).roundToInt())
                                        .coerceIn(constraints.minHeightCells, constraints.maxHeightCells)
                                    isDraggingResize = false
                                    resizeOffsetX = 0f
                                    resizeOffsetY = 0f
                                    onActiveGestureChange(false)
                                    onResizeCommit(targetW, targetH, constraints)
                                },
                                onDragCancel = {
                                    isDraggingResize = false
                                    resizeOffsetX = 0f
                                    resizeOffsetY = 0f
                                    onActiveGestureChange(false)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    resizeOffsetX += dragAmount.x
                                    resizeOffsetY += dragAmount.y
                                }
                            )
                        }
                        .testTag("widget_resize_handle_${placement.appWidgetId}"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(skin.numeralColor)
                            .border(1.5.dp, skin.plateBase, CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun WidgetUnavailableCard(
    appWidgetId: Int,
    onRemoveClick: () -> Unit
) {
    val skin = RotaryTheme.skin
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
            .testTag("widget_unavailable_$appWidgetId"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.WarningAmber,
            contentDescription = null,
            tint = skin.notepadHint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Widget unavailable",
            style = MaterialTheme.typography.labelMedium,
            color = skin.notepadText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedButton(
            onClick = onRemoveClick,
            modifier = Modifier
                .semantics { contentDescription = "Remove unavailable widget" }
                .testTag("widget_unavailable_remove_$appWidgetId")
        ) {
            Text("Remove", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun WidgetRebindCard(
    className: String,
    onRebindClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    val skin = RotaryTheme.skin
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Restore: $className",
            style = MaterialTheme.typography.labelMedium,
            color = skin.notepadText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = onRebindClick) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Re-add", style = MaterialTheme.typography.labelSmall)
            }
            OutlinedButton(onClick = onRemoveClick) {
                Text("Remove", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
