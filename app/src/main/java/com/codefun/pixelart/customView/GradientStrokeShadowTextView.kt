package com.codefun.pixelart.customView

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.graphics.toColorInt
import com.codefun.pixelart.R

class GradientStrokeShadowTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr) {

    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val outerStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Config - Based on Figma Design
    private var strokeWidth = 1f
    private var outerStrokeWidth = 0f
    private var shadowOffsetX = 0f
    private var shadowOffsetY = 1f
    private var shadowAlpha = 255
    private var shadowBlurRadius = 0f
    private var letterSpacing = 0f

    // Colors - Hỗ trợ cả gradient và solid color
    private var color1 = "#FFFFC7".toColorInt()
    private var color2 = "#FE9D5B".toColorInt()
    private var solidColor: Int? = null
    private var useGradient = true

    private var isTextAllCaps = false
    private var isDrawShadow = true
    private var isDrawStroke = true
    private var isDrawOuterStroke = false
    private var ellipsizeCustom = false
    private var maxCharsLimit = 5

    // Cache
    private var xPos = 0f
    private var yPos = 0f
    private var textStr = ""
    private var gradientShader: Shader? = null

    enum class TextGravity { LEFT, CENTER, RIGHT }
    private var textGravity: TextGravity = TextGravity.CENTER

    init {
        attrs?.let {
            val typedArray = context.obtainStyledAttributes(it, R.styleable.GradientStrokeShadowTextView, 0, 0)
            try {
                // Gradient colors
                color1 = typedArray.getColor(R.styleable.GradientStrokeShadowTextView_gradientColorTop, color1)
                color2 = typedArray.getColor(R.styleable.GradientStrokeShadowTextView_gradientColorBottom, color2)

                // Stroke
                strokeWidth = typedArray.getDimension(R.styleable.GradientStrokeShadowTextView_strokeWidth, strokeWidth)
                isDrawStroke = typedArray.getBoolean(R.styleable.GradientStrokeShadowTextView_drawStroke, isDrawStroke)

                // Shadow
                shadowOffsetX = typedArray.getDimension(R.styleable.GradientStrokeShadowTextView_shadowOffsetX, shadowOffsetX)
                shadowOffsetY = typedArray.getDimension(R.styleable.GradientStrokeShadowTextView_shadowOffsetY, shadowOffsetY)
                shadowAlpha = typedArray.getInt(R.styleable.GradientStrokeShadowTextView_shadowAlpha, shadowAlpha)
                isDrawShadow = typedArray.getBoolean(R.styleable.GradientStrokeShadowTextView_drawShadow, isDrawShadow)

                // Text gravity
                val gravityIndex = typedArray.getInt(R.styleable.GradientStrokeShadowTextView_textGravityCustom, 1)
                textGravity = when (gravityIndex) {
                    0 -> TextGravity.LEFT
                    1 -> TextGravity.CENTER
                    2 -> TextGravity.RIGHT
                    else -> TextGravity.CENTER
                }

                // Letter spacing
                letterSpacing = typedArray.getFloat(R.styleable.GradientStrokeShadowTextView_letterSpacingCustom, letterSpacing)

            } catch (e: Exception) {
                android.util.Log.e("GradientTextView", "❌ Error: ${e.message}")
            } finally {
                typedArray.recycle()
            }
        }

        // Đọc android:textColor nếu có (dùng làm solid color)
        currentTextColor.let { color ->
            if (color != 0) {
                solidColor = color
                useGradient = false
            } else {
                android.util.Log.d("GradientTextView", "✅ Using gradient: #${Integer.toHexString(color1).uppercase()} → #${Integer.toHexString(color2).uppercase()}")
            }
        }

        setLayerType(LAYER_TYPE_HARDWARE, null)
        initPaints()
    }

