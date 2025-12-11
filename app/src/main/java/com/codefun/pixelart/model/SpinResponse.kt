package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class SpinResponse(
    @SerializedName("spinId")
    val spinId: Int? = null,
    @SerializedName("duplicated")
    val duplicated: Boolean? = null,
    @SerializedName("won")
    val won: Won? = null,
    @SerializedName("rewardType")
    val rewardType: String? = null,
    @SerializedName("rewardValue")
    val rewardValue: Int? = null,
    @SerializedName("rewardMeta")
    val rewardMeta: String? = null,
    @SerializedName("wallet")
    val wallet: Wallet? = null,
    @SerializedName("freeSpinsLeft")
    val freeSpinsLeft: Int? = null,
): BaseModel()
