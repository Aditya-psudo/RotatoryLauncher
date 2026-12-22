package com.rotarylauncher.core.`data`.db

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AppPreferencesDao_Impl(
  __db: RoomDatabase,
) : AppPreferencesDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfHiddenAppEntity: EntityInsertAdapter<HiddenAppEntity>

  private val __insertAdapterOfRenamedAppEntity: EntityInsertAdapter<RenamedAppEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfHiddenAppEntity = object : EntityInsertAdapter<HiddenAppEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `hidden_apps` (`packageName`,`activityName`,`userSerial`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: HiddenAppEntity) {
        statement.bindText(1, entity.packageName)
        statement.bindText(2, entity.activityName)
        statement.bindLong(3, entity.userSerial)
      }
    }
    this.__insertAdapterOfRenamedAppEntity = object : EntityInsertAdapter<RenamedAppEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `renamed_apps` (`packageName`,`activityName`,`userSerial`,`customLabel`) VALUES (?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: RenamedAppEntity) {
        statement.bindText(1, entity.packageName)
        statement.bindText(2, entity.activityName)
        statement.bindLong(3, entity.userSerial)
        statement.bindText(4, entity.customLabel)
      }
    }
  }

  public override suspend fun insertHidden(entity: HiddenAppEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfHiddenAppEntity.insert(_connection, entity)
  }

  public override suspend fun insertAllHidden(entities: List<HiddenAppEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfHiddenAppEntity.insert(_connection, entities)
  }

  public override suspend fun upsertRenamed(entity: RenamedAppEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfRenamedAppEntity.insert(_connection, entity)
  }

  public override suspend fun insertAllRenamed(entities: List<RenamedAppEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfRenamedAppEntity.insert(_connection, entities)
  }

  public override fun observeHiddenApps(): Flow<List<HiddenAppEntity>> {
    val _sql: String = "SELECT * FROM hidden_apps"
    return createFlow(__db, false, arrayOf("hidden_apps")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPackageName: Int = getColumnIndexOrThrow(_stmt, "packageName")
        val _columnIndexOfActivityName: Int = getColumnIndexOrThrow(_stmt, "activityName")
        val _columnIndexOfUserSerial: Int = getColumnIndexOrThrow(_stmt, "userSerial")
        val _result: MutableList<HiddenAppEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HiddenAppEntity
          val _tmpPackageName: String
          _tmpPackageName = _stmt.getText(_columnIndexOfPackageName)
          val _tmpActivityName: String
          _tmpActivityName = _stmt.getText(_columnIndexOfActivityName)
          val _tmpUserSerial: Long
          _tmpUserSerial = _stmt.getLong(_columnIndexOfUserSerial)
          _item = HiddenAppEntity(_tmpPackageName,_tmpActivityName,_tmpUserSerial)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllHiddenApps(): List<HiddenAppEntity> {
    val _sql: String = "SELECT * FROM hidden_apps"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPackageName: Int = getColumnIndexOrThrow(_stmt, "packageName")
        val _columnIndexOfActivityName: Int = getColumnIndexOrThrow(_stmt, "activityName")
        val _columnIndexOfUserSerial: Int = getColumnIndexOrThrow(_stmt, "userSerial")
        val _result: MutableList<HiddenAppEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HiddenAppEntity
          val _tmpPackageName: String
          _tmpPackageName = _stmt.getText(_columnIndexOfPackageName)
          val _tmpActivityName: String
          _tmpActivityName = _stmt.getText(_columnIndexOfActivityName)
          val _tmpUserSerial: Long
          _tmpUserSerial = _stmt.getLong(_columnIndexOfUserSerial)
          _item = HiddenAppEntity(_tmpPackageName,_tmpActivityName,_tmpUserSerial)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeRenamedApps(): Flow<List<RenamedAppEntity>> {
    val _sql: String = "SELECT * FROM renamed_apps"
    return createFlow(__db, false, arrayOf("renamed_apps")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPackageName: Int = getColumnIndexOrThrow(_stmt, "packageName")
        val _columnIndexOfActivityName: Int = getColumnIndexOrThrow(_stmt, "activityName")
        val _columnIndexOfUserSerial: Int = getColumnIndexOrThrow(_stmt, "userSerial")
        val _columnIndexOfCustomLabel: Int = getColumnIndexOrThrow(_stmt, "customLabel")
        val _result: MutableList<RenamedAppEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: RenamedAppEntity
          val _tmpPackageName: String
          _tmpPackageName = _stmt.getText(_columnIndexOfPackageName)
          val _tmpActivityName: String
          _tmpActivityName = _stmt.getText(_columnIndexOfActivityName)
          val _tmpUserSerial: Long
          _tmpUserSerial = _stmt.getLong(_columnIndexOfUserSerial)
          val _tmpCustomLabel: String
          _tmpCustomLabel = _stmt.getText(_columnIndexOfCustomLabel)
          _item = RenamedAppEntity(_tmpPackageName,_tmpActivityName,_tmpUserSerial,_tmpCustomLabel)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllRenamedApps(): List<RenamedAppEntity> {
    val _sql: String = "SELECT * FROM renamed_apps"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPackageName: Int = getColumnIndexOrThrow(_stmt, "packageName")
        val _columnIndexOfActivityName: Int = getColumnIndexOrThrow(_stmt, "activityName")
        val _columnIndexOfUserSerial: Int = getColumnIndexOrThrow(_stmt, "userSerial")
        val _columnIndexOfCustomLabel: Int = getColumnIndexOrThrow(_stmt, "customLabel")
        val _result: MutableList<RenamedAppEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: RenamedAppEntity
          val _tmpPackageName: String
          _tmpPackageName = _stmt.getText(_columnIndexOfPackageName)
          val _tmpActivityName: String
          _tmpActivityName = _stmt.getText(_columnIndexOfActivityName)
          val _tmpUserSerial: Long
          _tmpUserSerial = _stmt.getLong(_columnIndexOfUserSerial)
          val _tmpCustomLabel: String
          _tmpCustomLabel = _stmt.getText(_columnIndexOfCustomLabel)
          _item = RenamedAppEntity(_tmpPackageName,_tmpActivityName,_tmpUserSerial,_tmpCustomLabel)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteHidden(
    packageName: String,
    activityName: String,
    userSerial: Long,
  ) {
    val _sql: String = "DELETE FROM hidden_apps WHERE packageName = ? AND activityName = ? AND userSerial = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, packageName)
        _argIndex = 2
        _stmt.bindText(_argIndex, activityName)
        _argIndex = 3
        _stmt.bindLong(_argIndex, userSerial)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteAllHidden() {
    val _sql: String = "DELETE FROM hidden_apps"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteRenamed(
    packageName: String,
    activityName: String,
    userSerial: Long,
  ) {
    val _sql: String = "DELETE FROM renamed_apps WHERE packageName = ? AND activityName = ? AND userSerial = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, packageName)
        _argIndex = 2
        _stmt.bindText(_argIndex, activityName)
        _argIndex = 3
        _stmt.bindLong(_argIndex, userSerial)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteAllRenamed() {
    val _sql: String = "DELETE FROM renamed_apps"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
