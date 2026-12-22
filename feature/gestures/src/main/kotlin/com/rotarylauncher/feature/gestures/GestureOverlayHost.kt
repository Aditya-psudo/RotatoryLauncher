package com.rotarylauncher.feature.gestures

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rotarylauncher.core.model.GestureAction
import com.rotarylauncher.core.model.GestureTrigger
import com.rotarylauncher.core.model.OverlayState
import com.rotarylauncher.core.model.SettingsZone
import com.rotarylauncher.core.ui.haptics.rememberHapticEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot

@Composable
fun LauncherGestureHost(
    overlayState: OverlayState,
    notepadBoundsInRoot: Rect,
    dividerBoundsInRoot: Rect,
    dialCenterInRoot: Offset?,
    dialRadiusPx: Float,
    modifier: Modifier = Modifier,
    viewModel: GestureHostViewModel = viewModel(),
    content: @Composable (
        onFingerStopLongPress: (Offset) -> Unit,
        onDialHalfSwipe: (dxPx: Float, dyPx: Float, durationMs: Long) -> Boolean
    ) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pendingPermission by viewModel.pendingPermissionPrompt.collectAsStateWithLifecycle()
    val notice by viewModel.ghostOrErrorNotice.collectAsStateWithLifecycle()
    val hapticEngine = rememberHapticEngine()
    val view = LocalView.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val edgeMarginPx = with(density) { 24.dp.toPx() }
    val latestOverlay by rememberUpdatedState(overlayState)
    val latestNotepadBounds by rememberUpdatedState(notepadBoundsInRoot)
    val latestDividerBounds by rememberUpdatedState(dividerBoundsInRoot)
    val latestDialCenter by rememberUpdatedState(dialCenterInRoot)
    val latestDialRadius by rememberUpdatedState(dialRadiusPx)
    val latestUiState by rememberUpdatedState(uiState)

    val tapHistory = remember { longArrayOf(0L) }

    val onFingerStopLongPress: (Offset) -> Unit = { rootPos ->
        viewModel.dispatchTrigger(
            trigger = GestureTrigger.LongPress(SettingsZone.FingerStopOrnament),
            originX = rootPos.x,
            originY = rootPos.y
        )
    }

    // Swipe callback invoked when a swipe originates on the dial plate or fast-promoted from a dial hole.
    // Intentionally emits NO haptics (Prompt 1 Part 2).
    val onDialHalfSwipe: (Float, Float, Long) -> Boolean = { dxPx, dyPx, durationMs ->
        val trigger = GestureClassifier.classifySwipe(
            dxPx = dxPx,
            dyPx = dyPx,
            durationMs = durationMs,
            density = density.density,
            sensitivity = latestUiState.settings.gestureSensitivity
        )
        if (trigger != null) {
            viewModel.dispatchTrigger(trigger)
        } else {
            false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(edgeMarginPx) {
                val touchSlop = viewConfiguration.touchSlop
                awaitPointerEventScope {
                    while (true) {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Main)
                        if (latestOverlay != OverlayState.None) continue

                        val pos = down.position
                        val containerWidth = size.width.toFloat()
                        if (!GestureClassifier.isInsideSafeArea(pos.x, containerWidth, edgeMarginPx)) {
                            continue
                        }

                        // Notepad text area keeps vertical scrolling and long-press text selection.
                        if (latestNotepadBounds.contains(pos)) {
                            continue
                        }

                        // Touches starting on the dial circle belong to the dial (including hole-swipe promotion).
                        val dCenter = latestDialCenter
                        val dRadius = latestDialRadius
                        if (dCenter != null && dRadius > 0f) {
                            val distToDial = hypot(pos.x - dCenter.x, pos.y - dCenter.y)
                            if (distToDial <= dRadius) {
                                continue
                            }
                        }

                        val inDivider = latestDividerBounds.contains(pos)
                        val emptyBgSettingsTrigger = GestureTrigger.LongPress(SettingsZone.EmptyBackground)
                        val resolvedLongPressTrigger = when {
                            inDivider -> GestureTrigger.LongPress(SettingsZone.DividerHandle)
                            (latestUiState.bindings[emptyBgSettingsTrigger] ?: GestureAction.None) != GestureAction.None ->
                                emptyBgSettingsTrigger
                            else -> GestureTrigger.LongPressBackground
                        }
                        val longPressBound =
                            (latestUiState.bindings[resolvedLongPressTrigger] ?: GestureAction.None) != GestureAction.None

                        var longPressFired = false
                        val longPressJob = if (longPressBound) {
                            scope.launch {
                                delay(latestUiState.settings.settingsHoldTimeMs.toLong())
                                longPressFired = true
                                hapticEngine.confirm(latestUiState.settings.hapticProfile, view)
                                viewModel.dispatchTrigger(resolvedLongPressTrigger, pos.x, pos.y)
                            }
                        } else null

                        val downTimeMs = System.currentTimeMillis()
                        var maxDragDist = 0f

                        // Track multi-touch for TwoFingerSwipeLeft / TwoFingerSwipeRight
                        val pointerStarts = mutableMapOf<PointerId, Offset>(down.id to pos)
                        val pointerEnds = mutableMapOf<PointerId, Offset>(down.id to pos)
                        var twoFingerEngaged = false

                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            for (change in event.changes) {
                                if (change.pressed && change.id !in pointerStarts) {
                                    val p = change.position
                                    // Two-finger gestures must not trigger if second finger lands in notepad or dial circle.
                                    val inNotepad = latestNotepadBounds.contains(p)
                                    val inDial = dCenter != null && dRadius > 0f &&
                                        hypot(p.x - dCenter.x, p.y - dCenter.y) <= dRadius
                                    if (!inNotepad && !inDial) {
                                        pointerStarts[change.id] = p
                                        pointerEnds[change.id] = p
                                        if (pointerStarts.size >= 2) {
                                            twoFingerEngaged = true
                                            longPressJob?.cancel()
                                        }
                                    }
                                }
                                if (change.id in pointerStarts) {
                                    pointerEnds[change.id] = change.position
                                }
                            }

                            val primary = event.changes.firstOrNull { it.id == down.id }
                            if (primary != null) {
                                val dist = (primary.position - pos).getDistance()
                                if (dist > maxDragDist) maxDragDist = dist
                                if (maxDragDist > touchSlop) {
                                    longPressJob?.cancel()
                                }
                            }

                            val anyStillPressed = event.changes.any { it.pressed && it.id in pointerStarts }
                            if (!anyStillPressed) {
                                longPressJob?.cancel()
                                if (longPressFired) break

                                val elapsed = System.currentTimeMillis() - downTimeMs
                                if (twoFingerEngaged && pointerStarts.size >= 2) {
                                    val ids = pointerStarts.keys.take(2)
                                    val d1 = pointerEnds[ids[0]]!! - pointerStarts[ids[0]]!!
                                    val d2 = pointerEnds[ids[1]]!! - pointerStarts[ids[1]]!!
                                    val twoFingerTrigger = GestureClassifier.classifyTwoFingerSwipe(
                                        dx1Px = d1.x,
                                        dy1Px = d1.y,
                                        dx2Px = d2.x,
                                        dy2Px = d2.y,
                                        durationMs = elapsed,
                                        density = density.density,
                                        sensitivity = latestUiState.settings.gestureSensitivity
                                    )
                                    if (twoFingerTrigger != null && viewModel.dispatchTrigger(twoFingerTrigger)) {
                                        event.changes.forEach { it.consume() }
                                    }
                                } else {
                                    val endPos = pointerEnds[down.id] ?: pos
                                    val delta = endPos - pos
                                    val swipeTrigger = GestureClassifier.classifySwipe(
                                        dxPx = delta.x,
                                        dyPx = delta.y,
                                        durationMs = elapsed,
                                        density = density.density,
                                        sensitivity = latestUiState.settings.gestureSensitivity
                                    )
                                    if (swipeTrigger != null) {
                                        // Swipe paths must NOT trigger haptics.
                                        if (viewModel.dispatchTrigger(swipeTrigger)) {
                                            primary?.consume()
                                        }
                                    } else if (maxDragDist <= touchSlop && !inDivider) {
                                        val now = System.currentTimeMillis()
                                        if (now - tapHistory[0] in 40L..320L) {
                                            tapHistory[0] = 0L
                                            if (viewModel.dispatchTrigger(GestureTrigger.DoubleTapBackground)) {
                                                primary?.consume()
                                            }
                                        } else {
                                            tapHistory[0] = now
                                        }
                                    }
                                }
                                break
                            }
                        }
                    }
                }
            }
    ) {
        content(onFingerStopLongPress, onDialHalfSwipe)

        notice?.let { msg ->
            LaunchedEffect(msg) {
                delay(2800L)
                viewModel.dismissNotice()
            }
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                action = {
                    TextButton(onClick = { viewModel.dismissNotice() }) {
                        Text("OK")
                    }
                }
            ) {
                Text(msg)
            }
        }
    }

    pendingPermission?.let { prompt ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissPermissionPrompt() },
            title = { Text(prompt.permissionTitle) },
            text = { Text(prompt.explanation) },
            confirmButton = {
                Button(onClick = {
                    viewModel.dismissPermissionPrompt()
                    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching { context.startActivity(intent) }
                }) {
                    Text("Open Accessibility Settings")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissPermissionPrompt() }) {
                    Text("Not now")
                }
            }
        )
    }
}
