package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class UserPuzzle(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("user_id")
    val userId: Int? = null,
    @SerializedName("puzzle_id")
    val puzzleId: Int? = null,
    @SerializedName("percent")
    val percent: Int? = null,
    @SerializedName("coins")
    val coins: Int? = null,
    @SerializedName("claimed")
    val claimed: Int? = null,
    @SerializedName("time_spent_sec")
    val timeSpentSec: Int? = null,
    @SerializedName("painted_bitset")
    val paintedBitset: PaintedBitSet? = null,
    @SerializedName("last_played_at")
    val lastPlayedAt: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null,
    @SerializedName("deleted_at")
    val deletedAt: String? = null
): BaseModel()
