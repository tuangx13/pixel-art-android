package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel

data class PackGroup(
    val title: String? = null,
    val packs: List<Pack>? = null
): BaseModel()
