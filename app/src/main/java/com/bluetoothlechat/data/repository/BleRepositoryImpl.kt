package com.bluetoothle.data.repository

import com.bluetoothle.common.BleManager
import com.bluetoothle.common.BleScanner
import com.bluetoothle.common.PeripheralManager
import com.bluetoothle.data.mapper.toDomain
import com.bluetoothle.domain.model.Device
import com.bluetoothle.domain.repository.BleRepository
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