package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class Item(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("label")
    val label: String? = null,
    @SerializedName("weight")
    val weight: Int? = null,
    @SerializedName("rewardType")
    val rewardType: String? = null,
    @SerializedName("rewardValue")
    val rewardValue: Int? = null,
    @SerializedName("rewardMeta")
    val rewardMeta: String? = null,
    @SerializedName("color")
    val color: String? = null,
): BaseModel()
