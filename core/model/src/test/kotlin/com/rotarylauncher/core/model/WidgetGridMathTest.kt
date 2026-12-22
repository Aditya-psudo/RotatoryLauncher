package com.rotarylauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetGridMathTest {

    private fun widget(
        id: Int,
        col: Int,
        row: Int,
        w: Int,
        h: Int,
        order: Int = id
    ) = WidgetPlacement(
        appWidgetId = id,
        providerPackage = "com.example.widgets",
        providerClass = "com.example.widgets.Provider$id",
        col = col,
        row = row,
        widthCells = w,
        heightCells = h,
        orderIndex = order
    )

    @Test
    fun `constants enforce 4 columns and 12 widget cap`() {
        assertEquals(4, WidgetGridMath.GRID_COLUMNS)
        assertEquals(12, WidgetGridMath.MAX_WIDGETS)
    }

    @Test
    fun `findFirstAvailableSlot fills row and wraps without overlap`() {
        val existing = listOf(
            widget(1, col = 0, row = 0, w = 2, h = 2),
            widget(2, col = 2, row = 0, w = 2, h = 1)
        )
        // Row 0 has cols 2..3 free at row 1 (since widget 1 occupies row 0..1 cols 0..1)
        assertEquals(2 to 1, WidgetGridMath.findFirstAvailableSlot(existing, widthCells = 2, heightCells = 1))

        // A 3-wide widget must start on row 2
        assertEquals(0 to 2, WidgetGridMath.findFirstAvailableSlot(existing, widthCells = 3, heightCells = 1))
    }

    @Test
    fun `canPlace and tryMove prevent overlap and out of bounds`() {
        val w1 = widget(1, col = 0, row = 0, w = 2, h = 2)
        val w2 = widget(2, col = 2, row = 0, w = 2, h = 2)
        val all = listOf(w1, w2)

        assertFalse(WidgetGridMath.canPlace(3, 0, 2, 1, emptyList()))
        assertFalse(WidgetGridMath.canPlace(-1, 0, 1, 1, emptyList()))
        assertFalse(WidgetGridMath.canPlace(1, 1, 1, 1, all))
        assertTrue(WidgetGridMath.canPlace(0, 2, 2, 1, all))

        // Moving w1 into w2 fails cleanly
        assertNull(WidgetGridMath.tryMove(all, appWidgetId = 1, targetCol = 1, targetRow = 0))
        // Moving w1 below w2 succeeds
        val moved = WidgetGridMath.tryMove(all, appWidgetId = 1, targetCol = 2, targetRow = 2)
        assertNotNull(moved)
        assertEquals(2, moved!!.col)
        assertEquals(2, moved.row)
    }

    @Test
    fun `computeSizeConstraints and tryResize respect minWidth minResizeWidth and resizeMode`() {
        val bothResizable = WidgetGridMath.computeSizeConstraints(
            minWidthDp = 180,
            minHeightDp = 110,
            minResizeWidthDp = 110,
            minResizeHeightDp = 40,
            maxResizeWidthDp = 0,
            maxResizeHeightDp = 0,
            resizeMode = WidgetGridMath.RESIZE_BOTH,
            cellWidthDp = 72f,
            cellHeightDp = 72f
        )
        assertEquals(3, bothResizable.defaultWidthCells)
        assertEquals(2, bothResizable.minWidthCells)
        assertEquals(4, bothResizable.maxWidthCells)
        assertEquals(2, bothResizable.defaultHeightCells)
        assertEquals(1, bothResizable.minHeightCells)

        // RESIZE_NONE locks size to default
        val fixed = WidgetGridMath.computeSizeConstraints(
            minWidthDp = 110,
            minHeightDp = 110,
            minResizeWidthDp = 40,
            minResizeHeightDp = 40,
            resizeMode = WidgetGridMath.RESIZE_NONE
        )
        assertEquals(fixed.defaultWidthCells, fixed.minWidthCells)
        assertEquals(fixed.defaultWidthCells, fixed.maxWidthCells)
        assertEquals(fixed.defaultHeightCells, fixed.minHeightCells)
        assertEquals(fixed.defaultHeightCells, fixed.maxHeightCells)

        // Shrinking below minResizeWidth clamps to minWidthCells (2)
        val w1 = widget(1, col = 0, row = 0, w = 3, h = 2)
        val w2 = widget(2, col = 3, row = 0, w = 1, h = 2)
        val existing = listOf(w1, w2)

        val shrunk = WidgetGridMath.tryResize(
            existing = existing,
            appWidgetId = 1,
            targetWidthCells = 1,
            targetHeightCells = 1,
            constraints = bothResizable
        )
        assertNotNull(shrunk)
        assertEquals(2, shrunk!!.widthCells)
        assertEquals(1, shrunk.heightCells)

        // Expanding w1 into w2 at col 3 is rejected
        assertNull(
            WidgetGridMath.tryResize(
                existing = existing,
                appWidgetId = 1,
                targetWidthCells = 4,
                targetHeightCells = 2,
                constraints = bothResizable
            )
        )
    }
}
