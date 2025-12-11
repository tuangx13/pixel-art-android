package com.codefun.pixelart.network


import com.codefun.pixelart.BuildConfig
import com.codefun.pixelart.network.interceptors.AuthInterceptor
import com.codefun.pixelart.network.interceptors.TokenExpiredInterceptor
import com.codefun.pixelart.network.interceptors.TokenRefreshInterceptor
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkClient {
    const val URL_REQUEST = "https://pixel-api.solarsoft.info/api/v1/"

    private const val TIME = 30L

    private fun okHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor()
        if (BuildConfig.DEBUG) {
            loggingInterceptor.level = HttpLoggingInterceptor.Level.BODY
        } else {
            loggingInterceptor.level = HttpLoggingInterceptor.Level.NONE
        }

        return OkHttpClient.Builder()
            .connectTimeout(TIME, TimeUnit.SECONDS)
            .readTimeout(TIME, TimeUnit.SECONDS)
            .writeTimeout(TIME, TimeUnit.SECONDS)
            .connectionPool(ConnectionPool(5, 5, TimeUnit.MINUTES))
            .protocols(listOf(Protocol.HTTP_2, Protocol.HTTP_1_1))

            // Application interceptors
            .addInterceptor(loggingInterceptor)
            .addInterceptor(AuthInterceptor())

            // Network interceptors
            .addNetworkInterceptor(TokenExpiredInterceptor())

            // Authenticator (handles 401)
            .authenticator(TokenRefreshInterceptor())
            .build()
    }

    val gson: Gson = GsonBuilder()
        .setLenient()
        .create()

    fun getInstance(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(URL_REQUEST)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .client(okHttpClient())
            .build()
    }
}