package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class RefreshTokenRequest (
    @SerializedName("refreshToken")
    val refreshToken : String? = null
): BaseModel()