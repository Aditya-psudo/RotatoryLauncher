package com.rotarylauncher.core.data

import androidx.datastore.core.DataStore
import com.rotarylauncher.core.model.LauncherSettings
import com.rotarylauncher.core.model.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProtoSettingsRepository @Inject constructor(
    private val dataStore: DataStore<LauncherSettings>
) : SettingsRepository {

    override fun observeSettings(): Flow<LauncherSettings> = dataStore.data

    override suspend fun update(transform: (LauncherSettings) -> LauncherSettings) {
        dataStore.updateData(transform)
    }
}
