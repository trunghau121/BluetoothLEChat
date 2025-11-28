package com.bluetoothlechat.common.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.os.Build
import androidx.core.content.getSystemService
import com.bluetoothlechat.common.CHAT_NOTIFY_CHAR_UUID
import com.bluetoothlechat.common.CHAT_SERVICE_UUID
import com.bluetoothlechat.common.CHAT_WRITE_CHAR_UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class BleManager(private val context: Context) {
    private val _isConnected = MutableStateFlow(false)
    val isConnected = _isConnected.asStateFlow()
    private val _messages = MutableSharedFlow<String>(replay = 20)
    val messages = _messages.asSharedFlow()
    private val _events = MutableSharedFlow<String>(replay = 20)
    val events = _events.asSharedFlow()
    private var gatt: BluetoothGatt? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val bluetoothManager = context.getSystemService<BluetoothManager>()
    private val btAdapter = bluetoothManager?.adapter

    /** ------------------ CHECK ------------------- */
    fun isBluetoothEnable(): Boolean {
        return btAdapter != null && btAdapter.isEnabled
    }

    /** ------------------ CONNECT ------------------- */
    @SuppressLint("MissingPermission")
    fun connect(address: String) {
        val device = btAdapter?.getRemoteDevice(address)
        if (device == null) {
            scope.launch { _events.emit("Invalid Bluetooth address") }
            return
        }

        gatt = device.connectGatt(
            context,
            false,
            gattCallback,
            BluetoothDevice.TRANSPORT_LE
        )
        scope.launch { _events.emit("Connecting to $address ...") }
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        gatt?.close()
        gatt = null
        _isConnected.value = false
        scope.launch { _events.emit("Disconnected") }
    }

    /** ------------------ WRITE ------------------- */
    @SuppressLint("MissingPermission")
    fun write(message: String) {
        val service = gatt?.getService(CHAT_SERVICE_UUID)
        if (service == null) {
            scope.launch { _events.emit("Service not found") }
            return
        }

        val characteristic = service.getCharacteristic(CHAT_WRITE_CHAR_UUID)

        if (characteristic == null) {
            scope.launch { _events.emit("Write characteristic missing") }
            return
        }

        val data = message.toByteArray()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            gatt?.writeCharacteristic(
                characteristic,
                data,
                BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
            )
        } else {
            @Suppress("DEPRECATION")
            characteristic.value = data
            @Suppress("DEPRECATION")
            gatt?.writeCharacteristic(characteristic)
        }
    }

    /** ------------------ ENABLE NOTIFY ------------------- */
    @SuppressLint("MissingPermission")
    private fun enableNotifications(characteristic: BluetoothGattCharacteristic) {
        gatt?.setCharacteristicNotification(characteristic, true)
        val descriptor = characteristic.getDescriptor(
            UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
        )

        descriptor?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                gatt?.writeDescriptor(descriptor, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)
            } else {
                @Suppress("DEPRECATION")
                descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                @Suppress("DEPRECATION")
                gatt?.writeDescriptor(descriptor)
            }
        }
    }

    /** ------------------ CALLBACK ------------------- */
    @SuppressLint("MissingPermission")
    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
            when (newState) {
                BluetoothProfile.STATE_CONNECTED -> {
                    gatt?.requestMtu(517)
                    _isConnected.value = true
                    scope.launch { _events.emit("Connected") }
                    g.discoverServices()
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    _isConnected.value = false
                    scope.launch { _events.emit("Disconnected") }
                }
            }
        }

        override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
            val service = g.getService(CHAT_SERVICE_UUID) ?: return
            val notifyChar = service.getCharacteristic(CHAT_NOTIFY_CHAR_UUID) ?: return
            enableNotifications(notifyChar)
        }

        override fun onCharacteristicChanged(
            g: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray
        ) {
            val msg = value.toString(Charsets.UTF_8)
            scope.launch { _messages.emit(msg) }
        }
    }
}
