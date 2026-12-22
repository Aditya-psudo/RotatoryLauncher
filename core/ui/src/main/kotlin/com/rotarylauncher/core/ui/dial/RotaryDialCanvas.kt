package com.rotarylauncher.core.ui.dial

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Typeface
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.rotarylauncher.core.model.AppEntry
import com.rotarylauncher.core.model.DialDisplayMode
import com.rotarylauncher.core.model.DialGeometry
import com.rotarylauncher.core.model.DialHit
import com.rotarylauncher.core.model.DialInteractionMode
import com.rotarylauncher.core.model.DialMapping
import com.rotarylauncher.core.model.DialRingSpec
import com.rotarylauncher.core.model.DialRingStyle
import com.rotarylauncher.core.model.IconShapeConfig
import com.rotarylauncher.core.model.LauncherSettings
import com.rotarylauncher.core.model.RingEdgeStyle
import com.rotarylauncher.core.ui.haptics.rememberHapticEngine
import com.rotarylauncher.core.ui.icons.ShapedAppIcon
import com.rotarylauncher.core.ui.theme.DialSkin
import com.rotarylauncher.core.ui.theme.DialSkins
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

data class DialSlotState(
    val digit: Int,
    val mapping: DialMapping?,
    val appEntry: AppEntry?,
    val isInstalled: Boolean,
    val ringColorArgb: Int? = null
)

object DialRingDefaults {
    const val GHOST_RING_COLOR_ARGB = 0xFF6E6E73.toInt()
    const val DEFAULT_RING_COLOR_ARGB = 0xFFD4AF37.toInt()
}

private object RotaryMotionMath {
    private const val STOP_TOLERANCE_DEG = 12f
    private const val HAPTIC_TICK_STEP_DEG = 30f

    fun pointerAngleDeg(dx: Float, dy: Float): Float {
        val raw = (-atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat()
        return DialGeometry.normalizeAngleDeg(raw)
    }

    fun stepClockwise(current: Float, prevDeg: Float, nextDeg: Float, digit: Int): Float {
        var diff = (nextDeg - prevDeg) % 360f
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f
        return (current - diff).coerceIn(0f, DialGeometry.angleForDigitDeg(digit))
    }

    fun reachedStop(rotDeg: Float, digit: Int): Boolean {
        return rotDeg >= DialGeometry.angleForDigitDeg(digit) - STOP_TOLERANCE_DEG
    }

    fun crossedTick(prevDeg: Float, nextDeg: Float): Boolean {
        return floor(prevDeg / HAPTIC_TICK_STEP_DEG).toInt() != floor(nextDeg / HAPTIC_TICK_STEP_DEG).toInt()
    }
}

@Composable
fun RotaryDialCanvas(
    slots: Map<Int, DialSlotState>,
    settings: LauncherSettings,
    loadIcon: suspend (AppEntry, IconShapeConfig, Int) -> Bitmap?,
    modifier: Modifier = Modifier,
    maxDiameter: Dp = 380.dp,
    interactive: Boolean = true,
    previewRevealSignal: Int = 0,
    homeResetSignal: Int = 0,
    onLaunchSlot: (Int) -> Boolean = { false },
    onRequestAssignSlot: (digit: Int, isGhost: Boolean) -> Unit = { _, _ -> },
    onMagnifierHoldStart: (dialCenterInRoot: Offset) -> Unit = {},
    onMagnifierHoldMove: (offsetFromDialCenter: Offset) -> Unit = {},
    onMagnifierHoldEnd: (offsetFromDialCenter: Offset) -> Unit = {},
    onMagnifierHoldCancel: () -> Unit = {},
    onMagnifierTap: () -> Unit = {},
    onLongPressAlphabetRingFallback: () -> Unit = {},
    onFingerStopLongPress: (rootOffset: Offset) -> Unit = {},
    onDialHalfSwipe: (dxPx: Float, dyPx: Float, durationMs: Long) -> Boolean = { _, _, _ -> false },
    onDialCenterChanged: (dialCenterInRoot: Offset, dialRadiusPx: Float) -> Unit = { _, _ -> }
) {
    val skin = DialSkins.forId(settings.dialSkin)
    val hapticEngine = rememberHapticEngine()
    val view = LocalView.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val isScreenReaderActive = remember(context) {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        am?.isEnabled == true && am.isTouchExplorationEnabled
    }

    val reducedMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }

    val rotationAnimatable = remember { Animatable(0f) }
    val revealAlpha = remember { Animatable(0f) }
    val segmentPulseAnim = remember { Animatable(0f) }

    var activeDigit by remember { mutableIntStateOf(-1) }
    var longPressedEmptyDigit by remember { mutableIntStateOf(-1) }
    var revealAllMode by remember { mutableStateOf(false) }
    var quickRevealDigit by remember { mutableIntStateOf(-1) }
    var pulsedDigit by remember { mutableIntStateOf(-1) }
    var revealHideJob by remember { mutableStateOf<Job?>(null) }

    val latestSlots by rememberUpdatedState(slots)
    val latestSettings by rememberUpdatedState(settings)
    val latestOnMagnifierHoldStart by rememberUpdatedState(onMagnifierHoldStart)
    val latestOnMagnifierHoldMove by rememberUpdatedState(onMagnifierHoldMove)
    val latestOnMagnifierHoldEnd by rememberUpdatedState(onMagnifierHoldEnd)
    val latestOnMagnifierHoldCancel by rememberUpdatedState(onMagnifierHoldCancel)
    val latestOnMagnifierTap by rememberUpdatedState(onMagnifierTap)
    val latestOnFingerStopLongPress by rememberUpdatedState(onFingerStopLongPress)
    val latestOnDialHalfSwipe by rememberUpdatedState(onDialHalfSwipe)

