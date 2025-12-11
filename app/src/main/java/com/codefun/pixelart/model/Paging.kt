package com.codefun.pixelart.model

import com.codefun.pixelart.base.BaseModel
import com.google.gson.annotations.SerializedName

data class Paging(
    @SerializedName("currentPage")
    val currentPage: Int? = null,

    @SerializedName("totalPage")
    val totalPage: Int? = null,

    @SerializedName("limit")
    val limit: Int? = null,

    @SerializedName("totalItems")
    val totalItems: Int? = null
) : BaseModel()
