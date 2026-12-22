package com.rotarylauncher.core.data.db

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "notes",
    indices = [Index(value = ["pageIndex"], unique = true)]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val pageIndex: Int,
    val title: String,
    val body: String,
    val pinned: Boolean,
    val updatedAt: Long
)

@Fts4(contentEntity = NoteEntity::class)
@Entity(tableName = "notes_fts")
data class NoteFtsEntity(
    val title: String,
    val body: String
)

@Entity(tableName = "dial_mappings")
data class DialMappingEntity(
    @PrimaryKey
    val digit: Int,
    val targetType: String,
    val packageName: String,
    val activityOrShortcutId: String,
    val userSerial: Long,
    val label: String,
    val ringColorArgb: Int? = null
)

@Entity(
    tableName = "hidden_apps",
    primaryKeys = ["packageName", "activityName", "userSerial"]
)
data class HiddenAppEntity(
    val packageName: String,
    val activityName: String,
    val userSerial: Long
)

@Entity(
    tableName = "renamed_apps",
    primaryKeys = ["packageName", "activityName", "userSerial"]
)
data class RenamedAppEntity(
    val packageName: String,
    val activityName: String,
    val userSerial: Long,
    val customLabel: String
)

@Entity(tableName = "widgets")
data class WidgetEntity(
    @PrimaryKey
    val appWidgetId: Int,
    val providerPackage: String,
    val providerClass: String,
    val userSerial: Long,
    val col: Int,
    val row: Int,
    val widthCells: Int,
    val heightCells: Int,
    val orderIndex: Int,
    val needsRebind: Boolean = false
)

@Dao
interface WidgetDao {
    @Query("SELECT * FROM widgets ORDER BY orderIndex ASC, row ASC, col ASC")
    fun observeAll(): Flow<List<WidgetEntity>>

    @Query("SELECT * FROM widgets ORDER BY orderIndex ASC, row ASC, col ASC")
    suspend fun getAll(): List<WidgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: WidgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<WidgetEntity>)

    @Query("DELETE FROM widgets WHERE appWidgetId = :appWidgetId")
    suspend fun deleteByAppWidgetId(appWidgetId: Int)

    @Query("DELETE FROM widgets")
    suspend fun deleteAll()
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY pageIndex ASC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes ORDER BY pageIndex ASC")
    suspend fun getAllNotes(): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE pageIndex = :pageIndex LIMIT 1")
    suspend fun getByPageIndex(pageIndex: Int): NoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: NoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<NoteEntity>)

    @Query("UPDATE notes SET pinned = :pinned, updatedAt = :updatedAt WHERE pageIndex = :pageIndex")
    suspend fun setPinned(pageIndex: Int, pinned: Boolean, updatedAt: Long): Int

    @Query(
        """
        SELECT notes.* FROM notes
        JOIN notes_fts ON notes.id = notes_fts.rowid
        WHERE notes_fts MATCH :ftsQuery
        ORDER BY notes.pinned DESC, notes.pageIndex ASC
        """
    )
    suspend fun searchFts(ftsQuery: String): List<NoteEntity>

    @Query(
        """
        SELECT * FROM notes
        WHERE title LIKE '%' || :query || '%' OR body LIKE '%' || :query || '%'
        ORDER BY pinned DESC, pageIndex ASC
        """
    )
    suspend fun searchLike(query: String): List<NoteEntity>

    @Query("DELETE FROM notes")
    suspend fun deleteAll()
}

@Dao
interface DialMappingDao {
    @Query("SELECT * FROM dial_mappings ORDER BY digit ASC")
    fun observeMappings(): Flow<List<DialMappingEntity>>

    @Query("SELECT * FROM dial_mappings ORDER BY digit ASC")
    suspend fun getAllMappings(): List<DialMappingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DialMappingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<DialMappingEntity>)

    @Query("DELETE FROM dial_mappings WHERE digit = :digit")
    suspend fun deleteByDigit(digit: Int)

    @Query("DELETE FROM dial_mappings")
    suspend fun deleteAll()
}

@Dao
interface AppPreferencesDao {
    @Query("SELECT * FROM hidden_apps")
    fun observeHiddenApps(): Flow<List<HiddenAppEntity>>

    @Query("SELECT * FROM hidden_apps")
    suspend fun getAllHiddenApps(): List<HiddenAppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHidden(entity: HiddenAppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllHidden(entities: List<HiddenAppEntity>)

    @Query("DELETE FROM hidden_apps WHERE packageName = :packageName AND activityName = :activityName AND userSerial = :userSerial")
    suspend fun deleteHidden(packageName: String, activityName: String, userSerial: Long)

    @Query("DELETE FROM hidden_apps")
    suspend fun deleteAllHidden()

    @Query("SELECT * FROM renamed_apps")
    fun observeRenamedApps(): Flow<List<RenamedAppEntity>>

    @Query("SELECT * FROM renamed_apps")
    suspend fun getAllRenamedApps(): List<RenamedAppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRenamed(entity: RenamedAppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllRenamed(entities: List<RenamedAppEntity>)

    @Query("DELETE FROM renamed_apps WHERE packageName = :packageName AND activityName = :activityName AND userSerial = :userSerial")
    suspend fun deleteRenamed(packageName: String, activityName: String, userSerial: Long)

    @Query("DELETE FROM renamed_apps")
    suspend fun deleteAllRenamed()
}

@Database(
    entities = [
        NoteEntity::class,
        NoteFtsEntity::class,
        DialMappingEntity::class,
        HiddenAppEntity::class,
        RenamedAppEntity::class,
        WidgetEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class RotaryDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun dialMappingDao(): DialMappingDao
    abstract fun appPreferencesDao(): AppPreferencesDao
    abstract fun widgetDao(): WidgetDao
}
