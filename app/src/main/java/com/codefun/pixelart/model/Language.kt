package com.codefun.pixelart.model

import androidx.annotation.DrawableRes
import com.codefun.pixelart.base.BaseModel

data class Language(
    var content: String? = null,
    var isSelected: Boolean = false,
    var value: String? = null,
    @DrawableRes var flags: Int? = null
) : BaseModel()