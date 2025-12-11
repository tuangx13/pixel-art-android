package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("username")
    val username : String? = null,
    @SerializedName("password")
    val password : String? = null,
): BaseModel()