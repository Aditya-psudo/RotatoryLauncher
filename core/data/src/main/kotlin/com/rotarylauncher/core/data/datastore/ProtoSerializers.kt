package com.rotarylauncher.core.data.datastore

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.google.protobuf.CodedInputStream
import com.google.protobuf.CodedOutputStream
import com.google.protobuf.WireFormat
import com.rotarylauncher.core.model.AppSortOrder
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
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream

/**
 * Binary Protobuf serializer wire-compatible with rotary_prefs.proto LauncherSettingsProto.
 */
object LauncherSettingsSerializer : Serializer<LauncherSettings> {
    override val defaultValue: LauncherSettings = LauncherSettings()

    override suspend fun readFrom(input: InputStream): LauncherSettings {
        try {
            val stream = CodedInputStream.newInstance(input)
            var initialized = false
            val d = LauncherSettings()
            var splitRatio = d.splitRatio
            var dialScale = d.dialScale
            var dialInteractionMode = d.dialInteractionMode
            var dialDisplayMode = d.dialDisplayMode
            var dialSkin = d.dialSkin
            var hapticProfile = d.hapticProfile
            var magnifierHoldTimeMs = d.magnifierHoldTimeMs
            var settingsHoldTimeMs = d.settingsHoldTimeMs
            var settingsLongPressOption = d.settingsLongPressOption
            var swipesAnywhereOnDialHalf = d.swipesAnywhereOnDialHalf
            var gestureSensitivity = d.gestureSensitivity
            var notepadPageCount = d.notepadPageCount
            var notepadFontSizeSp = d.notepadFontSizeSp
            var notepadMonospace = d.notepadMonospace
            var iconShapeId = d.iconShapeConfig.shapeId
            var squareCornerPercent = d.iconShapeConfig.squareCornerPercent
            var squircleExponent = d.iconShapeConfig.squircleExponent
            var autoBackdrop = d.iconShapeConfig.autoBackdrop
            var themedIcons = d.iconShapeConfig.themedIcons
            var autoLaunchSingle = d.autoLaunchSingleLetterResult
            var webSearchFallback = d.webSearchFallback
            var letterDrawerGrid = d.letterDrawerGrid
            var alphabetRingScale = d.alphabetRingScale
            var appSortOrder = d.appSortOrder
            var dialRingEnabled = d.dialRingEnabled
            var dialRingStyle = d.dialRingStyle
            var revealAppsOnMove = d.revealAppsOnMove
            var checkAllRingColorPairs = d.checkAllRingColorPairs
            var widgetsPageEnabled = d.widgetsPageEnabled

            while (!stream.isAtEnd) {
                val tag = stream.readTag()
                if (tag == 0) break
                when (WireFormat.getTagFieldNumber(tag)) {
                    1 -> initialized = stream.readBool()
                    2 -> splitRatio = stream.readFloat().coerceIn(0.30f, 0.70f)
                    3 -> dialScale = stream.readFloat().coerceIn(0.75f, 1.25f)
                    4 -> dialInteractionMode = enumOrDefault(stream.readString(), d.dialInteractionMode)
                    5 -> dialDisplayMode = enumOrDefault(stream.readString(), d.dialDisplayMode)
                    6 -> dialSkin = enumOrDefault(stream.readString(), d.dialSkin)
                    7 -> hapticProfile = enumOrDefault(stream.readString(), d.hapticProfile)
                    8 -> magnifierHoldTimeMs = stream.readInt32().coerceIn(200, 800)
                    9 -> settingsHoldTimeMs = stream.readInt32().coerceIn(300, 1000)
                    10 -> settingsLongPressOption = enumOrDefault(stream.readString(), d.settingsLongPressOption)
                    11 -> swipesAnywhereOnDialHalf = stream.readBool()
                    12 -> gestureSensitivity = enumOrDefault(stream.readString(), d.gestureSensitivity)
                    13 -> notepadPageCount = stream.readInt32().coerceIn(1, 10)
                    14 -> notepadFontSizeSp = stream.readFloat().coerceIn(12f, 24f)
                    15 -> notepadMonospace = stream.readBool()
                    16 -> iconShapeId = enumOrDefault(stream.readString(), d.iconShapeConfig.shapeId)
                    17 -> squareCornerPercent = stream.readFloat().coerceIn(0f, 0.12f)
                    18 -> squircleExponent = stream.readFloat().coerceIn(2f, 8f)
                    19 -> autoBackdrop = stream.readBool()
                    20 -> themedIcons = stream.readBool()
                    21 -> autoLaunchSingle = stream.readBool()
                    22 -> webSearchFallback = stream.readBool()
                    23 -> letterDrawerGrid = stream.readBool()
                    24 -> alphabetRingScale = stream.readFloat().coerceIn(0.75f, 1.25f)
                    25 -> appSortOrder = enumOrDefault(stream.readString(), d.appSortOrder)
                    26 -> dialRingEnabled = stream.readBool()
                    27 -> dialRingStyle = enumOrDefault(stream.readString(), d.dialRingStyle)
                    28 -> revealAppsOnMove = stream.readBool()
                    29 -> checkAllRingColorPairs = stream.readBool()
                    30 -> widgetsPageEnabled = stream.readBool()
                    else -> stream.skipField(tag)
                }
            }
            if (!initialized) return d
            return LauncherSettings(
                splitRatio = splitRatio,
                dialScale = dialScale,
                dialInteractionMode = dialInteractionMode,
                dialDisplayMode = dialDisplayMode,
                dialSkin = dialSkin,
                hapticProfile = hapticProfile,
                magnifierHoldTimeMs = magnifierHoldTimeMs,
                settingsHoldTimeMs = settingsHoldTimeMs,
                settingsLongPressOption = settingsLongPressOption,
                swipesAnywhereOnDialHalf = swipesAnywhereOnDialHalf,
                gestureSensitivity = gestureSensitivity,
                notepadPageCount = notepadPageCount,
                notepadFontSizeSp = notepadFontSizeSp,
                notepadMonospace = notepadMonospace,
                iconShapeConfig = IconShapeConfig(
                    shapeId = iconShapeId,
                    squareCornerPercent = squareCornerPercent,
                    squircleExponent = squircleExponent,
                    autoBackdrop = autoBackdrop,
                    themedIcons = themedIcons
                ),
                autoLaunchSingleLetterResult = autoLaunchSingle,
                webSearchFallback = webSearchFallback,
                letterDrawerGrid = letterDrawerGrid,
                alphabetRingScale = alphabetRingScale,
                appSortOrder = appSortOrder,
                dialRingEnabled = dialRingEnabled,
                dialRingStyle = dialRingStyle,
                revealAppsOnMove = revealAppsOnMove,
                checkAllRingColorPairs = checkAllRingColorPairs,
                widgetsPageEnabled = widgetsPageEnabled
            )
        } catch (e: Exception) {
            throw CorruptionException("Cannot read LauncherSettings protobuf.", e)
        }
    }

