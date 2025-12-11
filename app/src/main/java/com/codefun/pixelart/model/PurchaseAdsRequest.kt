package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class PurchaseAdsRequest(
    @SerializedName("itemId")
    val itemId: Int? = null,
    @SerializedName("clientOrderId")
    val clientOrderId: String? = null
) : BaseModel()