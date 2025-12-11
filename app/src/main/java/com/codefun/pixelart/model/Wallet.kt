package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class Wallet(
    @SerializedName("user_id")
    val userId: Int? = null,

    @SerializedName("coins")
    var coins: Int? = null,

    @SerializedName("hints")
    val hints: Int? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null
): BaseModel()
