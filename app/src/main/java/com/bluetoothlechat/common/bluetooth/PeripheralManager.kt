package com.bluetoothlechat.common.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothGattServer
import android.bluetooth.BluetoothGattServerCallback
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.BluetoothLeAdvertiser
import android.content.Context
import android.os.Build
import android.os.ParcelUuid
import androidx.annotation.RequiresPermission
import com.bluetoothlechat.common.CHAT_NOTIFY_CHAR_UUID
import com.bluetoothlechat.common.CHAT_SERVICE_UUID
import com.bluetoothlechat.common.CHAT_WRITE_CHAR_UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.nio.charset.Charset
import java.util.UUID

class PeripheralManager(private val context: Context) {
    private val bluetoothManager: BluetoothManager? =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val adapter: BluetoothAdapter? = bluetoothManager?.adapter
    private val advertiser: BluetoothLeAdvertiser? = adapter?.bluetoothLeAdvertiser
    private var gattServer: BluetoothGattServer? = null
    private var connectedDevice: BluetoothDevice? = null
    val isAdvertising = MutableStateFlow(false)
    val isServerRunning = MutableStateFlow(false)
    // Central -> Peripheral incoming messages
    val incomingMessages = MutableSharedFlow<String>(replay = 20)
    // events / debug
    val events = MutableSharedFlow<String>(replay = 20)
    private val scope = CoroutineScope(Dispatchers.Default + Job())

    @SuppressLint("MissingPermission")
    fun startAdvertising() {
        if (adapter == null || !adapter.isEnabled) {
            scope.launch { events.emit("Bluetooth adapter not available/enabled") }
            return
        }

        if (advertiser == null) {
            scope.launch { events.emit("BLE Advertiser not supported on this device") }
            return
        }

        startGattServer()

        val settings = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
            .setConnectable(true)
            .setTimeout(0)
            .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_MEDIUM)
            .build()

        val data = AdvertiseData.Builder()
            .setIncludeDeviceName(true)
            .addServiceUuid(ParcelUuid(CHAT_SERVICE_UUID))
            .build()

