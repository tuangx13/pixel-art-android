package com.codefun.pixelart.customView.listener


import com.codefun.pixelart.model.SpinData
fun interface RotationCompleteListener {
    fun onRotationComplete(wheelData: SpinData)
}