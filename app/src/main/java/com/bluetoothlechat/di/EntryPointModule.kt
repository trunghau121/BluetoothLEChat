package com.bluetoothlechat.di

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.bluetoothlechat.common.bluetooth.BleManager
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface EntryPointModule {
    fun provideBleManager(): BleManager
}

@Composable
fun entryPointAccessors(): EntryPointModule {
    val context = LocalContext.current
    return getEntryPointAccessors(context)
}

private fun getEntryPointAccessors(context: Context): EntryPointModule {
    return EntryPointAccessors.fromApplication(context, EntryPointModule::class.java)
}