    fun triggerRevealShow(allSlots: Boolean, focusDigit: Int = -1) {
        val currentSettings = latestSettings
        if (!currentSettings.revealAppsOnMove) return
        revealHideJob?.cancel()
        revealAllMode = allSlots
        quickRevealDigit = focusDigit
        scope.launch {
            revealAlpha.snapTo(1f)
        }
        if (focusDigit in 0..9 &&
            currentSettings.dialRingEnabled &&
            (currentSettings.dialRingStyle == DialRingStyle.EntireRing || currentSettings.dialRingStyle == DialRingStyle.Both)
        ) {
            if (pulsedDigit != focusDigit) {
                pulsedDigit = focusDigit
                scope.launch {
                    segmentPulseAnim.snapTo(1f)
                    val duration = if (reducedMotion) 0 else 280
                    segmentPulseAnim.animateTo(0f, tween(durationMillis = duration))
                }
            }
        }
    }

    fun scheduleRevealHide() {
        revealHideJob?.cancel()
        revealHideJob = scope.launch {
            delay(DialRingSpec.REVEAL_HOLD_AFTER_STOP_MS)
            if (reducedMotion) {
                revealAlpha.snapTo(0f)
            } else {
                revealAlpha.animateTo(0f, tween(durationMillis = DialRingSpec.REVEAL_FADE_OUT_MS))
            }
            revealAllMode = false
            quickRevealDigit = -1
            pulsedDigit = -1
        }
    }

    LaunchedEffect(homeResetSignal) {
        if (homeResetSignal > 0) {
            revealHideJob?.cancel()
            rotationAnimatable.snapTo(0f)
            revealAlpha.snapTo(0f)
            activeDigit = -1
            revealAllMode = false
            quickRevealDigit = -1
        }
    }

