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
import com.rotarylauncher.core.model.AppPreferencesRepository
import com.rotarylauncher.core.model.DialMapping
import com.rotarylauncher.core.model.DialMappingRepository
import com.rotarylauncher.core.model.HiddenAppEntry
import com.rotarylauncher.core.model.LaunchTarget
import com.rotarylauncher.core.model.NotePage
import com.rotarylauncher.core.model.NoteRepository
import com.rotarylauncher.core.model.RenamedAppEntry
import com.rotarylauncher.core.model.WidgetPlacement
import com.rotarylauncher.core.model.WidgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomNoteRepository @Inject constructor(
    private val noteDao: NoteDao
) : NoteRepository {

    override fun observePages(pageCount: Int): Flow<List<NotePage>> {
        val count = pageCount.coerceIn(1, 10)
        return noteDao.observeNotes().map { entities ->
            val byIndex = entities.associateBy { it.pageIndex }
            (0 until count).map { idx ->
                val existing = byIndex[idx]
                if (existing != null) {
                    existing.toDomain()
                } else {
                    NotePage(
                        id = 0L,
                        pageIndex = idx,
                        title = "Page ${idx + 1}",
                        body = "",
                        pinned = false,
                        updatedAt = 0L
                    )
                }
            }
        }
    }

    override suspend fun savePage(page: NotePage) {
        val existing = noteDao.getByPageIndex(page.pageIndex)
        val entity = NoteEntity(
            id = existing?.id ?: page.id,
            pageIndex = page.pageIndex,
            title = page.title,
            body = page.body,
            pinned = page.pinned,
            updatedAt = page.updatedAt
        )
        noteDao.upsert(entity)
    }

    override suspend fun setPinned(pageIndex: Int, pinned: Boolean) {
        val now = System.currentTimeMillis()
        val updatedRows = noteDao.setPinned(pageIndex, pinned, now)
        if (updatedRows == 0) {
            noteDao.upsert(
                NoteEntity(
                    pageIndex = pageIndex,
                    title = "Page ${pageIndex + 1}",
                    body = "",
                    pinned = pinned,
                    updatedAt = now
                )
            )
        }
    }

    override suspend fun searchNotes(query: String): List<NotePage> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val tokens = trimmed.split(Regex("\\s+"))
            .map { it.replace(Regex("[^\\p{L}\\p{Nd}_]"), "") }
            .filter { it.isNotEmpty() }

        val entities = if (tokens.isNotEmpty()) {
            val ftsQuery = tokens.joinToString(" ") { "$it*" }
            runCatching { noteDao.searchFts(ftsQuery) }
                .getOrElse { noteDao.searchLike(trimmed) }
        } else {
            noteDao.searchLike(trimmed)
        }
        return entities.map { it.toDomain() }
    }
}

private fun NoteEntity.toDomain() = NotePage(
    id = id,
    pageIndex = pageIndex,
    title = title,
    body = body,
    pinned = pinned,
    updatedAt = updatedAt
)

@Singleton
class RoomDialMappingRepository @Inject constructor(
    private val dialMappingDao: DialMappingDao
) : DialMappingRepository {

    override fun observeMappings(): Flow<Map<Int, DialMapping>> {
        return dialMappingDao.observeMappings().map { list ->
            list.associate { it.digit to it.toDomain() }
        }
    }

    override suspend fun assignMapping(mapping: DialMapping) {
        require(mapping.digit in 0..9) { "Dial digit must be 0..9" }
        dialMappingDao.upsert(mapping.toEntity())
    }

    override suspend fun clearMapping(digit: Int) {
        dialMappingDao.deleteByDigit(digit)
    }
}

internal fun DialMappingEntity.toDomain(): DialMapping {
    val target = when (targetType) {
        "SHORTCUT" -> LaunchTarget.Shortcut(packageName, activityOrShortcutId, userSerial)
        else -> LaunchTarget.App(packageName, activityOrShortcutId, userSerial)
    }
    return DialMapping(digit = digit, target = target, label = label, ringColorArgb = ringColorArgb)
}

