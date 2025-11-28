package com.bluetoothlechat.domain.repository

import com.bluetoothlechat.domain.model.Device
import kotlinx.coroutines.flow.Flow

interface BleRepository {
    val scannedDevices: Flow<List<Device>>
    val isConnected: Flow<Boolean>
    val messages: Flow<String>
    val events: Flow<String>
    val incomingMessages: Flow<String>
    val incomingEvents: Flow<String>
    fun startScan()
    fun stopScan()
    fun connect(address: String)
    fun disconnect()
    fun send(text: String)
    fun notifyToCentral(text: String)
    fun startPeripheralAdvertising()
    fun stopPeripheralAdvertising()
}
