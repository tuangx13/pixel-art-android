package com.codefun.pixelart.customView.listener

import com.codefun.pixelart.customView.constant.RotationStatus


fun interface RotationStatusListener {
    fun onRotationStatus(rotationStatus: RotationStatus)
}