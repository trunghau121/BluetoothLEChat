package com.bluetoothlechat.presentation.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.bluetoothlechat.MainActivity
import com.bluetoothlechat.presentation.chat.ChatScreen
import com.bluetoothlechat.presentation.device.DeviceListScreen
import com.bluetoothlechat.presentation.mode.ModeSelectScreen
import com.bluetoothlechat.presentation.peripheral.PeripheralScreen
import com.bluetoothlechat.presentation.theme.AppTheme

@Composable
fun NavigationRoot() {
    AppTheme {
        Surface(
            modifier = Modifier.safeDrawingPadding(),
            color = MaterialTheme.colorScheme.background
        ) {
            val backStack = rememberNavBackStack(Screen.Mode)
            val activity = LocalActivity.current as? MainActivity

            NavDisplay(
                backStack = backStack,
                entryProvider = entryProvider {
                    entry<Screen.Mode> {
                        ModeSelectScreen(
                            onSelectCentral = {
                                if (activity?.checkBluetoothEnable() == true) {
                                    backStack.add(Screen.DeviceList)
                                }
                            },
                            onSelectPeripheral = {
                                if (activity?.checkBluetoothEnable() == true) {
                                    backStack.add(Screen.Peripheral)
                                }
                            }
                        )
                    }

                    entry<Screen.DeviceList> {
                        PermissionGate {
                            DeviceListScreen(onDeviceSelected = { name ->
                                if (activity?.checkBluetoothEnable() == true) {
                                    backStack.add(Screen.Chat(name = name))
                                }
                            })
                        }
                    }

                    entry<Screen.Peripheral> {
                        PeripheralScreen(onBack = { backStack.removeLastOrNull() })
                    }

                    entry<Screen.Chat> (
                        metadata = mapOf("extraDataKey" to "extraDataValue")
                    ) { data ->
                        ChatScreen(
                            nameDevice = data.name,
                            onBack = { backStack.removeLastOrNull() }
                        )
                    }
                },
                transitionSpec = {
                    // Slide in from right when navigating forward
                    slideInHorizontally(initialOffsetX = { it }) togetherWith
                            slideOutHorizontally(targetOffsetX = { -it })
                },
                popTransitionSpec = {
                    // Slide in from left when navigating back
                    slideInHorizontally(initialOffsetX = { -it }) togetherWith
                            slideOutHorizontally(targetOffsetX = { it })
                },
                predictivePopTransitionSpec = {
                    // Slide in from left when navigating back
                    slideInHorizontally(initialOffsetX = { -it }) togetherWith
                            slideOutHorizontally(targetOffsetX = { it })
                }
            )
        }
    }
}
