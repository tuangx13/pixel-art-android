package com.codefun.pixelart.utils

import android.content.Context
import android.graphics.BlendMode
import android.graphics.BlendModeColorFilter
import android.graphics.PorterDuff
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.annotation.ColorInt
import androidx.core.content.ContextCompat
import androidx.swiperefreshlayout.widget.CircularProgressDrawable
import com.codefun.pixelart.R

fun Drawable.setColorFilter2(@ColorInt color: Int){
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        this.colorFilter = BlendModeColorFilter(color, BlendMode.SRC_ATOP)
    } else {
        this.setColorFilter(color, PorterDuff.Mode.SRC_ATOP)
    }
}

fun Context.createProgressDrawable(): Drawable{
    val circularProgressDrawable =  CircularProgressDrawable(this)
    circularProgressDrawable.setColorFilter2(ContextCompat.getColor(this, R.color.main_color))
    circularProgressDrawable.centerRadius = resources.getDimension(com.intuit.sdp.R.dimen._8sdp)
    circularProgressDrawable.start()
    return circularProgressDrawable
}

fun Context.createMatchParentProgressDrawable():Drawable{
    val circularProgressDrawable =  CircularProgressDrawable(this)
    circularProgressDrawable.setColorFilter2(ContextCompat.getColor(this, R.color.main_color))
    circularProgressDrawable.centerRadius = 0F
    circularProgressDrawable.start()
    return circularProgressDrawable
}