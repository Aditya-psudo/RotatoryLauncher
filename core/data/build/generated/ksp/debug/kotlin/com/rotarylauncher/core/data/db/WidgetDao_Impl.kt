package com.rotarylauncher.core.`data`.db

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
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
public class WidgetDao_Impl(
  __db: RoomDatabase,
) : WidgetDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfWidgetEntity: EntityInsertAdapter<WidgetEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfWidgetEntity = object : EntityInsertAdapter<WidgetEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `widgets` (`appWidgetId`,`providerPackage`,`providerClass`,`userSerial`,`col`,`row`,`widthCells`,`heightCells`,`orderIndex`,`needsRebind`) VALUES (?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: WidgetEntity) {
        statement.bindLong(1, entity.appWidgetId.toLong())
        statement.bindText(2, entity.providerPackage)
        statement.bindText(3, entity.providerClass)
        statement.bindLong(4, entity.userSerial)
        statement.bindLong(5, entity.col.toLong())
        statement.bindLong(6, entity.row.toLong())
        statement.bindLong(7, entity.widthCells.toLong())
        statement.bindLong(8, entity.heightCells.toLong())
        statement.bindLong(9, entity.orderIndex.toLong())
        val _tmp: Int = if (entity.needsRebind) 1 else 0
        statement.bindLong(10, _tmp.toLong())
      }
    }
  }

  public override suspend fun upsert(entity: WidgetEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfWidgetEntity.insert(_connection, entity)
  }

  public override suspend fun insertAll(entities: List<WidgetEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfWidgetEntity.insert(_connection, entities)
  }

  public override fun observeAll(): Flow<List<WidgetEntity>> {
    val _sql: String = "SELECT * FROM widgets ORDER BY orderIndex ASC, row ASC, col ASC"
    return createFlow(__db, false, arrayOf("widgets")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfAppWidgetId: Int = getColumnIndexOrThrow(_stmt, "appWidgetId")
        val _columnIndexOfProviderPackage: Int = getColumnIndexOrThrow(_stmt, "providerPackage")
        val _columnIndexOfProviderClass: Int = getColumnIndexOrThrow(_stmt, "providerClass")
        val _columnIndexOfUserSerial: Int = getColumnIndexOrThrow(_stmt, "userSerial")
        val _columnIndexOfCol: Int = getColumnIndexOrThrow(_stmt, "col")
        val _columnIndexOfRow: Int = getColumnIndexOrThrow(_stmt, "row")
        val _columnIndexOfWidthCells: Int = getColumnIndexOrThrow(_stmt, "widthCells")
        val _columnIndexOfHeightCells: Int = getColumnIndexOrThrow(_stmt, "heightCells")
        val _columnIndexOfOrderIndex: Int = getColumnIndexOrThrow(_stmt, "orderIndex")
        val _columnIndexOfNeedsRebind: Int = getColumnIndexOrThrow(_stmt, "needsRebind")
        val _result: MutableList<WidgetEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: WidgetEntity
          val _tmpAppWidgetId: Int
          _tmpAppWidgetId = _stmt.getLong(_columnIndexOfAppWidgetId).toInt()
          val _tmpProviderPackage: String
          _tmpProviderPackage = _stmt.getText(_columnIndexOfProviderPackage)
          val _tmpProviderClass: String
          _tmpProviderClass = _stmt.getText(_columnIndexOfProviderClass)
          val _tmpUserSerial: Long
          _tmpUserSerial = _stmt.getLong(_columnIndexOfUserSerial)
          val _tmpCol: Int
          _tmpCol = _stmt.getLong(_columnIndexOfCol).toInt()
          val _tmpRow: Int
          _tmpRow = _stmt.getLong(_columnIndexOfRow).toInt()
          val _tmpWidthCells: Int
          _tmpWidthCells = _stmt.getLong(_columnIndexOfWidthCells).toInt()
          val _tmpHeightCells: Int
          _tmpHeightCells = _stmt.getLong(_columnIndexOfHeightCells).toInt()
          val _tmpOrderIndex: Int
          _tmpOrderIndex = _stmt.getLong(_columnIndexOfOrderIndex).toInt()
          val _tmpNeedsRebind: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfNeedsRebind).toInt()
          _tmpNeedsRebind = _tmp != 0
          _item = WidgetEntity(_tmpAppWidgetId,_tmpProviderPackage,_tmpProviderClass,_tmpUserSerial,_tmpCol,_tmpRow,_tmpWidthCells,_tmpHeightCells,_tmpOrderIndex,_tmpNeedsRebind)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAll(): List<WidgetEntity> {
    val _sql: String = "SELECT * FROM widgets ORDER BY orderIndex ASC, row ASC, col ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfAppWidgetId: Int = getColumnIndexOrThrow(_stmt, "appWidgetId")
        val _columnIndexOfProviderPackage: Int = getColumnIndexOrThrow(_stmt, "providerPackage")
        val _columnIndexOfProviderClass: Int = getColumnIndexOrThrow(_stmt, "providerClass")
        val _columnIndexOfUserSerial: Int = getColumnIndexOrThrow(_stmt, "userSerial")
        val _columnIndexOfCol: Int = getColumnIndexOrThrow(_stmt, "col")
        val _columnIndexOfRow: Int = getColumnIndexOrThrow(_stmt, "row")
        val _columnIndexOfWidthCells: Int = getColumnIndexOrThrow(_stmt, "widthCells")
        val _columnIndexOfHeightCells: Int = getColumnIndexOrThrow(_stmt, "heightCells")
        val _columnIndexOfOrderIndex: Int = getColumnIndexOrThrow(_stmt, "orderIndex")
        val _columnIndexOfNeedsRebind: Int = getColumnIndexOrThrow(_stmt, "needsRebind")
        val _result: MutableList<WidgetEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: WidgetEntity
          val _tmpAppWidgetId: Int
          _tmpAppWidgetId = _stmt.getLong(_columnIndexOfAppWidgetId).toInt()
          val _tmpProviderPackage: String
          _tmpProviderPackage = _stmt.getText(_columnIndexOfProviderPackage)
          val _tmpProviderClass: String
          _tmpProviderClass = _stmt.getText(_columnIndexOfProviderClass)
          val _tmpUserSerial: Long
          _tmpUserSerial = _stmt.getLong(_columnIndexOfUserSerial)
          val _tmpCol: Int
          _tmpCol = _stmt.getLong(_columnIndexOfCol).toInt()
          val _tmpRow: Int
          _tmpRow = _stmt.getLong(_columnIndexOfRow).toInt()
          val _tmpWidthCells: Int
          _tmpWidthCells = _stmt.getLong(_columnIndexOfWidthCells).toInt()
          val _tmpHeightCells: Int
          _tmpHeightCells = _stmt.getLong(_columnIndexOfHeightCells).toInt()
          val _tmpOrderIndex: Int
          _tmpOrderIndex = _stmt.getLong(_columnIndexOfOrderIndex).toInt()
          val _tmpNeedsRebind: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfNeedsRebind).toInt()
          _tmpNeedsRebind = _tmp != 0
          _item = WidgetEntity(_tmpAppWidgetId,_tmpProviderPackage,_tmpProviderClass,_tmpUserSerial,_tmpCol,_tmpRow,_tmpWidthCells,_tmpHeightCells,_tmpOrderIndex,_tmpNeedsRebind)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteByAppWidgetId(appWidgetId: Int) {
    val _sql: String = "DELETE FROM widgets WHERE appWidgetId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, appWidgetId.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteAll() {
    val _sql: String = "DELETE FROM widgets"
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
