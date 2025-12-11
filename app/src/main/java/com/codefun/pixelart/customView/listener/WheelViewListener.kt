package com.codefun.pixelart.customView.listener

import com.codefun.pixelart.customView.constant.RotationStatus
import com.codefun.pixelart.data.local.WheelData
import com.codefun.pixelart.model.SpinData

internal interface WheelViewListener {
    fun onRotationComplete(wheelData: SpinData)
    fun onRotationStatus(rotationStatus: RotationStatus)
}