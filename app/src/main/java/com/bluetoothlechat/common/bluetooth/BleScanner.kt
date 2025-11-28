package com.bluetoothlechat.common.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Build
import android.os.ParcelUuid
import com.bluetoothlechat.common.SERVICE_UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

data class RawBleDevice(val name: String?, val address: String, val rssi: Int)

class BleScanner(context: Context) {
    private val bluetoothAdapter: BluetoothAdapter? =
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
    private val scanner: BluetoothLeScanner? = bluetoothAdapter?.bluetoothLeScanner
    private val _devices = MutableStateFlow<List<RawBleDevice>>(emptyList())
    val devices = _devices.asStateFlow()

    @SuppressLint("MissingPermission")
    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val d = RawBleDevice(result.device.name, result.device.address, result.rssi)
            val current = _devices.value
            if (current.none { it.address == d.address }) {
                _devices.value = current + d
            } else {
                // update rssi if exists
                _devices.value = current.map { if (it.address == d.address) d else it }
            }
        }

        override fun onBatchScanResults(results: List<ScanResult>) {
            val current = _devices.value.toMutableList()
            for (r in results) {
                val d = RawBleDevice(r.device.name, r.device.address, r.rssi)
                val idx = current.indexOfFirst { it.address == d.address }
                if (idx >= 0) current[idx] = d else current += d
            }
            _devices.value = current
        }

        override fun onScanFailed(errorCode: Int) {
            // optionally expose via events or logs
        }
    }

    /**
     * Start scan filtered by CHAT service UUID (recommended)
     * Caller must have runtime permission BLUETOOTH_SCAN (Android 12+).
     */
    @SuppressLint("MissingPermission")
    fun startScan(serviceUuid: UUID = SERVICE_UUID) {
        val scannerLocal = scanner ?: return

        val filter = ScanFilter.Builder()
            .setServiceUuid(ParcelUuid(serviceUuid))
            .build()

        val settingsBuilder = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)

        // set callback type / match mode if API supported
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            settingsBuilder.setMatchMode(ScanSettings.MATCH_MODE_AGGRESSIVE)
        }

        val settings = settingsBuilder.build()
        scannerLocal.startScan(listOf(filter), settings, scanCallback)
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        scanner?.stopScan(scanCallback)
    }
}