        advertiser.startAdvertising(settings, data, advertiseCallback)
        isAdvertising.value = true
        scope.launch { events.emit("Advertising started") }
    }

    @SuppressLint("MissingPermission")
    fun stopAdvertising() {
        advertiser?.stopAdvertising(advertiseCallback)
        isAdvertising.value = false
        scope.launch { events.emit("Advertising stopped") }
        // Keep server optionally or stop
        stopGattServer()
    }

    @SuppressLint("MissingPermission")
    fun startGattServer() {
        if (gattServer != null) return
        val mgr = bluetoothManager ?: run {
            scope.launch { events.emit("BluetoothManager null") }
            return
        }

        gattServer = mgr.openGattServer(context, gattServerCallback).also { server ->
            // Create service and characteristics
            val service =
                BluetoothGattService(CHAT_SERVICE_UUID, BluetoothGattService.SERVICE_TYPE_PRIMARY)
            val writeChar = BluetoothGattCharacteristic(
                CHAT_WRITE_CHAR_UUID,
                BluetoothGattCharacteristic.PROPERTY_WRITE
                        or BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE,
                BluetoothGattCharacteristic.PERMISSION_WRITE
            )

            val notifyChar = BluetoothGattCharacteristic(
                CHAT_NOTIFY_CHAR_UUID,
                BluetoothGattCharacteristic.PROPERTY_NOTIFY,
                BluetoothGattCharacteristic.PERMISSION_READ
            )

            // CCC descriptor for notifications
            val ccc = BluetoothGattDescriptor(
                UUID.fromString("00002902-0000-1000-8000-00805f9b34fb"),
                BluetoothGattDescriptor.PERMISSION_READ or BluetoothGattDescriptor.PERMISSION_WRITE
            )

            notifyChar.addDescriptor(ccc)
            service.addCharacteristic(writeChar)
            service.addCharacteristic(notifyChar)
            server.addService(service)
            isServerRunning.value = true

            scope.launch { events.emit("GATT Server started and service added") }
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun stopGattServer() {
        gattServer?.let { server ->
            bluetoothManager?.getConnectedDevices(BluetoothProfile.GATT)?.forEach { device ->
                server.cancelConnection(device)
            }
        }
        gattServer?.close()
        gattServer = null
        connectedDevice = null
        isServerRunning.value = false
        scope.launch { events.emit("GATT Server stopped") }
    }

    /**
     * Notify connected central with message.
     * If multiple centrals connected, this implementation notifies the single connectedDevice.
     */
    @SuppressLint("MissingPermission")
    fun notifyToCentral(message: String) {
        val server = gattServer ?: run {
            scope.launch { events.emit("Gatt server not running") }
            return
        }

        val device = connectedDevice ?: run {
            scope.launch { events.emit("No central connected") }
            return
        }

        val service = server.getService(CHAT_SERVICE_UUID) ?: run {
            scope.launch { events.emit("Chat service missing") }
            return
        }

        val notifyChar = service.getCharacteristic(CHAT_NOTIFY_CHAR_UUID) ?: run {
            scope.launch { events.emit("Notify characteristic missing") }
            return
        }

        val success = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            server.notifyCharacteristicChanged(device, notifyChar, false,  message.toByteArray(
                Charset.forName("UTF-8")))
        } else {
            // older call works
            @Suppress("DEPRECATION")
            notifyChar.value = message.toByteArray(Charset.forName("UTF-8"))
            @Suppress("DEPRECATION")
            server.notifyCharacteristicChanged(device, notifyChar, false)
        }

        scope.launch { events.emit("Notify to ${device.address} success=$success") }
    }

    // GATT server callback
    private val gattServerCallback = object : BluetoothGattServerCallback() {
        override fun onConnectionStateChange(device: BluetoothDevice?, status: Int, newState: Int) {
            if (device == null) return
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                connectedDevice = device
                scope.launch { events.emit("Central connected: ${device.address}") }
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                if (connectedDevice?.address == device.address) {
                    connectedDevice = null
                }
                scope.launch { events.emit("Central disconnected: ${device.address}") }
            }
        }

        @SuppressLint("MissingPermission")
        override fun onCharacteristicWriteRequest(
            device: BluetoothDevice?,
            requestId: Int,
            characteristic: BluetoothGattCharacteristic?,
            preparedWrite: Boolean,
            responseNeeded: Boolean,
            offset: Int,
            value: ByteArray?
        ) {
            if (characteristic == null) return
            if (characteristic.uuid == CHAT_WRITE_CHAR_UUID) {
                val text = value?.toString(Charset.forName("UTF-8")) ?: ""
                scope.launch {
                    incomingMessages.emit(text)
                    events.emit("Write request received: $text from ${device?.address}")
                }
            }

            if (responseNeeded && device != null) {
                gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, 0, null)
            }
        }

        @SuppressLint("MissingPermission")
        override fun onDescriptorWriteRequest(
            device: BluetoothDevice?,
            requestId: Int,
            descriptor: BluetoothGattDescriptor?,
            preparedWrite: Boolean,
            responseNeeded: Boolean,
            offset: Int,
            value: ByteArray?
        ) {
            // handle CCC writes (subscribe/unsubscribe)
            if (descriptor?.uuid == UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")) {
                scope.launch { events.emit("Descriptor (CCC) write from ${device?.address}") }
            }
            if (responseNeeded && device != null) {
                gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, 0, null)
            }
        }
    }

    private val advertiseCallback = object : AdvertiseCallback() {
        override fun onStartSuccess(settingsInEffect: AdvertiseSettings?) {
            scope.launch { events.emit("Advertise start success") }
        }

        override fun onStartFailure(errorCode: Int) {
            scope.launch { events.emit("Advertise failed: $errorCode") }
        }
    }
}