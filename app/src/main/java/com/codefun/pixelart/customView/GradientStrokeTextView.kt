package com.codefun.pixelart.customView

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.graphics.toColorInt

class GradientStrokeTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : AppCompatTextView(context, attrs) {

    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    init {
        strokePaint.style = Paint.Style.STROKE
        strokePaint.strokeWidth = 6f // Độ dày viền
        strokePaint.color = Color.BLACK // Màu viền

        fillPaint.style = Paint.Style.FILL
        fillPaint.textSize = textSize
        fillPaint.typeface = typeface
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        val metrics = fillPaint.fontMetrics
        val textHeight = metrics.descent - metrics.ascent

        val shader = LinearGradient(
            0f, 0f, 0f, textHeight, // Gradient từ trên xuống
            intArrayOf("#FFFFC7".toColorInt(), "#FE9D5B".toColorInt()),
            null,
            Shader.TileMode.CLAMP
        )
        fillPaint.shader = shader
    }

    override fun onDraw(canvas: Canvas) {
        val textStr = text.toString()
        val x = (width - fillPaint.measureText(textStr)) / 2f // căn giữa ngang
        val y = (height / 2f) - ((fillPaint.descent() + fillPaint.ascent()) / 2) // căn giữa dọc

        // Đồng bộ kiểu chữ
        strokePaint.textSize = fillPaint.textSize
        strokePaint.typeface = fillPaint.typeface

        // Vẽ stroke
        canvas.drawText(textStr, x, y, strokePaint)

        // Vẽ fill (gradient)
        canvas.drawText(textStr, x, y, fillPaint)
    }
}

