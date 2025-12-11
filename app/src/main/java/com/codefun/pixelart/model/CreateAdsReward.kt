package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName


data class CreateAdsRewardRequest(
    @SerializedName("nonce")
    val nonce: Long? = null,

    @SerializedName("network")
    val network: String? = null,

    @SerializedName("adUnitId")
    val adUnitId: String? = null
): BaseModel()

data class CreateAdsRewardResponse(
    @SerializedName("token")
    val token: String? = null,

    @SerializedName("issuedAt")
    val issuedAt: String? = null, // ISO 8601 format: "2025-10-17T14:24:42.316Z"

    @SerializedName("expiresAt")
    val expiresAt: String? = null // ISO 8601 format: "2025-10-17T14:27:42.316Z"
): BaseModel()