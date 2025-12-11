package com.codefun.pixelart.di


import com.codefun.pixelart.BuildConfig
import com.codefun.pixelart.R
import com.codefun.pixelart.network.NetworkClient
import com.codefun.pixelart.network.interceptors.TokenExpiredInterceptor
import com.codefun.pixelart.network.interceptors.TokenRefreshInterceptor
import com.codefun.pixelart.network.service.API
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.firebase.remoteconfig.ktx.remoteConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Dispatcher
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton
import kotlin.jvm.java

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val MINIMUM_FETCH_INTERVAL = 30L
    private const val MINIMUM_FETCH_INTERVAL_PROD = 300L

    @Singleton
    @Provides
    fun provideFirebaseRemoteConfig() =
        Firebase.remoteConfig.apply {
            setDefaultsAsync(R.xml.network_remote_configs_default)
        }

    @Singleton
    @Provides
    fun provideRemoteConfigSettings() = FirebaseRemoteConfigSettings.Builder()
        .apply {
            minimumFetchIntervalInSeconds = if (BuildConfig.DEBUG) MINIMUM_FETCH_INTERVAL
            else MINIMUM_FETCH_INTERVAL_PROD
        }
        .build()

    @Provides
    fun provideTokenExpiredInterceptor(): TokenExpiredInterceptor =
        TokenExpiredInterceptor()

    @Provides
    fun provideTokenRefreshInterceptor(): TokenRefreshInterceptor =
        TokenRefreshInterceptor()

    @Provides
    @Singleton
    fun provideDispatcher(): Dispatcher {
        val dispatcher = Dispatcher().apply {
            maxRequests = 1
        }
        return dispatcher
    }

    @Provides
    fun provideGsonConverterFactory(): GsonConverterFactory = GsonConverterFactory.create()

    @Provides
    @Singleton
    fun provideApiService(): API {
        return NetworkClient.getInstance().create(API::class.java)
    }
}