    override suspend fun writeTo(t: LauncherSettings, output: OutputStream) {
        val coded = CodedOutputStream.newInstance(output)
        coded.writeBool(1, true)
        coded.writeFloat(2, t.splitRatio.coerceIn(0.30f, 0.70f))
        coded.writeFloat(3, t.dialScale.coerceIn(0.75f, 1.25f))
        coded.writeString(4, t.dialInteractionMode.name)
        coded.writeString(5, t.dialDisplayMode.name)
        coded.writeString(6, t.dialSkin.name)
        coded.writeString(7, t.hapticProfile.name)
        coded.writeInt32(8, t.magnifierHoldTimeMs.coerceIn(200, 800))
        coded.writeInt32(9, t.settingsHoldTimeMs.coerceIn(300, 1000))
        coded.writeString(10, t.settingsLongPressOption.name)
        coded.writeBool(11, t.swipesAnywhereOnDialHalf)
        coded.writeString(12, t.gestureSensitivity.name)
        coded.writeInt32(13, t.notepadPageCount.coerceIn(1, 10))
        coded.writeFloat(14, t.notepadFontSizeSp.coerceIn(12f, 24f))
        coded.writeBool(15, t.notepadMonospace)
        coded.writeString(16, t.iconShapeConfig.shapeId.name)
        coded.writeFloat(17, t.iconShapeConfig.squareCornerPercent.coerceIn(0f, 0.12f))
        coded.writeFloat(18, t.iconShapeConfig.squircleExponent.coerceIn(2f, 8f))
        coded.writeBool(19, t.iconShapeConfig.autoBackdrop)
        coded.writeBool(20, t.iconShapeConfig.themedIcons)
        coded.writeBool(21, t.autoLaunchSingleLetterResult)
        coded.writeBool(22, t.webSearchFallback)
        coded.writeBool(23, t.letterDrawerGrid)
        coded.writeFloat(24, t.alphabetRingScale.coerceIn(0.75f, 1.25f))
        coded.writeString(25, t.appSortOrder.name)
        coded.writeBool(26, t.dialRingEnabled)
        coded.writeString(27, t.dialRingStyle.name)
        coded.writeBool(28, t.revealAppsOnMove)
        coded.writeBool(29, t.checkAllRingColorPairs)
        coded.writeBool(30, t.widgetsPageEnabled)
        coded.flush()
    }
}