internal fun DialMapping.toEntity(): DialMappingEntity = when (val t = target) {
    is LaunchTarget.App -> DialMappingEntity(
        digit = digit,
        targetType = "APP",
        packageName = t.packageName,
        activityOrShortcutId = t.activityName,
        userSerial = t.userSerial,
        label = label,
        ringColorArgb = ringColorArgb
    )
    is LaunchTarget.Shortcut -> DialMappingEntity(
        digit = digit,
        targetType = "SHORTCUT",
        packageName = t.packageName,
        activityOrShortcutId = t.shortcutId,
        userSerial = t.userSerial,
        label = label,
        ringColorArgb = ringColorArgb
    )
}

@Singleton
class RoomAppPreferencesRepository @Inject constructor(
    private val dao: AppPreferencesDao
) : AppPreferencesRepository {

    override fun observeHiddenApps(): Flow<List<HiddenAppEntry>> =
        dao.observeHiddenApps().map { list ->
            list.map { HiddenAppEntry(it.packageName, it.activityName, it.userSerial) }
        }

    override fun observeRenamedApps(): Flow<List<RenamedAppEntry>> =
        dao.observeRenamedApps().map { list ->
            list.map { RenamedAppEntry(it.packageName, it.activityName, it.userSerial, it.customLabel) }
        }

    override suspend fun hideApp(packageName: String, activityName: String, userSerial: Long) {
        dao.insertHidden(HiddenAppEntity(packageName, activityName, userSerial))
    }

    override suspend fun unhideApp(packageName: String, activityName: String, userSerial: Long) {
        dao.deleteHidden(packageName, activityName, userSerial)
    }

    override suspend fun renameApp(
        packageName: String,
        activityName: String,
        userSerial: Long,
        customLabel: String
    ) {
        val trimmed = customLabel.trim()
        if (trimmed.isEmpty()) {
            clearRename(packageName, activityName, userSerial)
        } else {
            dao.upsertRenamed(RenamedAppEntity(packageName, activityName, userSerial, trimmed))
        }
    }

    override suspend fun clearRename(packageName: String, activityName: String, userSerial: Long) {
        dao.deleteRenamed(packageName, activityName, userSerial)
    }
}

@Singleton
class RoomWidgetRepository @Inject constructor(
    private val widgetDao: WidgetDao
) : WidgetRepository {

    override fun observeWidgets(): Flow<List<WidgetPlacement>> =
        widgetDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getAll(): List<WidgetPlacement> =
        widgetDao.getAll().map { it.toDomain() }

    override suspend fun upsert(placement: WidgetPlacement) {
        widgetDao.upsert(placement.toEntity())
    }

    override suspend fun replaceAll(placements: List<WidgetPlacement>) {
        widgetDao.deleteAll()
        widgetDao.insertAll(placements.map { it.toEntity() })
    }

    override suspend fun deleteByAppWidgetId(appWidgetId: Int) {
        widgetDao.deleteByAppWidgetId(appWidgetId)
    }

    override suspend fun deleteAll() {
        widgetDao.deleteAll()
    }

    private fun WidgetEntity.toDomain() = WidgetPlacement(
        appWidgetId = appWidgetId,
        providerPackage = providerPackage,
        providerClass = providerClass,
        userSerial = userSerial,
        col = col,
        row = row,
        widthCells = widthCells,
        heightCells = heightCells,
        orderIndex = orderIndex,
        needsRebind = needsRebind
    )

    private fun WidgetPlacement.toEntity() = WidgetEntity(
        appWidgetId = appWidgetId,
        providerPackage = providerPackage,
        providerClass = providerClass,
        userSerial = userSerial,
        col = col,
        row = row,
        widthCells = widthCells,
        heightCells = heightCells,
        orderIndex = orderIndex,
        needsRebind = needsRebind
    )
}