    LaunchedEffect(previewRevealSignal) {
        if (previewRevealSignal > 0) {
            triggerRevealShow(allSlots = true, focusDigit = 1)
            scheduleRevealHide()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("dial_container"),
        contentAlignment = Alignment.Center
    ) {
        val maxSide = min(maxWidth, maxHeight)
        val dialDiameter = (maxSide * 0.92f).coerceAtMost(maxDiameter) * settings.dialScale
        val dialDiameterPx = with(density) { dialDiameter.toPx() }
        val dialRadiusPx = dialDiameterPx / 2f
        var rootTopLeft by remember { mutableStateOf(Offset.Zero) }

        val interactionModifier = if (!interactive) {
            Modifier
        } else {
            Modifier.pointerInput(dialRadiusPx, isScreenReaderActive) {
                val center = Offset(dialRadiusPx, dialRadiusPx)
                val touchSlop = viewConfiguration.touchSlop
                val swipeThresholdPx = with(density) { 48.dp.toPx() }
                val holeHoldTimeoutMs = 500L

                awaitPointerEventScope {
                    while (true) {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Main)
                        val relDown = down.position - center
                        val hit = DialGeometry.hitTest(relDown.x, relDown.y, dialRadiusPx)
                        if (hit == DialHit.Outside) {
                            continue
                        }

                        down.consume()
                        val downTimeMs = System.currentTimeMillis()

                        when (hit) {
                            is DialHit.DigitHole -> {
                                /**
                                 * Dial-hole vs swipe conflict rule:
                                 * - In AuthenticRotary mode on an installed mapped hole, drag rotates the
                                 *   dial plate toward the finger stop (and activates Reveal on Move).
                                 * - Otherwise (QuickTap mode, empty slot, or ghost slot), if the finger
                                 *   moves across holes in QuickTap it reveals the hole under the finger;
                                 *   if it moves past 48 dp before 500 ms hold, it promotes to a dial-half swipe
                                 *   (without swipe haptics). Normal taps launch immediately with zero delay.
                                 */
                                val digit = hit.digit
                                activeDigit = digit
                                val slot = latestSlots[digit]
                                val useAuthentic = latestSettings.dialInteractionMode == DialInteractionMode.AuthenticRotary &&
                                    !isScreenReaderActive &&
                                    slot?.mapping != null &&
                                    slot.isInstalled

                                var longPressFired = false
                                val longPressJob = scope.launch {
                                    delay(holeHoldTimeoutMs)
                                    longPressFired = true
                                    if (slot?.mapping == null) {
                                        longPressedEmptyDigit = digit
                                    }
                                    hapticEngine.confirm(latestSettings.hapticProfile, view)
                                    activeDigit = -1
                                    onRequestAssignSlot(digit, slot?.mapping != null && !slot.isInstalled)
                                }

                                var movedPastSlop = false
                                var draggingRotary = false
                                var promotedToSwipe = false
                                var prevAngleDeg = RotaryMotionMath.pointerAngleDeg(relDown.x, relDown.y)
                                var currentRotDeg = 0f
                                var lastTickAngleDeg = 0f

                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Main)
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        change.consume()
                                        longPressJob.cancel()
                                        if (promotedToSwipe) {
                                            val delta = change.position - down.position
                                            val elapsed = System.currentTimeMillis() - downTimeMs
                                            latestOnDialHalfSwipe(delta.x, delta.y, elapsed)
                                            if (latestSettings.revealAppsOnMove) scheduleRevealHide()
                                        } else if (draggingRotary) {
                                            val shouldLaunch = RotaryMotionMath.reachedStop(currentRotDeg, digit)
                                            if (shouldLaunch) {
                                                hapticEngine.confirm(latestSettings.hapticProfile, view)
                                                onLaunchSlot(digit)
                                            }
                                            scope.launch {
                                                var lastSpringTick = rotationAnimatable.value
                                                rotationAnimatable.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                                        stiffness = Spring.StiffnessMediumLow
                                                    )
                                                ) {
                                                    if (RotaryMotionMath.crossedTick(lastSpringTick, value)) {
                                                        hapticEngine.tick(latestSettings.hapticProfile, view)
                                                        lastSpringTick = value
                                                    }
                                                }
                                                if (latestSettings.revealAppsOnMove) {
                                                    scheduleRevealHide()
                                                }
                                            }
                                        } else if (!longPressFired && !movedPastSlop) {
                                            if (slot?.mapping == null) {
                                                onRequestAssignSlot(digit, false)
                                            } else if (!slot.isInstalled) {
                                                onRequestAssignSlot(digit, true)
                                            } else if (!useAuthentic) {
                                                hapticEngine.tick(latestSettings.hapticProfile, view)
                                                onLaunchSlot(digit)
                                            }
                                        } else if (movedPastSlop && latestSettings.revealAppsOnMove) {
                                            scheduleRevealHide()
                                        }
                                        activeDigit = -1
                                        longPressedEmptyDigit = -1
                                        break
                                    }

                                    val distFromDown = (change.position - down.position).getDistance()
                                    if (distFromDown > touchSlop) {
                                        movedPastSlop = true
                                        longPressJob.cancel()
                                        if (useAuthentic) {
                                            if (!draggingRotary) {
                                                draggingRotary = true
                                                triggerRevealShow(allSlots = true, focusDigit = digit)
                                            }
                                        } else {
                                            if (latestSettings.revealAppsOnMove) {
                                                val relMove = change.position - center
                                                val hoverHit = DialGeometry.hitTest(relMove.x, relMove.y, dialRadiusPx)
                                                if (hoverHit is DialHit.DigitHole) {
                                                    triggerRevealShow(allSlots = false, focusDigit = hoverHit.digit)
                                                }
                                            }
                                            if (!longPressFired &&
                                                distFromDown >= swipeThresholdPx &&
                                                (System.currentTimeMillis() - downTimeMs) < holeHoldTimeoutMs
                                            ) {
                                                promotedToSwipe = true
                                                activeDigit = -1
                                            }
                                        }
                                    }

                                    if (draggingRotary) {
                                        change.consume()
                                        val rel = change.position - center
                                        val nextAngle = RotaryMotionMath.pointerAngleDeg(rel.x, rel.y)
                                        val nextRot = RotaryMotionMath.stepClockwise(
                                            current = currentRotDeg,
                                            prevDeg = prevAngleDeg,
                                            nextDeg = nextAngle,
                                            digit = digit
                                        )
                                        if (RotaryMotionMath.crossedTick(lastTickAngleDeg, nextRot)) {
                                            hapticEngine.tick(latestSettings.hapticProfile, view)
                                            lastTickAngleDeg = nextRot
                                        }
                                        currentRotDeg = nextRot
                                        prevAngleDeg = nextAngle
                                        scope.launch { rotationAnimatable.snapTo(nextRot) }
                                    }
                                }
                            }

                            DialHit.CentreCap -> {
                                var ringStarted = false
                                val holdJob = scope.launch {
                                    delay(latestSettings.magnifierHoldTimeMs.toLong())
                                    ringStarted = true
                                    hapticEngine.confirm(latestSettings.hapticProfile, view)
                                    latestOnMagnifierHoldStart(rootTopLeft + center)
                                }

                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Main)
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    val rel = change.position - center
                                    if (!change.pressed) {
                                        change.consume()
                                        holdJob.cancel()
                                        if (ringStarted) {
                                            latestOnMagnifierHoldEnd(rel)
                                        } else {
                                            val dist = (change.position - down.position).getDistance()
                                            if (dist <= touchSlop) {
                                                hapticEngine.tick(latestSettings.hapticProfile, view)
                                                latestOnMagnifierTap()
                                            }
                                        }
                                        break
                                    }

                                    if (ringStarted) {
                                        change.consume()
                                        latestOnMagnifierHoldMove(rel)
                                    } else {
                                        val dist = (change.position - down.position).getDistance()
                                        if (dist > dialRadiusPx * DialGeometry.CENTRE_CAP_RADIUS_RATIO) {
                                            holdJob.cancel()
                                            latestOnMagnifierHoldCancel()
                                            break
                                        }
                                    }
                                }
                            }

                            DialHit.FingerStop -> {
                                var fired = false
                                val holdJob = scope.launch {
                                    delay(latestSettings.settingsHoldTimeMs.toLong())
                                    fired = true
                                    hapticEngine.confirm(latestSettings.hapticProfile, view)
                                    latestOnFingerStopLongPress(rootTopLeft + down.position)
                                }
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Main)
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        holdJob.cancel()
                                        break
                                    }
                                    if ((change.position - down.position).getDistance() > touchSlop && !fired) {
                                        holdJob.cancel()
                                        break
                                    }
                                }
                            }

                            DialHit.PlateBackground -> {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Main)
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    val relMove = change.position - center
                                    if (change.pressed && latestSettings.revealAppsOnMove &&
                                        latestSettings.dialInteractionMode == DialInteractionMode.QuickTap
                                    ) {
                                        val hoverHit = DialGeometry.hitTest(relMove.x, relMove.y, dialRadiusPx)
                                        if (hoverHit is DialHit.DigitHole) {
                                            triggerRevealShow(allSlots = false, focusDigit = hoverHit.digit)
                                        }
                                    }
                                    if (!change.pressed) {
                                        if (latestSettings.revealAppsOnMove) scheduleRevealHide()
                                        val delta = change.position - down.position
                                        if (delta.getDistance() >= swipeThresholdPx) {
                                            val elapsed = System.currentTimeMillis() - downTimeMs
                                            if (latestOnDialHalfSwipe(delta.x, delta.y, elapsed)) {
                                                change.consume()
                                            }
                                        }
                                        break
                                    }
                                }
                            }

                            DialHit.Outside -> Unit
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .size(dialDiameter)
                .onGloballyPositioned { coords ->
                    rootTopLeft = coords.positionInRoot()
                    val centerInRoot = rootTopLeft + Offset(dialRadiusPx, dialRadiusPx)
                    onDialCenterChanged(centerInRoot, dialRadiusPx)
                }
                .testTag("rotary_dial")
                .then(interactionModifier)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawStaticPlate(skin)
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationZ = rotationAnimatable.value
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRotatingHolesAndNumerals(
                        skin = skin,
                        slots = slots,
                        displayMode = settings.dialDisplayMode,
                        dialRingEnabled = settings.dialRingEnabled,
                        dialRingStyle = settings.dialRingStyle,
                        activeDigit = activeDigit,
                        longPressedEmptyDigit = longPressedEmptyDigit,
                        pulsedDigit = pulsedDigit,
                        pulseAmount = segmentPulseAnim.value,
                        revealAppsOnMove = settings.revealAppsOnMove,
                        revealAllMode = revealAllMode,
                        quickRevealDigit = quickRevealDigit,
                        revealAlpha = revealAlpha.value
                    )
                }

                if (settings.dialDisplayMode != DialDisplayMode.NumeralOnly) {
                    val holeDiameterDp = dialDiameter * DialGeometry.HOLE_RADIUS_RATIO
                    val iconSizeDp = if (settings.dialDisplayMode == DialDisplayMode.IconOnly) {
                        holeDiameterDp * 0.72f
                    } else {
                        holeDiameterDp * 0.44f
                    }
                    val iconOffsetYRatio = if (settings.dialDisplayMode == DialDisplayMode.NumeralWithIcon) {
                        DialGeometry.HOLE_RADIUS_RATIO * 0.28f
                    } else {
                        0f
                    }

                    val staticDigits = DialGeometry.DIGITS_ORDER.filter { digit ->
                        val slot = slots[digit]
                        slot?.appEntry != null && slot.isInstalled
                    }
                    Layout(
                        modifier = Modifier.fillMaxSize(),
                        content = {
                            for (digit in staticDigits) {
                                val slot = slots[digit]!!
                                ShapedAppIcon(
                                    entry = slot.appEntry!!,
                                    shapeConfig = settings.iconShapeConfig,
                                    loadIcon = loadIcon,
                                    size = iconSizeDp
                                )
                            }
                        }
                    ) { measurables, constraints ->
                        val w = constraints.maxWidth
                        val h = constraints.maxHeight
                        val radius = minOf(w, h) / 2f
                        val cxDial = w / 2f
                        val cyDial = h / 2f
                        val childConstraints = constraints.copy(minWidth = 0, minHeight = 0)
                        val placeables = measurables.map { it.measure(childConstraints) }
                        layout(w, h) {
                            placeables.forEachIndexed { idx, placeable ->
                                val digit = staticDigits[idx]
                                val (nx, ny) = DialGeometry.holeCenterNormalized(digit)
                                val hx = cxDial + nx * radius
                                val hy = cyDial + ny * radius + iconOffsetYRatio * radius
                                placeable.placeRelative(
                                    x = (hx - placeable.width / 2f).roundToInt(),
                                    y = (hy - placeable.height / 2f).roundToInt()
                                )
                            }
                        }
                    }
                }

                if (settings.revealAppsOnMove && (revealAllMode || quickRevealDigit in 0..9)) {
                    val holeDiameterDp = dialDiameter * DialGeometry.HOLE_RADIUS_RATIO
                    val revealIconDp = holeDiameterDp * 0.54f
                    val boxSizeDp = holeDiameterDp * 0.96f

                    val revealedDigits = DialGeometry.DIGITS_ORDER.filter { digit ->
                        (revealAllMode || digit == quickRevealDigit) && slots[digit]?.mapping != null
                    }

                    Layout(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = revealAlpha.value }
                            .testTag("dial_reveal_layer"),
                        content = {
                            for (digit in revealedDigits) {
                                val slot = slots[digit]!!
                                val isGhost = !slot.isInstalled
                                val rawLabel = if (isGhost) "Removed" else slot.mapping!!.label.trim()
                                val shortLabel = if (rawLabel.length > 8) {
                                    rawLabel.take(7) + "…"
                                } else {
                                    rawLabel
                                }

                                Column(
                                    modifier = Modifier
                                        .size(boxSizeDp)
                                        .testTag("dial_reveal_slot_$digit"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                                ) {
                                    if (!isGhost && slot.appEntry != null) {
                                        ShapedAppIcon(
                                            entry = slot.appEntry,
                                            shapeConfig = settings.iconShapeConfig,
                                            loadIcon = loadIcon,
                                            size = revealIconDp
                                        )
                                    }
                                    Text(
                                        text = shortLabel,
                                        color = if (isGhost) Color(0xFFE06C5A) else skin.numeralGlowColor,
                                        fontSize = 8.sp,
                                        lineHeight = 9.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .widthIn(max = boxSizeDp)
                                            .background(
                                                color = skin.plateRimOuter.copy(alpha = 0.88f),
                                                shape = RoundedCornerShape(3.dp)
                                            )
                                            .padding(horizontal = 3.dp, vertical = 0.5.dp)
                                    )
                                }
                            }
                        }
                    ) { measurables, constraints ->
                        val w = constraints.maxWidth
                        val h = constraints.maxHeight
                        val radius = minOf(w, h) / 2f
                        val cxDial = w / 2f
                        val cyDial = h / 2f
                        val childConstraints = constraints.copy(minWidth = 0, minHeight = 0)
                        val placeables = measurables.map { it.measure(childConstraints) }
                        layout(w, h) {
                            placeables.forEachIndexed { idx, placeable ->
                                val digit = revealedDigits[idx]
                                val (nx, ny) = DialGeometry.holeCenterNormalized(digit)
                                val hx = cxDial + nx * radius
                                val hy = cyDial + ny * radius
                                placeable.placeRelative(
                                    x = (hx - placeable.width / 2f).roundToInt(),
                                    y = (hy - placeable.height / 2f).roundToInt()
                                )
                            }
                        }
                    }
                }
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawFingerStopOrnament(skin)
                drawCentreMagnifierCap(skin)
            }

            if (interactive) {
                DialAccessibilityTargets(
                    dialDiameterPx = dialDiameterPx,
                    slots = slots,
                    onTapHole = { digit ->
                        val slot = slots[digit]
                        if (slot?.mapping == null) {
                            onRequestAssignSlot(digit, false)
                        } else if (!slot.isInstalled) {
                            onRequestAssignSlot(digit, true)
                        } else {
                            hapticEngine.tick(settings.hapticProfile, view)
                            onLaunchSlot(digit)
                        }
                    },
                    onLongPressHole = { digit ->
                        val slot = slots[digit]
                        hapticEngine.confirm(settings.hapticProfile, view)
                        onRequestAssignSlot(digit, slot?.mapping != null && !slot.isInstalled)
                    },
                    onTapCentre = {
                        hapticEngine.tick(settings.hapticProfile, view)
                        onMagnifierTap()
                    },
                    onLongPressCentre = {
                        hapticEngine.confirm(settings.hapticProfile, view)
                        onLongPressAlphabetRingFallback()
                    }
                )
            }
        }
    }
}

