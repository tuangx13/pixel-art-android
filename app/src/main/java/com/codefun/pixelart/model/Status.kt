package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.network.resultCode.ResultCode.FAIL
import com.codefun.pixelart.utils.EMPTY_STRING
import com.google.gson.annotations.SerializedName

data class Status(
    @SerializedName(value = "code")
    var code: String = FAIL,
    @SerializedName(value = "message")
    var message: String = EMPTY_STRING
) : BaseModel()
