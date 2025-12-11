package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class Meta(
    @SerializedName("artist")
    val artist: String? = null
): BaseModel()
