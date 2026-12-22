package com.rotarylauncher.core.data

import android.content.Context
import androidx.datastore.core.DataStoreFactory
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import com.rotarylauncher.core.data.datastore.GestureBindingsSerializer
import com.rotarylauncher.core.data.datastore.LauncherSettingsSerializer
import com.rotarylauncher.core.data.db.RotaryDatabase
import com.rotarylauncher.core.model.AppSortOrder
import com.rotarylauncher.core.model.DialDisplayMode
import com.rotarylauncher.core.model.DialInteractionMode
import com.rotarylauncher.core.model.DialMapping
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
import com.rotarylauncher.core.model.NotePage
import com.rotarylauncher.core.model.SettingsZone
import com.rotarylauncher.core.model.WidgetPlacement
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File

@RunWith(RobolectricTestRunner::class)
class CoreDataTests {

    private lateinit var db: RotaryDatabase

    @Before
    fun setUp() {
        val context: Context = RuntimeEnvironment.getApplication()
        db = Room.inMemoryDatabaseBuilder(context, RotaryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `proto serializers round-trip LauncherSettings and GestureBindings`() = runTest {
        val settings = LauncherSettings(
            splitRatio = 0.55f,
            dialScale = 0.9f,
            dialInteractionMode = DialInteractionMode.AuthenticRotary,
            dialDisplayMode = DialDisplayMode.NumeralWithIcon,
            dialSkin = DialSkinId.MinimalDark,
            hapticProfile = HapticProfile.Subtle,
            magnifierHoldTimeMs = 450,
            settingsHoldTimeMs = 650,
            gestureSensitivity = GestureSensitivity.High,
            notepadPageCount = 7,
            notepadFontSizeSp = 18f,
            notepadMonospace = true,
            iconShapeConfig = IconShapeConfig(
                shapeId = IconShapeId.Square,
                squareCornerPercent = 0.08f,
                squircleExponent = 4.5f,
                autoBackdrop = false,
                themedIcons = true
            ),
            autoLaunchSingleLetterResult = true,
            webSearchFallback = false,
            letterDrawerGrid = true,
            alphabetRingScale = 1.1f,
            appSortOrder = AppSortOrder.ReverseAlphabetical,
            dialRingEnabled = false,
            dialRingStyle = DialRingStyle.Both,
            revealAppsOnMove = false,
            checkAllRingColorPairs = true,
            widgetsPageEnabled = false
        )
        val sOut = ByteArrayOutputStream()
        LauncherSettingsSerializer.writeTo(settings, sOut)
        val sDecoded = LauncherSettingsSerializer.readFrom(ByteArrayInputStream(sOut.toByteArray()))
        assertEquals(settings, sDecoded)

        // Migration test: minimal legacy settings proto with only field 1 (initialized=true) gets safe defaults
        val baos = ByteArrayOutputStream()
        val coded = com.google.protobuf.CodedOutputStream.newInstance(baos)
        coded.writeBool(1, true)
        coded.writeFloat(2, 0.50f)
        coded.flush()
        val migratedSettings = LauncherSettingsSerializer.readFrom(ByteArrayInputStream(baos.toByteArray()))
        assertEquals(false, migratedSettings.dialRingEnabled)
        assertEquals(DialRingStyle.Individual, migratedSettings.dialRingStyle)
        assertTrue(migratedSettings.revealAppsOnMove)
        assertEquals(false, migratedSettings.checkAllRingColorPairs)
        assertTrue(migratedSettings.widgetsPageEnabled)

        val bindings = GestureConfigValidator.defaultBindings().toMutableMap().apply {
            this[GestureTrigger.SwipeLeft] = GestureAction.Launch(
                LaunchTarget.App("com.example.cam", "com.example.cam.Main", 0L),
                "Camera"
            )
            this[GestureTrigger.TwoFingerSwipeLeft] = GestureAction.Launch(
                LaunchTarget.App("com.example.notes", "com.example.notes.Main", 0L),
                "Notes"
            )
            this[GestureTrigger.DiagonalSwipeUpRight] = GestureAction.OpenSearch
            this[GestureTrigger.LongPressBackground] = GestureAction.ToggleFlashlight
            this[GestureTrigger.LongPress(SettingsZone.FingerStopOrnament)] = GestureAction.OpenLauncherSettings
        }
        val bOut = ByteArrayOutputStream()
        GestureBindingsSerializer.writeTo(bindings, bOut)
        val bDecoded = GestureBindingsSerializer.readFrom(ByteArrayInputStream(bOut.toByteArray()))
        assertEquals(bindings, bDecoded)

        // Migration test: old data containing only a subset of legacy triggers loads cleanly with new defaults
        val legacyOnly = mapOf<GestureTrigger, GestureAction>(
            GestureTrigger.LongPress(SettingsZone.DividerHandle) to GestureAction.OpenLauncherSettings,
            GestureTrigger.SwipeDown to GestureAction.ExpandNotifications
        )
        val legacyOut = ByteArrayOutputStream()
        GestureBindingsSerializer.writeTo(legacyOnly, legacyOut)
        val migrated = GestureBindingsSerializer.readFrom(ByteArrayInputStream(legacyOut.toByteArray()))
        assertEquals(GestureAction.None, migrated[GestureTrigger.TwoFingerSwipeLeft])
        assertEquals(GestureAction.None, migrated[GestureTrigger.DiagonalSwipeUpLeft])
        assertEquals(GestureAction.None, migrated[GestureTrigger.LongPressBackground])
        assertEquals(GestureAction.OpenLauncherSettings, migrated[GestureTrigger.LongPress(SettingsZone.DividerHandle)])
    }

    @Test
    fun `room note repository saves pages and searches via FTS`() = runTest {
        val repo = RoomNoteRepository(db.noteDao())
        repo.savePage(NotePage(pageIndex = 0, title = "Shopping", body = "- [ ] Milk\n- [x] Coffee", pinned = true, updatedAt = 100L))
        repo.savePage(NotePage(pageIndex = 1, title = "Ideas", body = "Rotary dial phone launcher", pinned = false, updatedAt = 200L))

        val pages = repo.observePages(3).first()
        assertEquals(3, pages.size)
        assertEquals("Shopping", pages[0].title)
        assertTrue(pages[0].pinned)
        assertEquals("", pages[2].body)

        val hits = repo.searchNotes("Rotary")
        assertEquals(1, hits.size)
        assertEquals(1, hits[0].pageIndex)
    }

    @Test
    fun `room dial mapping repository persists and clears mappings`() = runTest {
        val repo = RoomDialMappingRepository(db.dialMappingDao())
        val mapping = DialMapping(
            digit = 5,
            target = LaunchTarget.App("com.android.camera", "com.android.camera.Camera", 0L),
            label = "Camera",
            ringColorArgb = 0xFF42A5F5.toInt()
        )
        repo.assignMapping(mapping)
        assertEquals(mapping, repo.observeMappings().first()[5])

        repo.clearMapping(5)
        assertTrue(repo.observeMappings().first().isEmpty())
    }

    @Test
    fun `room widget repository round-trip persists and removes widgets`() = runTest {
        val repo = RoomWidgetRepository(db.widgetDao())
        val first = WidgetPlacement(
            appWidgetId = 101,
            providerPackage = "com.android.deskclock",
            providerClass = "com.android.deskclock.ClockWidget",
            userSerial = 0L,
            col = 0,
            row = 0,
            widthCells = 2,
            heightCells = 2,
            orderIndex = 0
        )
        val second = WidgetPlacement(
            appWidgetId = 102,
            providerPackage = "com.example.weather",
            providerClass = "com.example.weather.WeatherWidget",
            userSerial = 10L,
            col = 2,
            row = 0,
            widthCells = 2,
            heightCells = 1,
            orderIndex = 1
        )
        repo.upsert(first)
        repo.upsert(second)
        assertEquals(listOf(first, second), repo.observeWidgets().first())

        repo.deleteByAppWidgetId(101)
        assertEquals(listOf(second), repo.getAll())

        repo.deleteAll()
        assertTrue(repo.getAll().isEmpty())
    }

    @Test
    fun `migration 2 to 3 preserves existing data and creates widgets table`() = runTest {
        val context: Context = RuntimeEnvironment.getApplication()
        val dbName = "migration_test_${System.nanoTime()}.db"
        context.deleteDatabase(dbName)

        // Create a v2 database using SQLite directly
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(2) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS notes (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, pageIndex INTEGER NOT NULL, title TEXT NOT NULL, body TEXT NOT NULL, pinned INTEGER NOT NULL, updatedAt INTEGER NOT NULL)")
                        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_notes_pageIndex ON notes (pageIndex)")
                        db.execSQL("CREATE VIRTUAL TABLE IF NOT EXISTS notes_fts USING FTS4(content=`notes`, title TEXT NOT NULL, body TEXT NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS dial_mappings (digit INTEGER NOT NULL PRIMARY KEY, targetType TEXT NOT NULL, packageName TEXT NOT NULL, activityOrShortcutId TEXT NOT NULL, userSerial INTEGER NOT NULL, label TEXT NOT NULL, ringColorArgb INTEGER)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS hidden_apps (packageName TEXT NOT NULL, activityName TEXT NOT NULL, userSerial INTEGER NOT NULL, PRIMARY KEY(packageName, activityName, userSerial))")
                        db.execSQL("CREATE TABLE IF NOT EXISTS renamed_apps (packageName TEXT NOT NULL, activityName TEXT NOT NULL, userSerial INTEGER NOT NULL, customLabel TEXT NOT NULL, PRIMARY KEY(packageName, activityName, userSerial))")
                        db.execSQL("INSERT INTO notes (pageIndex, title, body, pinned, updatedAt) VALUES (0, 'KeepMe', 'Existing note', 1, 999)")
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        helper.writableDatabase.close()

        val migratedDb = Room.databaseBuilder(context, RotaryDatabase::class.java, dbName)
            .addMigrations(CoreDataModule.MIGRATION_1_2, CoreDataModule.MIGRATION_2_3)
            .allowMainThreadQueries()
            .build()
        try {
            val notes = migratedDb.noteDao().getAllNotes()
            assertEquals(1, notes.size)
            assertEquals("Existing note", notes.first().body)

            val widgetRepo = RoomWidgetRepository(migratedDb.widgetDao())
            val w = WidgetPlacement(
                appWidgetId = 55,
                providerPackage = "com.example.cal",
                providerClass = "com.example.cal.CalWidget",
                col = 0,
                row = 0,
                widthCells = 4,
                heightCells = 2,
                orderIndex = 0
            )
            widgetRepo.upsert(w)
            assertEquals(listOf(w), widgetRepo.getAll())
        } finally {
            migratedDb.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun `json backup exports and imports widget layout marked for rebind`() = runTest {
        val context: Context = RuntimeEnvironment.getApplication()
        val tempDir = File(context.cacheDir, "backup_test_${System.nanoTime()}").apply { mkdirs() }
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val settingsStore = DataStoreFactory.create(
            serializer = LauncherSettingsSerializer,
            scope = scope,
            produceFile = { File(tempDir, "settings.pb") }
        )
        val bindingsStore = DataStoreFactory.create(
            serializer = GestureBindingsSerializer,
            scope = scope,
            produceFile = { File(tempDir, "bindings.pb") }
        )
        val settingsRepo = ProtoSettingsRepository(settingsStore)
        val bindingsRepo = ProtoGestureBindingRepository(bindingsStore)
        val widgetRepo = RoomWidgetRepository(db.widgetDao())
        val backupRepo = JsonBackupRepository(
            settingsRepository = settingsRepo,
            gestureBindingRepository = bindingsRepo,
            noteDao = db.noteDao(),
            dialMappingDao = db.dialMappingDao(),
            appPreferencesDao = db.appPreferencesDao(),
            widgetDao = db.widgetDao()
        )

        settingsRepo.update { it.copy(widgetsPageEnabled = false) }
        widgetRepo.upsert(
            WidgetPlacement(
                appWidgetId = 301,
                providerPackage = "com.example.clock",
                providerClass = "com.example.clock.ClockWidget",
                userSerial = 0L,
                col = 1,
                row = 2,
                widthCells = 2,
                heightCells = 2,
                orderIndex = 0
            )
        )
        val exported = backupRepo.exportJson()

        // Wipe DB and reset settings before import
        widgetRepo.deleteAll()
        settingsRepo.update { LauncherSettings(widgetsPageEnabled = true) }

        val importResult = backupRepo.importJson(exported)
        assertTrue(importResult.isSuccess)
        assertEquals(false, settingsRepo.observeSettings().first().widgetsPageEnabled)

        val restoredWidgets = widgetRepo.getAll()
        assertEquals(1, restoredWidgets.size)
        val restored = restoredWidgets.first()
        assertEquals("com.example.clock", restored.providerPackage)
        assertEquals("com.example.clock.ClockWidget", restored.providerClass)
        assertEquals(1, restored.col)
        assertEquals(2, restored.row)
        assertEquals(2, restored.widthCells)
        assertEquals(2, restored.heightCells)
        assertTrue(restored.needsRebind)
        assertTrue(restored.appWidgetId < 0)
        tempDir.deleteRecursively()
    }
}
