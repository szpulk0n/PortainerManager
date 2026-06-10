package com.example.portainergrafanamanager.data.repository

import com.example.portainergrafanamanager.data.local.SettingsDao
import com.example.portainergrafanamanager.data.local.SettingsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(private val dao: SettingsDao) {
    
    val portainerUrl: Flow<String> = dao.getSettings().map { it?.portainerUrl ?: "" }
    val portainerApiKey: Flow<String> = dao.getSettings().map { it?.apiKey ?: "" }
    val environmentId: Flow<String> = dao.getSettings().map { it?.environmentId ?: "1" }

    suspend fun saveSettings(portainerUrl: String, portainerApiKey: String, environmentId: String) {
        dao.upsertSettings(
            SettingsEntity(
                portainerUrl = portainerUrl,
                apiKey = portainerApiKey,
                environmentId = environmentId
            )
        )
    }
}