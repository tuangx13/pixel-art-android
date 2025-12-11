package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel

data class Category(
    val content: String? = null,
    val listArt: MutableList<PixelArt>? = null
): BaseModel()