@Composable
private fun DialAccessibilityTargets(
    dialDiameterPx: Float,
    slots: Map<Int, DialSlotState>,
    onTapHole: (Int) -> Unit,
    onLongPressHole: (Int) -> Unit,
    onTapCentre: () -> Unit,
    onLongPressCentre: () -> Unit
) {
    val radius = dialDiameterPx / 2f
    val density = LocalDensity.current
    val holeDiameterDp = with(density) { (radius * DialGeometry.HOLE_RADIUS_RATIO * 2f).toDp() }
    val holeRadiusPx = radius * DialGeometry.HOLE_RADIUS_RATIO
    val centreDiameterDp = with(density) { (radius * DialGeometry.CENTRE_CAP_RADIUS_RATIO * 2f).toDp() }
    val centreRadiusPx = radius * DialGeometry.CENTRE_CAP_RADIUS_RATIO

    for (digit in DialGeometry.DIGITS_ORDER) {
        val slot = slots[digit]
        val desc = when {
            slot?.mapping == null -> "Digit $digit, unassigned, double-tap to assign"
            !slot.isInstalled -> "Digit $digit, App removed, double-tap to reassign"
            else -> "Digit $digit, ${slot.mapping.label}, double-tap to open, long-press to change"
        }
        val (nx, ny) = DialGeometry.holeCenterNormalized(digit)
        val cx = radius + nx * radius
        val cy = radius + ny * radius

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (cx - holeRadiusPx).roundToInt(),
                        y = (cy - holeRadiusPx).roundToInt()
                    )
                }
                .size(holeDiameterDp.coerceAtLeast(48.dp))
                .testTag("dial_hole_$digit")
                .semantics {
                    contentDescription = desc
                    onClick(label = "Open") {
                        onTapHole(digit)
                        true
                    }
                    onLongClick(label = "Change app") {
                        onLongPressHole(digit)
                        true
                    }
                    customActions = listOf(
                        CustomAccessibilityAction("Assign app") {
                            onLongPressHole(digit)
                            true
                        }
                    )
                }
        )
    }

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (radius - centreRadiusPx).roundToInt(),
                    y = (radius - centreRadiusPx).roundToInt()
                )
            }
            .size(centreDiameterDp.coerceAtLeast(48.dp))
            .testTag("dial_centre_magnifier")
            .semantics {
                contentDescription = "Search apps, double-tap to search, long-press for alphabet ring"
                onClick(label = "Open search") {
                    onTapCentre()
                    true
                }
                onLongClick(label = "Open alphabet ring") {
                    onLongPressCentre()
                    true
                }
            }
    )
}

