package com.jmanrique.testandrickmorty.di

import com.jmanrique.testandrickmorty.core.connectivity.NetworkMonitor
import com.jmanrique.testandrickmorty.core.connectivity.NetworkMonitorImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ConnectivityModule {

    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(
        networkMonitorImpl: NetworkMonitorImpl
    ): NetworkMonitor
}
