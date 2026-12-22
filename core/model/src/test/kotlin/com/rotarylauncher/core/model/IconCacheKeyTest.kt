package com.rotarylauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class IconCacheKeyTest {

    @Test
    fun `cache keys differ when shape changes`() {
        val circle = IconCacheKey.fromConfig(
            packageName = "com.example.app",
            activityName = "com.example.app.MainActivity",
            userSerial = 0L,
            config = IconShapeConfig(shapeId = IconShapeId.Circle),
            sizePx = 128,
            themeVersion = 1
        )
        val square = IconCacheKey.fromConfig(
            packageName = "com.example.app",
            activityName = "com.example.app.MainActivity",
            userSerial = 0L,
            config = IconShapeConfig(shapeId = IconShapeId.Square, squareCornerPercent = 0.08f),
            sizePx = 128,
            themeVersion = 1
        )
        val squircle = IconCacheKey.fromConfig(
            packageName = "com.example.app",
            activityName = "com.example.app.MainActivity",
            userSerial = 0L,
            config = IconShapeConfig(shapeId = IconShapeId.Squircle, squircleExponent = 4.5f),
            sizePx = 128,
            themeVersion = 1
        )

        assertNotEquals(circle, square)
        assertNotEquals(square, squircle)
        assertNotEquals(circle, squircle)
    }

    @Test
    fun `cache keys differ when theme version or shape parameter changes`() {
        val base = IconCacheKey.fromConfig(
            packageName = "com.example.app",
            activityName = "com.example.app.MainActivity",
            userSerial = 0L,
            config = IconShapeConfig(shapeId = IconShapeId.Squircle, squircleExponent = 4.0f),
            sizePx = 128,
            themeVersion = 1
        )
        val newTheme = IconCacheKey.fromConfig(
            packageName = "com.example.app",
            activityName = "com.example.app.MainActivity",
            userSerial = 0L,
            config = IconShapeConfig(shapeId = IconShapeId.Squircle, squircleExponent = 4.0f),
            sizePx = 128,
            themeVersion = 2
        )
        val newExponent = IconCacheKey.fromConfig(
            packageName = "com.example.app",
            activityName = "com.example.app.MainActivity",
            userSerial = 0L,
            config = IconShapeConfig(shapeId = IconShapeId.Squircle, squircleExponent = 5.0f),
            sizePx = 128,
            themeVersion = 1
        )
        val identical = IconCacheKey.fromConfig(
            packageName = "com.example.app",
            activityName = "com.example.app.MainActivity",
            userSerial = 0L,
            config = IconShapeConfig(shapeId = IconShapeId.Squircle, squircleExponent = 4.0f),
            sizePx = 128,
            themeVersion = 1
        )

        assertNotEquals(base, newTheme)
        assertNotEquals(base, newExponent)
        assertEquals(base, identical)
    }
}
