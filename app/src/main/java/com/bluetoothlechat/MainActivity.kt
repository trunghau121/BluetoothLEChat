package com.bluetoothlechat

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.bluetoothle.presentation.NavigationRoot
import dagger.hilt.android.AndroidEntryPoint
import kotlin.collections.plusAssign
import kotlin.collections.toTypedArray

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val enableBluetoothLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { }

    private val requestPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        splash.setKeepOnScreenCondition { false }

        val btAdapter = BluetoothAdapter.getDefaultAdapter()
        if (btAdapter != null && !btAdapter.isEnabled) {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            enableBluetoothLauncher.launch(enableBtIntent)
        }

        val perms = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            perms plusAssign Manifest.permission.BLUETOOTH_SCAN
            perms plusAssign Manifest.permission.BLUETOOTH_CONNECT
            perms plusAssign Manifest.permission.BLUETOOTH_ADVERTISE
        }
        perms plusAssign Manifest.permission.ACCESS_FINE_LOCATION
        requestPermissions.launch(perms.toTypedArray())

        setContent {
            NavigationRoot()
        }
    }
}