private fun DrawScope.drawStaticPlate(skin: DialSkin) {
    val radius = size.minDimension / 2f
    val center = Offset(size.width / 2f, size.height / 2f)
    val capRadius = radius * DialGeometry.CENTRE_CAP_RADIUS_RATIO

    // Subtle near-black radial gradient
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(skin.plateRimInner, skin.plateBase, skin.plateRimOuter),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )

    // Double gold outer rim: thicker outer line + thin inner line
    drawCircle(
        color = skin.centerCapRing.copy(alpha = 0.88f),
        radius = radius * 0.972f,
        center = center,
        style = Stroke(width = radius * 0.015f)
    )
    drawCircle(
        color = skin.filigreeAccent.copy(alpha = 0.58f),
        radius = radius * 0.944f,
        center = center,
        style = Stroke(width = radius * 0.006f)
    )

    // Evenly spaced small gold dots around outer edge of the plate
    if (skin.showFiligree) {
        for (i in 0 until 12) {
            val deg = i * 30.0
            val rad = deg * PI / 180.0
            val dx = center.x + (radius * 0.910f * cos(rad)).toFloat()
            val dy = center.y - (radius * 0.910f * sin(rad)).toFloat()
            val isCardinal = i % 3 == 0
            drawCircle(
                color = skin.filigreeHighlight.copy(alpha = 0.88f),
                radius = radius * (if (isCardinal) 0.014f else 0.008f),
                center = Offset(dx, dy)
            )
        }
    }

    // Two concentric thin gold rings around the centre cap on the plate
    drawCircle(
        color = skin.filigreeAccent.copy(alpha = 0.55f),
        radius = capRadius * 1.16f,
        center = center,
        style = Stroke(width = radius * 0.006f)
    )
    drawCircle(
        color = skin.filigreeAccent.copy(alpha = 0.45f),
        radius = capRadius * 1.48f,
        center = center,
        style = Stroke(width = radius * 0.006f)
    )
}

