package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class StartRequest(
    @SerializedName("device_id")
    val deviceId: String? = null,
    @SerializedName("locale")
    val locale: String? = null,
): BaseModel()
