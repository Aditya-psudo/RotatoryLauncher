package com.rotarylauncher.core.model

interface BackupRepository {
    suspend fun exportJson(): String
    suspend fun importJson(json: String): Result<Unit>
}
