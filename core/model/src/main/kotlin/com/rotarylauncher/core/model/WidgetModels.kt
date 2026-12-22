package com.rotarylauncher.core.model

import kotlinx.coroutines.flow.Flow
import kotlin.math.ceil

data class WidgetPlacement(
    val appWidgetId: Int,
    val providerPackage: String,
    val providerClass: String,
    val userSerial: Long = 0L,
    val col: Int,
    val row: Int,
    val widthCells: Int,
    val heightCells: Int,
    val orderIndex: Int,
    val needsRebind: Boolean = false
) {
    val flattenedComponent: String
        get() = "$providerPackage/$providerClass"
}

data class WidgetSizeConstraints(
    val minWidthCells: Int,
    val maxWidthCells: Int,
    val minHeightCells: Int,
    val maxHeightCells: Int,
    val defaultWidthCells: Int,
    val defaultHeightCells: Int
)

interface WidgetIdDeleter {
    fun deleteAppWidgetId(appWidgetId: Int)
}

interface WidgetRepository {
    fun observeWidgets(): Flow<List<WidgetPlacement>>
    suspend fun getAll(): List<WidgetPlacement>
    suspend fun upsert(placement: WidgetPlacement)
    suspend fun replaceAll(placements: List<WidgetPlacement>)
    suspend fun deleteByAppWidgetId(appWidgetId: Int)
    suspend fun deleteAll()
}

object WidgetGridMath {
    const val GRID_COLUMNS = 4
    const val MAX_WIDGETS = 12
    const val MAX_HEIGHT_CELLS = 6

    const val RESIZE_NONE = 0
    const val RESIZE_HORIZONTAL = 1
    const val RESIZE_VERTICAL = 2
    const val RESIZE_BOTH = 3

    /**
     * Converts a size in dp into grid cells using Android's standard widget formula:
     * ceil((dp + 30) / 70) when cellDp is ~70-80dp, or scaled proportionally to [cellDp].
     */
    fun dpToCells(dp: Int, cellDp: Float = 72f): Int {
        if (dp <= 0) return 1
        val step = cellDp.coerceAtLeast(40f)
        val raw = ceil((dp + 30f) / step).toInt()
        return raw.coerceAtLeast(1)
    }

    fun computeSizeConstraints(
        minWidthDp: Int,
        minHeightDp: Int,
        minResizeWidthDp: Int,
        minResizeHeightDp: Int,
        maxResizeWidthDp: Int = 0,
        maxResizeHeightDp: Int = 0,
        resizeMode: Int,
        targetCellWidth: Int = 0,
        targetCellHeight: Int = 0,
        cellWidthDp: Float = 72f,
        cellHeightDp: Float = 72f,
        columns: Int = GRID_COLUMNS,
        maxHeightCap: Int = MAX_HEIGHT_CELLS
    ): WidgetSizeConstraints {
        val defaultW = if (targetCellWidth > 0) {
            targetCellWidth.coerceIn(1, columns)
        } else {
            dpToCells(minWidthDp, cellWidthDp).coerceIn(1, columns)
        }
        val defaultH = if (targetCellHeight > 0) {
            targetCellHeight.coerceIn(1, maxHeightCap)
        } else {
            dpToCells(minHeightDp, cellHeightDp).coerceIn(1, maxHeightCap)
        }

        val canResizeH = (resizeMode and RESIZE_HORIZONTAL) != 0
        val canResizeV = (resizeMode and RESIZE_VERTICAL) != 0

        val minW = if (!canResizeH) {
            defaultW
        } else if (minResizeWidthDp > 0) {
            dpToCells(minResizeWidthDp, cellWidthDp).coerceIn(1, columns).coerceAtMost(defaultW)
        } else {
            dpToCells(minWidthDp, cellWidthDp).coerceIn(1, columns)
        }

        val minH = if (!canResizeV) {
            defaultH
        } else if (minResizeHeightDp > 0) {
            dpToCells(minResizeHeightDp, cellHeightDp).coerceIn(1, maxHeightCap).coerceAtMost(defaultH)
        } else {
            dpToCells(minHeightDp, cellHeightDp).coerceIn(1, maxHeightCap)
        }

        val maxW = if (!canResizeH) {
            defaultW
        } else if (maxResizeWidthDp > 0) {
            dpToCells(maxResizeWidthDp, cellWidthDp).coerceIn(minW, columns)
        } else {
            columns
        }

        val maxH = if (!canResizeV) {
            defaultH
        } else if (maxResizeHeightDp > 0) {
            dpToCells(maxResizeHeightDp, cellHeightDp).coerceIn(minH, maxHeightCap)
        } else {
            maxHeightCap
        }

        return WidgetSizeConstraints(
            minWidthCells = minW,
            maxWidthCells = maxW.coerceAtLeast(minW),
            minHeightCells = minH,
            maxHeightCells = maxH.coerceAtLeast(minH),
            defaultWidthCells = defaultW.coerceIn(minW, maxW.coerceAtLeast(minW)),
            defaultHeightCells = defaultH.coerceIn(minH, maxH.coerceAtLeast(minH))
        )
    }

