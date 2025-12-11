package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import kotlinx.serialization.SerialName

data class ClaimResponse (
    @SerialName("user_id")
    val userId : Int? = null,
    @SerialName("coins")
    val coins : Int? = null, // số coins trong ví hiện tại
    @SerialName("hints")
    val hints : Int? = null,
    @SerialName("updated_at")
    val updatedAt : String? = null,
): BaseModel()