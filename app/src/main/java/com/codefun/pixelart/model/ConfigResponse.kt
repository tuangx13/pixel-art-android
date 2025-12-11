package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class ConfigResponse(
    @SerializedName("wheel")
    val wheel: Wheel? = null,
    @SerializedName("items")
    val items: List<Item>? = null,
    @SerializedName("freeSpinsLeft")
    val freeSpinsLeft: Int? = null,
): BaseModel()
