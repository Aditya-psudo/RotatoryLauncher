package com.rotarylauncher.core.model

import kotlinx.coroutines.flow.Flow

data class NotePage(
    val id: Long = 0L,
    val pageIndex: Int,
    val title: String,
    val body: String,
    val pinned: Boolean,
    val updatedAt: Long
)

interface NoteRepository {
    fun observePages(pageCount: Int): Flow<List<NotePage>>
    suspend fun savePage(page: NotePage)
    suspend fun setPinned(pageIndex: Int, pinned: Boolean)
    suspend fun searchNotes(query: String): List<NotePage>
}
