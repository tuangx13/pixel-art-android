package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class UseToolRequest(
    @SerializedName("tool")
    val tool: String? = null,
): BaseModel()
