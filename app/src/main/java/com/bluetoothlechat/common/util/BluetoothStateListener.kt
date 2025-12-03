package com.bluetoothlechat.common.util

import android.bluetooth.BluetoothAdapter
import android.content.IntentFilter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.bluetoothlechat.common.bluetooth.BluetoothStateReceiver

@Composable
fun BluetoothStateListener(onBluetoothOff: EmptyFunc) {
    val context = LocalContext.current
    val bluetoothState = remember { mutableIntStateOf(BluetoothAdapter.STATE_OFF) }

    DisposableEffect(Unit) {
        val receiver = BluetoothStateReceiver { state ->
            bluetoothState.intValue = state
            if (state == BluetoothAdapter.STATE_OFF) {
                onBluetoothOff()
            }
        }
        val filter = IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED)
        context.registerReceiver(receiver, filter)

        onDispose {
            context.unregisterReceiver(receiver)
        }
    }
}