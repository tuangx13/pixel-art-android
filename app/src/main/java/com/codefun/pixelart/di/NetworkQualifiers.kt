package com.codefun.pixelart.di

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class StandardOkHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RefreshTokenOkHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class LocalizeOkHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class StandardRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RefreshTokenRetrofit
