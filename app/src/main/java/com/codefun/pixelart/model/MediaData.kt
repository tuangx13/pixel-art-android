package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class CreateResponse(
    @SerializedName("path")
    val path: String? = null,
    @SerializedName("url")
    val url: String? = null
): BaseModel()