    fun overlaps(a: WidgetPlacement, b: WidgetPlacement): Boolean {
        val noOverlapH = a.col + a.widthCells <= b.col || b.col + b.widthCells <= a.col
        val noOverlapV = a.row + a.heightCells <= b.row || b.row + b.heightCells <= a.row
        return !(noOverlapH || noOverlapV)
    }

    fun canPlace(
        col: Int,
        row: Int,
        widthCells: Int,
        heightCells: Int,
        existing: List<WidgetPlacement>,
        ignoreWidgetId: Int? = null,
        columns: Int = GRID_COLUMNS
    ): Boolean {
        if (col < 0 || row < 0 || widthCells < 1 || heightCells < 1) return false
        if (col + widthCells > columns) return false
        val probe = WidgetPlacement(
            appWidgetId = ignoreWidgetId ?: Int.MIN_VALUE,
            providerPackage = "",
            providerClass = "",
            col = col,
            row = row,
            widthCells = widthCells,
            heightCells = heightCells,
            orderIndex = 0
        )
        return existing.none { other ->
            other.appWidgetId != ignoreWidgetId && overlaps(probe, other)
        }
    }

    fun findFirstAvailableSlot(
        existing: List<WidgetPlacement>,
        widthCells: Int,
        heightCells: Int,
        columns: Int = GRID_COLUMNS
    ): Pair<Int, Int> {
        val w = widthCells.coerceIn(1, columns)
        val h = heightCells.coerceAtLeast(1)
        val maxSearchRow = (existing.maxOfOrNull { it.row + it.heightCells } ?: 0) + 1
        for (row in 0..maxSearchRow) {
            for (col in 0..(columns - w)) {
                if (canPlace(col, row, w, h, existing, columns = columns)) {
                    return col to row
                }
            }
        }
        return 0 to maxSearchRow
    }

    fun tryMove(
        existing: List<WidgetPlacement>,
        appWidgetId: Int,
        targetCol: Int,
        targetRow: Int,
        columns: Int = GRID_COLUMNS
    ): WidgetPlacement? {
        val current = existing.firstOrNull { it.appWidgetId == appWidgetId } ?: return null
        val clampedCol = targetCol.coerceIn(0, (columns - current.widthCells).coerceAtLeast(0))
        val clampedRow = targetRow.coerceAtLeast(0)
        if (!canPlace(
                col = clampedCol,
                row = clampedRow,
                widthCells = current.widthCells,
                heightCells = current.heightCells,
                existing = existing,
                ignoreWidgetId = appWidgetId,
                columns = columns
            )
        ) {
            return null
        }
        return current.copy(col = clampedCol, row = clampedRow)
    }

    fun tryResize(
        existing: List<WidgetPlacement>,
        appWidgetId: Int,
        targetWidthCells: Int,
        targetHeightCells: Int,
        constraints: WidgetSizeConstraints,
        columns: Int = GRID_COLUMNS
    ): WidgetPlacement? {
        val current = existing.firstOrNull { it.appWidgetId == appWidgetId } ?: return null
        val clampedW = targetWidthCells.coerceIn(constraints.minWidthCells, constraints.maxWidthCells)
            .coerceIn(1, columns)
        val clampedH = targetHeightCells.coerceIn(constraints.minHeightCells, constraints.maxHeightCells)
            .coerceAtLeast(1)
        // Shift left if expanding past right edge
        val adjustedCol = current.col.coerceAtMost((columns - clampedW).coerceAtLeast(0))
        if (!canPlace(
                col = adjustedCol,
                row = current.row,
                widthCells = clampedW,
                heightCells = clampedH,
                existing = existing,
                ignoreWidgetId = appWidgetId,
                columns = columns
            )
        ) {
            return null
        }
        return current.copy(col = adjustedCol, widthCells = clampedW, heightCells = clampedH)
    }

    fun totalRows(widgets: List<WidgetPlacement>, minRows: Int = 4): Int {
        val usedRows = widgets.maxOfOrNull { it.row + it.heightCells } ?: 0
        return maxOf(minRows, usedRows)
    }
}
