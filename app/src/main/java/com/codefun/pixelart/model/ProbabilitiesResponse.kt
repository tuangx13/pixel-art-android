package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class ProbabilitiesResponse(
    @SerializedName("probabilities")
    val probabilities: List<Probabilities>? = null,
): BaseModel()
