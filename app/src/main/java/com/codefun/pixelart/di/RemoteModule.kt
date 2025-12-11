package com.codefun.pixelart.di

import com.codefun.pixelart.data.remote.SampleRemoteData
import com.codefun.pixelart.network.service.API
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RemoteModule {

    @Singleton
    @Provides
    fun provideSampleRemoteData(
        apiService: API
    ): SampleRemoteData {
        return SampleRemoteData(apiService)
    }
}