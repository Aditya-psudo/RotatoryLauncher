package com.rotarylauncher.core.ui.icons

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import com.rotarylauncher.core.model.IconShapeConfig
import com.rotarylauncher.core.model.IconShapeId
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

interface IconShape {
    val id: String
    fun path(size: Size): Path
}

class CircleIconShape : IconShape {
    override val id: String = "circle"

    override fun path(size: Size): Path {
        return Path().apply {
            addOval(Rect(0f, 0f, size.width, size.height))
        }
    }
}

class SquareIconShape(
    private val cornerPercent: Float = 0.12f
) : IconShape {
    override val id: String = "square"

    override fun path(size: Size): Path {
        val clamped = cornerPercent.coerceIn(0f, 0.12f)
        val radius = minOf(size.width, size.height) * clamped
        return Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(0f, 0f, size.width, size.height),
                    cornerRadius = CornerRadius(radius, radius)
                )
            )
        }
    }
}

/**
 * Superellipse squircle: |x/a|^n + |y/b|^n = 1 (default n = 4.5).
 */
class SquircleIconShape(
    private val exponent: Float = 4.5f
) : IconShape {
    override val id: String = "squircle"

    override fun path(size: Size): Path {
        val n = exponent.coerceIn(2f, 8f).toDouble()
        val a = size.width / 2.0
        val b = size.height / 2.0
        val cx = a
        val cy = b
        val steps = 72
        val power = 2.0 / n

        return Path().apply {
            for (i in 0..steps) {
                val theta = (2.0 * PI * i) / steps
                val cosT = cos(theta)
                val sinT = sin(theta)
                val x = cx + a * sign(cosT) * abs(cosT).pow(power)
                val y = cy + b * sign(sinT) * abs(sinT).pow(power)
                if (i == 0) moveTo(x.toFloat(), y.toFloat()) else lineTo(x.toFloat(), y.toFloat())
            }
            close()
        }
    }
}

fun IconShapeConfig.toIconShape(): IconShape = when (shapeId) {
    IconShapeId.Circle -> CircleIconShape()
    IconShapeId.Square -> SquareIconShape(squareCornerPercent)
    IconShapeId.Squircle -> SquircleIconShape(squircleExponent)
}

fun IconShape.toAndroidPath(width: Int, height: Int): android.graphics.Path {
    return android.graphics.Path(path(Size(width.toFloat(), height.toFloat())).asAndroidPath())
}
