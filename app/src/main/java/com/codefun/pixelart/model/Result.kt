package com.codefun.pixelart.model

import com.google.gson.annotations.SerializedName

/**
 * A generic class that holds a value with its loading status.
 *
 * Result is usually created by the Repository classes where they return
 * `LiveData<Result<T>>` to pass back the latest data to the UI with its fetch status.
 */

data class Result<T>(
    @SerializedName("data")
    var data: T? = null,
    @SerializedName("paging")
    var paging: Paging? = null,
    @SerializedName("error")
    var error: Error? = null // Nếu API lỗi thì sẽ có object error
) {
    fun isSuccessful(): Boolean = error == null
    object Code {
        const val SUCCESS = 200
        const val ERROR = -1
        const val ERROR_NETWORK_CONNECTION = -2
        const val ERROR_TIME_OUT = -3
    }
}
