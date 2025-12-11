package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class Pack(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("slug")
    val slug: String? = null,
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("cover_url")
    val coverUrl: String? = null,
    @SerializedName("is_premium")
    val isPremium: Int? = null,
    @SerializedName("price_cents")
    val priceCents: Int? = null,
    @SerializedName("tags")
    val tags: List<String>? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null,
    @SerializedName("deleted_at")
    val deletedAt: String? = null,
): BaseModel()