private fun DrawScope.drawRotatingHolesAndNumerals(
    skin: DialSkin,
    slots: Map<Int, DialSlotState>,
    displayMode: DialDisplayMode,
    dialRingEnabled: Boolean,
    dialRingStyle: DialRingStyle,
    activeDigit: Int,
    longPressedEmptyDigit: Int,
    pulsedDigit: Int,
    pulseAmount: Float,
    revealAppsOnMove: Boolean,
    revealAllMode: Boolean,
    quickRevealDigit: Int,
    revealAlpha: Float
) {
    val radius = size.minDimension / 2f
    val center = Offset(size.width / 2f, size.height / 2f)
    val holeRadius = radius * DialGeometry.HOLE_RADIUS_RATIO
    val plateArgb = skin.plateBase.toArgb()

    if (dialRingEnabled && (dialRingStyle == DialRingStyle.EntireRing || dialRingStyle == DialRingStyle.Both)) {
        drawOuterSegmentedRing(
            radius = radius,
            center = center,
            skin = skin,
            plateArgb = plateArgb,
            slots = slots,
            pulsedDigit = pulsedDigit,
            pulseAmount = pulseAmount
        )
    }

    if (skin.showFiligree) {
        // Thin gold spoke lines between adjacent holes, each ending in a small gold dot near the rim
        val spokeAngles = listOf(60f, 90f, 120f, 150f, 180f, 210f, 240f, 270f, 300f)
        for (deg in spokeAngles) {
            val rad = deg * (PI / 180.0)
            val cosA = cos(rad).toFloat()
            val sinA = sin(rad).toFloat()
            val start = Offset(center.x + radius * 0.48f * cosA, center.y - radius * 0.48f * sinA)
            val end = Offset(center.x + radius * 0.855f * cosA, center.y - radius * 0.855f * sinA)
            drawLine(
                color = skin.filigreeAccent.copy(alpha = 0.55f),
                start = start,
                end = end,
                strokeWidth = radius * 0.0055f
            )
            drawCircle(
                color = skin.filigreeHighlight.copy(alpha = 0.88f),
                radius = radius * 0.009f,
                center = end
            )
        }
    }

    val numeralPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    }

    for (digit in DialGeometry.DIGITS_ORDER) {
        val (nx, ny) = DialGeometry.holeCenterNormalized(digit)
        val holeCenter = Offset(center.x + nx * radius, center.y + ny * radius)
        val slot = slots[digit]
        val isActive = activeDigit == digit
        val isGhost = slot?.mapping != null && !slot.isInstalled
        val isEmpty = slot?.mapping == null

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    if (isActive) skin.holeActiveTint else skin.holeRecess,
                    skin.plateRimOuter
                ),
                center = holeCenter,
                radius = holeRadius
            ),
            radius = holeRadius,
            center = holeCenter
        )

        drawCircle(
            color = if (isActive) skin.numeralGlowColor else skin.holeBorder.copy(alpha = if (isEmpty) 0.70f else 0.92f),
            radius = holeRadius,
            center = holeCenter,
            style = Stroke(width = radius * 0.010f)
        )

        if (dialRingEnabled && !isEmpty &&
            (dialRingStyle == DialRingStyle.Individual || dialRingStyle == DialRingStyle.Both)
        ) {
            val ringArgb = slot?.ringColorArgb ?: DialRingDefaults.DEFAULT_RING_COLOR_ARGB
            drawIndividualHoleRing(
                holeCenter = holeCenter,
                holeRadius = holeRadius,
                ringColor = Color(ringArgb),
                edgeStyle = DialRingSpec.edgeStyleForDigit(digit),
                needsContrast = DialRingSpec.needsContrastOutline(ringArgb, plateArgb),
                skin = skin
            )
        }

        val showNumeral = when {
            isEmpty -> true
            isGhost -> true
            displayMode == DialDisplayMode.NumeralOnly -> true
            displayMode == DialDisplayMode.NumeralWithIcon -> true
            displayMode == DialDisplayMode.IconOnly -> false
            else -> true
        }

        if (showNumeral) {
            val isRevealed = revealAppsOnMove && !isEmpty && (revealAllMode || digit == quickRevealDigit)
            val numeralAlpha = if (isRevealed) (1f - revealAlpha).coerceIn(0f, 1f) else 1f
            if (numeralAlpha > 0.02f) {
                val baseTextColor = when {
                    isActive -> skin.numeralGlowColor
                    isGhost -> skin.numeralGhostColor
                    isEmpty -> skin.numeralGhostColor
                    else -> skin.numeralColor
                }
                val textColor = baseTextColor.copy(alpha = baseTextColor.alpha * numeralAlpha)
                val textSizePx = if (displayMode == DialDisplayMode.NumeralWithIcon && !isEmpty && !isGhost) {
                    holeRadius * 0.58f
                } else {
                    holeRadius * 1.05f
                }
                numeralPaint.color = textColor.toArgb()
                numeralPaint.textSize = textSizePx
                val yOffset = if (displayMode == DialDisplayMode.NumeralWithIcon && !isEmpty && !isGhost) {
                    -holeRadius * 0.34f
                } else {
                    0f
                }
                val baseline = holeCenter.y + yOffset - (numeralPaint.descent() + numeralPaint.ascent()) / 2f
                val text = if (isEmpty && longPressedEmptyDigit == digit) "+" else digit.toString()
                drawContext.canvas.nativeCanvas.drawText(text, holeCenter.x, baseline, numeralPaint)

                // Small gold dot below each numeral
                if (skin.showFiligree && displayMode == DialDisplayMode.NumeralOnly) {
                    drawCircle(
                        color = textColor.copy(alpha = textColor.alpha * 0.85f),
                        radius = holeRadius * 0.075f,
                        center = Offset(holeCenter.x, holeCenter.y + holeRadius * 0.60f)
                    )
                }
            }

            if (isGhost) {
                drawCircle(
                    color = Color(0xFFE06C5A),
                    radius = holeRadius * 0.16f,
                    center = Offset(holeCenter.x + holeRadius * 0.58f, holeCenter.y - holeRadius * 0.58f)
                )
            }
        }
    }
}

