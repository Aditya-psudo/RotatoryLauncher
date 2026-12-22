package com.rotarylauncher.core.apps

import android.graphics.Bitmap
import android.util.LruCache
import com.rotarylauncher.core.model.IconCacheKey
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IconLruCache @Inject constructor() {

    private val maxKb: Int = (Runtime.getRuntime().maxMemory() / 1024L / 8L)
        .toInt()
        .coerceIn(4 * 1024, 24 * 1024)

    private val cache = object : LruCache<IconCacheKey, Bitmap>(maxKb) {
        override fun sizeOf(key: IconCacheKey, value: Bitmap): Int {
            return (value.allocationByteCount / 1024).coerceAtLeast(1)
        }
    }

    fun get(key: IconCacheKey): Bitmap? = cache.get(key)

    fun put(key: IconCacheKey, bitmap: Bitmap) {
        cache.put(key, bitmap)
    }

    fun invalidatePackage(packageName: String) {
        val snapshot = cache.snapshot().keys.filter { it.packageName == packageName }
        snapshot.forEach { cache.remove(it) }
    }

    fun clear() {
        cache.evictAll()
    }

    fun size(): Int = cache.size()
}
