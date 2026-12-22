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
public class DialMappingDao_Impl(
  __db: RoomDatabase,
) : DialMappingDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfDialMappingEntity: EntityInsertAdapter<DialMappingEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfDialMappingEntity = object : EntityInsertAdapter<DialMappingEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `dial_mappings` (`digit`,`targetType`,`packageName`,`activityOrShortcutId`,`userSerial`,`label`,`ringColorArgb`) VALUES (?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: DialMappingEntity) {
        statement.bindLong(1, entity.digit.toLong())
        statement.bindText(2, entity.targetType)
        statement.bindText(3, entity.packageName)
        statement.bindText(4, entity.activityOrShortcutId)
        statement.bindLong(5, entity.userSerial)
        statement.bindText(6, entity.label)
        val _tmpRingColorArgb: Int? = entity.ringColorArgb
        if (_tmpRingColorArgb == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmpRingColorArgb.toLong())
        }
      }
    }
  }

  public override suspend fun upsert(entity: DialMappingEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfDialMappingEntity.insert(_connection, entity)
  }

  public override suspend fun insertAll(entities: List<DialMappingEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfDialMappingEntity.insert(_connection, entities)
  }

  public override fun observeMappings(): Flow<List<DialMappingEntity>> {
    val _sql: String = "SELECT * FROM dial_mappings ORDER BY digit ASC"
    return createFlow(__db, false, arrayOf("dial_mappings")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfDigit: Int = getColumnIndexOrThrow(_stmt, "digit")
        val _columnIndexOfTargetType: Int = getColumnIndexOrThrow(_stmt, "targetType")
        val _columnIndexOfPackageName: Int = getColumnIndexOrThrow(_stmt, "packageName")
        val _columnIndexOfActivityOrShortcutId: Int = getColumnIndexOrThrow(_stmt, "activityOrShortcutId")
        val _columnIndexOfUserSerial: Int = getColumnIndexOrThrow(_stmt, "userSerial")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfRingColorArgb: Int = getColumnIndexOrThrow(_stmt, "ringColorArgb")
        val _result: MutableList<DialMappingEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: DialMappingEntity
          val _tmpDigit: Int
          _tmpDigit = _stmt.getLong(_columnIndexOfDigit).toInt()
          val _tmpTargetType: String
          _tmpTargetType = _stmt.getText(_columnIndexOfTargetType)
          val _tmpPackageName: String
          _tmpPackageName = _stmt.getText(_columnIndexOfPackageName)
          val _tmpActivityOrShortcutId: String
          _tmpActivityOrShortcutId = _stmt.getText(_columnIndexOfActivityOrShortcutId)
          val _tmpUserSerial: Long
          _tmpUserSerial = _stmt.getLong(_columnIndexOfUserSerial)
          val _tmpLabel: String
          _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          val _tmpRingColorArgb: Int?
          if (_stmt.isNull(_columnIndexOfRingColorArgb)) {
            _tmpRingColorArgb = null
          } else {
            _tmpRingColorArgb = _stmt.getLong(_columnIndexOfRingColorArgb).toInt()
          }
          _item = DialMappingEntity(_tmpDigit,_tmpTargetType,_tmpPackageName,_tmpActivityOrShortcutId,_tmpUserSerial,_tmpLabel,_tmpRingColorArgb)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllMappings(): List<DialMappingEntity> {
    val _sql: String = "SELECT * FROM dial_mappings ORDER BY digit ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfDigit: Int = getColumnIndexOrThrow(_stmt, "digit")
        val _columnIndexOfTargetType: Int = getColumnIndexOrThrow(_stmt, "targetType")
        val _columnIndexOfPackageName: Int = getColumnIndexOrThrow(_stmt, "packageName")
        val _columnIndexOfActivityOrShortcutId: Int = getColumnIndexOrThrow(_stmt, "activityOrShortcutId")
        val _columnIndexOfUserSerial: Int = getColumnIndexOrThrow(_stmt, "userSerial")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfRingColorArgb: Int = getColumnIndexOrThrow(_stmt, "ringColorArgb")
        val _result: MutableList<DialMappingEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: DialMappingEntity
          val _tmpDigit: Int
          _tmpDigit = _stmt.getLong(_columnIndexOfDigit).toInt()
          val _tmpTargetType: String
          _tmpTargetType = _stmt.getText(_columnIndexOfTargetType)
          val _tmpPackageName: String
          _tmpPackageName = _stmt.getText(_columnIndexOfPackageName)
          val _tmpActivityOrShortcutId: String
          _tmpActivityOrShortcutId = _stmt.getText(_columnIndexOfActivityOrShortcutId)
          val _tmpUserSerial: Long
          _tmpUserSerial = _stmt.getLong(_columnIndexOfUserSerial)
          val _tmpLabel: String
          _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          val _tmpRingColorArgb: Int?
          if (_stmt.isNull(_columnIndexOfRingColorArgb)) {
            _tmpRingColorArgb = null
          } else {
            _tmpRingColorArgb = _stmt.getLong(_columnIndexOfRingColorArgb).toInt()
          }
          _item = DialMappingEntity(_tmpDigit,_tmpTargetType,_tmpPackageName,_tmpActivityOrShortcutId,_tmpUserSerial,_tmpLabel,_tmpRingColorArgb)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteByDigit(digit: Int) {
    val _sql: String = "DELETE FROM dial_mappings WHERE digit = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, digit.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteAll() {
    val _sql: String = "DELETE FROM dial_mappings"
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
