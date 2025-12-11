package com.codefun.pixelart.model

import androidx.annotation.DrawableRes
import com.codefun.pixelart.base.BaseModel

data class PixelArt(
    @DrawableRes var content: Int? = null,
    var type: String? = null,
    var create: String? = null
): BaseModel()