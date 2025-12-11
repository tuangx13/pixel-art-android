package com.codefun.pixelart.model

import android.graphics.drawable.Drawable
import com.codefun.pixelart.base.BaseModel

data class PageOnboard(
    val pos: Int,
    var imageDrawable: Drawable?,
    var title: String,
    var content: String
): BaseModel()