package com.bluetoothlechat.presentation.peripheral

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.bluetoothlechat.common.util.EmptyFunc

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeripheralScreen(viewModel: PeripheralViewModel = hiltViewModel(), onBack: EmptyFunc) {
    val incoming = remember { viewModel.incoming }
    val events = remember { viewModel.events }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { viewModel.startAdvertising() }) {
                Text("Start Advertise")
            }
            OutlinedButton(onClick = {
                viewModel.stopAdvertising()
            }) {
                Text("Stop")
            }
            Spacer(Modifier.weight(1f))
            Button(onClick = onBack) { Text("Back") }
        }

        Spacer(Modifier.height(12.dp))
        Text("Incoming messages:")

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(incoming) { m ->
                Text(m, modifier = Modifier.padding(6.dp))
            }
        }

        Text("Events:")
        LazyColumn(modifier = Modifier.height(120.dp)) {
            items(events) { e ->
                Text(e, modifier = Modifier.padding(4.dp))
            }
        }

        Row {
            var out by remember { mutableStateOf("") }
            OutlinedTextField(
                value = out,
                onValueChange = { out = it },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    if (out.isNotBlank()) {
                        viewModel.notifyToCentral(out)
                        out = ""
                    }
                }
            ) {
                Text("Send Notify")
            }
        }
    }
}
