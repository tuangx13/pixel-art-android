package com.codefun.pixelart.model

import android.graphics.drawable.Drawable
import androidx.annotation.ColorRes
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseModel

data class ValidMessage(
    var content: String = "",
    var drawableLeft: Drawable? = null,
    @ColorRes
    var textColor: Int = R.color.regent_gray
) : BaseModel()