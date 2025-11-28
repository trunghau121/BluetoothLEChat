package com.bluetoothle.di

import android.content.Context
import com.bluetoothle.common.BleManager
import com.bluetoothle.common.BleScanner
import com.bluetoothle.common.PeripheralManager
import com.bluetoothle.data.repository.BleRepositoryImpl
import com.bluetoothle.domain.repository.BleRepository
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