private fun DrawScope.drawIndividualHoleRing(
    holeCenter: Offset,
    holeRadius: Float,
    ringColor: Color,
    edgeStyle: RingEdgeStyle,
    needsContrast: Boolean,
    skin: DialSkin
) {
    val ringRadius = holeRadius * 1.13f
    val bandWidth = holeRadius * 0.13f
    val darkOutline = Color.Black.copy(alpha = 0.88f)

    if (needsContrast) {
        drawCircle(
            color = skin.filigreeHighlight.copy(alpha = 0.90f),
            radius = ringRadius,
            center = holeCenter,
            style = Stroke(width = bandWidth + 3.5.dp.toPx())
        )
    }

    drawCircle(
        color = darkOutline,
        radius = ringRadius + bandWidth / 2f + 1.dp.toPx(),
        center = holeCenter,
        style = Stroke(width = 1.5.dp.toPx())
    )
    drawCircle(
        color = darkOutline,
        radius = ringRadius - bandWidth / 2f - 1.dp.toPx(),
        center = holeCenter,
        style = Stroke(width = 1.5.dp.toPx())
    )

    when (edgeStyle) {
        RingEdgeStyle.Plain -> {
            drawCircle(
                color = ringColor,
                radius = ringRadius,
                center = holeCenter,
                style = Stroke(width = bandWidth)
            )
        }
        RingEdgeStyle.Notched -> {
            drawCircle(
                color = ringColor,
                radius = ringRadius,
                center = holeCenter,
                style = Stroke(width = bandWidth)
            )
            val innerR = ringRadius - bandWidth * 0.55f
            val outerR = ringRadius + bandWidth * 0.55f
            for (i in 0 until 10) {
                val rad = (i * 36.0) * PI / 180.0
                drawLine(
                    color = darkOutline,
                    start = Offset(
                        holeCenter.x + (innerR * cos(rad)).toFloat(),
                        holeCenter.y + (innerR * sin(rad)).toFloat()
                    ),
                    end = Offset(
                        holeCenter.x + (outerR * cos(rad)).toFloat(),
                        holeCenter.y + (outerR * sin(rad)).toFloat()
                    ),
                    strokeWidth = 1.6.dp.toPx()
                )
            }
        }
        RingEdgeStyle.DoubleLine -> {
            val subWidth = bandWidth * 0.36f
            val offset = bandWidth * 0.32f
            drawCircle(
                color = ringColor,
                radius = ringRadius + offset,
                center = holeCenter,
                style = Stroke(width = subWidth)
            )
            drawCircle(
                color = ringColor,
                radius = ringRadius - offset,
                center = holeCenter,
                style = Stroke(width = subWidth)
            )
        }
    }
}

private fun DrawScope.drawOuterSegmentedRing(
    radius: Float,
    center: Offset,
    skin: DialSkin,
    plateArgb: Int,
    slots: Map<Int, DialSlotState>,
    pulsedDigit: Int,
    pulseAmount: Float
) {
    val arcRadius = radius * 0.945f
    val arcWidth = radius * 0.044f
    val arcRect = Size(arcRadius * 2f, arcRadius * 2f)
    val arcTopLeft = Offset(center.x - arcRadius, center.y - arcRadius)
    val darkOutline = Color.Black.copy(alpha = 0.88f)
    val sweep = DialRingSpec.SEGMENT_ARC_SWEEP_DEG

    val contrastStroke = Stroke(width = arcWidth + 3.dp.toPx(), cap = StrokeCap.Butt)
    val outlineStroke = Stroke(width = arcWidth + 2.dp.toPx(), cap = StrokeCap.Butt)
    val mainStroke = Stroke(width = arcWidth, cap = StrokeCap.Butt)
    val subStroke = Stroke(width = arcWidth * 0.34f, cap = StrokeCap.Butt)

    for (digit in DialGeometry.DIGITS_ORDER) {
        val startAngle = DialRingSpec.composeArcStartAngleDeg(digit)
        val slot = slots[digit]
        val isEmpty = slot?.mapping == null
        val ringArgb = slot?.ringColorArgb
        val baseColor = when {
            isEmpty -> skin.dividerColor.copy(alpha = 0.40f)
            ringArgb != null -> Color(ringArgb)
            else -> skin.filigreeAccent
        }
        val isPulsing = pulsedDigit == digit && pulseAmount > 0.01f
        val segmentColor = if (isPulsing) {
            Color(
                red = (baseColor.red + (1f - baseColor.red) * 0.55f * pulseAmount).coerceIn(0f, 1f),
                green = (baseColor.green + (1f - baseColor.green) * 0.55f * pulseAmount).coerceIn(0f, 1f),
                blue = (baseColor.blue + (1f - baseColor.blue) * 0.55f * pulseAmount).coerceIn(0f, 1f),
                alpha = 1f
            )
        } else {
            baseColor
        }

        val edgeStyle = DialRingSpec.edgeStyleForDigit(digit)
        val needsContrast = !isEmpty && ringArgb != null &&
            DialRingSpec.needsContrastOutline(ringArgb, plateArgb)

        if (needsContrast) {
            drawArc(
                color = skin.filigreeHighlight.copy(alpha = 0.9f),
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcRect,
                style = contrastStroke
            )
        }

        drawArc(
            color = darkOutline,
            startAngle = startAngle,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcRect,
            style = outlineStroke
        )

        when (edgeStyle) {
            RingEdgeStyle.Plain -> {
                drawArc(
                    color = segmentColor,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcRect,
                    style = mainStroke
                )
            }
            RingEdgeStyle.Notched -> {
                drawArc(
                    color = segmentColor,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcRect,
                    style = mainStroke
                )
                for (step in listOf(0.25f, 0.5f, 0.75f)) {
                    val deg = startAngle + sweep * step
                    val rad = deg * PI / 180.0
                    val rIn = arcRadius - arcWidth * 0.55f
                    val rOut = arcRadius + arcWidth * 0.55f
                    drawLine(
                        color = darkOutline,
                        start = Offset(center.x + (rIn * cos(rad)).toFloat(), center.y + (rIn * sin(rad)).toFloat()),
                        end = Offset(center.x + (rOut * cos(rad)).toFloat(), center.y + (rOut * sin(rad)).toFloat()),
                        strokeWidth = 1.6.dp.toPx()
                    )
                }
            }
            RingEdgeStyle.DoubleLine -> {
                val rOffset = arcWidth * 0.31f
                val outerR = arcRadius + rOffset
                val innerR = arcRadius - rOffset
                drawArc(
                    color = segmentColor,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(center.x - outerR, center.y - outerR),
                    size = Size(outerR * 2f, outerR * 2f),
                    style = subStroke
                )
                drawArc(
                    color = segmentColor,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(center.x - innerR, center.y - innerR),
                    size = Size(innerR * 2f, innerR * 2f),
                    style = subStroke
                )
            }
        }

        for (endDeg in listOf(startAngle, startAngle + sweep)) {
            val rad = endDeg * PI / 180.0
            val rIn = arcRadius - arcWidth * 0.55f
            val rOut = arcRadius + arcWidth * 0.55f
            drawLine(
                color = darkOutline,
                start = Offset(center.x + (rIn * cos(rad)).toFloat(), center.y + (rIn * sin(rad)).toFloat()),
                end = Offset(center.x + (rOut * cos(rad)).toFloat(), center.y + (rOut * sin(rad)).toFloat()),
                strokeWidth = 1.8.dp.toPx()
            )
        }
    }
}

