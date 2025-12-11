package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class SpinRequest(
    @SerializedName("wheel")
    val wheel: String? = null,
    @SerializedName("costType")
    val costType: String? = null,
    @SerializedName("idempotencyKey")
    val idempotencyKey: String? = null,
): BaseModel()
