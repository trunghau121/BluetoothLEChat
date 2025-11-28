package com.bluetoothlechat.common.components

import android.bluetooth.BluetoothAdapter
import android.content.IntentFilter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.bluetoothlechat.common.bluetooth.BluetoothStateReceiver
import com.bluetoothlechat.common.util.EmptyFunc

@Composable
fun BluetoothStateListener(onBluetoothOff: EmptyFunc) {
    val context = LocalContext.current
    val bluetoothState = remember { mutableStateOf(BluetoothAdapter.STATE_OFF) }

    DisposableEffect(Unit) {
        val receiver = BluetoothStateReceiver { state ->
            bluetoothState.value = state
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