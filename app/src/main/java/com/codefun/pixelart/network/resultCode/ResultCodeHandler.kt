package com.codefun.pixelart.network.resultCode

import android.content.Context
import com.codefun.pixelart.R
import com.codefun.pixelart.network.resultCode.ResultCode.ERROR
import com.codefun.pixelart.network.resultCode.ResultCode.TOO_MANY_REQUESTS
import com.codefun.pixelart.utils.showAlertDialog

object ResultCodeHandler {
    /**
     * show dialog with result code and the default result String if result code has not yet implemented
     */
    fun showDialogWithResultCode(
        context: Context,
        resultCode: String?,
        onClickConfirm: ((String?) -> Unit)? = null
    ) {
        var title = context.getString(R.string.attention)
        var message = context.getString(R.string.notify_system_error)

        // Mapping title and message by result code
        when (resultCode) {
            TOO_MANY_REQUESTS -> {
                title = context.getString(R.string.attention)
                message = context.getString(R.string.too_many_request_otp)
            }
            ERROR -> {
                title = context.getString(R.string.attention)
                message = context.getString(R.string.default_error)
            }
        }

        context.showAlertDialog(
            title = title,
            message = message,
            onPositiveClick = {
                onClickConfirm?.invoke(resultCode)
            }
        )
    }
}