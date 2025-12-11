package com.codefun.pixelart.customView

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView
import kotlin.random.Random

class PixelDissolveImageView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : AppCompatImageView(context, attrs) {

    private var revealProgress = 100f
    private var dissolveMask: Bitmap? = null
    private val paint = Paint()

    init {
        setLayerType(LAYER_TYPE_HARDWARE, null)
    }

    override fun onDraw(canvas: Canvas) {
        val drawable = drawable ?: return
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val tmpCanvas = Canvas(bitmap)

        drawable.setBounds(0, 0, width, height)
        drawable.draw(tmpCanvas)

        if (dissolveMask == null) {
            dissolveMask = Bitmap.createBitmap(width, height, Bitmap.Config.ALPHA_8)
            generateDissolveMask()
        }

        val layerId = canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), null)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)

        // Dùng Xfermode để tạo hiệu ứng hòa tan
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
        val mask = createRevealMask()
        canvas.drawBitmap(mask, 0f, 0f, paint)
        paint.xfermode = null

        canvas.restoreToCount(layerId)
    }

    private fun generateDissolveMask() {
        val maskCanvas = Canvas(dissolveMask!!)
        val random = Random(System.currentTimeMillis())
        val pixels = IntArray(width * height)
        for (i in pixels.indices) {
            pixels[i] = if (random.nextBoolean()) 255 else 0
        }
        dissolveMask!!.setPixels(pixels, 0, width, 0, 0, width, height)
    }

    private fun createRevealMask(): Bitmap {
        val mask = Bitmap.createBitmap(width, height, Bitmap.Config.ALPHA_8)
        val canvas = Canvas(mask)
        val paint = Paint().apply { color = Color.BLACK }
        val threshold = (revealProgress * 255).toInt()

        val pixels = IntArray(width * height)
        dissolveMask!!.getPixels(pixels, 0, width, 0, 0, width, height)
        for (i in pixels.indices) {
            pixels[i] = if (pixels[i] and 0xFF <= threshold) 0xFF else 0x00
        }
        mask.setPixels(pixels, 0, width, 0, 0, width, height)
        return mask
    }

    fun setRevealProgress(progress: Float) {
        revealProgress = progress
        invalidate()
    }
}
