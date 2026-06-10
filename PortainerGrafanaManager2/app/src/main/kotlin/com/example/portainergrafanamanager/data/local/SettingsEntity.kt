package com.example.portainergrafanamanager.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val portainerUrl: String = "",
    val apiKey: String = "",
    val environmentId: String = "1"
)