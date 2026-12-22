package com.rotarylauncher.core.apps

import android.graphics.Bitmap
import com.rotarylauncher.core.model.IconCacheKey
import com.rotarylauncher.core.model.IconShapeConfig
import com.rotarylauncher.core.model.IconShapeId
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class IconLruCacheTest {

    @Test
    fun `cache invalidates entries only for changed package`() {
        val cache = IconLruCache()
        val keyA = IconCacheKey.fromConfig(
            packageName = "com.example.a",
            activityName = "com.example.a.Main",
            userSerial = 0L,
            config = IconShapeConfig(IconShapeId.Circle),
            sizePx = 64,
            themeVersion = 1
        )
        val keyB = IconCacheKey.fromConfig(
            packageName = "com.example.b",
            activityName = "com.example.b.Main",
            userSerial = 0L,
            config = IconShapeConfig(IconShapeId.Squircle),
            sizePx = 64,
            themeVersion = 1
        )

        cache.put(keyA, Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888))
        cache.put(keyB, Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888))

        cache.invalidatePackage("com.example.a")

        assertNull(cache.get(keyA))
        assertNotNull(cache.get(keyB))
    }
}
