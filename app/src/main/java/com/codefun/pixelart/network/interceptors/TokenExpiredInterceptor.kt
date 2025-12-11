package com.codefun.pixelart.network.interceptors

import com.google.firebase.crashlytics.FirebaseCrashlytics
import okhttp3.Interceptor
import okhttp3.Response

class TokenExpiredInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        // In the case access token expired, change response code 400 -> 401, to trigger Authenticator
        return if (response.code != TOKEN_EXPIRE_CODE) {
            response
        } else {
            try {
                response.newBuilder().code(TOKEN_EXPIRE_CODE).build()
            } catch (e: Exception) {
                FirebaseCrashlytics.getInstance().recordException(e)
                response
            }
        }
    }

    companion object {
        const val TOKEN_EXPIRE_CODE = 401
    }
}
