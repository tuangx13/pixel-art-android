package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class SettingResponse(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("device_id")
    val deviceId: String? = null,
    @SerializedName("username")
    val username: String? = null,
    @SerializedName("password_hash")
    val passwordHash: String? = null,
    @SerializedName("ggId")
    val ggId: String? = null,
    @SerializedName("role")
    val role: String? = null,
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("premium_until")
    val premiumUntil: String? = null,
    @SerializedName("coins")
    val coins: Int? = null,
    @SerializedName("sound")
    val sound: Int? = null,
    @SerializedName("music")
    val music: Int? = null,
    @SerializedName("vibration")
    val vibration: Int? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null,
    @SerializedName("deleted_at")
    val deletedAt: String? = null,
): BaseModel()
