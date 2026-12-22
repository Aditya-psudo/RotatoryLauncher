package com.rotarylauncher.core.model

import kotlinx.coroutines.flow.Flow
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Polar geometry for the 10-hole rotary dial using math convention:
 * 0 deg = east (3 o'clock), counter-clockwise positive.
 *
 * Digits 1..9 sit at 45 deg + 30 deg * (d - 1); digit 0 sits at 315 deg.
 * The 90 deg gap between 315 deg and 45 deg holds the finger-stop ornament around 0 deg.
 */
object DialGeometry {
    const val CENTRE_CAP_RADIUS_RATIO = 0.30f
    const val HOLE_RADIUS_RATIO = 0.14f
    const val HOLE_ORBIT_RADIUS_RATIO = 0.72f
    const val HIT_SLOP_MULTIPLIER = 1.18f

    const val FINGER_STOP_ANGLE_DEG = 0f
    const val FINGER_STOP_MIN_ANGLE_DEG = 334f
    const val FINGER_STOP_MAX_ANGLE_DEG = 26f

    val DIGITS_ORDER: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 0)

    fun angleForDigitDeg(digit: Int): Float {
        require(digit in 0..9) { "Digit must be 0..9, was $digit" }
        return if (digit == 0) 315f else 45f + 30f * (digit - 1)
    }

    /**
     * Normalized center offset of [digit] in unit-radius dial space (where dial radius = 1f,
     * +x is right, +y is down in screen coordinates).
     */
    fun holeCenterNormalized(digit: Int): Pair<Float, Float> {
        val rad = angleForDigitDeg(digit) * (PI / 180.0)
        val x = (HOLE_ORBIT_RADIUS_RATIO * cos(rad)).toFloat()
        val y = (-HOLE_ORBIT_RADIUS_RATIO * sin(rad)).toFloat()
        return x to y
    }

    /**
     * Polar hit test relative to dial center (dx right, dy down).
     */
    fun hitTest(dx: Float, dy: Float, dialRadiusPx: Float): DialHit {
        if (dialRadiusPx <= 0f) return DialHit.Outside
        val nx = dx / dialRadiusPx
        val ny = dy / dialRadiusPx
        val r = hypot(nx, ny)
        if (r > 1.0f) return DialHit.Outside
        if (r <= CENTRE_CAP_RADIUS_RATIO) return DialHit.CentreCap

        val holeHitRadius = HOLE_RADIUS_RATIO * HIT_SLOP_MULTIPLIER
        for (digit in DIGITS_ORDER) {
            val (hx, hy) = holeCenterNormalized(digit)
            if (hypot(nx - hx, ny - hy) <= holeHitRadius) {
                return DialHit.DigitHole(digit)
            }
        }

        val angleDeg = normalizeAngleDeg((-atan2(ny.toDouble(), nx.toDouble()) * 180.0 / PI).toFloat())
        if (r in 0.45f..0.98f &&
            (angleDeg >= FINGER_STOP_MIN_ANGLE_DEG || angleDeg <= FINGER_STOP_MAX_ANGLE_DEG)
        ) {
            return DialHit.FingerStop
        }

        return DialHit.PlateBackground
    }

    fun normalizeAngleDeg(deg: Float): Float {
        var normalized = deg % 360f
        if (normalized < 0f) normalized += 360f
        return normalized
    }
}

sealed interface DialHit {
    data object Outside : DialHit
    data object CentreCap : DialHit
    data class DigitHole(val digit: Int) : DialHit
    data object FingerStop : DialHit
    data object PlateBackground : DialHit
}

enum class DialInteractionMode {
    QuickTap,
    AuthenticRotary
}

enum class DialDisplayMode {
    NumeralOnly,
    IconOnly,
    NumeralWithIcon
}

enum class DialSkinId {
    IronAndGold,
    MinimalDark,
    MinimalLight
}

enum class DialRingStyle {
    Individual,
    EntireRing,
    Both
}

