package com.example.portainergrafanamanager.data.repository

import com.example.portainergrafanamanager.data.api.PortainerApi
import com.example.portainergrafanamanager.data.model.ContainerResponse
import okhttp3.OkHttpClient
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PortainerRepository @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val json: Json,
    private val okHttpClient: OkHttpClient
) {
    private suspend fun getApi(): Pair<PortainerApi, String> {
        var url = settingsRepository.portainerUrl.first()
        val apiKey = settingsRepository.portainerApiKey.first()

        if (url.isBlank() || apiKey.isBlank()) {
            throw IllegalStateException("Portainer URL or API Key is missing")
        }

        if (!url.endsWith("/")) {
            url += "/"
        }

        val retrofit = Retrofit.Builder()
            .baseUrl(url)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

        return retrofit.create(PortainerApi::class.java) to apiKey
    }

    private suspend fun getEndpointId(): Int {
        return settingsRepository.environmentId.first().toIntOrNull() ?: 1
    }

    suspend fun getContainers(): List<ContainerResponse> {
        val (api, apiKey) = getApi()
        return api.getContainers(apiKey, getEndpointId())
    }

    suspend fun startContainer(id: String) {
        val (api, apiKey) = getApi()
        api.startContainer(apiKey, getEndpointId(), id)
    }

    suspend fun stopContainer(id: String) {
        val (api, apiKey) = getApi()
        api.stopContainer(apiKey, getEndpointId(), id)
    }

    suspend fun restartContainer(id: String) {
        val (api, apiKey) = getApi()
        api.restartContainer(apiKey, getEndpointId(), id)
    }

    suspend fun getContainerLogs(id: String): String {
        val (api, apiKey) = getApi()
        val response = api.getContainerLogs(apiKey, getEndpointId(), id)
        return response.string()
    }
}