package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class LoginGGRequest (
    @SerializedName("token")
    val token : String? = null,
): BaseModel()