    private fun initPaints() {
        fillPaint.set(paint)
        fillPaint.style = Paint.Style.FILL
        fillPaint.textAlign = Paint.Align.LEFT
        fillPaint.letterSpacing = letterSpacing

        strokePaint.set(fillPaint)
        strokePaint.style = Paint.Style.STROKE
        strokePaint.strokeWidth = strokeWidth
        strokePaint.color = Color.BLACK
        strokePaint.strokeJoin = Paint.Join.ROUND
        strokePaint.strokeCap = Paint.Cap.ROUND

        outerStrokePaint.set(strokePaint)
        outerStrokePaint.strokeWidth = strokeWidth + outerStrokeWidth

        shadowPaint.set(fillPaint)
        shadowPaint.style = Paint.Style.FILL
        shadowPaint.color = Color.BLACK
        shadowPaint.alpha = shadowAlpha
        if (shadowBlurRadius > 0) {
            shadowPaint.maskFilter = BlurMaskFilter(shadowBlurRadius, BlurMaskFilter.Blur.NORMAL)
        }
    }

    // ========== PUBLIC METHODS ==========

    fun setColorGradient(color1: String, color2: String) {
        this.color1 = color1.toColorInt()
        this.color2 = color2.toColorInt()
        this.solidColor = null
        this.useGradient = true
        if (width > 0 && height > 0) {
            updatePositionAndShader()
            invalidate()
        } else {
            post {
                updatePositionAndShader()
                invalidate()
            }
        }
    }

    override fun setTextColor(color: Int) {
        super.setTextColor(color)
        // Khi set android:textColor, tự động chuyển sang solid color mode
        this.solidColor = color
        this.useGradient = false
        invalidate()
    }

    fun setTextGravity(gravity: TextGravity) {
        textGravity = gravity
        updatePositionAndShader()
        invalidate()
    }

    fun isTextAllCaps(isAllCaps: Boolean) {
        isTextAllCaps = isAllCaps
        updateTextString()
    }

    fun isEllipsize(isUse: Boolean, maxChars: Int = 5) {
        ellipsizeCustom = isUse
        maxCharsLimit = maxChars
        updateTextString()
    }

    fun drawStroke(isUse: Boolean) {
        isDrawStroke = isUse
        invalidate()
    }

    fun drawOuterStroke(isUse: Boolean) {
        isDrawOuterStroke = isUse
        invalidate()
    }

    fun drawShadow(isUse: Boolean) {
        isDrawShadow = isUse
        invalidate()
    }

    fun setShadow(offsetX: Float, offsetY: Float, alpha: Int, blurRadius: Float = 0f) {
        shadowOffsetX = offsetX
        shadowOffsetY = offsetY
        shadowAlpha = alpha.coerceIn(0, 255)
        shadowBlurRadius = blurRadius

        shadowPaint.alpha = shadowAlpha
        if (blurRadius > 0) {
            shadowPaint.maskFilter = BlurMaskFilter(shadowBlurRadius, BlurMaskFilter.Blur.NORMAL)
        } else {
            shadowPaint.maskFilter = null
        }
        invalidate()
    }

    fun setStrokeWidth(width: Float, outerWidth: Float = 2f) {
        strokeWidth = width
        outerStrokeWidth = outerWidth
        strokePaint.strokeWidth = strokeWidth
        outerStrokePaint.strokeWidth = strokeWidth + outerStrokeWidth
        invalidate()
    }

    override fun setLetterSpacing(spacing: Float) {
        letterSpacing = spacing
        fillPaint.letterSpacing = spacing
        strokePaint.letterSpacing = spacing
        outerStrokePaint.letterSpacing = spacing
        shadowPaint.letterSpacing = spacing
        invalidate()
    }

    // ========== PRIVATE METHODS ==========

    private fun applyCharLimit(input: String): String {
        return if (input.length > maxCharsLimit) {
            input.take(maxCharsLimit) + "…"
        } else {
            input
        }
    }

    private fun updateTextString() {
        val rawText = text?.toString() ?: ""
        textStr = when {
            ellipsizeCustom && isTextAllCaps -> applyCharLimit(rawText.uppercase())
            ellipsizeCustom -> applyCharLimit(rawText)
            isTextAllCaps -> rawText.uppercase()
            else -> rawText
        }
        updatePositionAndShader()
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (textStr.isEmpty()) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
            return
        }

