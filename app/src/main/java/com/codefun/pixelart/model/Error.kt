package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class Error(
    @SerializedName("code")
    val code : Int? = null,
    @SerializedName("message")
    val message : String? = null,
    @SerializedName("type")
    val type: String? = null
): BaseModel()