package com.codefun.pixelart.model

import com.google.gson.annotations.SerializedName

data class ClaimX2Request(
    @SerializedName("ad_coin_event_id")
    private val adCoinEventId : Int? = null
)