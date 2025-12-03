package com.bluetoothlechat.common.bluetooth

import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.bluetoothlechat.common.util.ParamFunc

class BluetoothStateReceiver(private val onBluetoothStateChanged: ParamFunc<Int>) : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == BluetoothAdapter.ACTION_STATE_CHANGED) {
            val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
            onBluetoothStateChanged(state)
        }
    }
}