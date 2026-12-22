package com.rotarylauncher.feature.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchUtilsTest {

    @Test
    fun `fuzzyScore ranks prefix higher than subsequence`() {
        val prefix = SearchUtils.fuzzyScore("cam", "Camera")
        val subseq = SearchUtils.fuzzyScore("cam", "Calculator Maps")
        assertTrue(prefix > subseq)
        assertTrue(SearchUtils.fuzzyScore("zzz", "Camera") < 0)
    }

    @Test
    fun `alphabet ring adaptive layout switches to outer ring above 30 buckets`() {
        val standard = ('A'..'Z').map { it.toString() } + "#"
        val singleRing = AlphabetRingMath.layoutBuckets(standard)
        assertTrue(singleRing.none { it.isOuterRing })

        val large = (1..36).map { "L$it" }
        val dualRing = AlphabetRingMath.layoutBuckets(large)
        assertTrue(dualRing.any { it.isOuterRing })
        assertTrue(dualRing.any { !it.isOuterRing })
    }

    @Test
    fun `angular hit test forgives thumb drift toward center and skips empty buckets`() {
        val buckets = listOf("A", "B", "C", "D")
        val nonEmpty = setOf("A", "C")

        // Top (12 o'clock: dx=0, dy=-60) maps to "A"
        assertEquals(
            "A",
            AlphabetRingMath.hitTestBucket(
                dx = 0f,
                dy = -60f,
                innerCancelRadiusPx = 20f,
                midRingSplitPx = 80f,
                outerCancelRadiusPx = 200f,
                buckets = buckets,
                nonEmptyBuckets = nonEmpty
            )
        )

        // East (3 o'clock: dx=60, dy=0) maps to empty "B" -> null
        assertNull(
            AlphabetRingMath.hitTestBucket(
                dx = 60f,
                dy = 0f,
                innerCancelRadiusPx = 20f,
                midRingSplitPx = 80f,
                outerCancelRadiusPx = 200f,
                buckets = buckets,
                nonEmptyBuckets = nonEmpty
            )
        )

        // Dead center cancels -> null
        assertNull(
            AlphabetRingMath.hitTestBucket(
                dx = 5f,
                dy = 5f,
                innerCancelRadiusPx = 20f,
                midRingSplitPx = 80f,
                outerCancelRadiusPx = 200f,
                buckets = buckets,
                nonEmptyBuckets = nonEmpty
            )
        )
    }
}
