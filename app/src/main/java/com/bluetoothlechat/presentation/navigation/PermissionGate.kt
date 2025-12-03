package com.bluetoothlechat.presentation.navigation

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import com.bluetoothlechat.common.util.EmptyCompose
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermissionGate(content: EmptyCompose) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        content()
        return
    }

    val context = LocalContext.current
    val perms = listOf(Manifest.permission.BLUETOOTH_SCAN)
    val state = rememberMultiplePermissionsState(perms)
    when {
        state.allPermissionsGranted -> content()
        state.shouldShowRationale || !state.allPermissionsGranted -> {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Permission") },
                text = { Text("The app needs Bluetooth permission to scan the device") },
                confirmButton = {
                    TextButton(onClick = { state.launchMultiplePermissionRequest() }) {
                        Text("Allow")
                    }
                })
        }

        else -> {
            AlertDialog(
                onDismissRequest = {},
                title = {
                    Text("Permission rejected")
                },
                text = { Text("Open Permission setting") },
                confirmButton = {
                    TextButton(onClick = {
                        val i = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            "package:${context.packageName}".toUri()
                        )
                        context.startActivity(i)
                    }) {
                        Text("Open Setting")
                    }
                })
        }
    }
}
