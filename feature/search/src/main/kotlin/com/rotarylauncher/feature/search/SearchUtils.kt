package com.rotarylauncher.feature.search

import com.rotarylauncher.core.model.AppEntry
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

object SearchUtils {

    /**
     * Computes a fuzzy match score for [query] against [candidate], or -1 if it does not match.
     * Higher scores indicate better matches.
     */
    fun fuzzyScore(query: String, candidate: String): Int {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return 0
        val target = candidate.lowercase()

        if (target == q) return 1000
        if (target.startsWith(q)) return 850 - (target.length - q.length).coerceAtMost(200)

        val substringIdx = target.indexOf(q)
        if (substringIdx >= 0) {
            val isWordStart = substringIdx == 0 || !target[substringIdx - 1].isLetterOrDigit()
            return (if (isWordStart) 700 else 550) - substringIdx
        }

        // Ordered subsequence match
        var qi = 0
        var consecutive = 0
        var score = 200
        for (i in target.indices) {
            if (target[i] == q[qi]) {
                if (i == 0 || !target[i - 1].isLetterOrDigit()) score += 18
                score += consecutive * 12
                consecutive++
                qi++
                if (qi == q.length) {
                    return score - (target.length - q.length)
                }
            } else {
                consecutive = 0
            }
        }
        return -1
    }

    fun filterAndRank(query: String, apps: List<AppEntry>): List<AppEntry> {
        val q = query.trim()
        if (q.isEmpty()) return apps
        return apps.mapNotNull { entry ->
            val labelScore = fuzzyScore(q, entry.label)
            val pkgScore = fuzzyScore(q, entry.packageName) / 2
            val best = maxOf(labelScore, pkgScore)
            if (best >= 0) entry to best else null
        }.sortedWith(compareByDescending<Pair<AppEntry, Int>> { it.second }.thenBy { it.first.label })
            .map { it.first }
    }
}

data class RingItemPosition(
    val label: String,
    val angleRad: Double,
    val isOuterRing: Boolean
)

object AlphabetRingMath {
    const val ADAPTIVE_OUTER_RING_THRESHOLD = 30

    data class RingRadii(
        val ringRadiusPx: Float,
        val innerRingRadiusPx: Float,
        val innerCancelRadiusPx: Float,
        val midRingSplitPx: Float,
        val outerCancelRadiusPx: Float
    )

    fun computeRadii(
        dialRadiusPx: Float,
        fullWidthPx: Float,
        density: Float,
        ringScaleSetting: Float
    ): RingRadii {
        val baseRadiusPx = if (dialRadiusPx > 0f) dialRadiusPx else 145f * density
        val ringRadiusPx = (baseRadiusPx * 0.86f * ringScaleSetting).coerceAtMost(fullWidthPx * 0.44f)
        val innerRingRadiusPx = ringRadiusPx * 0.68f
        val innerCancelRadiusPx = 26f * density
        val outerCancelRadiusPx = ringRadiusPx + 72f * density
        val midRingSplitPx = (innerRingRadiusPx + ringRadiusPx) / 2f
        return RingRadii(
            ringRadiusPx = ringRadiusPx,
            innerRingRadiusPx = innerRingRadiusPx,
            innerCancelRadiusPx = innerCancelRadiusPx,
            midRingSplitPx = midRingSplitPx,
            outerCancelRadiusPx = outerCancelRadiusPx
        )
    }

    /**
     * Computes ring layout angles starting from 12 o'clock (-PI/2 in screen coords) clockwise.
     * Switches to two concentric rings when bucket count exceeds 30.
     */
    fun layoutBuckets(buckets: List<String>): List<RingItemPosition> {
        if (buckets.isEmpty()) return emptyList()
        if (buckets.size <= ADAPTIVE_OUTER_RING_THRESHOLD) {
            val step = (2.0 * PI) / buckets.size
            return buckets.mapIndexed { index, label ->
                RingItemPosition(
                    label = label,
                    angleRad = -PI / 2.0 + index * step,
                    isOuterRing = false
                )
            }
        }
        val innerCount = buckets.size / 2
        val outerCount = buckets.size - innerCount
        val innerStep = (2.0 * PI) / innerCount
        val outerStep = (2.0 * PI) / outerCount
        return buildList {
            for (i in 0 until innerCount) {
                add(RingItemPosition(buckets[i], -PI / 2.0 + i * innerStep, isOuterRing = false))
            }
            for (i in 0 until outerCount) {
                add(RingItemPosition(buckets[innerCount + i], -PI / 2.0 + i * outerStep, isOuterRing = true))
            }
        }
    }

    /**
     * Angular hit test relative to ring center. Hit zones extend into the empty centre outside
     * [innerCancelRadiusPx] so thumb drift is forgiving.
     * Returns null if inside cancel center, outside [outerCancelRadiusPx], or if bucket has no apps.
     */
    fun hitTestBucket(
        dx: Float,
        dy: Float,
        innerCancelRadiusPx: Float,
        midRingSplitPx: Float,
        outerCancelRadiusPx: Float,
        buckets: List<String>,
        nonEmptyBuckets: Set<String>
    ): String? {
        if (buckets.isEmpty()) return null
        val dist = hypot(dx, dy)
        if (dist <= innerCancelRadiusPx || dist > outerCancelRadiusPx) return null

        // Angle clockwise from 12 o'clock (0..2*PI)
        var angle = atan2(dy.toDouble(), dx.toDouble()) + PI / 2.0
        if (angle < 0.0) angle += 2.0 * PI
        if (angle >= 2.0 * PI) angle -= 2.0 * PI

        val candidate = if (buckets.size <= ADAPTIVE_OUTER_RING_THRESHOLD) {
            val step = (2.0 * PI) / buckets.size
            val idx = (((angle + step / 2.0) % (2.0 * PI)) / step).toInt().coerceIn(0, buckets.lastIndex)
            buckets[idx]
        } else {
            val innerCount = buckets.size / 2
            val outerCount = buckets.size - innerCount
            if (dist < midRingSplitPx) {
                val step = (2.0 * PI) / innerCount
                val idx = (((angle + step / 2.0) % (2.0 * PI)) / step).toInt().coerceIn(0, innerCount - 1)
                buckets[idx]
            } else {
                val step = (2.0 * PI) / outerCount
                val idx = (((angle + step / 2.0) % (2.0 * PI)) / step).toInt().coerceIn(0, outerCount - 1)
                buckets[innerCount + idx]
            }
        }

        return if (candidate in nonEmptyBuckets) candidate else null
    }
}
