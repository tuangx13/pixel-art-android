package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class Won(
    @SerializedName("itemId")
    val itemId: Int? = null,
    @SerializedName("label")
    val label: String? = null,
): BaseModel()
