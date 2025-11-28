package com.bluetoothlechat.data.repository

import com.bluetoothlechat.common.bluetooth.BleManager
import com.bluetoothlechat.common.bluetooth.BleScanner
import com.bluetoothlechat.common.bluetooth.PeripheralManager
import com.bluetoothlechat.data.mapper.toDomain
import com.bluetoothlechat.domain.model.Device
import com.bluetoothlechat.domain.repository.BleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BleRepositoryImpl @Inject constructor(
    private val scanner: BleScanner,
    private val manager: BleManager,
    private val peripheral: PeripheralManager
) : BleRepository {
    override val scannedDevices: Flow<List<Device>> = scanner.devices.map { list -> list.map { it.toDomain() } }
    override val isConnected = manager.isConnected
    override val messages = manager.messages
    override val events = manager.events
    override val incomingMessages = peripheral.incomingMessages
    override val incomingEvents = peripheral.events
    override fun startScan() = scanner.startScan()
    override fun stopScan() = scanner.stopScan()
    override fun connect(address: String) = manager.connect(address)
    override fun disconnect() = manager.disconnect()
    override fun send(text: String) = manager.write(text)
    override fun notifyToCentral(text: String) = peripheral.notifyToCentral(text)
    override fun startPeripheralAdvertising() = peripheral.startAdvertising()
    override fun stopPeripheralAdvertising() = peripheral.stopAdvertising()
}