package com.codefun.pixelart.base

import com.codefun.pixelart.R
import com.codefun.pixelart.model.Error
import com.codefun.pixelart.model.Result
import com.codefun.pixelart.utils.LogUtils
import com.codefun.pixelart.utils.getStringExt
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

abstract class BaseRepository {

    suspend inline fun <reified T : Result<*>> safeCallApi(
        defaultErrorMessage: String? = getStringExt(R.string.network_string_default_error),
        crossinline call: suspend () -> Response<T>,
    ): T {
        return withContext(Dispatchers.IO) {
            try {
                val response = call.invoke()
                if (response.isSuccessful) {
                    val result = response.body() ?: createEmptyResult<T>()
                    return@withContext result
                } else {
                    return@withContext handleErrorResponse(response, defaultErrorMessage)
                }
            } catch (e: Exception) {
                return@withContext handleException<T>(e, defaultErrorMessage)
            }
        }
    }

    @PublishedApi
    internal inline fun <reified T : Result<*>> createEmptyResult(): T {
        return try {
            T::class.java.getDeclaredConstructor().newInstance()
        } catch (e: Exception) {
            @Suppress("UNCHECKED_CAST")
            Result<Any>() as T
        }
    }

    @PublishedApi
    internal inline fun <reified T : Result<*>> handleErrorResponse(
        response: Response<T>,
        defaultErrorMessage: String?
    ): T {
        return try {
            val errorBodyString = response.errorBody()?.string()
            var errorMessage = defaultErrorMessage ?: "Unknown error"
            var errorCode = response.code()

            // Parse error từ errorBody
            if (!errorBodyString.isNullOrBlank()) {
                try {
                    // Parse error object từ errorBody
                    val errorResponse = Gson().fromJson(errorBodyString, object : TypeToken<Map<String, Any>>() {}.type) as? Map<String, Any>
                    val errorObject = errorResponse?.get("error") as? Map<String, Any>

                    errorObject?.let { error ->
                        (error["message"] as? String)?.let { msg ->
                            if (msg.isNotBlank()) {
                                errorMessage = msg
                            }
                        }
                        (error["code"] as? Double)?.toInt()?.let { code ->
                            errorCode = code
                        }
                    }
                } catch (e: Exception) {
                    LogUtils.e("Failed to parse error body: ${e.message}")
                }
            }

            return createEmptyResult<T>().apply {
                error = Error(
                    code = errorCode,
                    message = errorMessage
                )
            }
        } catch (e: Exception) {
            LogUtils.e("Error parsing error response: ${e.message}")
            createEmptyResult<T>().apply {
                error = Error(
                    code = response.code(),
                    message = defaultErrorMessage ?: "Parse error"
                )
            }
        }
    }

    @PublishedApi
    internal inline fun <reified T : Result<*>> handleException(
        e: Exception,
        defaultErrorMessage: String?
    ): T {
        FirebaseCrashlytics.getInstance().recordException(e)
        LogUtils.e("API call failed: ${e.stackTraceToString()}")

        val errorCode = when (e) {
            is ConnectException -> Result.Code.ERROR_NETWORK_CONNECTION
            is SocketTimeoutException -> Result.Code.ERROR_TIME_OUT
            is UnknownHostException -> Result.Code.ERROR_NETWORK_CONNECTION
            else -> Result.Code.ERROR
        }

        return createEmptyResult<T>().apply {
            error = Error(
                code = errorCode,
                message = e.localizedMessage ?: defaultErrorMessage ?: "Unknown error"
            )
        }
    }
}

// Extension cho việc xử lý data nếu cần
inline fun <reified T> Result<*>.parseDataAs(): T? {
    return try {
        val json = Gson().toJson(this.data)
        Gson().fromJson(json, T::class.java)
    } catch (e: Exception) {
        LogUtils.e("Failed to parse data: ${e.message}")
        null
    }
}