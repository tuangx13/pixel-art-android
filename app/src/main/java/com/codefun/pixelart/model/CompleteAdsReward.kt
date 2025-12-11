package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName


data class CompleteAdsRewardRequest(
    @SerializedName("token")
    val token: String? = null,

    @SerializedName("idempotencyKey")
    val idempotencyKey: String? = null,

    @SerializedName("network")
    val network: String? = null,

    @SerializedName("adUnitId")
    val adUnitId: String? = null,

    @SerializedName("meta")
    val meta: AdsMeta? = null,

    @SerializedName("user_puzzle_id")
    val userPuzzleId : Int? = null
): BaseModel()

data class CompleteAdsRewardResponse(
    @SerializedName("coinsGranted")
    val coinsGranted: Int? = null,

    @SerializedName("ad_coin_event_id")
    val adCoinEventId: Int? = null,

    @SerializedName("duplicated")
    val duplicated: Boolean? = null,

    @SerializedName("balance")
    val balance : Int? = null
) : BaseModel()