package com.bluetoothle.data.mapper

import com.bluetoothle.common.RawBleDevice
import com.bluetoothle.domain.model.Device

fun RawBleDevice.toDomain(): Device = Device(name = this.name, address = this.address)
