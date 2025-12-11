package com.codefun.pixelart.base

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

abstract class BaseModel(
    @Transient
    val viewType : Int = DEFAULT_VIEW_TYPE
) : Serializable{
    companion object{
        const val DEFAULT_VIEW_TYPE = 0
    }
}