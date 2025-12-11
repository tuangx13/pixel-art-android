package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class UpdatePuzzleRequest(
    @SerializedName("puzzle_id")
    val puzzleId: Int? = null,
    @SerializedName("percent")
    val percent: Int? = null,
    @SerializedName("time_spent_sec")
    val timeSpentSec: Int? = null,
    @SerializedName("painted_bitset")
    val paintedBitset: String? = "",
): BaseModel()
