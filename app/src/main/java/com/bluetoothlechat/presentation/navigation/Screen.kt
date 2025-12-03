package com.bluetoothlechat.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

data object Screen {
    @Serializable
    data object Mode : NavKey

    @Serializable
    data object DeviceList : NavKey

    @Serializable
    data object Peripheral : NavKey

    @Serializable
    data class Chat(val name: String) : NavKey
}