/**
 * Binary Protobuf serializer wire-compatible with rotary_prefs.proto GestureBindingsProto.
 */
object GestureBindingsSerializer : Serializer<Map<GestureTrigger, GestureAction>> {
    override val defaultValue: Map<GestureTrigger, GestureAction> = GestureConfigValidator.defaultBindings()

    override suspend fun readFrom(input: InputStream): Map<GestureTrigger, GestureAction> {
        try {
            val stream = CodedInputStream.newInstance(input)
            var initialized = false
            val parsed = GestureConfigValidator.defaultBindings().toMutableMap()
            while (!stream.isAtEnd) {
                val tag = stream.readTag()
                if (tag == 0) break
                when (WireFormat.getTagFieldNumber(tag)) {
                    1 -> initialized = stream.readBool()
                    2 -> {
                        val bytes = stream.readByteArray()
                        readEntry(bytes)?.let { (trigger, action) ->
                            parsed[trigger] = action
                        }
                    }
                    else -> stream.skipField(tag)
                }
            }
            if (!initialized) return GestureConfigValidator.defaultBindings()
            if (!GestureConfigValidator.hasSettingsRoute(parsed)) {
                parsed[GestureTrigger.LongPress(SettingsZone.DividerHandle)] = GestureAction.OpenLauncherSettings
            }
            return parsed
        } catch (e: Exception) {
            throw CorruptionException("Cannot read GestureBindings protobuf.", e)
        }
    }

    override suspend fun writeTo(t: Map<GestureTrigger, GestureAction>, output: OutputStream) {
        val coded = CodedOutputStream.newInstance(output)
        coded.writeBool(1, true)
        for ((trigger, action) in t) {
            val entryBytes = writeEntry(trigger, action)
            coded.writeByteArray(2, entryBytes)
        }
        coded.flush()
    }

    private fun writeEntry(trigger: GestureTrigger, action: GestureAction): ByteArray {
        val baos = ByteArrayOutputStream()
        val coded = CodedOutputStream.newInstance(baos)
        when (trigger) {
            GestureTrigger.SwipeLeft -> coded.writeString(1, "SWIPE_LEFT")
            GestureTrigger.SwipeRight -> coded.writeString(1, "SWIPE_RIGHT")
            GestureTrigger.SwipeDown -> coded.writeString(1, "SWIPE_DOWN")
            GestureTrigger.SwipeUp -> coded.writeString(1, "SWIPE_UP")
            GestureTrigger.DoubleTapBackground -> coded.writeString(1, "DOUBLE_TAP")
            GestureTrigger.TwoFingerSwipeLeft -> coded.writeString(1, "TWO_FINGER_SWIPE_LEFT")
            GestureTrigger.TwoFingerSwipeRight -> coded.writeString(1, "TWO_FINGER_SWIPE_RIGHT")
            GestureTrigger.DiagonalSwipeUpLeft -> coded.writeString(1, "DIAGONAL_SWIPE_UP_LEFT")
            GestureTrigger.DiagonalSwipeUpRight -> coded.writeString(1, "DIAGONAL_SWIPE_UP_RIGHT")
            GestureTrigger.DiagonalSwipeDownLeft -> coded.writeString(1, "DIAGONAL_SWIPE_DOWN_LEFT")
            GestureTrigger.DiagonalSwipeDownRight -> coded.writeString(1, "DIAGONAL_SWIPE_DOWN_RIGHT")
            GestureTrigger.LongPressBackground -> coded.writeString(1, "LONG_PRESS_BACKGROUND")
            is GestureTrigger.LongPress -> {
                coded.writeString(1, "LONG_PRESS")
                coded.writeString(2, trigger.zone.name)
            }
        }
        when (action) {
            is GestureAction.Launch -> {
                coded.writeString(3, "LAUNCH")
                coded.writeString(8, action.label)
                when (val target = action.target) {
                    is LaunchTarget.App -> {
                        coded.writeString(4, "APP")
                        coded.writeString(5, target.packageName)
                        coded.writeString(6, target.activityName)
                        coded.writeInt64(7, target.userSerial)
                    }
                    is LaunchTarget.Shortcut -> {
                        coded.writeString(4, "SHORTCUT")
                        coded.writeString(5, target.packageName)
                        coded.writeString(6, target.shortcutId)
                        coded.writeInt64(7, target.userSerial)
                    }
                }
            }
            GestureAction.OpenLauncherSettings -> coded.writeString(3, "OPEN_LAUNCHER_SETTINGS")
            GestureAction.OpenSearch -> coded.writeString(3, "OPEN_SEARCH")
            GestureAction.OpenAppDrawer -> coded.writeString(3, "OPEN_APP_DRAWER")
            GestureAction.ExpandNotifications -> coded.writeString(3, "EXPAND_NOTIFICATIONS")
            GestureAction.LockScreen -> coded.writeString(3, "LOCK_SCREEN")
            GestureAction.ToggleFlashlight -> coded.writeString(3, "TOGGLE_FLASHLIGHT")
            GestureAction.FocusNotepad -> coded.writeString(3, "FOCUS_NOTEPAD")
            GestureAction.None -> coded.writeString(3, "NONE")
        }
        coded.flush()
        return baos.toByteArray()
    }

