package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class MyWorkResponse(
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
    val paintedBitSet: PaintedBitSet? = null,
    @SerializedName("last_played_at")
    val lastPlayedAt: String? = null,
    @SerializedName("puzzle_title")
    val puzzleTitle: String? = null,
    @SerializedName("puzzle_preview_url")
    val puzzlePreviewUrl: String? = null,
    @SerializedName("puzzle_palette_json")
    val puzzlePaletteJson: List<String>? = null,
    @SerializedName("puzzle_cells")
    val puzzleCells: Cells? = null,
    @SerializedName("puzzle_grid_w")
    val puzzleGridW: Int? = null,
    @SerializedName("puzzle_grid_h")
    val puzzleGridH: Int? = null,
    @SerializedName("puzzle_is_premium")
    val puzzleIsPremium: Int? = null,
    @SerializedName("puzzle_difficulty")
    val puzzleDifficulty: Int? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null,
    @SerializedName("deleted_at")
    val deletedAt: String? = null,
): BaseModel()