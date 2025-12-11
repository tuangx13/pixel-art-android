package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class DetailProgressResponse(
    @SerializedName("userPuzzle")
    val userPuzzle: UserPuzzle? = null,
    @SerializedName("puzzle")
    val puzzle: PuzzleDetailProgress? = null
): BaseModel()
