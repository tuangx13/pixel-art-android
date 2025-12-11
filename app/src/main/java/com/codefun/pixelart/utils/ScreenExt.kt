package com.codefun.pixelart.utils

import android.app.Activity
import android.view.WindowManager

// Set full screen activity
fun Activity.setupSystemWindowInset() {
    window.setFlags(
        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
    )
}