private fun DrawScope.drawFingerStopOrnament(skin: DialSkin) {
    val radius = size.minDimension / 2f
    val center = Offset(size.width / 2f, size.height / 2f)

    // Straight tapered rounded-tip gold gradient arm on the right (matching reference)
    val tipCenter = Offset(center.x + radius * 0.51f, center.y + radius * 0.08f)
    val tipRadius = radius * 0.044f
    val outerTop = Offset(center.x + radius * 0.965f, center.y + radius * 0.075f)
    val outerBottom = Offset(center.x + radius * 0.950f, center.y + radius * 0.225f)

    val stopPath = Path().apply {
        moveTo(tipCenter.x, tipCenter.y - tipRadius)
        lineTo(outerTop.x, outerTop.y)
        lineTo(outerBottom.x, outerBottom.y)
        lineTo(tipCenter.x - tipRadius * 0.15f, tipCenter.y + tipRadius)
        quadraticTo(
            tipCenter.x - tipRadius * 1.15f,
            tipCenter.y,
            tipCenter.x,
            tipCenter.y - tipRadius
        )
        close()
    }

    drawPath(
        path = stopPath,
        brush = Brush.linearGradient(
            colors = listOf(skin.fingerStopHighlight, skin.fingerStopBase),
            start = tipCenter,
            end = outerBottom
        )
    )
    drawPath(
        path = stopPath,
        color = skin.filigreeHighlight.copy(alpha = 0.65f),
        style = Stroke(width = radius * 0.005f)
    )

    if (skin.showFiligree) {
        // Bullseye gold ring marker above the finger-stop arm
        val markerCenter = Offset(center.x + radius * 0.74f, center.y - radius * 0.15f)
        drawCircle(
            color = skin.filigreeHighlight.copy(alpha = 0.90f),
            radius = radius * 0.042f,
            center = markerCenter,
            style = Stroke(width = radius * 0.013f)
        )
        drawCircle(
            color = skin.filigreeAccent.copy(alpha = 0.85f),
            radius = radius * 0.015f,
            center = markerCenter
        )
    }
}

private fun DrawScope.drawCentreMagnifierCap(skin: DialSkin) {
    val radius = size.minDimension / 2f
    val center = Offset(size.width / 2f, size.height / 2f)
    val capRadius = radius * DialGeometry.CENTRE_CAP_RADIUS_RATIO

    // Black cap body
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(skin.plateRimInner, skin.centerCapBase),
            center = center,
            radius = capRadius
        ),
        radius = capRadius,
        center = center
    )
    // Gold outer ring on cap
    drawCircle(
        color = skin.centerCapRing,
        radius = capRadius,
        center = center,
        style = Stroke(width = radius * 0.013f)
    )
    // Second thin gold ring inside the cap
    drawCircle(
        color = skin.filigreeAccent.copy(alpha = 0.75f),
        radius = capRadius * 0.84f,
        center = center,
        style = Stroke(width = radius * 0.008f)
    )

    val lensRadius = capRadius * 0.34f
    val lensCenter = Offset(center.x - capRadius * 0.08f, center.y - capRadius * 0.08f)
    drawCircle(
        color = skin.magnifierColor,
        radius = lensRadius,
        center = lensCenter,
        style = Stroke(width = capRadius * 0.11f)
    )
    val handleStart = Offset(
        lensCenter.x + lensRadius * 0.72f,
        lensCenter.y + lensRadius * 0.72f
    )
    val handleEnd = Offset(
        center.x + capRadius * 0.44f,
        center.y + capRadius * 0.44f
    )
    drawLine(
        color = skin.magnifierColor,
        start = handleStart,
        end = handleEnd,
        strokeWidth = capRadius * 0.15f,
        cap = StrokeCap.Round
    )
}
