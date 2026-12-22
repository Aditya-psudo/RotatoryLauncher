package com.rotarylauncher.core.data

import com.rotarylauncher.core.data.db.AppPreferencesDao
import com.rotarylauncher.core.data.db.DialMappingDao
import com.rotarylauncher.core.data.db.DialMappingEntity
import com.rotarylauncher.core.data.db.HiddenAppEntity
import com.rotarylauncher.core.data.db.NoteDao
import com.rotarylauncher.core.data.db.NoteEntity
import com.rotarylauncher.core.data.db.RenamedAppEntity
import com.rotarylauncher.core.data.db.WidgetDao
import com.rotarylauncher.core.data.db.WidgetEntity
import com.rotarylauncher.core.model.AppSortOrder
import com.rotarylauncher.core.model.BackupRepository
import com.rotarylauncher.core.model.DialDisplayMode
import com.rotarylauncher.core.model.DialInteractionMode
import com.rotarylauncher.core.model.DialRingStyle
import com.rotarylauncher.core.model.DialSkinId
import com.rotarylauncher.core.model.GestureAction
import com.rotarylauncher.core.model.GestureConfigValidator
import com.rotarylauncher.core.model.GestureSensitivity
import com.rotarylauncher.core.model.GestureTrigger
import com.rotarylauncher.core.model.HapticProfile
import com.rotarylauncher.core.model.IconShapeConfig
import com.rotarylauncher.core.model.IconShapeId
import com.rotarylauncher.core.model.LaunchTarget
import com.rotarylauncher.core.model.LauncherSettings
import com.rotarylauncher.core.model.SettingsLongPressOption
import com.rotarylauncher.core.model.SettingsZone
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JsonBackupRepository @Inject constructor(
    private val settingsRepository: ProtoSettingsRepository,
    private val gestureBindingRepository: ProtoGestureBindingRepository,
    private val noteDao: NoteDao,
    private val dialMappingDao: DialMappingDao,
    private val appPreferencesDao: AppPreferencesDao,
    private val widgetDao: WidgetDao
) : BackupRepository {

    override suspend fun exportJson(): String {
        val settings = settingsRepository.observeSettings().first()
        val bindings = gestureBindingRepository.observe().first()
        val notes = noteDao.getAllNotes()
        val mappings = dialMappingDao.getAllMappings()
        val hidden = appPreferencesDao.getAllHiddenApps()
        val renamed = appPreferencesDao.getAllRenamedApps()
        val widgets = widgetDao.getAll()

        val root = JSONObject().apply {
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("settings", settingsToJson(settings))
            put("mappings", JSONArray().apply {
                mappings.forEach { m ->
                    put(JSONObject().apply {
                        put("digit", m.digit)
                        put("targetType", m.targetType)
                        put("packageName", m.packageName)
                        put("activityOrShortcutId", m.activityOrShortcutId)
                        put("userSerial", m.userSerial)
                        put("label", m.label)
                        if (m.ringColorArgb != null) put("ringColorArgb", m.ringColorArgb)
                    })
                }
            })
            put("gestureBindings", bindingsToJson(bindings))
            put("notes", JSONArray().apply {
                notes.forEach { n ->
                    put(JSONObject().apply {
                        put("pageIndex", n.pageIndex)
                        put("title", n.title)
                        put("body", n.body)
                        put("pinned", n.pinned)
                        put("updatedAt", n.updatedAt)
                    })
                }
            })
            put("hiddenApps", JSONArray().apply {
                hidden.forEach { h ->
                    put(JSONObject().apply {
                        put("packageName", h.packageName)
                        put("activityName", h.activityName)
                        put("userSerial", h.userSerial)
                    })
                }
            })
            put("renamedApps", JSONArray().apply {
                renamed.forEach { r ->
                    put(JSONObject().apply {
                        put("packageName", r.packageName)
                        put("activityName", r.activityName)
                        put("userSerial", r.userSerial)
                        put("customLabel", r.customLabel)
                    })
                }
            })
            put("widgets", JSONArray().apply {
                widgets.forEach { w ->
                    put(JSONObject().apply {
                        put("appWidgetId", w.appWidgetId)
                        put("providerPackage", w.providerPackage)
                        put("providerClass", w.providerClass)
                        put("userSerial", w.userSerial)
                        put("col", w.col)
                        put("row", w.row)
                        put("widthCells", w.widthCells)
                        put("heightCells", w.heightCells)
                        put("orderIndex", w.orderIndex)
                    })
                }
            })
        }
        return root.toString(2)
    }

    override suspend fun importJson(json: String): Result<Unit> = runCatching {
        val root = JSONObject(json)
        val version = root.optInt("version", 0)
        require(version >= 1) { "Unsupported backup format version: $version" }

        root.optJSONObject("settings")?.let { sObj ->
            val parsed = jsonToSettings(sObj)
            settingsRepository.update { parsed }
        }

        root.optJSONArray("gestureBindings")?.let { arr ->
            val parsedBindings = jsonToBindings(arr)
            gestureBindingRepository.replaceAll(parsedBindings).getOrThrow()
        }

        root.optJSONArray("mappings")?.let { arr ->
            val list = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val digit = o.getInt("digit")
                    if (digit in 0..9) {
                        add(
                            DialMappingEntity(
                                digit = digit,
                                targetType = o.optString("targetType", "APP"),
                                packageName = o.getString("packageName"),
                                activityOrShortcutId = o.getString("activityOrShortcutId"),
                                userSerial = o.optLong("userSerial", 0L),
                                label = o.optString("label", ""),
                                ringColorArgb = if (o.has("ringColorArgb") && !o.isNull("ringColorArgb")) {
                                    o.getInt("ringColorArgb")
                                } else null
                            )
                        )
                    }
                }
            }
            dialMappingDao.deleteAll()
            dialMappingDao.insertAll(list)
        }

        root.optJSONArray("notes")?.let { arr ->
            val list = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        NoteEntity(
                            pageIndex = o.getInt("pageIndex"),
                            title = o.optString("title", ""),
                            body = o.optString("body", ""),
                            pinned = o.optBoolean("pinned", false),
                            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }
            noteDao.deleteAll()
            noteDao.insertAll(list)
        }

        root.optJSONArray("hiddenApps")?.let { arr ->
            val list = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        HiddenAppEntity(
                            packageName = o.getString("packageName"),
                            activityName = o.getString("activityName"),
                            userSerial = o.optLong("userSerial", 0L)
                        )
                    )
                }
            }
            appPreferencesDao.deleteAllHidden()
            appPreferencesDao.insertAllHidden(list)
        }

        root.optJSONArray("renamedApps")?.let { arr ->
            val list = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        RenamedAppEntity(
                            packageName = o.getString("packageName"),
                            activityName = o.getString("activityName"),
                            userSerial = o.optLong("userSerial", 0L),
                            customLabel = o.getString("customLabel")
                        )
                    )
                }
            }
            appPreferencesDao.deleteAllRenamed()
            appPreferencesDao.insertAllRenamed(list)
        }

        root.optJSONArray("widgets")?.let { arr ->
            val list = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val pkg = o.optString("providerPackage", "")
                    val cls = o.optString("providerClass", "")
                    if (pkg.isNotBlank() && cls.isNotBlank()) {
                        add(
                            WidgetEntity(
                                appWidgetId = -(i + 1),
                                providerPackage = pkg,
                                providerClass = cls,
                                userSerial = o.optLong("userSerial", 0L),
                                col = o.optInt("col", 0).coerceIn(0, 3),
                                row = o.optInt("row", i).coerceAtLeast(0),
                                widthCells = o.optInt("widthCells", 2).coerceIn(1, 4),
                                heightCells = o.optInt("heightCells", 2).coerceIn(1, 6),
                                orderIndex = o.optInt("orderIndex", i),
                                needsRebind = true
                            )
                        )
                    }
                }
            }
            widgetDao.deleteAll()
            widgetDao.insertAll(list)
        }
    }

    private fun settingsToJson(s: LauncherSettings) = JSONObject().apply {
        put("splitRatio", s.splitRatio.toDouble())
        put("dialScale", s.dialScale.toDouble())
        put("dialInteractionMode", s.dialInteractionMode.name)
        put("dialDisplayMode", s.dialDisplayMode.name)
        put("dialSkin", s.dialSkin.name)
        put("hapticProfile", s.hapticProfile.name)
        put("magnifierHoldTimeMs", s.magnifierHoldTimeMs)
        put("settingsHoldTimeMs", s.settingsHoldTimeMs)
        put("settingsLongPressOption", s.settingsLongPressOption.name)
        put("swipesAnywhereOnDialHalf", s.swipesAnywhereOnDialHalf)
        put("gestureSensitivity", s.gestureSensitivity.name)
        put("notepadPageCount", s.notepadPageCount)
        put("notepadFontSizeSp", s.notepadFontSizeSp.toDouble())
        put("notepadMonospace", s.notepadMonospace)
        put("iconShapeId", s.iconShapeConfig.shapeId.name)
        put("squareCornerPercent", s.iconShapeConfig.squareCornerPercent.toDouble())
        put("squircleExponent", s.iconShapeConfig.squircleExponent.toDouble())
        put("autoBackdrop", s.iconShapeConfig.autoBackdrop)
        put("themedIcons", s.iconShapeConfig.themedIcons)
        put("autoLaunchSingleLetterResult", s.autoLaunchSingleLetterResult)
        put("webSearchFallback", s.webSearchFallback)
        put("letterDrawerGrid", s.letterDrawerGrid)
        put("alphabetRingScale", s.alphabetRingScale.toDouble())
        put("appSortOrder", s.appSortOrder.name)
        put("dialRingEnabled", s.dialRingEnabled)
        put("dialRingStyle", s.dialRingStyle.name)
        put("revealAppsOnMove", s.revealAppsOnMove)
        put("checkAllRingColorPairs", s.checkAllRingColorPairs)
        put("widgetsPageEnabled", s.widgetsPageEnabled)
    }

    private fun jsonToSettings(o: JSONObject): LauncherSettings {
        val d = LauncherSettings()
        return LauncherSettings(
            splitRatio = o.optDouble("splitRatio", d.splitRatio.toDouble()).toFloat().coerceIn(0.30f, 0.70f),
            dialScale = o.optDouble("dialScale", d.dialScale.toDouble()).toFloat().coerceIn(0.75f, 1.25f),
            dialInteractionMode = enumValueOr(o.optString("dialInteractionMode"), d.dialInteractionMode),
            dialDisplayMode = enumValueOr(o.optString("dialDisplayMode"), d.dialDisplayMode),
            dialSkin = enumValueOr(o.optString("dialSkin"), d.dialSkin),
            hapticProfile = enumValueOr(o.optString("hapticProfile"), d.hapticProfile),
            magnifierHoldTimeMs = o.optInt("magnifierHoldTimeMs", d.magnifierHoldTimeMs).coerceIn(200, 800),
            settingsHoldTimeMs = o.optInt("settingsHoldTimeMs", d.settingsHoldTimeMs).coerceIn(300, 1000),
            settingsLongPressOption = enumValueOr(o.optString("settingsLongPressOption"), d.settingsLongPressOption),
            swipesAnywhereOnDialHalf = o.optBoolean("swipesAnywhereOnDialHalf", d.swipesAnywhereOnDialHalf),
            gestureSensitivity = enumValueOr(o.optString("gestureSensitivity"), d.gestureSensitivity),
            notepadPageCount = o.optInt("notepadPageCount", d.notepadPageCount).coerceIn(1, 10),
            notepadFontSizeSp = o.optDouble("notepadFontSizeSp", d.notepadFontSizeSp.toDouble()).toFloat().coerceIn(12f, 24f),
            notepadMonospace = o.optBoolean("notepadMonospace", d.notepadMonospace),
            iconShapeConfig = IconShapeConfig(
                shapeId = enumValueOr(o.optString("iconShapeId"), d.iconShapeConfig.shapeId),
                squareCornerPercent = o.optDouble("squareCornerPercent", d.iconShapeConfig.squareCornerPercent.toDouble()).toFloat().coerceIn(0f, 0.12f),
                squircleExponent = o.optDouble("squircleExponent", d.iconShapeConfig.squircleExponent.toDouble()).toFloat().coerceIn(2f, 8f),
                autoBackdrop = o.optBoolean("autoBackdrop", d.iconShapeConfig.autoBackdrop),
                themedIcons = o.optBoolean("themedIcons", d.iconShapeConfig.themedIcons)
            ),
            autoLaunchSingleLetterResult = o.optBoolean("autoLaunchSingleLetterResult", d.autoLaunchSingleLetterResult),
            webSearchFallback = o.optBoolean("webSearchFallback", d.webSearchFallback),
            letterDrawerGrid = o.optBoolean("letterDrawerGrid", d.letterDrawerGrid),
            alphabetRingScale = o.optDouble("alphabetRingScale", d.alphabetRingScale.toDouble()).toFloat().coerceIn(0.75f, 1.25f),
            appSortOrder = enumValueOr(o.optString("appSortOrder"), d.appSortOrder),
            dialRingEnabled = o.optBoolean("dialRingEnabled", d.dialRingEnabled),
            dialRingStyle = enumValueOr(o.optString("dialRingStyle"), d.dialRingStyle),
            revealAppsOnMove = o.optBoolean("revealAppsOnMove", d.revealAppsOnMove),
            checkAllRingColorPairs = o.optBoolean("checkAllRingColorPairs", d.checkAllRingColorPairs),
            widgetsPageEnabled = o.optBoolean("widgetsPageEnabled", d.widgetsPageEnabled)
        )
    }

    private fun bindingsToJson(bindings: Map<GestureTrigger, GestureAction>): JSONArray {
        return JSONArray().apply {
            for ((trigger, action) in bindings) {
                put(JSONObject().apply {
                    when (trigger) {
                        GestureTrigger.SwipeLeft -> put("trigger", "SwipeLeft")
                        GestureTrigger.SwipeRight -> put("trigger", "SwipeRight")
                        GestureTrigger.SwipeDown -> put("trigger", "SwipeDown")
                        GestureTrigger.SwipeUp -> put("trigger", "SwipeUp")
                        GestureTrigger.DoubleTapBackground -> put("trigger", "DoubleTapBackground")
                        GestureTrigger.TwoFingerSwipeLeft -> put("trigger", "TwoFingerSwipeLeft")
                        GestureTrigger.TwoFingerSwipeRight -> put("trigger", "TwoFingerSwipeRight")
                        GestureTrigger.DiagonalSwipeUpLeft -> put("trigger", "DiagonalSwipeUpLeft")
                        GestureTrigger.DiagonalSwipeUpRight -> put("trigger", "DiagonalSwipeUpRight")
                        GestureTrigger.DiagonalSwipeDownLeft -> put("trigger", "DiagonalSwipeDownLeft")
                        GestureTrigger.DiagonalSwipeDownRight -> put("trigger", "DiagonalSwipeDownRight")
                        GestureTrigger.LongPressBackground -> put("trigger", "LongPressBackground")
                        is GestureTrigger.LongPress -> {
                            put("trigger", "LongPress")
                            put("zone", trigger.zone.name)
                        }
                    }
                    when (action) {
                        is GestureAction.Launch -> {
                            put("action", "Launch")
                            put("label", action.label)
                            when (val t = action.target) {
                                is LaunchTarget.App -> {
                                    put("targetType", "App")
                                    put("packageName", t.packageName)
                                    put("activityOrShortcutId", t.activityName)
                                    put("userSerial", t.userSerial)
                                }
                                is LaunchTarget.Shortcut -> {
                                    put("targetType", "Shortcut")
                                    put("packageName", t.packageName)
                                    put("activityOrShortcutId", t.shortcutId)
                                    put("userSerial", t.userSerial)
                                }
                            }
                        }
                        GestureAction.OpenLauncherSettings -> put("action", "OpenLauncherSettings")
                        GestureAction.OpenSearch -> put("action", "OpenSearch")
                        GestureAction.OpenAppDrawer -> put("action", "OpenAppDrawer")
                        GestureAction.ExpandNotifications -> put("action", "ExpandNotifications")
                        GestureAction.LockScreen -> put("action", "LockScreen")
                        GestureAction.ToggleFlashlight -> put("action", "ToggleFlashlight")
                        GestureAction.FocusNotepad -> put("action", "FocusNotepad")
                        GestureAction.None -> put("action", "None")
                    }
                })
            }
        }
    }

    private fun jsonToBindings(arr: JSONArray): Map<GestureTrigger, GestureAction> {
        val result = GestureConfigValidator.defaultBindings().toMutableMap()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val trigger = when (o.optString("trigger")) {
                "SwipeLeft" -> GestureTrigger.SwipeLeft
                "SwipeRight" -> GestureTrigger.SwipeRight
                "SwipeDown" -> GestureTrigger.SwipeDown
                "SwipeUp" -> GestureTrigger.SwipeUp
                "DoubleTapBackground" -> GestureTrigger.DoubleTapBackground
                "TwoFingerSwipeLeft" -> GestureTrigger.TwoFingerSwipeLeft
                "TwoFingerSwipeRight" -> GestureTrigger.TwoFingerSwipeRight
                "DiagonalSwipeUpLeft" -> GestureTrigger.DiagonalSwipeUpLeft
                "DiagonalSwipeUpRight" -> GestureTrigger.DiagonalSwipeUpRight
                "DiagonalSwipeDownLeft" -> GestureTrigger.DiagonalSwipeDownLeft
                "DiagonalSwipeDownRight" -> GestureTrigger.DiagonalSwipeDownRight
                "LongPressBackground" -> GestureTrigger.LongPressBackground
                "LongPress" -> {
                    val zone = SettingsZone.entries.firstOrNull { it.name == o.optString("zone") } ?: continue
                    GestureTrigger.LongPress(zone)
                }
                else -> continue
            }
            val action = when (o.optString("action")) {
                "Launch" -> {
                    val pkg = o.optString("packageName")
                    val id = o.optString("activityOrShortcutId")
                    val user = o.optLong("userSerial", 0L)
                    val target = if (o.optString("targetType") == "Shortcut") {
                        LaunchTarget.Shortcut(pkg, id, user)
                    } else {
                        LaunchTarget.App(pkg, id, user)
                    }
                    GestureAction.Launch(target, o.optString("label"))
                }
                "OpenLauncherSettings" -> GestureAction.OpenLauncherSettings
                "OpenSearch" -> GestureAction.OpenSearch
                "OpenAppDrawer" -> GestureAction.OpenAppDrawer
                "ExpandNotifications" -> GestureAction.ExpandNotifications
                "LockScreen" -> GestureAction.LockScreen
                "ToggleFlashlight" -> GestureAction.ToggleFlashlight
                "FocusNotepad" -> GestureAction.FocusNotepad
                "None" -> GestureAction.None
                else -> continue
            }
            result[trigger] = action
        }
        return result
    }

    private inline fun <reified T : Enum<T>> enumValueOr(name: String, default: T): T {
        return enumValues<T>().firstOrNull { it.name == name } ?: default
    }
}
