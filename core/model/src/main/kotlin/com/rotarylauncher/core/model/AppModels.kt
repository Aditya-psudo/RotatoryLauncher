package com.rotarylauncher.core.model

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

enum class IconShapeId {
    Circle,
    Square,
    Squircle
}

enum class AppSortOrder {
    Alphabetical,
    ReverseAlphabetical
}

data class HiddenAppEntry(
    val packageName: String,
    val activityName: String,
    val userSerial: Long
)

data class RenamedAppEntry(
    val packageName: String,
    val activityName: String,
    val userSerial: Long,
    val customLabel: String
)

interface AppPreferencesRepository {
    fun observeHiddenApps(): Flow<List<HiddenAppEntry>>
    fun observeRenamedApps(): Flow<List<RenamedAppEntry>>
    suspend fun hideApp(packageName: String, activityName: String, userSerial: Long)
    suspend fun unhideApp(packageName: String, activityName: String, userSerial: Long)
    suspend fun renameApp(packageName: String, activityName: String, userSerial: Long, customLabel: String)
    suspend fun clearRename(packageName: String, activityName: String, userSerial: Long)
}

data class IconShapeConfig(
    val shapeId: IconShapeId = IconShapeId.Squircle,
    val squareCornerPercent: Float = 0.12f,
    val squircleExponent: Float = 4.5f,
    val autoBackdrop: Boolean = true,
    val themedIcons: Boolean = false
)

data class IconCacheKey(
    val packageName: String,
    val activityName: String,
    val userSerial: Long,
    val shapeId: IconShapeId,
    val shapeParam: Int,
    val sizePx: Int,
    val themeVersion: Int,
    val autoBackdrop: Boolean,
    val themedIcons: Boolean
) {
    companion object {
        fun fromConfig(
            packageName: String,
            activityName: String,
            userSerial: Long,
            config: IconShapeConfig,
            sizePx: Int,
            themeVersion: Int
        ): IconCacheKey {
            val shapeParam = when (config.shapeId) {
                IconShapeId.Circle -> 0
                IconShapeId.Square -> (config.squareCornerPercent.coerceIn(0f, 0.12f) * 1000).toInt()
                IconShapeId.Squircle -> (config.squircleExponent.coerceIn(2f, 8f) * 100).toInt()
            }
            return IconCacheKey(
                packageName = packageName,
                activityName = activityName,
                userSerial = userSerial,
                shapeId = config.shapeId,
                shapeParam = shapeParam,
                sizePx = sizePx,
                themeVersion = themeVersion,
                autoBackdrop = config.autoBackdrop,
                themedIcons = config.themedIcons
            )
        }
    }
}

data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val userSerial: Long,
    val isWorkProfile: Boolean,
    val isSuspended: Boolean,
    val indexBucket: String,
    val originalLabel: String = label
)

data class AppShortcutEntry(
    val packageName: String,
    val shortcutId: String,
    val label: String,
    val userSerial: Long
)

sealed interface LaunchTarget {
    data class App(
        val packageName: String,
        val activityName: String,
        val userSerial: Long
    ) : LaunchTarget

    data class Shortcut(
        val packageName: String,
        val shortcutId: String,
        val userSerial: Long
    ) : LaunchTarget
}

interface AppCatalog {
    val apps: StateFlow<List<AppEntry>>
    val allApps: StateFlow<List<AppEntry>>
    val buckets: StateFlow<Map<String, List<AppEntry>>>
    val bucketOrder: StateFlow<List<String>>

    suspend fun refresh()
    fun launch(target: LaunchTarget): Boolean
    fun launchApp(entry: AppEntry): Boolean = launch(
        LaunchTarget.App(entry.packageName, entry.activityName, entry.userSerial)
    )
    fun isTargetInstalled(target: LaunchTarget): Boolean
    fun getShortcuts(packageName: String, userSerial: Long): List<AppShortcutEntry>
    fun openAppInfo(entry: AppEntry)
    fun requestUninstall(entry: AppEntry)
}
