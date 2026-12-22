package com.rotarylauncher.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.dataStoreFile
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.rotarylauncher.core.data.datastore.GestureBindingsSerializer
import com.rotarylauncher.core.data.datastore.LauncherSettingsSerializer
import com.rotarylauncher.core.data.db.AppPreferencesDao
import com.rotarylauncher.core.data.db.DialMappingDao
import com.rotarylauncher.core.data.db.NoteDao
import com.rotarylauncher.core.data.db.RotaryDatabase
import com.rotarylauncher.core.data.db.WidgetDao
import com.rotarylauncher.core.model.AppPreferencesRepository
import com.rotarylauncher.core.model.BackupRepository
import com.rotarylauncher.core.model.DialMappingRepository
import com.rotarylauncher.core.model.GestureAction
import com.rotarylauncher.core.model.GestureBindingRepository
import com.rotarylauncher.core.model.GestureTrigger
import com.rotarylauncher.core.model.LauncherSettings
import com.rotarylauncher.core.model.NoteRepository
import com.rotarylauncher.core.model.SettingsRepository
import com.rotarylauncher.core.model.WidgetRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CoreDataModule {

    @Binds
    abstract fun bindSettingsRepository(impl: ProtoSettingsRepository): SettingsRepository

    @Binds
    abstract fun bindGestureBindingRepository(impl: ProtoGestureBindingRepository): GestureBindingRepository

    @Binds
    abstract fun bindNoteRepository(impl: RoomNoteRepository): NoteRepository

    @Binds
    abstract fun bindDialMappingRepository(impl: RoomDialMappingRepository): DialMappingRepository

    @Binds
    abstract fun bindAppPreferencesRepository(impl: RoomAppPreferencesRepository): AppPreferencesRepository

    @Binds
    abstract fun bindBackupRepository(impl: JsonBackupRepository): BackupRepository

    @Binds
    abstract fun bindWidgetRepository(impl: RoomWidgetRepository): WidgetRepository

    companion object {
        internal val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE dial_mappings ADD COLUMN ringColorArgb INTEGER")
            }
        }

        internal val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS widgets (
                        appWidgetId INTEGER NOT NULL PRIMARY KEY,
                        providerPackage TEXT NOT NULL,
                        providerClass TEXT NOT NULL,
                        userSerial INTEGER NOT NULL,
                        col INTEGER NOT NULL,
                        row INTEGER NOT NULL,
                        widthCells INTEGER NOT NULL,
                        heightCells INTEGER NOT NULL,
                        orderIndex INTEGER NOT NULL,
                        needsRebind INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        @Provides
        @Singleton
        fun provideRotaryDatabase(@ApplicationContext context: Context): RotaryDatabase {
            return Room.databaseBuilder(
                context,
                RotaryDatabase::class.java,
                "rotary_launcher.db"
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .fallbackToDestructiveMigration(dropAllTables = false)
                .build()
        }

        @Provides
        fun provideNoteDao(db: RotaryDatabase): NoteDao = db.noteDao()

        @Provides
        fun provideDialMappingDao(db: RotaryDatabase): DialMappingDao = db.dialMappingDao()

        @Provides
        fun provideAppPreferencesDao(db: RotaryDatabase): AppPreferencesDao = db.appPreferencesDao()

        @Provides
        fun provideWidgetDao(db: RotaryDatabase): WidgetDao = db.widgetDao()

        @Provides
        @Singleton
        fun provideLauncherSettingsDataStore(
            @ApplicationContext context: Context
        ): DataStore<LauncherSettings> = DataStoreFactory.create(
            serializer = LauncherSettingsSerializer,
            produceFile = { context.dataStoreFile("launcher_settings.pb") }
        )

        @Provides
        @Singleton
        fun provideGestureBindingsDataStore(
            @ApplicationContext context: Context
        ): DataStore<Map<GestureTrigger, GestureAction>> = DataStoreFactory.create(
            serializer = GestureBindingsSerializer,
            produceFile = { context.dataStoreFile("gesture_bindings.pb") }
        )
    }
}
