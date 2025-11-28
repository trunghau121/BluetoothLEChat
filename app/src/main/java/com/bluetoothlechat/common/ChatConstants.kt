package com.bluetoothlechat.common

import java.util.UUID

// Chat service & characteristics used for Peripheral <-> Central chat
val CHAT_SERVICE_UUID: UUID = UUID.fromString("0000aaaa-0000-1000-8000-00805f9b34fb")
val CHAT_WRITE_CHAR_UUID: UUID = UUID.fromString("0000aa01-0000-1000-8000-00805f9b34fb")
val CHAT_NOTIFY_CHAR_UUID: UUID = UUID.fromString("0000aa02-0000-1000-8000-00805f9b34fb")

// For central BleManager defaults (point to chat service)
val SERVICE_UUID = CHAT_SERVICE_UUID
val CHAR_UUID = CHAT_NOTIFY_CHAR_UUID // we will subscribe to notify char
val WRITE_CHAR_UUID = CHAT_WRITE_CHAR_UUID // central writes to this char
