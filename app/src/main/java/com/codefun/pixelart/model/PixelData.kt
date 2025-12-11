package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel

data class PixelData(
    val id: Int? = null,
    val gridW: Int? = null,
    val gridH: Int? = null,
    val paletteJson: List<String>? = null,
    val cellData: Cells? = null,
    val processDB: ProcessDB? = null,
    val userPuzzle: UserPuzzle? = null
): BaseModel()