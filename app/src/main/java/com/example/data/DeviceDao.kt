package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {
    @Query("SELECT * FROM devices ORDER BY timestamp DESC")
    fun getAllDevices(): Flow<List<DeviceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: DeviceEntity)

    @Query("DELETE FROM devices WHERE id = :id")
    suspend fun deleteDeviceById(id: Int)

    @Query("SELECT * FROM wifi_credentials ORDER BY timestamp DESC")
    fun getAllWifiCredentials(): Flow<List<WifiCredentialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWifiCredential(credential: WifiCredentialEntity)

    @Query("DELETE FROM wifi_credentials WHERE ssid = :ssid")
    suspend fun deleteWifiCredentialBySsid(ssid: String)
}
