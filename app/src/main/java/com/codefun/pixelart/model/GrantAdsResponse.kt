package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class GrantAdsResponse(
    @SerializedName("itemId")
    val itemId: Int? = null,

    @SerializedName("credits")
    val credits: Int? = null,

    @SerializedName("duplicated")
    val duplicated: Boolean? = null
) : BaseModel()