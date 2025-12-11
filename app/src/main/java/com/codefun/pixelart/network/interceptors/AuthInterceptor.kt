package com.codefun.pixelart.network.interceptors

import android.os.Build
import com.codefun.pixelart.BuildConfig
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.utils.Constant
import com.codefun.pixelart.utils.Constant.EMPTY_STRING
import com.codefun.pixelart.utils.DeviceUtil
import okhttp3.Interceptor
import okhttp3.Response
import kotlin.collections.forEachIndexed
import kotlin.text.indices
import kotlin.text.isNullOrBlank

class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()
        val appVersion = BuildConfig.VERSION_NAME
        val bearerToken =
            if (AppPreferences.accessToken.isNullOrBlank())
                EMPTY_STRING
            else
                "Bearer ${AppPreferences.accessToken}"

        val userId =
            if (AppPreferences.userId.isNullOrBlank())
                EMPTY_STRING
            else
                "${AppPreferences.userId}"

        request = request.newBuilder()
            .header("Accept", "application/json")
            .header("Content-Type", "application/json")
            .header("Authorization", getSafeValue(bearerToken))
            .header("AndroidVersion", Build.VERSION.SDK_INT.toString())
            .header("AppVersion", appVersion)
            .header("DeviceModel", DeviceUtil.getDeviceModel())
            .header("X-User-Id", userId)
            .build()
        return chain.proceed(request)
    }

    private fun getSafeValue(value: String, defaultValue: String = EMPTY_STRING): String {
        value.indices.forEachIndexed { index, _ ->
            val c = value[index]
            if ((c == '\t' || c in '\u0020'..'\u007e').not()) {
                return defaultValue
            }
        }
        return value
    }
}