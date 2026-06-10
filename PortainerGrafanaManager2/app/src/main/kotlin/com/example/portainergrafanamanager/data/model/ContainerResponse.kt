package com.example.portainergrafanamanager.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ContainerResponse(
    @SerialName("Id") val id: String,
    @SerialName("Names") val names: List<String>,
    @SerialName("State") val state: String,
    @SerialName("Status") val status: String
) {
    val displayName: String
        get() = names.firstOrNull()?.removePrefix("/") ?: id.take(12)
}