    private fun readEntry(bytes: ByteArray): Pair<GestureTrigger, GestureAction>? {
        val stream = CodedInputStream.newInstance(bytes)
        var triggerType = ""
        var settingsZone = ""
        var actionType = ""
        var targetType = ""
        var packageName = ""
        var activityOrShortcutId = ""
        var userSerial = 0L
        var label = ""

        while (!stream.isAtEnd) {
            val tag = stream.readTag()
            if (tag == 0) break
            when (WireFormat.getTagFieldNumber(tag)) {
                1 -> triggerType = stream.readString()
                2 -> settingsZone = stream.readString()
                3 -> actionType = stream.readString()
                4 -> targetType = stream.readString()
                5 -> packageName = stream.readString()
                6 -> activityOrShortcutId = stream.readString()
                7 -> userSerial = stream.readInt64()
                8 -> label = stream.readString()
                else -> stream.skipField(tag)
            }
        }

        val trigger = when (triggerType) {
            "SWIPE_LEFT" -> GestureTrigger.SwipeLeft
            "SWIPE_RIGHT" -> GestureTrigger.SwipeRight
            "SWIPE_DOWN" -> GestureTrigger.SwipeDown
            "SWIPE_UP" -> GestureTrigger.SwipeUp
            "DOUBLE_TAP" -> GestureTrigger.DoubleTapBackground
            "TWO_FINGER_SWIPE_LEFT" -> GestureTrigger.TwoFingerSwipeLeft
            "TWO_FINGER_SWIPE_RIGHT" -> GestureTrigger.TwoFingerSwipeRight
            "DIAGONAL_SWIPE_UP_LEFT" -> GestureTrigger.DiagonalSwipeUpLeft
            "DIAGONAL_SWIPE_UP_RIGHT" -> GestureTrigger.DiagonalSwipeUpRight
            "DIAGONAL_SWIPE_DOWN_LEFT" -> GestureTrigger.DiagonalSwipeDownLeft
            "DIAGONAL_SWIPE_DOWN_RIGHT" -> GestureTrigger.DiagonalSwipeDownRight
            "LONG_PRESS_BACKGROUND" -> GestureTrigger.LongPressBackground
            "LONG_PRESS" -> {
                val zone = SettingsZone.entries.firstOrNull { it.name == settingsZone } ?: return null
                GestureTrigger.LongPress(zone)
            }
            else -> return null
        }

        val action = when (actionType) {
            "LAUNCH" -> {
                val target = when (targetType) {
                    "APP" -> LaunchTarget.App(packageName, activityOrShortcutId, userSerial)
                    "SHORTCUT" -> LaunchTarget.Shortcut(packageName, activityOrShortcutId, userSerial)
                    else -> return null
                }
                GestureAction.Launch(target, label)
            }
            "OPEN_LAUNCHER_SETTINGS" -> GestureAction.OpenLauncherSettings
            "OPEN_SEARCH" -> GestureAction.OpenSearch
            "OPEN_APP_DRAWER" -> GestureAction.OpenAppDrawer
            "EXPAND_NOTIFICATIONS" -> GestureAction.ExpandNotifications
            "LOCK_SCREEN" -> GestureAction.LockScreen
            "TOGGLE_FLASHLIGHT" -> GestureAction.ToggleFlashlight
            "FOCUS_NOTEPAD" -> GestureAction.FocusNotepad
            "NONE" -> GestureAction.None
            else -> return null
        }
        return trigger to action
    }
}

private inline fun <reified T : Enum<T>> enumOrDefault(name: String, default: T): T {
    if (name.isBlank()) return default
    return enumValues<T>().firstOrNull { it.name == name } ?: default
}
