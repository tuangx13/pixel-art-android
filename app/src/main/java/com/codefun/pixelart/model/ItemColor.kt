package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel

data class ItemColor(
    val id: Int,
    val color: String,
    var progress: Int,
    var isSelected: Boolean = false,
    var isComplete: Boolean = false,
): BaseModel()