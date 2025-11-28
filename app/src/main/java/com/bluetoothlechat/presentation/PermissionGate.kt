package com.bluetoothlechat.presentation

import android.content.Intent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermissionGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val perms = listOf(android.Manifest.permission.BLUETOOTH_SCAN)
    val state = rememberMultiplePermissionsState(perms)
    when {
        state.allPermissionsGranted -> content()
        state.shouldShowRationale || !state.allPermissionsGranted -> {
            AlertDialog(onDismissRequest = {}, title = { Text("Quyền cần thiết") }, text = { Text("Ứng dụng cần quyền Bluetooth để quét thiết bị.") }, confirmButton = { TextButton(onClick = { state.launchMultiplePermissionRequest() }) { Text("Cho phép") } })
        }
        else -> {
            AlertDialog(onDismissRequest = {}, title = { Text("Quyền bị từ chối") }, text = { Text("Mở cài đặt để cấp quyền") }, confirmButton = { TextButton(onClick = { val i = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                "package:${context.packageName}".toUri()); context.startActivity(i) }) { Text("Mở cài đặt") } })
        }
    }
}
