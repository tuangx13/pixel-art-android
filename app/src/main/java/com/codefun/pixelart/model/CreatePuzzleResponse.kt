package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class CreatePuzzleResponse(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("owner_id")
    val ownerId: Int? = null,
    @SerializedName("pack_id")
    val packId: Int? = null,
    @SerializedName("title")
    val title: String? = null,
    @SerializedName("grid_w")
    val gridW: Int? = null,
    @SerializedName("grid_h")
    val gridH: Int? = null,
    @SerializedName("palette_json")
    val paletteJson: List<String>? = null,
    @SerializedName("description")
    val cells: Cells? = null,
    @SerializedName("preview_url")
    val previewUrl: String? = null,
    @SerializedName("difficulty")
    val difficulty: Int? = null,
    @SerializedName("is_premium")
    val isPremium: Int? = null,
    @SerializedName("meta")
    val meta: Meta? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updatedAt")
    val updatedAt: String? = null,
    @SerializedName("deleted_at")
    val deletedAt: String? = null,
): BaseModel()
