package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class PastChallenge(
    @SerializedName("challenge_id")
    val challengeId: Int? = null,
    @SerializedName("date")
    val date: String? = null,
    @SerializedName("puzzle_id")
    val puzzleId: Int? = null,
    @SerializedName("challenge_deleted_at")
    val challengeDeletedAt: String? = null,
    @SerializedName("title")
    val title: String? = null,
    @SerializedName("preview_url")
    val previewUrl: String? = null,
    @SerializedName("grid_w")
    val gridW: Int? = null,
    @SerializedName("grid_h")
    val gridH: Int? = null,
    @SerializedName("difficulty")
    val difficulty: Int? = null,
    @SerializedName("is_premium")
    val isPremium: Int? = null,
    @SerializedName("meta")
    val meta: Meta? = null,
    @SerializedName("puzzle_created_at")
    val puzzleCreatedAt: String? = null,
    @SerializedName("puzzle_updated_at")
    val puzzleUpdatedAt: String? = null,
): BaseModel()
