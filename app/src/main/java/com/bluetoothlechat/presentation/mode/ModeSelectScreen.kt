package com.bluetoothlechat.presentation.mode

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bluetoothlechat.common.util.EmptyFunc

@Composable
fun ModeSelectScreen(onSelectCentral: EmptyFunc, onSelectPeripheral: EmptyFunc) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Choose mode", modifier = Modifier.padding(bottom = 24.dp))
            Button(
                onClick = onSelectCentral,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text("Central (Scan & Connect)")
            }
            Button(
                onClick = onSelectPeripheral,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text("Peripheral (Advertise & Serve)")
            }
        }
    }
}
