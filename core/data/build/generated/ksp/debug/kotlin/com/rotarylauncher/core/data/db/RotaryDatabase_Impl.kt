package com.rotarylauncher.core.`data`.db

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.FtsTableInfo
import androidx.room.util.TableInfo
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass
import androidx.room.util.FtsTableInfo.Companion.read as ftsTableInfoRead
import androidx.room.util.TableInfo.Companion.read as tableInfoRead

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class RotaryDatabase_Impl : RotaryDatabase() {
  private val _noteDao: Lazy<NoteDao> = lazy {
    NoteDao_Impl(this)
  }

  private val _dialMappingDao: Lazy<DialMappingDao> = lazy {
    DialMappingDao_Impl(this)
  }

  private val _appPreferencesDao: Lazy<AppPreferencesDao> = lazy {
    AppPreferencesDao_Impl(this)
  }

  private val _widgetDao: Lazy<WidgetDao> = lazy {
    WidgetDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(3, "f46c8c095fab9f89b6e8319c8c78458d", "f44d07eedaf94580b9f87c9db6f58cda") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `notes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `pageIndex` INTEGER NOT NULL, `title` TEXT NOT NULL, `body` TEXT NOT NULL, `pinned` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_notes_pageIndex` ON `notes` (`pageIndex`)")
        connection.execSQL("CREATE VIRTUAL TABLE IF NOT EXISTS `notes_fts` USING FTS4(`title` TEXT NOT NULL, `body` TEXT NOT NULL, content=`notes`)")
        connection.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_notes_fts_BEFORE_UPDATE BEFORE UPDATE ON `notes` BEGIN DELETE FROM `notes_fts` WHERE `docid`=OLD.`rowid`; END")
        connection.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_notes_fts_BEFORE_DELETE BEFORE DELETE ON `notes` BEGIN DELETE FROM `notes_fts` WHERE `docid`=OLD.`rowid`; END")
        connection.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_notes_fts_AFTER_UPDATE AFTER UPDATE ON `notes` BEGIN INSERT INTO `notes_fts`(`docid`, `title`, `body`) VALUES (NEW.`rowid`, NEW.`title`, NEW.`body`); END")
        connection.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_notes_fts_AFTER_INSERT AFTER INSERT ON `notes` BEGIN INSERT INTO `notes_fts`(`docid`, `title`, `body`) VALUES (NEW.`rowid`, NEW.`title`, NEW.`body`); END")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `dial_mappings` (`digit` INTEGER NOT NULL, `targetType` TEXT NOT NULL, `packageName` TEXT NOT NULL, `activityOrShortcutId` TEXT NOT NULL, `userSerial` INTEGER NOT NULL, `label` TEXT NOT NULL, `ringColorArgb` INTEGER, PRIMARY KEY(`digit`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `hidden_apps` (`packageName` TEXT NOT NULL, `activityName` TEXT NOT NULL, `userSerial` INTEGER NOT NULL, PRIMARY KEY(`packageName`, `activityName`, `userSerial`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `renamed_apps` (`packageName` TEXT NOT NULL, `activityName` TEXT NOT NULL, `userSerial` INTEGER NOT NULL, `customLabel` TEXT NOT NULL, PRIMARY KEY(`packageName`, `activityName`, `userSerial`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `widgets` (`appWidgetId` INTEGER NOT NULL, `providerPackage` TEXT NOT NULL, `providerClass` TEXT NOT NULL, `userSerial` INTEGER NOT NULL, `col` INTEGER NOT NULL, `row` INTEGER NOT NULL, `widthCells` INTEGER NOT NULL, `heightCells` INTEGER NOT NULL, `orderIndex` INTEGER NOT NULL, `needsRebind` INTEGER NOT NULL, PRIMARY KEY(`appWidgetId`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'f46c8c095fab9f89b6e8319c8c78458d')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `notes`")
        connection.execSQL("DROP TABLE IF EXISTS `notes_fts`")
        connection.execSQL("DROP TABLE IF EXISTS `dial_mappings`")
        connection.execSQL("DROP TABLE IF EXISTS `hidden_apps`")
        connection.execSQL("DROP TABLE IF EXISTS `renamed_apps`")
        connection.execSQL("DROP TABLE IF EXISTS `widgets`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
        connection.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_notes_fts_BEFORE_UPDATE BEFORE UPDATE ON `notes` BEGIN DELETE FROM `notes_fts` WHERE `docid`=OLD.`rowid`; END")
        connection.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_notes_fts_BEFORE_DELETE BEFORE DELETE ON `notes` BEGIN DELETE FROM `notes_fts` WHERE `docid`=OLD.`rowid`; END")
        connection.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_notes_fts_AFTER_UPDATE AFTER UPDATE ON `notes` BEGIN INSERT INTO `notes_fts`(`docid`, `title`, `body`) VALUES (NEW.`rowid`, NEW.`title`, NEW.`body`); END")
        connection.execSQL("CREATE TRIGGER IF NOT EXISTS room_fts_content_sync_notes_fts_AFTER_INSERT AFTER INSERT ON `notes` BEGIN INSERT INTO `notes_fts`(`docid`, `title`, `body`) VALUES (NEW.`rowid`, NEW.`title`, NEW.`body`); END")
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsNotes: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsNotes.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("pageIndex", TableInfo.Column("pageIndex", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("body", TableInfo.Column("body", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("pinned", TableInfo.Column("pinned", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNotes.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysNotes: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesNotes: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesNotes.add(TableInfo.Index("index_notes_pageIndex", true, listOf("pageIndex"), listOf("ASC")))
        val _infoNotes: TableInfo = TableInfo("notes", _columnsNotes, _foreignKeysNotes, _indicesNotes)
        val _existingNotes: TableInfo = tableInfoRead(connection, "notes")
        if (!_infoNotes.equals(_existingNotes)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |notes(com.rotarylauncher.core.data.db.NoteEntity).
              | Expected:
              |""".trimMargin() + _infoNotes + """
              |
              | Found:
              |""".trimMargin() + _existingNotes)
        }
        val _columnsNotesFts: MutableSet<String> = mutableSetOf()
        _columnsNotesFts.add("title")
        _columnsNotesFts.add("body")
        val _infoNotesFts: FtsTableInfo = FtsTableInfo("notes_fts", _columnsNotesFts, "CREATE VIRTUAL TABLE IF NOT EXISTS `notes_fts` USING FTS4(`title` TEXT NOT NULL, `body` TEXT NOT NULL, content=`notes`)")
        val _existingNotesFts: FtsTableInfo = ftsTableInfoRead(connection, "notes_fts")
        if (!_infoNotesFts.equals(_existingNotesFts)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |notes_fts(com.rotarylauncher.core.data.db.NoteFtsEntity).
              | Expected:
              |""".trimMargin() + _infoNotesFts + """
              |
              | Found:
              |""".trimMargin() + _existingNotesFts)
        }
        val _columnsDialMappings: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsDialMappings.put("digit", TableInfo.Column("digit", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDialMappings.put("targetType", TableInfo.Column("targetType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDialMappings.put("packageName", TableInfo.Column("packageName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDialMappings.put("activityOrShortcutId", TableInfo.Column("activityOrShortcutId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDialMappings.put("userSerial", TableInfo.Column("userSerial", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDialMappings.put("label", TableInfo.Column("label", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDialMappings.put("ringColorArgb", TableInfo.Column("ringColorArgb", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysDialMappings: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesDialMappings: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoDialMappings: TableInfo = TableInfo("dial_mappings", _columnsDialMappings, _foreignKeysDialMappings, _indicesDialMappings)
        val _existingDialMappings: TableInfo = tableInfoRead(connection, "dial_mappings")
        if (!_infoDialMappings.equals(_existingDialMappings)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |dial_mappings(com.rotarylauncher.core.data.db.DialMappingEntity).
              | Expected:
              |""".trimMargin() + _infoDialMappings + """
              |
              | Found:
              |""".trimMargin() + _existingDialMappings)
        }
        val _columnsHiddenApps: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsHiddenApps.put("packageName", TableInfo.Column("packageName", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHiddenApps.put("activityName", TableInfo.Column("activityName", "TEXT", true, 2, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHiddenApps.put("userSerial", TableInfo.Column("userSerial", "INTEGER", true, 3, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysHiddenApps: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesHiddenApps: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoHiddenApps: TableInfo = TableInfo("hidden_apps", _columnsHiddenApps, _foreignKeysHiddenApps, _indicesHiddenApps)
        val _existingHiddenApps: TableInfo = tableInfoRead(connection, "hidden_apps")
        if (!_infoHiddenApps.equals(_existingHiddenApps)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |hidden_apps(com.rotarylauncher.core.data.db.HiddenAppEntity).
              | Expected:
              |""".trimMargin() + _infoHiddenApps + """
              |
              | Found:
              |""".trimMargin() + _existingHiddenApps)
        }
        val _columnsRenamedApps: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsRenamedApps.put("packageName", TableInfo.Column("packageName", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRenamedApps.put("activityName", TableInfo.Column("activityName", "TEXT", true, 2, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRenamedApps.put("userSerial", TableInfo.Column("userSerial", "INTEGER", true, 3, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRenamedApps.put("customLabel", TableInfo.Column("customLabel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysRenamedApps: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesRenamedApps: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoRenamedApps: TableInfo = TableInfo("renamed_apps", _columnsRenamedApps, _foreignKeysRenamedApps, _indicesRenamedApps)
        val _existingRenamedApps: TableInfo = tableInfoRead(connection, "renamed_apps")
        if (!_infoRenamedApps.equals(_existingRenamedApps)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |renamed_apps(com.rotarylauncher.core.data.db.RenamedAppEntity).
              | Expected:
              |""".trimMargin() + _infoRenamedApps + """
              |
              | Found:
              |""".trimMargin() + _existingRenamedApps)
        }
        val _columnsWidgets: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsWidgets.put("appWidgetId", TableInfo.Column("appWidgetId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWidgets.put("providerPackage", TableInfo.Column("providerPackage", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWidgets.put("providerClass", TableInfo.Column("providerClass", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWidgets.put("userSerial", TableInfo.Column("userSerial", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWidgets.put("col", TableInfo.Column("col", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWidgets.put("row", TableInfo.Column("row", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWidgets.put("widthCells", TableInfo.Column("widthCells", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWidgets.put("heightCells", TableInfo.Column("heightCells", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWidgets.put("orderIndex", TableInfo.Column("orderIndex", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWidgets.put("needsRebind", TableInfo.Column("needsRebind", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysWidgets: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesWidgets: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoWidgets: TableInfo = TableInfo("widgets", _columnsWidgets, _foreignKeysWidgets, _indicesWidgets)
        val _existingWidgets: TableInfo = tableInfoRead(connection, "widgets")
        if (!_infoWidgets.equals(_existingWidgets)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |widgets(com.rotarylauncher.core.data.db.WidgetEntity).
              | Expected:
              |""".trimMargin() + _infoWidgets + """
              |
              | Found:
              |""".trimMargin() + _existingWidgets)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    _shadowTablesMap.put("notes_fts", "notes")
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "notes", "notes_fts", "dial_mappings", "hidden_apps", "renamed_apps", "widgets")
  }

  public override fun clearAllTables() {
    super.performClear(false, "notes", "notes_fts", "dial_mappings", "hidden_apps", "renamed_apps", "widgets")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(NoteDao::class, NoteDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(DialMappingDao::class, DialMappingDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(AppPreferencesDao::class, AppPreferencesDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(WidgetDao::class, WidgetDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun noteDao(): NoteDao = _noteDao.value

  public override fun dialMappingDao(): DialMappingDao = _dialMappingDao.value

  public override fun appPreferencesDao(): AppPreferencesDao = _appPreferencesDao.value

  public override fun widgetDao(): WidgetDao = _widgetDao.value
}
