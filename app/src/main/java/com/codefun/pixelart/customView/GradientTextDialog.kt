package com.codefun.pixelart.customView

import android.content.Context
import android.graphics.*
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.graphics.toColorInt
import kotlin.math.max

class GradientTextDialog @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr) {

    // --- Paints ---
    private val strokePaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val fillPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val shadowPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)

    // --- Configs ---
    private var strokeWidth = 6f
    private var shadowOffsetX = 8f
    private var shadowOffsetY = 12f
    private var shadowAlpha = 255
    private var color1 = "#FFFFC7".toColorInt()
    private var color2 = "#FE9D5B".toColorInt()
    private var isTextAllCaps = false

    // --- Cache ---
    private var textStr: CharSequence = ""
    private var isDrawShadow: Boolean = true
    private var isDrawStroke: Boolean = true
    private var gradientShader: Shader? = null
    private var staticLayout: StaticLayout? = null

    private var actualMaxLineWidth = 0f

    // Biến kiểm soát Line Spacing.
    private var lineSpacingExtra = 0f
    private var lineSpacingMultiplier = 1f

    enum class TextGravity { LEFT, CENTER, RIGHT }

    private var textGravity: TextGravity = TextGravity.LEFT

    // SỬA: Đổi tên để tránh xung đột và đọc giá trị từ XML
    private var customMaxLines: Int = Int.MAX_VALUE
    private var customEllipsize: TextUtils.TruncateAt? = null


    init {
        setLayerType(LAYER_TYPE_HARDWARE, null)
        initPaints()

        // BỔ SUNG: Lấy giá trị Line Spacing, maxLines, ellipsize mặc định từ AppCompatTextView
        lineSpacingExtra = super.getLineSpacingExtra()
        lineSpacingMultiplier = super.getLineSpacingMultiplier()
        customMaxLines = super.getMaxLines()
        customEllipsize = super.getEllipsize()
    }

    private fun initPaints() {
        // Fill Paint
        fillPaint.set(paint)
        fillPaint.style = Paint.Style.FILL
        fillPaint.textAlign = Paint.Align.LEFT

        // Stroke Paint
        strokePaint.set(fillPaint)
        strokePaint.style = Paint.Style.STROKE
        strokePaint.strokeWidth = strokeWidth
        strokePaint.color = Color.BLACK
        strokePaint.textAlign = Paint.Align.LEFT

        // Shadow Paint
        shadowPaint.set(fillPaint)
        shadowPaint.style = Paint.Style.FILL
        shadowPaint.color = Color.BLACK
        shadowPaint.alpha = shadowAlpha
        shadowPaint.textAlign = Paint.Align.LEFT
    }

    // --- Public Setters ---

    override fun setMaxLines(maxLines: Int) {
        super.setMaxLines(maxLines)
        customMaxLines = maxLines
        requestLayout()
    }

    override fun setEllipsize(where: TextUtils.TruncateAt?) {
        super.setEllipsize(where)
        customEllipsize = where
        requestLayout()
    }

    fun setColorGradient(color1: String, color2: String) {
        this.color1 = color1.toColorInt()
        this.color2 = color2.toColorInt()
        if (staticLayout != null) {
            updateGradient(staticLayout!!.height.toFloat())
            invalidate()
        } else {
            post {
                staticLayout?.let {
                    updateGradient(it.height.toFloat())
                    invalidate()
                }
            }
        }
    }

    fun isTextAllCaps(isAllCaps: Boolean) {
        this.isTextAllCaps = isAllCaps
        requestLayout()
    }

    fun setTextGravity(gravity: TextGravity) {
        textGravity = gravity
        requestLayout()
    }

    fun drawStroke(isUse: Boolean) {
        isDrawStroke = isUse
        invalidate()
    }

    fun drawShadow(isUse: Boolean) {
        isDrawShadow = isUse
        invalidate()
    }

    fun setShadow(offsetX: Float, offsetY: Float, alpha: Int) {
        shadowOffsetX = offsetX
        shadowOffsetY = offsetY
        shadowAlpha = alpha.coerceIn(0, 255)
        shadowPaint.alpha = shadowAlpha
        invalidate()
    }

    fun setStrokeWidth(width: Float) {
        strokeWidth = width
        strokePaint.strokeWidth = strokeWidth
        requestLayout()
    }

    override fun setLineSpacing(add: Float, mult: Float) {
        super.setLineSpacing(add, mult)
        lineSpacingExtra = add
        lineSpacingMultiplier = mult
        requestLayout()
    }

    // --- Layout and Drawing ---

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        textStr = if (isTextAllCaps) text?.toString()?.uppercase() ?: "" else text ?: ""

        if (textStr.isEmpty()) {
            setMeasuredDimension(0, 0) // Hoặc gọi super nếu muốn giữ hành vi mặc định
            return
        }

        val textPaint = TextPaint(paint)
        textPaint.style = Paint.Style.FILL
        textPaint.textAlign = Paint.Align.LEFT

        val maxW = MeasureSpec.getSize(widthMeasureSpec) - paddingLeft - paddingRight
        val layoutConstraintWidth = max(1, maxW)

        val alignment = when (textGravity) {
            TextGravity.LEFT -> Layout.Alignment.ALIGN_NORMAL
            TextGravity.CENTER -> Layout.Alignment.ALIGN_CENTER
            TextGravity.RIGHT -> Layout.Alignment.ALIGN_OPPOSITE
        }

        val layout = StaticLayout.Builder.obtain(
            textStr, 0, textStr.length, textPaint, layoutConstraintWidth
        )
            .setAlignment(alignment)
            .setIncludePad(false)
            .setMaxLines(customMaxLines)
            .setEllipsize(customEllipsize)
            // SỬA: Sử dụng line spacing đã đọc từ XML hoặc được set bằng code
            .setLineSpacing(lineSpacingExtra, lineSpacingMultiplier)
            .build()

        staticLayout = layout

        var maxLineWidth = 0f
        for (i in 0 until layout.lineCount) {
            maxLineWidth = max(maxLineWidth, layout.getLineWidth(i))
        }
        actualMaxLineWidth = maxLineWidth

        val actualTextWidth = maxLineWidth.toInt()
        val layoutHeight = layout.height

        // SỬA: Tính toán lại không gian cần thiết cho stroke và shadow
        val extraHorizontal = if (isDrawStroke) strokeWidth else 0f
        val extraVertical = (if (isDrawStroke) strokeWidth else 0f) +
                if (isDrawShadow) shadowOffsetY else 0f

        val desiredWidth = (actualTextWidth + paddingLeft + paddingRight + extraHorizontal).toInt()
        // SỬA: Tính toán lại chiều cao mong muốn để chứa cả text, padding và các hiệu ứng
        val desiredHeight = (layoutHeight + paddingTop + paddingBottom + extraVertical).toInt()

        val finalWidth = resolveSize(desiredWidth, widthMeasureSpec)
        val finalHeight = resolveSize(desiredHeight, heightMeasureSpec)

        setMeasuredDimension(finalWidth, finalHeight)
        updateGradient(layoutHeight.toFloat())
    }


    private fun updateGradient(layoutHeight: Float) {
        if (layoutHeight <= 0) return
        gradientShader = LinearGradient(
            0f, 0f, 0f, layoutHeight,
            intArrayOf(color1, color2),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
    }


    override fun onTextChanged(text: CharSequence?, start: Int, lengthBefore: Int, lengthAfter: Int) {
        super.onTextChanged(text, start, lengthBefore, lengthAfter)
        requestLayout()
    }

    override fun onDraw(canvas: Canvas) {
        val layout = staticLayout ?: return

        val drawingPaint = layout.paint

        // Lưu trạng thái gốc của paint
        val originalStyle = drawingPaint.style
        val originalShader = drawingPaint.shader
        val originalStrokeWidth = drawingPaint.strokeWidth
        val originalColor = drawingPaint.color
        val originalAlpha = drawingPaint.alpha

        // Tính toán vị trí vẽ
        val totalLayoutHeight = layout.height
        val verticalCenterOffset = (height - paddingTop - paddingBottom - totalLayoutHeight) / 2f
        val textTopY = paddingTop + verticalCenterOffset.coerceAtLeast(0f)

        // Offset để stroke và shadow không bị cắt ở cạnh
        val overallOffsetX = if (isDrawStroke) strokeWidth / 2f else 0f
        val overallOffsetY = if (isDrawStroke) strokeWidth / 2f else 0f

        canvas.save()
        canvas.translate(paddingLeft + overallOffsetX, textTopY + overallOffsetY)

        // --- Vẽ Shadow ---
        if (isDrawShadow) {
            drawingPaint.shader = null
            drawingPaint.style = Paint.Style.FILL
            drawingPaint.color = shadowPaint.color
            drawingPaint.alpha = shadowPaint.alpha

            canvas.save()
            canvas.translate(shadowOffsetX, shadowOffsetY)
            layout.draw(canvas)
            canvas.restore()
        }

        // --- Vẽ Stroke ---
        if (isDrawStroke) {
            drawingPaint.shader = null
            drawingPaint.style = Paint.Style.STROKE
            drawingPaint.strokeWidth = strokeWidth
            drawingPaint.color = strokePaint.color
            drawingPaint.alpha = strokePaint.alpha
            layout.draw(canvas)
        }

        // --- Vẽ Fill (Gradient) ---
        drawingPaint.shader = gradientShader
        drawingPaint.style = Paint.Style.FILL
        // Khôi phục màu và alpha gốc để gradient hiển thị đúng
        drawingPaint.color = originalColor
        drawingPaint.alpha = originalAlpha
        layout.draw(canvas)

        // Khôi phục paint về trạng thái ban đầu
        drawingPaint.style = originalStyle
        drawingPaint.shader = originalShader
        drawingPaint.strokeWidth = originalStrokeWidth
        drawingPaint.color = originalColor
        drawingPaint.alpha = originalAlpha

        canvas.restore()
    }
}
