package com.codefun.pixelart.model

import androidx.annotation.DrawableRes
import com.codefun.pixelart.base.BaseModel

data class ControlPlayer(
    @DrawableRes var content: Int? = null,
    var isSelected: Boolean = false,
    var type: String? = null,
): BaseModel()
