package com.codefun.pixelart.base

import com.codefun.pixelart.model.Status

data class BaseResponseModel<T>(
    var status: Status = Status(),
    var data: T? = null
) : BaseModel()
