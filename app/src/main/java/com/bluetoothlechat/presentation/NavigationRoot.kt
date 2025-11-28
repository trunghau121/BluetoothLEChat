package com.bluetoothlechat.presentation

import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bluetoothlechat.presentation.chat.ChatScreen
import com.bluetoothlechat.presentation.device.DeviceListScreen
import com.bluetoothlechat.presentation.mode.ModeSelectScreen
import com.bluetoothlechat.presentation.peripheral.PeripheralScreen
import com.bluetoothlechat.presentation.splash.SplashScreenRoot
import com.bluetoothlechat.presentation.theme.AppTheme

@Composable
fun NavigationRoot() {
    AppTheme {
        Surface(
            modifier = Modifier.safeDrawingPadding(),
            color = MaterialTheme.colorScheme.background
        ) {
            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = "splash") {
                composable("mode") {
                    ModeSelectScreen(
                        onSelectCentral = { navController.navigate("device_list") },
                        onSelectPeripheral = { navController.navigate("peripheral") })
                }
                composable("device_list") {
                    PermissionGate {
                        DeviceListScreen(onDeviceSelected = { address ->
                            navController.navigate(
                                "chat/$address"
                            )
                        })
                    }
                }
                composable("peripheral") { PeripheralScreen(onBack = { navController.popBackStack() }) }
                composable("chat/{address}") { backStackEntry ->
                    val address = backStackEntry.arguments?.getString("address") ?: ""; ChatScreen(
                    nameDevice = address,
                    onBack = { navController.popBackStack() })
                }
                composable("splash") {
                    SplashScreenRoot(onFinished = {
                        navController.navigate("mode") {
                            popUpTo(
                                "splash"
                            ) { inclusive = true }
                        }
                    })
                }
            }
        }
    }
}
