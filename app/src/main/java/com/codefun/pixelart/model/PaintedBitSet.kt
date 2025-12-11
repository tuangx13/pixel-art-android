package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class PaintedBitSet(
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("data")
    val data: List<Int>? = null,
): BaseModel()
