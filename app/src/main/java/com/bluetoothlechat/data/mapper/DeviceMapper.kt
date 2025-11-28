package com.bluetoothlechat.data.mapper

import com.bluetoothlechat.common.bluetooth.RawBleDevice
import com.bluetoothlechat.domain.model.Device

fun RawBleDevice.toDomain(): Device = Device(name = this.name, address = this.address)
