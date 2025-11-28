package com.bluetoothlechat.di

import android.content.Context
import com.bluetoothlechat.common.bluetooth.BleManager
import com.bluetoothlechat.common.bluetooth.BleScanner
import com.bluetoothlechat.common.bluetooth.PeripheralManager
import com.bluetoothlechat.data.repository.BleRepositoryImpl
import com.bluetoothlechat.domain.repository.BleRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BleModule {
    companion object {
        @Provides @Singleton fun provideBleScanner(@ApplicationContext context: Context): BleScanner = BleScanner(context)
        @Provides @Singleton fun provideBleManager(@ApplicationContext context: Context): BleManager = BleManager(context)
        @Provides @Singleton fun providePeripheralManager(@ApplicationContext context: Context): PeripheralManager = PeripheralManager(context)
    }
    @Binds abstract fun bindBleRepository(impl: BleRepositoryImpl): BleRepository
}
