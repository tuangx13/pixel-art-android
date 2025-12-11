package com.codefun.pixelart.network.interceptors

import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseRepository
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.model.RefreshTokenRequest
import com.codefun.pixelart.network.NetworkClient
import com.codefun.pixelart.network.service.API
import com.codefun.pixelart.utils.MainEvent
import com.codefun.pixelart.utils.MainEventDispatcher
import com.codefun.pixelart.utils.getStringExt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.util.concurrent.locks.ReentrantLock
import javax.inject.Inject
import kotlin.concurrent.withLock

class TokenRefreshInterceptor : Authenticator, BaseRepository() {

    private val api: API by lazy {
        NetworkClient.getInstance().create(API::class.java)
    }

    companion object {
        private const val MAX_RETRY_COUNT = 2
        private const val HEADER_AUTHORIZATION = "Authorization"
        private const val BEARER_PREFIX = "Bearer "

        // ✅ FIXED: Static lock cho thread safety
        private val refreshLock = ReentrantLock()
    }

    private val Response.retryCount: Int
        get() {
            var currentResponse = priorResponse
            var result = 0
            while (currentResponse != null) {
                result++
                currentResponse = currentResponse.priorResponse
            }
            return result
        }

    override fun authenticate(route: Route?, response: Response): Request? {
        val currentAccessToken = AppPreferences.accessToken
        val refreshToken = AppPreferences.refreshToken

        if (response.retryCount > MAX_RETRY_COUNT || refreshToken == null) {
            handleAuthFailure("Max retry exceeded or no refresh token")
            return null
        }

        return refreshLock.withLock {
            val newAccessToken = AppPreferences.accessToken

            // Kiểm tra xem token đã được refresh bởi thread khác chưa
            if (newAccessToken != currentAccessToken && !newAccessToken.isNullOrEmpty()) {
                return@withLock createRequestWithToken(response.request, newAccessToken)
            }

            // Thực hiện refresh token
            val updatedAccessToken = runBlocking {
                refreshAccessToken()
            }

            if (updatedAccessToken != null) {
                createRequestWithToken(response.request, updatedAccessToken)
            } else {
                handleAuthFailure("Token refresh failed")
                null
            }
        }
    }

    // ✅ IMPROVED: Tên method rõ ràng hơn
    private fun createRequestWithToken(
        originalRequest: Request,
        accessToken: String
    ): Request {
        return originalRequest.newBuilder()
            .header(HEADER_AUTHORIZATION, "$BEARER_PREFIX$accessToken")
            .build()
    }

    private suspend fun refreshAccessToken(): String? {
        val refreshToken = AppPreferences.refreshToken

        if (refreshToken == null) {
            return null
        }

        return try {
            // ✅ FIXED: Sử dụng refresh token đúng cách
            val request = RefreshTokenRequest(
                refreshToken = refreshToken  // Dùng refresh token, KHÔNG phải access token
            )

            val response = safeCallApi { api.refreshToken(request) }

            if (response.isSuccessful()) {
                val tokenData = response.data

                if (tokenData?.accessToken != null) {
                    // ✅ FIXED: Lưu đúng loại token
                    AppPreferences.accessToken = tokenData.accessToken

                    // ✅ ADDED: Lưu refresh token mới nếu có (token rotation)
                    tokenData.refreshToken?.let { newRefreshToken ->
                        AppPreferences.refreshToken = newRefreshToken
                    }

                    tokenData.accessToken
                } else {
                    null
                }
            } else {
                // Refresh thất bại
                null
            }
        } catch (e: Exception) {
            // Log error nếu cần
            null
        }
    }

    private fun handleAuthFailure(reason: String) {
        // Clear tất cả tokens
        AppPreferences.accessToken = null
        AppPreferences.refreshToken = null

        // ✅ FIXED: Wrap trong coroutine scope
        GlobalScope.launch(Dispatchers.Main) {
            // Notify UI về việc logout
            MainEventDispatcher.dispatchEvent(
                MainEvent.ShowToastMessage(getStringExt(R.string.token_expire))
            )
        }
    }
}