        fillPaint.set(paint)
        fillPaint.letterSpacing = letterSpacing

        val textWidth = fillPaint.measureText(textStr).toInt()
        val fm = fillPaint.fontMetrics
        val textHeight = (fm.descent - fm.ascent).toInt()

        val extraW = (strokeWidth + outerStrokeWidth + shadowOffsetX).toInt()
        val extraH = (strokeWidth + outerStrokeWidth + shadowOffsetY).toInt()

        val desiredWidth = textWidth + paddingLeft + paddingRight + extraW
        val desiredHeight = textHeight + paddingTop + paddingBottom + extraH

        val finalWidth = resolveSize(desiredWidth, widthMeasureSpec)
        val finalHeight = resolveSize(desiredHeight, heightMeasureSpec)

        setMeasuredDimension(finalWidth, finalHeight)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updatePositionAndShader()
    }

    override fun onTextChanged(text: CharSequence?, start: Int, lengthBefore: Int, lengthAfter: Int) {
        super.onTextChanged(text, start, lengthBefore, lengthAfter)
        updateTextString()
    }

    private fun updatePositionAndShader() {
        if (textStr.isEmpty() || width == 0 || height == 0) return

        fillPaint.set(paint)
        fillPaint.style = Paint.Style.FILL
        fillPaint.letterSpacing = letterSpacing

        strokePaint.set(fillPaint)
        strokePaint.style = Paint.Style.STROKE
        strokePaint.strokeWidth = strokeWidth
        strokePaint.color = Color.BLACK
        strokePaint.strokeJoin = Paint.Join.ROUND
        strokePaint.strokeCap = Paint.Cap.ROUND

        outerStrokePaint.set(strokePaint)
        outerStrokePaint.strokeWidth = strokeWidth + outerStrokeWidth

        shadowPaint.set(fillPaint)
        shadowPaint.color = Color.BLACK
        shadowPaint.alpha = shadowAlpha
        if (shadowBlurRadius > 0) {
            shadowPaint.maskFilter = BlurMaskFilter(shadowBlurRadius, BlurMaskFilter.Blur.NORMAL)
        }

        val textWidth = fillPaint.measureText(textStr)
        val fm = fillPaint.fontMetrics
        val textHeight = fm.descent - fm.ascent

        // Tạo gradient hoặc không (tùy useGradient)
        if (useGradient) {
            gradientShader = LinearGradient(
                0f, 0f, 0f, textHeight,
                intArrayOf(color1, color2),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        } else {
            gradientShader = null
        }

        val availWidth = width - paddingLeft - paddingRight
        xPos = when (textGravity) {
            TextGravity.LEFT -> paddingLeft.toFloat()
            TextGravity.CENTER -> paddingLeft + (availWidth - textWidth) / 2f
            TextGravity.RIGHT -> width - paddingRight - textWidth
        }

        yPos = (height / 2f) - ((fillPaint.descent() + fillPaint.ascent()) / 2f)
    }

    override fun onDraw(canvas: Canvas) {
        if (textStr.isEmpty()) {
            super.onDraw(canvas)
            return
        }

        if (useGradient && gradientShader == null) {
            updatePositionAndShader()
        }

        // Set màu cho fill
        if (useGradient) {
            fillPaint.shader = gradientShader
        } else {
            fillPaint.shader = null
            fillPaint.color = solidColor ?: Color.WHITE
        }

        // Shadow
        if (isDrawShadow) {
            canvas.drawText(textStr, xPos + shadowOffsetX, yPos + shadowOffsetY, shadowPaint)
        }

        // Outer stroke
        if (isDrawOuterStroke && isDrawStroke) {
            canvas.drawText(textStr, xPos, yPos, outerStrokePaint)
        }

        // Main stroke
        if (isDrawStroke) {
            canvas.drawText(textStr, xPos, yPos, strokePaint)
        }

        // Fill
        canvas.drawText(textStr, xPos, yPos, fillPaint)
    }
}