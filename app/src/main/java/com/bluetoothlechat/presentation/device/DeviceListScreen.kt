package com.bluetoothlechat.presentation.device

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.bluetoothlechat.common.util.ParamFunc
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import kotlinx.coroutines.launch

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun DeviceListScreen(
    viewModel: DeviceListViewModel = hiltViewModel(),
    onDeviceSelected: ParamFunc<String>
) {
    val context = LocalContext.current

    val blePermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) listOf(
        Manifest.permission.BLUETOOTH_SCAN,
        Manifest.permission.BLUETOOTH_CONNECT
    ) else listOf(Manifest.permission.ACCESS_FINE_LOCATION)
    val permissionState = rememberMultiplePermissionsState(blePermissions)

    var showRationale by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    when {
        permissionState.allPermissionsGranted -> DeviceListContent(viewModel, onDeviceSelected)
        permissionState.shouldShowRationale -> showRationale = true
        !permissionState.allPermissionsGranted -> if (!permissionState.shouldShowRationale) {
            showSettingsDialog = true
        }
    }

    if (showRationale) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Bluetooth permissions") },
            text = { Text("The app needs Bluetooth permissions to scan and connect BLE device to chat") },
            confirmButton = {
                TextButton(onClick = {
                    showRationale = false
                    permissionState.launchMultiplePermissionRequest()
                }) {
                    Text("Allow")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRationale = false }) {
                    Text("Close")
                }
            })
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Permission rejected") },
            text = { Text("You have rejected the permission. Open Setting to allow permission") },
            confirmButton = {
                TextButton(onClick = {
                    showSettingsDialog = false
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        "package:${context.packageName}".toUri()
                    )
                    context.startActivity(intent)
                }) { Text("Open Setting") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showSettingsDialog = false
                }) { Text("Cancel") }
            })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeviceListContent(viewModel: DeviceListViewModel, onDeviceSelected: ParamFunc<String>) {
    val devices by viewModel.devices.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    Scaffold(topBar = { TopAppBar(title = { Text("BLE Devices") }) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = viewModel::startScan) {
                    Text(
                        "Scan"
                    )
                }
                OutlinedButton(onClick = viewModel::stopScan) { Text("Stop") }
            }
            Spacer(Modifier.height(16.dp))
            if (devices.isEmpty()) Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Device not found")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(devices) { d ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.connect(d.address)
                                    scope.launch {
                                        onDeviceSelected(d.name ?: "Unknown")
                                    }
                                }
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(
                                    d.name ?: "Unknown",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(d.address, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
