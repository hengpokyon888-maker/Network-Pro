package com.example.data

import kotlinx.coroutines.flow.Flow

class DeviceRepository(private val deviceDao: DeviceDao) {
    val allDevices: Flow<List<DeviceEntity>> = deviceDao.getAllDevices()
    val allWifiCredentials: Flow<List<WifiCredentialEntity>> = deviceDao.getAllWifiCredentials()

    suspend fun insertDevice(device: DeviceEntity) {
        deviceDao.insertDevice(device)
    }

    suspend fun deleteDevice(id: Int) {
        deviceDao.deleteDeviceById(id)
    }

    suspend fun insertWifiCredential(credential: WifiCredentialEntity) {
        deviceDao.insertWifiCredential(credential)
    }

    suspend fun deleteWifiCredential(ssid: String) {
        deviceDao.deleteWifiCredentialBySsid(ssid)
    }
}
