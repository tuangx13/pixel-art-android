package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class RefreshTokenResponse (
    @SerializedName("accessToken")
    val accessToken : String? = null,
    @SerializedName("refreshToken")
    val refreshToken : String? = null,
): BaseModel()