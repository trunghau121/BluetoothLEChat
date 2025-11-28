package com.bluetoothlechat.presentation.device

import androidx.lifecycle.ViewModel
import com.bluetoothlechat.domain.repository.BleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class DeviceListViewModel @Inject constructor(private val repo: BleRepository) : ViewModel() {
    val devices = repo.scannedDevices
    fun startScan() = repo.startScan()
    fun stopScan() = repo.stopScan()
    fun connect(address: String) = repo.connect(address)
}
