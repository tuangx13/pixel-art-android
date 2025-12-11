package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("device_id")
    val deviceId: String? = null,

    @SerializedName("username")
    val username: String? = null,

    @SerializedName("email")
    val email: String? = null,

    @SerializedName("ggId")
    val ggId: String? = null,

    @SerializedName("role")
    val role: String? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("premium_until")
    val premiumUntil: String? = null,

    @SerializedName("sound")
    val sound: Int? = null,

    @SerializedName("wallet")
    var wallet: Wallet? = null,

    @SerializedName("music")
    val music: Int? = null,

    @SerializedName("vibration")
    val vibration: Int? = null,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null,
): BaseModel()
