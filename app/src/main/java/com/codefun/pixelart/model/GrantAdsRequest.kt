package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class GrantAdsRequest(
    @SerializedName("itemId")
    val itemId: Int? = null,

    @SerializedName("network")
    val network: String? = null,

    @SerializedName("adUnitId")
    val adUnitId: String? = null,

    @SerializedName("idempotencyKey")
    val idempotencyKey: String? = null,

    @SerializedName("meta")
    val meta: AdsMeta? = null
): BaseModel()

data class AdsMeta(
    @SerializedName("reward")
    val reward: String? = null
): BaseModel()