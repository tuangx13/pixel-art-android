package com.codefun.pixelart.customView

import android.content.Context
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatSeekBar
import androidx.core.graphics.drawable.toDrawable
import androidx.core.graphics.scale

class SeekBarAward @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
): AppCompatSeekBar(context, attrs, defStyle) {

    override fun setThumb(thumb: Drawable?) {
        if (thumb != null) {
//            val desiredSize = (12 * resources.displayMetrics.density).toInt()
            val desiredSize = (22 * resources.displayMetrics.density).toInt()
            val scaledThumb = (thumb as BitmapDrawable).bitmap.scale(desiredSize, desiredSize)
            super.setThumb(scaledThumb.toDrawable(resources))
        } else {
            super.setThumb(null)
        }
    }
}