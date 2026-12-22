package com.rotarylauncher.core.apps

import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.UserManager
import com.rotarylauncher.core.model.AppEntry
import com.rotarylauncher.core.model.IconCacheKey
import com.rotarylauncher.core.model.IconShapeConfig
import com.rotarylauncher.core.ui.icons.toAndroidPath
import com.rotarylauncher.core.ui.icons.toIconShape
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppIconPipeline @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cache: IconLruCache
) {
    private val launcherApps: LauncherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager: UserManager = context.getSystemService(UserManager::class.java)
    private val themeVersionCounter = AtomicInteger(1)
    private val dominantColorCache = ConcurrentHashMap<String, Int>()

    val themeVersion: Int
        get() = themeVersionCounter.get()

    fun bumpThemeVersion() {
        themeVersionCounter.incrementAndGet()
    }

    fun invalidatePackage(packageName: String) {
        cache.invalidatePackage(packageName)
        dominantColorCache.keys.removeAll { it.startsWith("$packageName:") }
    }

    suspend fun extractDominantColor(entry: AppEntry): Int {
        val cacheKey = "${entry.packageName}:${entry.activityName}:${entry.userSerial}"
        dominantColorCache[cacheKey]?.let { return it }

        return withContext(Dispatchers.IO) {
            dominantColorCache[cacheKey]?.let { return@withContext it }
            val userHandle = userManager.getUserForSerialNumber(entry.userSerial) ?: return@withContext 0xFFD4AF37.toInt()
            val component = ComponentName(entry.packageName, entry.activityName)
            val activities = launcherApps.getActivityList(entry.packageName, userHandle)
            val info = activities.firstOrNull { it.componentName == component } ?: return@withContext 0xFFD4AF37.toInt()
            val density = context.resources.displayMetrics.densityDpi
            val rawDrawable = info.getIcon(density) ?: return@withContext 0xFFD4AF37.toInt()
            val color = extractVibrantDominantColor(rawDrawable)
            dominantColorCache[cacheKey] = color
            color
        }
    }

    private fun extractVibrantDominantColor(drawable: Drawable): Int {
        val sample = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888)
        val c = Canvas(sample)
        drawable.setBounds(0, 0, 24, 24)
        drawable.draw(c)

        var bestColor = 0xFFD4AF37.toInt()
        var bestScore = -1f
        val hsv = FloatArray(3)
        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0L

        for (x in 0 until 24) {
            for (y in 0 until 24) {
                val px = sample.getPixel(x, y)
                if (Color.alpha(px) > 160) {
                    val r = Color.red(px)
                    val g = Color.green(px)
                    val b = Color.blue(px)
                    rSum += r
                    gSum += g
                    bSum += b
                    count++
                    Color.RGBToHSV(r, g, b, hsv)
                    val saturation = hsv[1]
                    val value = hsv[2]
                    // Prefer saturated, visible colors over pure black/white
                    val score = saturation * 2f + (if (value in 0.20f..0.92f) 1f else 0.2f)
                    if (score > bestScore && saturation > 0.22f) {
                        bestScore = score
                        bestColor = Color.rgb(r, g, b)
                    }
                }
            }
        }
        sample.recycle()
        if (bestScore > 0f) return bestColor
        if (count == 0L) return 0xFFD4AF37.toInt()
        return Color.rgb((rSum / count).toInt(), (gSum / count).toInt(), (bSum / count).toInt())
    }

    suspend fun loadIcon(
        entry: AppEntry,
        shapeConfig: IconShapeConfig,
        sizePx: Int
    ): Bitmap? {
        val safeSize = sizePx.coerceIn(24, 512)
        val key = IconCacheKey.fromConfig(
            packageName = entry.packageName,
            activityName = entry.activityName,
            userSerial = entry.userSerial,
            config = shapeConfig,
            sizePx = safeSize,
            themeVersion = themeVersion
        )
        cache.get(key)?.let { return it }

        return withContext(Dispatchers.IO) {
            cache.get(key)?.let { return@withContext it }
            val userHandle = userManager.getUserForSerialNumber(entry.userSerial) ?: return@withContext null
            val component = ComponentName(entry.packageName, entry.activityName)
            val activities = launcherApps.getActivityList(entry.packageName, userHandle)
            val info = activities.firstOrNull { it.componentName == component } ?: return@withContext null
            val density = context.resources.displayMetrics.densityDpi
            val rawDrawable = info.getIcon(density) ?: return@withContext null

            val rendered = renderShapedBitmap(
                drawable = rawDrawable,
                shapeConfig = shapeConfig,
                sizePx = safeSize,
                isWorkProfile = entry.isWorkProfile
            )
            cache.put(key, rendered)
            rendered
        }
    }

    private fun renderShapedBitmap(
        drawable: Drawable,
        shapeConfig: IconShapeConfig,
        sizePx: Int,
        isWorkProfile: Boolean
    ): Bitmap {
        val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val clipPath = shapeConfig.toIconShape().toAndroidPath(sizePx, sizePx)

        canvas.save()
        canvas.clipPath(clipPath)

        if (drawable is AdaptiveIconDrawable) {
            renderAdaptiveIcon(canvas, drawable, shapeConfig, sizePx)
        } else {
            renderLegacyIcon(canvas, drawable, shapeConfig, sizePx)
        }

        canvas.restore()

        if (isWorkProfile) {
            drawWorkBadge(canvas, sizePx)
        }
        return out
    }

    private fun renderAdaptiveIcon(
        canvas: Canvas,
        adaptive: AdaptiveIconDrawable,
        shapeConfig: IconShapeConfig,
        sizePx: Int
    ) {
        val inset = (sizePx * 0.22f).toInt()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shapeConfig.themedIcons) {
            val monochrome = adaptive.monochrome
            if (monochrome != null) {
                canvas.drawColor(0xFF1F1D19.toInt())
                monochrome.mutate().apply {
                    colorFilter = PorterDuffColorFilter(0xFFD4AF37.toInt(), PorterDuff.Mode.SRC_IN)
                    setBounds(-inset, -inset, sizePx + inset, sizePx + inset)
                    draw(canvas)
                }
                return
            }
        }
        adaptive.background?.let { bg ->
            bg.setBounds(-inset, -inset, sizePx + inset, sizePx + inset)
            bg.draw(canvas)
        }
        adaptive.foreground?.let { fg ->
            fg.setBounds(-inset, -inset, sizePx + inset, sizePx + inset)
            fg.draw(canvas)
        }
    }

    private fun renderLegacyIcon(
        canvas: Canvas,
        drawable: Drawable,
        shapeConfig: IconShapeConfig,
        sizePx: Int
    ) {
        if (shapeConfig.autoBackdrop) {
            val backdropColor = extractDominantBackdropColor(drawable)
            canvas.drawColor(backdropColor)
            val pad = (sizePx * 0.14f).toInt()
            drawable.setBounds(pad, pad, sizePx - pad, sizePx - pad)
            drawable.draw(canvas)
        } else {
            drawable.setBounds(0, 0, sizePx, sizePx)
            drawable.draw(canvas)
        }
    }

    private fun extractDominantBackdropColor(drawable: Drawable): Int {
        val sample = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        val c = Canvas(sample)
        drawable.setBounds(0, 0, 16, 16)
        drawable.draw(c)

        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0L
        for (x in 0 until 16) {
            for (y in 0 until 16) {
                val px = sample.getPixel(x, y)
                if (Color.alpha(px) > 128) {
                    rSum += Color.red(px)
                    gSum += Color.green(px)
                    bSum += Color.blue(px)
                    count++
                }
            }
        }
        sample.recycle()
        if (count == 0L) return 0xFF282622.toInt()
        val r = ((rSum / count) * 0.45f).toInt().coerceIn(24, 180)
        val g = ((gSum / count) * 0.45f).toInt().coerceIn(24, 180)
        val b = ((bSum / count) * 0.45f).toInt().coerceIn(24, 180)
        return Color.rgb(r, g, b)
    }

    private fun drawWorkBadge(canvas: Canvas, sizePx: Int) {
        val badgeRadius = sizePx * 0.16f
        val cx = sizePx - badgeRadius * 1.15f
        val cy = sizePx - badgeRadius * 1.15f
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD4AF37.toInt()
        }
        val fgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF101012.toInt()
            strokeWidth = (sizePx * 0.04f).coerceAtLeast(1.5f)
            style = Paint.Style.STROKE
        }
        canvas.drawCircle(cx, cy, badgeRadius, bgPaint)
        val w = badgeRadius * 0.5f
        canvas.drawRect(cx - w, cy - w * 0.7f, cx + w, cy + w * 0.7f, fgPaint)
    }
}
