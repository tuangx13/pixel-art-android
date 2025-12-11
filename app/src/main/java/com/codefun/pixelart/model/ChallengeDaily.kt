package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

data class ChallengeDaily(
    @SerializedName("date")
    val date: String? = null,
    @SerializedName("dailyPuzzle")
    val dailyPuzzle: DailyPuzzle? = null,
): BaseModel()

