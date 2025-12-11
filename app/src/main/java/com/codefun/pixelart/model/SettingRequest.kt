package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class SettingRequest(
    @SerializedName("sound")
    val sound: Int? = null,
    @SerializedName("music")
    val music: Int? = null,
    @SerializedName("vibration")
    val vibration: Int? = null,
): BaseModel()
