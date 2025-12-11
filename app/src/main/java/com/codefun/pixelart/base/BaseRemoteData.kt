package com.codefun.pixelart.base

import com.codefun.pixelart.R
import com.codefun.pixelart.network.resultCode.ResultCode.ERROR
import com.codefun.pixelart.utils.LogUtils
import com.codefun.pixelart.utils.getStringExt
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.net.ConnectException
import java.net.UnknownHostException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import retrofit2.Response

abstract class BaseRemoteData {

    suspend inline fun <reified T : BaseResponseModel<*>> safeCallApi(
        crossinline call: suspend () -> Response<T>,
        defaultErrorMessage: String? = getStringExt(R.string.default_error)
    ): T {
        return withContext(Dispatchers.IO) {
            try {
                val response = call.invoke()
                val resultSuccess = response.body() ?: T::class.java.newInstance()

                if (response.isSuccessful) {
                    return@withContext resultSuccess
                } else {
                    val type = object : TypeToken<T>() {}.type
                    val resultError: T = Gson().fromJson(response.errorBody()?.string(), type)
                    with(resultError.status.message) {
                        return@with if (isBlank() && !defaultErrorMessage.isNullOrBlank()) {
                            defaultErrorMessage
                        } else {
                            this
                        }
                    }
                    return@withContext resultError
                }
            } catch (e: Exception) {
                FirebaseCrashlytics.getInstance().recordException(e)
                LogUtils.e(e.stackTraceToString())
                val response = T::class.java.newInstance()
                response.status.code = ERROR

                if (e is ConnectException || e is UnknownHostException) {
                    response.status.message = getStringExt(R.string.connection_timeout)
                } else {
                    response.status.message =
                        defaultErrorMessage ?: getStringExt(R.string.default_error)
                }
                return@withContext response
            }
        }
    }

    suspend inline fun <reified T : BaseResponseModel<*>> safeCallApiWithFlow(
        crossinline call: suspend () -> Response<T>,
        defaultErrorMessage: String? = getStringExt(R.string.default_error)
    ): Flow<T> = flow {
        val response = safeCallApi(
            call = { call.invoke() },
            defaultErrorMessage = defaultErrorMessage
        )
        emit(response)
    }
}
