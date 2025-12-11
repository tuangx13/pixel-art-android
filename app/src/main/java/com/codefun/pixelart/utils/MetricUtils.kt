package com.codefun.pixelart.utils

import android.content.res.Resources
import android.util.DisplayMetrics

fun getScreenWidth(): Int {
    return Resources.getSystem().displayMetrics.widthPixels
}

fun getScreenHeight(): Int {
    return Resources.getSystem().displayMetrics.heightPixels
}

/**
 * This method converts dp unit to equivalent pixels, depending on device density.
 */

fun Float.toPixel(): Float {
    return this * ( Resources.getSystem()
        .displayMetrics.densityDpi / DisplayMetrics.DENSITY_DEFAULT)
}

/**
 * This method converts device specific pixels to density independent pixels.
 */
fun Float.toDp(): Float {
    return this / (Resources.getSystem()
        .displayMetrics.densityDpi / DisplayMetrics.DENSITY_DEFAULT)
}