enum class RingEdgeStyle {
    Plain,
    Notched,
    DoubleLine
}

object DialRingSpec {
    const val SEGMENT_ARC_SWEEP_DEG = 24f
    const val REVEAL_HOLD_AFTER_STOP_MS = 800L
    const val REVEAL_FADE_OUT_MS = 200
    const val SIMILAR_COLOR_DISTANCE_THRESHOLD = 55.0
    const val PLATE_CONTRAST_DISTANCE_THRESHOLD = 48.0

    val ADJACENT_DIGIT_PAIRS: List<Pair<Int, Int>> = listOf(
        1 to 2, 2 to 3, 3 to 4, 4 to 5, 5 to 6, 6 to 7, 7 to 8, 8 to 9, 9 to 0
    )

    val ALL_DIGIT_PAIRS: List<Pair<Int, Int>> = buildList {
        val order = DialGeometry.DIGITS_ORDER
        for (i in order.indices) {
            for (j in i + 1 until order.size) {
                add(order[i] to order[j])
            }
        }
    }

    /**
     * Assigns one of 3 edge styles sequentially along [DialGeometry.DIGITS_ORDER] (1..9, 0).
     * Since index 0..9 mod 3 cycles cleanly (0,1,2,0,1,2,0,1,2,0), adjacent pairs (including 9 and 0)
     * never share an edge style, and 0 and 1 are separated by the finger-stop gap.
     */
    fun edgeStyleForDigit(digit: Int): RingEdgeStyle {
        val index = DialGeometry.DIGITS_ORDER.indexOf(digit)
        require(index >= 0) { "Digit must be 0..9, was $digit" }
        return RingEdgeStyle.entries[index % RingEdgeStyle.entries.size]
    }

    /**
     * Compose Canvas arc start angle in degrees (0 = east, clockwise positive),
     * centered on [DialGeometry.angleForDigitDeg] converted from math CCW convention.
     */
    fun composeArcStartAngleDeg(digit: Int): Float {
        val centerComposeDeg = -DialGeometry.angleForDigitDeg(digit)
        return centerComposeDeg - (SEGMENT_ARC_SWEEP_DEG / 2f)
    }

    fun colorDistance(argbA: Int, argbB: Int): Double {
        val dr = ((argbA shr 16) and 0xFF) - ((argbB shr 16) and 0xFF)
        val dg = ((argbA shr 8) and 0xFF) - ((argbB shr 8) and 0xFF)
        val db = (argbA and 0xFF) - (argbB and 0xFF)
        return kotlin.math.sqrt((dr * dr + dg * dg + db * db).toDouble())
    }

    fun areColorsSimilar(argbA: Int, argbB: Int): Boolean {
        return colorDistance(argbA, argbB) < SIMILAR_COLOR_DISTANCE_THRESHOLD
    }

    fun needsContrastOutline(ringArgb: Int, plateArgb: Int): Boolean {
        return colorDistance(ringArgb, plateArgb) < PLATE_CONTRAST_DISTANCE_THRESHOLD
    }

    fun findSimilarColorPairs(
        slotColors: Map<Int, Int>,
        checkAllPairs: Boolean
    ): List<Pair<Int, Int>> {
        val pairs = if (checkAllPairs) ALL_DIGIT_PAIRS else ADJACENT_DIGIT_PAIRS
        return pairs.filter { (a, b) ->
            val colA = slotColors[a] ?: return@filter false
            val colB = slotColors[b] ?: return@filter false
            areColorsSimilar(colA, colB)
        }
    }
}

data class DialMapping(
    val digit: Int,
    val target: LaunchTarget,
    val label: String,
    val ringColorArgb: Int? = null
)

interface DialMappingRepository {
    fun observeMappings(): Flow<Map<Int, DialMapping>>
    suspend fun assignMapping(mapping: DialMapping)
    suspend fun clearMapping(digit: Int)
}
