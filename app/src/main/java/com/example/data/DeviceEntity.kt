package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hostname: String,
    val ipAddress: String,
    val macAddress: String,
    val status: String,
    val serialNumber: String,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "wifi_credentials")
data class WifiCredentialEntity(
    @PrimaryKey val ssid: String,
    val security: String,
    val password: String,
    val timestamp: Long = System.currentTimeMillis()
)
