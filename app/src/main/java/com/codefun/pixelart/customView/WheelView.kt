package com.codefun.pixelart.customView

import android.R.attr.centerX
import android.R.attr.centerY
import android.animation.Animator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.annotation.FloatRange
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.toColorInt
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random
import androidx.core.graphics.withSave
import androidx.core.graphics.withTranslation
import com.codefun.pixelart.R
import com.codefun.pixelart.customView.constant.RotationDirection
import com.codefun.pixelart.customView.constant.RotationSpeed
import com.codefun.pixelart.customView.constant.RotationStatus
import com.codefun.pixelart.customView.constant.TextOrientation
import com.codefun.pixelart.customView.listener.WheelViewListener
import com.codefun.pixelart.data.local.WheelData
import com.codefun.pixelart.model.SpinData
import com.codefun.pixelart.utils.LogUtils
import kotlin.collections.forEachIndexed
import kotlin.collections.isNotEmpty
import kotlin.math.abs


internal class WheelView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private lateinit var wheelItemBackgroundPaint: Paint
    private lateinit var wheelStrokePaint: Paint
    private lateinit var wheelShadowStrokePaint: Paint
    private lateinit var wheelOuterStrokePaint: Paint
    private lateinit var wheelItemSeparatorPaint: Paint
    private lateinit var wheelItemTextPaint: Paint

    private lateinit var wheelSize: RectF

    private var wheelRadius: Float = 0F
    private var wheelStrokeRadius: Float = 0F

    private var centerOfWheel: Float = 0F

    private var wheelStrokeColor: IntArray = intArrayOf(Color.BLACK)
    private var drawWheelStroke: Boolean = false
    private var wheelStrokeThickness: Float = 4F

    private var wheelItemSeparatorColor: IntArray = intArrayOf(Color.BLACK)
    private var drawItemSeparator: Boolean = false
    private var itemSeparatorThickness: Float = 2F

    private var drawCenterPoint: Boolean = false
    private var centerPointColor: Int = Color.WHITE
    private var centerPointRadius: Float = 40F

    private var wheelData: ArrayList<WheelData>
    private var spinData: List<SpinData>

    private var stopCenterOfItem: Boolean = false

    private var rotationDirection: RotationDirection = RotationDirection.CLOCKWISE

    private var rotateTime: Long = 5000
    private var rotateSpeed: RotationSpeed = RotationSpeed.NORMAL
    private var rotateSpeedMultiplier: Float = 1F

    private var textOrientation: TextOrientation = TextOrientation.HORIZONTAL
    private var textPadding: Float = resources.getDimensionPixelSize(R.dimen.dp4).toFloat()
    private var itemTextSize: Float = resources.getDimensionPixelSize(R.dimen.sp16).toFloat()
    private var itemTextLetterSpacing: Float = 0.1F
    private var itemTextFont: Typeface = ResourcesCompat.getFont(context, R.font.montserrat_extrabold)!!
    private var textPositionFraction: Float = 0.9F

    private var iconSizeMultiplier: Float = 1.0F
    private var iconPositionFraction: Float = 0.5F

    private var drawCornerPoints: Boolean = false
    private var cornerPointsEachSlice: Int = 1
    private var cornerPointsColor: IntArray = intArrayOf()
    private var useRandomCornerPointsColor: Boolean = true
    private var useCornerPointsGlowEffect: Boolean = true
    private var cornerPointsColorChangeSpeedMs: Int = 500
    private var cornerPointsRadius: Float = 10F

    private var wheelCornerPointColors: IntArray = intArrayOf(Color.WHITE)

    private var wheelViewListener: WheelViewListener? = null

    init {
        setupPaints()
        wheelData = ArrayList()
        spinData = ArrayList()

//        val pointsOnCircle = wheelData.size + (wheelData.size * cornerPointsEachSlice)
        val pointsOnCircle = spinData.size + (spinData.size * cornerPointsEachSlice)
        wheelCornerPointColors = IntArray(pointsOnCircle) { Color.WHITE }
        postDelayed(object : Runnable {
            override fun run() {
                if (useRandomCornerPointsColor || cornerPointsColor.isEmpty()) {
                    wheelCornerPointColors.indices.forEach { i ->
//                        wheelCornerPointColors[i] = if ((0..1).random() == 0) Color.WHITE else Color.RED
                        wheelCornerPointColors[i] = Color.valueOf(
                            (0..255).random() / 255f,
                            (0..255).random() / 255f,
                            (0..255).random() / 255f
                        ).toArgb()
                    }
                } else {
                    wheelCornerPointColors.indices.forEach { i ->
                        wheelCornerPointColors[i] = cornerPointsColor[cornerPointsColor.indices.random()]
                    }
                }
                invalidate()
                postDelayed(this, cornerPointsColorChangeSpeedMs.toLong())
            }
        }, cornerPointsColorChangeSpeedMs.toLong())
    }

    private fun setupPaints() {
        wheelSize = RectF(
            0f,
            0f,
            wheelRadius,
            wheelRadius
        )

        wheelItemBackgroundPaint = Paint().apply {
            isAntiAlias = true
            isDither = true
        }

        wheelStrokePaint = Paint().apply {
            isAntiAlias = true
            isDither = true
        }

        wheelShadowStrokePaint = Paint().apply {
            isAntiAlias = true
            isDither = true
            style = Paint.Style.STROKE
            color = Color.BLACK
            alpha = 50
            strokeWidth = 8f
            setShadowLayer(15f, 0f, 10f, Color.BLACK)
        }

        wheelOuterStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.WHITE
            alpha = 120
            strokeWidth = 6f
        }

        wheelItemSeparatorPaint = Paint().apply {
            isAntiAlias = true
            isDither = true
        }

        wheelItemTextPaint = Paint().apply {
            isAntiAlias = true
            isDither = true
            letterSpacing = itemTextLetterSpacing
            textSize = itemTextSize
            Paint().apply {
                typeface = itemTextFont
            }
            color = Color.RED
            style = Paint.Style.FILL
            textAlign = Paint.Align.CENTER
        }
    }

    /**
     * @param wheelData is an ArrayList of [WheelData], check info for [WheelData] description
     */
    fun setWheelData(wheelData: ArrayList<WheelData>) {
        this.wheelData = wheelData
        invalidate()
    }

    fun setSpinData(spinData: List<SpinData>) {
        this.spinData = spinData
        invalidate()
    }

    /*fun rotateWheel(winningItemId: Int) {
        if (wheelDataList.isEmpty() || rotationStatus == RotationStatus.ROTATING) return

        // 1. Tìm segment chiến thắng
        val targetSegment = wheelDataList.find { it.itemId == winningItemId }

        if (targetSegment == null) {
            println("Lỗi: Không tìm thấy segment với itemId: $winningItemId")
            return
        }

        rotationStatus = RotationStatus.ROTATING
        (context as? SpinViewListener)?.onRotationStatusListener(RotationStatus.ROTATING)

        // 2. Tính toán góc quay mục tiêu
        val medianAngleOfTargetSegment = targetSegment.startAngle + targetSegment.sweepAngle / 2f

        // Góc cần xoay để đưa tâm segment về vị trí mũi tên (90 độ)
        val requiredRotationAngle = 90f - medianAngleOfTargetSegment

        // 3. Đảm bảo vòng quay luôn tiến và thêm số vòng quay phụ
        val extraRotations = 5 * 360f // 5 vòng quay phụ

        // Chuẩn hóa góc quay hiện tại và góc mục tiêu về [0, 360)
        val currentAngleNorm = (currentRotationAngle % 360f + 360f) % 360f
        val targetAngleNorm = (requiredRotationAngle % 360f + 360f) % 360f

        // Tính toán khoảng cách ngắn nhất (độ) từ góc hiện tại đến góc mục tiêu (theo chiều kim đồng hồ)
        val degreesToTarget = if (targetAngleNorm >= currentAngleNorm) {
            targetAngleNorm - currentAngleNorm
        } else {
            360f - currentAngleNorm + targetAngleNorm
        }

        // Góc cuối cùng = góc hiện tại + khoảng cách + số vòng phụ
        val finalAngle = currentRotationAngle + degreesToTarget + extraRotations

        // 4. Bắt đầu Animator
        val animator = ValueAnimator.ofFloat(currentRotationAngle, finalAngle)
        animator.duration = 4000L // 4 giây
        animator.interpolator = DecelerateInterpolator()

        animator.addUpdateListener { animation ->
            currentRotationAngle = animation.animatedValue as Float
            postInvalidate()
        }

        animator.addListener(object : Animator.AnimatorListener {
            override fun onAnimationStart(animation: Animator) {}
            override fun onAnimationCancel(animation: Animator) {
                rotationStatus = RotationStatus.CANCELED
                (context as? SpinViewListener)?.onRotationStatusListener(RotationStatus.CANCELED)
            }
            override fun onAnimationRepeat(animation: Animator) {}
            override fun onAnimationEnd(animation: Animator) {
                // Cập nhật góc quay hiện tại để làm điểm bắt đầu cho lần quay tiếp theo
                currentRotationAngle = finalAngle % 360f

                rotationStatus = RotationStatus.COMPLETED
                (context as? SpinViewListener)?.onRotationStatusListener(RotationStatus.COMPLETED)

                // Trả về item chiến thắng đã xác định
                (context as? SpinViewListener)?.onRotationCompleteListener(targetSegment)
            }
        })

        animator.start()
    }*/

    /**
     * @param rotationDirection is wheel rotate direction [RotationDirection.CLOCKWISE], [RotationDirection.COUNTER_CLOCKWISE], default value [RotationDirection.CLOCKWISE]
     */
    fun setRotateDirection(rotationDirection: RotationDirection) {
        this.rotationDirection = rotationDirection
    }

    /**
     * @param stopCenterOfItem
     * * default value `false`
     * * if `true` the arrow points to the center of the slice
     * - if `false` the arrow points to a random point on the slice.
     */
    fun stopCenterOfItem(stopCenterOfItem: Boolean) {
        this.stopCenterOfItem = stopCenterOfItem
    }


    fun setRotateTime(rotateTime: Long, rotateSpeed: RotationSpeed, rotateSpeedMultiplier: Float) {
        setRotateTime(rotateTime = rotateTime)
        setRotateSpeed(rotateSpeed = rotateSpeed)
        setRotateSpeedMultiplier(rotateSpeedMultiplier = rotateSpeedMultiplier)
    }

    /**
     * @param rotateTime is wheel rotate duration, default value `5000ms`
     */
    fun setRotateTime(rotateTime: Long) {
        this.rotateTime = rotateTime
    }

    /**
     * @param rotateSpeed is wheel rotate speed [RotationSpeed.FAST], [RotationSpeed.NORMAL] or [RotationSpeed.SLOW], default value [RotationSpeed.NORMAL]
     */
    fun setRotateSpeed(rotateSpeed: RotationSpeed) {
        this.rotateSpeed = rotateSpeed
    }

    /**
     * @param rotateSpeedMultiplier is wheel rotate speed multiplier, default value `1F`
     */
    fun setRotateSpeedMultiplier(rotateSpeedMultiplier: Float) {
        this.rotateSpeedMultiplier = rotateSpeedMultiplier
    }


    fun drawWheelStroke(drawWheelStroke: Boolean, wheelStrokeColor: IntArray, wheelStrokeThickness: Float) {
        drawWheelStroke(drawWheelStroke = drawWheelStroke)
        setWheelStrokeColor(wheelStrokeColor = wheelStrokeColor)
        setWheelStrokeThickness(wheelStrokeThickness = wheelStrokeThickness)
    }

    /**
     * @param drawWheelStroke is enable or disable wheel corner stroke drawing, default value `false`
     */
    fun drawWheelStroke(drawWheelStroke: Boolean) {
        this.drawWheelStroke = drawWheelStroke
    }

    /**
     * @param wheelStrokeColor
     * * * is color of stroke line
     *  * - if [wheelStrokeColor] size = 1 then gradient stroke color disable and stroke color will be value of `wheelStrokeColor[0]`
     *  * - if [wheelStrokeColor] size > 1 then gradient stroke color enable
     *  * - if [wheelStrokeColor] is empty then gradient stroke color disable and stroke color will be [Color.BLACK]

     */
    fun setWheelStrokeColor(wheelStrokeColor: IntArray) {
        this.wheelStrokeColor = wheelStrokeColor
    }

    /**
     * @param wheelStrokeThickness is thickness of item stroke circle, default value `4dp`
     */
    fun setWheelStrokeThickness(wheelStrokeThickness: Float) {
        this.wheelStrokeThickness = wheelStrokeThickness
    }


    fun drawItemSeparator(drawItemSeparator: Boolean, wheelItemSeparatorColor: IntArray, itemSeparatorThickness: Float) {
        drawItemSeparator(drawItemSeparator = drawItemSeparator)
        setWheelItemSeparatorColor(wheelItemSeparatorColor = wheelItemSeparatorColor)
        setItemSeparatorThickness(itemSeparatorThickness = itemSeparatorThickness)
    }

    /**
     * @param drawItemSeparator is enable or disable wheel item separator drawing, default value `false`
     */
    fun drawItemSeparator(drawItemSeparator: Boolean) {
        this.drawItemSeparator = drawItemSeparator
    }

    /**
     * @param wheelItemSeparatorColor
     * * is color of item separator line
     * - if [wheelItemSeparatorColor] size = 1 then gradient separator color disable and separator color will be value of `wheelItemSeparatorColor[0]`
     * - if [wheelItemSeparatorColor] size > 1 then gradient separator color enable
     * - if [wheelItemSeparatorColor] is empty then gradient separator color disable and separator color will be [Color.BLACK]
     */
    fun setWheelItemSeparatorColor(wheelItemSeparatorColor: IntArray) {
        this.wheelItemSeparatorColor = wheelItemSeparatorColor
    }

    /**
     * @param itemSeparatorThickness is thickness of item separator line, default value `2dp`
     */
    fun setItemSeparatorThickness(itemSeparatorThickness: Float) {
        this.itemSeparatorThickness = itemSeparatorThickness
    }


    fun drawCenterPoint(drawCenterPoint: Boolean, centerPointColor: Int, centerPointRadius: Float) {
        drawCenterPoint(drawCenterPoint = drawCenterPoint)
        setCenterPointColor(centerPointColor = centerPointColor)
        setCenterPointRadius(centerPointRadius = centerPointRadius)
    }

    /**
     * @param drawCenterPoint is enable or disable center point drawing, default value `false`
     */
    fun drawCenterPoint(drawCenterPoint: Boolean) {
        this.drawCenterPoint = drawCenterPoint
    }

    /**
     * @param centerPointColor is color of center point, default value [Color.WHITE]
     */
    fun setCenterPointColor(centerPointColor: Int) {
        this.centerPointColor = centerPointColor
    }

    /**
     * @param centerPointRadius is radius of center point,  default value `20dp`
     */
    fun setCenterPointRadius(centerPointRadius: Float) {
        this.centerPointRadius = centerPointRadius
    }


    fun drawCornerPoints(drawCornerPoints: Boolean, cornerPointsEachSlice: Int, useRandomCornerPointsColor: Boolean, useCornerPointsGlowEffect: Boolean, cornerPointsColorChangeSpeedMs: Int, cornerPointsColor: IntArray, cornerPointsRadius: Float) {
        drawCornerPoints(drawCornerPoints)
        setCornerPointsEachSlice(cornerPointsEachSlice)
        setUseRandomCornerPointsColor(useRandomCornerPointsColor)
        setUseCornerPointsGlowEffect(useCornerPointsGlowEffect)
        setCornerPointsColorChangeSpeedMs(cornerPointsColorChangeSpeedMs)
        setCornerPointsColor(cornerPointsColor)
        setCornerPointsRadius(cornerPointsRadius)
    }

    /**
     * @param drawCornerPoints is enable or disable corner points drawing, default value `false`
     */
    fun drawCornerPoints(drawCornerPoints: Boolean) {
        this.drawCornerPoints = drawCornerPoints
    }

    /**
     * @param cornerPointsEachSlice is count of point in a slice,  default value `1`
     */
    fun setCornerPointsEachSlice(cornerPointsEachSlice: Int) {
        this.cornerPointsEachSlice = cornerPointsEachSlice
    }

    /**
     * @param useRandomCornerPointsColor is enable or disable random corner points colors,  default value `true`
     */
    fun setUseRandomCornerPointsColor(useRandomCornerPointsColor: Boolean) {
        this.useRandomCornerPointsColor = useRandomCornerPointsColor
    }

    /**
     * @param useCornerPointsGlowEffect is enable or disable corner points glow effect, default value `true`
     */
    fun setUseCornerPointsGlowEffect(useCornerPointsGlowEffect: Boolean) {
        this.useCornerPointsGlowEffect = useCornerPointsGlowEffect
    }

    /**
     * @param cornerPointsColorChangeSpeedMs is corner points color change duration, default value `500ms`
     */
    fun setCornerPointsColorChangeSpeedMs(cornerPointsColorChangeSpeedMs: Int) {
        this.cornerPointsColorChangeSpeedMs = cornerPointsColorChangeSpeedMs
    }

    /**
     * @param cornerPointsColor
     * * is colors of corner points
     * - if [cornerPointsColor] is empty and [setUseRandomCornerPointsColor] is `false` then corner colors will be randomly
     * - if [cornerPointsColor] is not empty and [setUseRandomCornerPointsColor] is `true` then corner colors will be randomly
     */
    fun setCornerPointsColor(cornerPointsColor: IntArray) {
        this.cornerPointsColor = cornerPointsColor
    }

    /**
     * @param cornerPointsRadius is radius of corner point, default value `4dp`
     */
    fun setCornerPointsRadius(cornerPointsRadius: Float) {
        this.cornerPointsRadius = cornerPointsRadius
    }


    fun setWheelItemText(textOrientation: TextOrientation, textPadding: Float, textSize: Float, letterSpacing: Float, typeface: Typeface) {
        setTextOrientation(textOrientation = textOrientation)
        setTextPadding(textPadding = textPadding)
        setTextSize(textSize = textSize)
        setTextLetterSpacing(letterSpacing = letterSpacing)
        setTextFont(typeface = typeface)
    }

    /**
     * @param textOrientation is text orientation of wheel items [TextOrientation.HORIZONTAL], [TextOrientation.VERTICAL], [TextOrientation.VERTICAL_TO_CENTER] or [TextOrientation.VERTICAL_TO_CORNER] default value [TextOrientation.HORIZONTAL]
     */
    fun setTextOrientation(textOrientation: TextOrientation) {
        this.textOrientation = textOrientation
    }

    /**
     * @param textPadding is text padding from wheel corner, default value `4dp`
     */
    fun setTextPadding(textPadding: Float) {
        this.textPadding = textPadding
    }

    /**
     * @param textSize is text size of wheel items, default value `16sp`
     */
    fun setTextSize(textSize: Float) {
        itemTextSize = textSize
    }

    /**
     * @param letterSpacing
     * * is letter spacing of wheel items text
     * - letterSpacing must be in range `0.0F` - `1.0F`
     * - letterSpacing is not in range then letter spacing be `0.1F`
     * - default value `0.1F`
     */
    fun setTextLetterSpacing(letterSpacing: Float) {
        itemTextLetterSpacing = letterSpacing
    }

    /**
     * @param typeface is custom font typeface of wheel items text
     */
    fun setTextFont(typeface: Typeface) {
        itemTextFont = typeface
    }

    /**
     * @param textPositionFraction
     * * is text vertical position fraction in wheel slice only effect when [TextOrientation] is [TextOrientation.VERTICAL_TO_CENTER] or [TextOrientation.VERTICAL_TO_CORNER]
     * - The smaller the value, the closer to the center
     * - The larger the value, the closer to the corners
     * - default value `0.7F`
     */
    fun setTextPositionFraction(@FloatRange(from = 0.1, to = 0.9) textPositionFraction: Float) {
        this.textPositionFraction = textPositionFraction
    }

    /**
     * @param sizeMultiplier is item icon size multiplier value, default value `1.0F` and default icon size `36dp`
     */
    fun setIconSizeMultiplier(sizeMultiplier: Float) {
        iconSizeMultiplier = sizeMultiplier
    }

    /**
     * @param iconPositionFraction
     * * is icon vertical position fraction in wheel slice
     * - The smaller the value, the closer to the center
     * - The larger the value, the closer to the corners
     * - default value `0.5F`
     */
    fun setIconPositionFraction(@FloatRange(from = 0.1, to = 0.9) iconPositionFraction: Float) {
        this.iconPositionFraction = iconPositionFraction
    }

    /**
     * this function set rotation listener to wheel view
     * also if this function don't call then wheel view is not notify user
     */
    fun setWheelViewListener(wheelViewListener: WheelViewListener) {
        this.wheelViewListener = wheelViewListener
    }

    /**
     * this function rotate wheel to given target
     */
    fun rotateWheelToTarget(target: Int) {

        if (target < 0) {
            throw IllegalArgumentException("WheelView target must be bigger than 0 (zero). Provided target: $target")
        } else if (target > spinData.size) {
            throw IndexOutOfBoundsException("WheelView target must be between 0 and wheelItems last index ${wheelData.size - 1} (exclusive). Provided target: $target")
        } else {
            val animatorListener = object : Animator.AnimatorListener {
                override fun onAnimationStart(animation: Animator) {
                    wheelViewListener?.onRotationStatus(RotationStatus.ROTATING)
                }

                override fun onAnimationEnd(animation: Animator) {
                    wheelViewListener?.onRotationStatus(RotationStatus.COMPLETED)
                    LogUtils.e("Target: $target")
                    wheelViewListener?.onRotationComplete(spinData[target])

                    animation.removeAllListeners()
                    clearAnimation()
                }

                override fun onAnimationCancel(animation: Animator) {
                    wheelViewListener?.onRotationStatus(RotationStatus.CANCELED)
                }

                override fun onAnimationRepeat(animation: Animator) { // no need
                }
            }

            animate().apply {
                interpolator = DecelerateInterpolator()
                duration = rotateTime
                rotation(getRotationValueOfTarget(target = target))
                setListener(animatorListener)
                start()
            }
        }
    }

    /**
     * this function rotate wheel to given random target
     */
    fun rotateWheelRandomTarget() {
        val randomTarget: Int = Random.nextInt(0, spinData.size)

        val animatorListener = object : Animator.AnimatorListener {
            override fun onAnimationStart(animation: Animator) {
                wheelViewListener?.onRotationStatus(RotationStatus.ROTATING)
            }

            override fun onAnimationEnd(animation: Animator) {
                wheelViewListener?.onRotationStatus(RotationStatus.COMPLETED)

                wheelViewListener?.onRotationComplete(spinData[randomTarget])

                animation.removeAllListeners()
                clearAnimation()
            }

            override fun onAnimationCancel(animation: Animator) {
                wheelViewListener?.onRotationStatus(RotationStatus.CANCELED)
            }

            override fun onAnimationRepeat(animation: Animator) { // no need
            }
        }

        animate().apply {
            interpolator = DecelerateInterpolator()
            duration = rotateTime
            rotation(getRotationValueOfTarget(target = randomTarget))
            setListener(animatorListener)
            start()
        }
    }

    fun resetWheel() {
        val animatorListener = object : Animator.AnimatorListener {
            override fun onAnimationStart(animation: Animator) { // no need
            }

            override fun onAnimationEnd(animation: Animator) {
                wheelViewListener?.onRotationStatus(RotationStatus.IDLE)
                animation.removeAllListeners()
                clearAnimation()
            }

            override fun onAnimationCancel(animation: Animator) { // no need
            }

            override fun onAnimationRepeat(animation: Animator) { // no need
            }
        }
        animate().apply {
            duration = 0
            rotation(0F)
            setListener(animatorListener)
            start()
        }
    }

    /**
     * this function provide wheel rotate value
     */
    /*private fun getRotationValueOfTarget(target: Int): Float {
        val sweepAngle: Float = (360 / wheelData.size.toFloat())
        val halfOfWheelItem: Float = sweepAngle / 2
        val targetItemAngle: Float = sweepAngle * (target + 1)

        val rotationSpeed = when (rotateSpeed) {
            RotationSpeed.FAST -> 15 * rotateSpeedMultiplier
            RotationSpeed.NORMAL -> 10 * rotateSpeedMultiplier
            RotationSpeed.SLOW -> 5 * rotateSpeedMultiplier
        }

        return when (rotationDirection) {
            RotationDirection.CLOCKWISE -> {
                val rotationAngleOfTarget = if (stopCenterOfItem) {
                    270 - targetItemAngle + halfOfWheelItem
                } else {
                    val maxRange: Int = sweepAngle.toInt() - 1
                    val stopPosition = Random.nextInt(1, maxRange)
                    270 - targetItemAngle + stopPosition
                }

                (360 * rotationSpeed) + rotationAngleOfTarget
            }
            RotationDirection.COUNTER_CLOCKWISE -> {
                val rotationAngleOfTarget = if (stopCenterOfItem) {
                    -270 + targetItemAngle - halfOfWheelItem
                } else {
                    val maxRange: Int = sweepAngle.toInt() - 1
                    val stopPosition = Random.nextInt(1, maxRange)
                    -270 + targetItemAngle - stopPosition
                }

                -((360 * rotationSpeed) + rotationAngleOfTarget)
            }
        }
    }*/

    private fun getRotationValueOfTarget(target: Int): Float {
        val sweepAngle = 360f / spinData.size
        val halfOfWheelItem = sweepAngle / 2

        // 1. Tính Góc Trung Tâm của ô mục tiêu khi Wheel ở 0 độ
        val targetItemCenterAngle = sweepAngle * target + halfOfWheelItem

        // 2. Tính số vòng quay ngẫu nhiên (để mỗi lần quay là khác nhau)
        val minRotations = when (rotateSpeed) {
            // Ví dụ: tối thiểu 5 vòng
            RotationSpeed.FAST -> 5
            RotationSpeed.NORMAL -> 8
            RotationSpeed.SLOW -> 12
        } * rotateSpeedMultiplier.toInt()

        // Thêm ngẫu nhiên 1 đến 3 vòng
        val extraRandomRotations = Random.nextInt(1, 4)
        val totalRotations = (minRotations + extraRandomRotations).toFloat()

        // 3. Góc Dừng Cuối Cùng (final angle)
        return when (rotationDirection) {
            RotationDirection.CLOCKWISE -> {
                val rotationAngleOfTarget: Float

                if (stopCenterOfItem) {
                    // Quay ngược chiều kim đồng hồ để đưa mục tiêu đến 270 độ (12 giờ)
                    rotationAngleOfTarget = 270f - targetItemCenterAngle
                } else {
                    // Dừng ngẫu nhiên trong phạm vi ô
                    val randomOffset = Random.nextFloat() * sweepAngle // Ngẫu nhiên từ 0 đến sweepAngle
                    rotationAngleOfTarget = 270f - (sweepAngle * target + randomOffset)
                }

                // Công thức: (Tổng số vòng * 360) + Góc dừng cuối cùng (luôn phải là góc dương)
                var finalAngle = (360f * totalRotations) + rotationAngleOfTarget

                // Đảm bảo góc dừng không bị âm (ví dụ: -50 độ thành 310 độ)
                while (finalAngle < 0) {
                    finalAngle += 360f
                }
                return finalAngle
            }

            RotationDirection.COUNTER_CLOCKWISE -> {
                // Quay ngược chiều kim đồng hồ, cần giá trị âm.
                // Logic ngược lại: Mục tiêu cần nằm ở 270 độ sau khi quay.

                val rotationAngleOfTarget: Float

                if (stopCenterOfItem) {
                    // Đưa mục tiêu đến 270 độ, giá trị âm
                    rotationAngleOfTarget = -(targetItemCenterAngle - 270f)
                } else {
                    val randomOffset = Random.nextFloat() * sweepAngle
                    rotationAngleOfTarget = -( (sweepAngle * target + randomOffset) - 270f )
                }

                // Công thức: -( (Tổng số vòng * 360) + Giá trị tuyệt đối của góc dừng)
                // (Đảm bảo giá trị trả về là âm và lớn hơn 1 vòng quay)
                return -((360f * totalRotations) + abs(rotationAngleOfTarget))
            }
        }
    }

/*    private fun getRotationValueOfTarget(target: Int): Float {
        val sweepAngle = 360f / spinData.size
        val halfOfWheelItem = sweepAngle / 2
        val targetItemAngle = sweepAngle * target

        val rotationSpeed = when (rotateSpeed) {
            RotationSpeed.FAST -> 15 * rotateSpeedMultiplier
            RotationSpeed.NORMAL -> 10 * rotateSpeedMultiplier
            RotationSpeed.SLOW -> 5 * rotateSpeedMultiplier
        }

        return when (rotationDirection) {
            RotationDirection.CLOCKWISE -> {
                val rotationAngleOfTarget = if (stopCenterOfItem) {
                    270f - (targetItemAngle + halfOfWheelItem)
                } else {
                    val maxRange = sweepAngle.toInt() - 1
                    val stopPosition = Random.nextInt(1, maxRange)
                    270f - (targetItemAngle + stopPosition)
                }
                (360f * rotationSpeed) + rotationAngleOfTarget
            }
            RotationDirection.COUNTER_CLOCKWISE -> {
                val rotationAngleOfTarget = if (stopCenterOfItem) {
                    -270f + (targetItemAngle + halfOfWheelItem)
                } else {
                    val maxRange = sweepAngle.toInt() - 1
                    val stopPosition = Random.nextInt(1, maxRange)
                    -270f + (targetItemAngle + stopPosition)
                }
                -((360f * rotationSpeed) + rotationAngleOfTarget)
            }
        }
    }*/


    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)

        val minDimension = min(measuredWidth, measuredHeight)

        var finalWheelStrokeThickness = 0f
        if (drawWheelStroke) {
            finalWheelStrokeThickness = wheelStrokeThickness

            wheelStrokeRadius = minDimension / 2F
        }

        wheelRadius = minDimension / 2F - finalWheelStrokeThickness

        centerOfWheel = minDimension / 2F

        setMeasuredDimension(minDimension, minDimension)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        setupPaints()

        drawWheelOuterStroke(canvas)
        drawWheelStroke(canvas)
//        drawWheelShadowStroke(canvas)

        drawWheelBackground(canvas = canvas)

        if (spinData.isNotEmpty()) {
//            drawWheelItems(canvas = canvas)
            drawSpinItems(canvas = canvas)
            drawItemSeparator(canvas = canvas)
        }

        drawCornerPoints(canvas = canvas)

        drawCenterPoint(canvas = canvas)
    }

    private fun drawSpinItems(canvas: Canvas) {
        var startAngle = 0F
        val sweepAngle: Float = 360F / spinData.size
        spinData.forEach { item ->
//            val wheelBackgroundColorShader = if (item.backgroundColor.size == 1) {
            val wheelBackgroundColor = item.backgroundColor[0]
//            wheelItemBackgroundPaint.shader = wheelBackgroundShader
            wheelItemBackgroundPaint.style = Paint.Style.FILL
            wheelItemBackgroundPaint.color = wheelBackgroundColor
            val itemArc = RectF(
                centerOfWheel - wheelRadius + 15f,
                centerOfWheel - wheelRadius + 15f,
                centerOfWheel + wheelRadius - 15f,
                centerOfWheel + wheelRadius - 15f,
            )

            canvas.drawArc(itemArc, startAngle,sweepAngle, true, wheelItemBackgroundPaint)

            val itemTextTypeface = item.textFontTypeface ?: itemTextFont

            wheelItemTextPaint.textSize = item.textSize

            val adjustedRadius = (wheelRadius - wheelItemTextPaint.textSize - textPadding)

            val textRectF = RectF(
                centerOfWheel - adjustedRadius,
                centerOfWheel - adjustedRadius,
                centerOfWheel + adjustedRadius,
                centerOfWheel + adjustedRadius,
            )

            val path = Path().apply {
                addArc(textRectF, startAngle,sweepAngle)
            }

            val bounds = RectF()
            path.computeBounds(bounds, true)

//            val textPaintShader = if (item.textColor.size == 1) {
            val textPaintColor = if (item.textColor.size == 1) {
                item.textColor[0]
            } else if (item.textColor.isEmpty()) {
                throw IllegalArgumentException("At least one color value is required: textColor list is empty.")
            } else {
                item.textColor[0]
            }
            wheelItemTextPaint.apply {
                Paint().apply {
                    typeface = itemTextTypeface
//                    shader = textPaintShader
                    color = textPaintColor
                    style = Paint.Style.FILL
                }
            }
            // Tính vị trí icon trước (trước đây dùng cho icon)
/*            val iconRadius = wheelRadius * iconPositionFraction
            val iconAngle = sweepAngle * spinData.indexOf(item).toFloat() + sweepAngle / 2
            val iconRadians = Math.toRadians(iconAngle.toDouble())
            val iconX = centerOfWheel + iconRadius * cos(iconRadians).toFloat()
            val iconY = centerOfWheel + iconRadius * sin(iconRadians).toFloat()*/

            // --- Tính vị trí text trước đây (trước đây dùng cho text) ---
            val textRadius = wheelRadius * 0.8f
            val middleAngle = (startAngle + sweepAngle / 2)
            val middleAngleRad = Math.toRadians(middleAngle.toDouble()).toFloat()
            val textX = centerOfWheel + textRadius * cos(middleAngleRad)
            val textY = centerOfWheel + textRadius * sin(middleAngleRad)

            val angle = sweepAngle * spinData.indexOf(item).toFloat() + sweepAngle / 2
            val radians = Math.toRadians(angle.toDouble())

            val sliceCenterX = (centerOfWheel + (wheelRadius * iconPositionFraction) * cos(radians)).toFloat()
            val sliceCenterY = (centerOfWheel + (wheelRadius * iconPositionFraction) * sin(radians)).toFloat()

            // --- Vẽ text ở vị trí icon trước đây ---
            canvas.withSave {
//                rotate(iconAngle, iconX, iconY) // xoay theo góc icon
        // 1. Di chuyển Canvas đến tâm vị trí Text
                if (item.text.contains("x") || item.text.contains("+") || item.icon != null) {
                    translate(textX, textY)
                } else {
                    translate(sliceCenterX, sliceCenterY)
                }
                // 2. Xoay Canvas
                val rotationAngle = middleAngle
                rotate(rotationAngle)

                // 3. Vẽ Text tại gốc (0, 0) của canvas đã xoay
                // Vị trí X=0: Text được căn giữa theo chiều ngang (vuông góc với bán kính)
                // Vị trí Y: Vẫn là giá trị cũ của bạn, điều chỉnh vị trí dọc theo bán kính
                if (rotationAngle <= 180F) {
                    drawText(
                        item.text,
                        0F,
                        wheelItemTextPaint.textSize / 3,
                        wheelItemTextPaint
                    )
                } else {
                    if (item.text.length <= 13) {
                        drawText(
                            item.text,
                            20F,
                            wheelItemTextPaint.textSize / 3,
                            wheelItemTextPaint
                        )
                    } else {
                        drawText(
                            item.text,
                            33F,
                            wheelItemTextPaint.textSize / 3,
                            wheelItemTextPaint
                        )
                    }
                }
/*                drawText(
                    item.text,
                    textX,
                    textY + (wheelItemTextPaint.textSize / 3),
                    wheelItemTextPaint
                )*/
            }

            // --- Vẽ icon ở vị trí text trước đây ---
            item.icon?.let { icon ->
                val imgWidth: Int = (resources.getDimensionPixelSize(R.dimen.dp36) * iconSizeMultiplier).toInt()
                val angle = sweepAngle * spinData.indexOf(item).toFloat() + sweepAngle / 2
                val radians = Math.toRadians(angle.toDouble())

                val sliceCenterX = (centerOfWheel + (wheelRadius * iconPositionFraction) * cos(radians)).toFloat()
                val sliceCenterY = (centerOfWheel + (wheelRadius * iconPositionFraction) * sin(radians)).toFloat()

                canvas.withTranslation(sliceCenterX, sliceCenterY) {
                    rotate(angle + 90F)

                    val rect = Rect(
                        -imgWidth / 2,
                        -imgWidth / 2,
                        imgWidth / 2,
                        imgWidth / 2
                    )

                    drawBitmap(icon, null, rect, null)
                }
            }
            startAngle += sweepAngle
        }
    }
    /**
     * this function is draw a wheel items with given wheelData list
     * if wheelData list is empty then wheel items are not drawn
     */
    private fun drawWheelItems(canvas: Canvas) {
        var startAngle = 0F
        val sweepAngle: Float = 360F / wheelData.size

        wheelData.forEach { item ->
//            val wheelBackgroundColorShader = if (item.backgroundColor.size == 1) {
            val wheelBackgroundColor = if (item.backgroundColor.size == 1) {
                  item.backgroundColor[0]
             /*   RadialGradient(
                    centerOfWheel,
                    centerOfWheel,
                    wheelRadius,
                    intArrayOf(item.backgroundColor[0], item.backgroundColor[0]),
                    null,
                    Shader.TileMode.CLAMP
                )*/
            } else if (item.backgroundColor.isEmpty()) {
                throw IllegalArgumentException("At least one color value is required: backgroundColor array is empty.")
            } else {
                if (wheelData.indexOf(item) % 2 == 0) {
                    item.backgroundColor[0]
                } else {
                    item.backgroundColor[1]
                }
/*                RadialGradient(
                    centerOfWheel,
                    centerOfWheel,
                    wheelRadius,
                    item.backgroundColor,
                    null,
                    Shader.TileMode.CLAMP
                )*/

            }
//            wheelItemBackgroundPaint.shader = wheelBackgroundShader
            wheelItemBackgroundPaint.style = Paint.Style.FILL
            wheelItemBackgroundPaint.color = wheelBackgroundColor
            val itemArc = RectF(
                centerOfWheel - wheelRadius + 15f,
                centerOfWheel - wheelRadius + 15f,
                centerOfWheel + wheelRadius - 15f,
                centerOfWheel + wheelRadius - 15f,
            )

            canvas.drawArc(itemArc, startAngle, sweepAngle, true, wheelItemBackgroundPaint)

            val itemTextTypeface = item.textFontTypeface ?: itemTextFont

            val adjustedRadius = (wheelRadius - wheelItemTextPaint.textSize - textPadding)

            val textRectF = RectF(
                centerOfWheel - adjustedRadius,
                centerOfWheel - adjustedRadius,
                centerOfWheel + adjustedRadius,
                centerOfWheel + adjustedRadius,
            )

            val path = Path().apply {
                addArc(textRectF, startAngle, sweepAngle)
            }

            val bounds = RectF()
            path.computeBounds(bounds, true)

//            val textPaintShader = if (item.textColor.size == 1) {
            val textPaintColor = if (item.textColor.size == 1) {
                item.textColor[0]
               /* LinearGradient(
                    bounds.left,
                    bounds.left,
                    bounds.right,
                    bounds.right,
                    intArrayOf(item.textColor[0], item.textColor[0]),
                    null,
                    Shader.TileMode.CLAMP
                )*/
            } else if (item.textColor.isEmpty()) {
                throw IllegalArgumentException("At least one color value is required: textColor list is empty.")
            } else {
                item.textColor[0]
               /* LinearGradient(
                    bounds.left,
                    bounds.left,
                    bounds.right,
                    bounds.right,
                    item.textColor,
                    null,
                    Shader.TileMode.CLAMP
                )*/
            }
            wheelItemTextPaint.apply {
                Paint().apply {
                    typeface = itemTextTypeface
//                    shader = textPaintShader
                    color = textPaintColor
                    style = Paint.Style.FILL
                }
            }

            // Tính vị trí icon trước (trước đây dùng cho icon)
            val iconRadius = wheelRadius * iconPositionFraction
            val iconAngle = sweepAngle * wheelData.indexOf(item).toFloat() + sweepAngle / 2
            val iconRadians = Math.toRadians(iconAngle.toDouble())
            val iconX = centerOfWheel + iconRadius * cos(iconRadians).toFloat()
            val iconY = centerOfWheel + iconRadius * sin(iconRadians).toFloat()

            // --- Vẽ text ở vị trí icon trước đây ---
            canvas.withSave {
//                rotate(iconAngle, iconX, iconY) // xoay theo góc icon
                drawText(item.text, iconX, iconY + (wheelItemTextPaint.textSize / 3), wheelItemTextPaint)
            }

            // --- Tính vị trí text trước đây (trước đây dùng cho text) ---
            val textRadius = wheelRadius * 0.8f
            val middleAngle = startAngle + sweepAngle / 2
            val middleAngleRad = Math.toRadians(middleAngle.toDouble()).toFloat()
            val textX = centerOfWheel + textRadius * cos(middleAngleRad)
            val textY = centerOfWheel + textRadius * sin(middleAngleRad)

            // --- Vẽ icon ở vị trí text trước đây ---
            item.icon?.let { icon ->
                val imgWidth: Int = (resources.getDimensionPixelSize(R.dimen.dp36) * iconSizeMultiplier).toInt()
                canvas.withTranslation(textX, textY) {
                    if (wheelData.indexOf(item) % 2 == 0) {
                        rotate(middleAngle + 15F)
                    } else {
                        rotate(middleAngle + 180F)
                    }
                    val rect = Rect(-imgWidth / 2, -imgWidth / 2, imgWidth / 2, imgWidth / 2)
                    drawBitmap(icon, null, rect, null)
                }
            }


            /*            when (textOrientation) {
                            TextOrientation.HORIZONTAL -> {
                                val separatedText = item.text.split("\n")

                                val horizontalOffset = (((wheelRadius * Math.PI) / wheelRadius)).toFloat()
                                val verticalOffset = ((wheelRadius / 2 / 3) - 75)

                                if (separatedText.size > 1) {
                                    separatedText.forEachIndexed { lineIndex, lineText ->
                                        canvas.drawTextOnPath(
                                            lineText,
                                            path,
                                            horizontalOffset,
                                            verticalOffset + ((wheelItemTextPaint.textSize + wheelItemTextPaint.letterSpacing) * lineIndex),
                                            wheelItemTextPaint
                                        )
                                    }
                                } else {
                                    canvas.drawTextOnPath(
                                        item.text,
                                        path,
                                        horizontalOffset,
                                        verticalOffset,
                                        wheelItemTextPaint
                                    )
                                }
                            }
                            TextOrientation.VERTICAL -> {
                                val textArray = item.text.toCharArray()

                                val horizontalOffset = (((wheelRadius * Math.PI) / wheelRadius)).toFloat()
                                val verticalOffset = ((wheelRadius / 2 / 3) - 75)

                                textArray.forEachIndexed { index, char ->
                                    canvas.drawTextOnPath(
                                        char.toString(),
                                        path,
                                        horizontalOffset,
                                        verticalOffset + (index * wheelItemTextPaint.textSize),
                                        wheelItemTextPaint
                                    )
                                }
                            }
                            TextOrientation.VERTICAL_TO_CENTER -> {
                                val middleAngle = startAngle + sweepAngle / 2
                                val middleAngleRad = Math.toRadians(middleAngle.toDouble()).toFloat()
                                val textRadius = wheelRadius * textPositionFraction

                                val x = centerOfWheel + textRadius * cos(middleAngleRad)
                                val y = centerOfWheel + textRadius * sin(middleAngleRad)

                                canvas.withSave {
                                    val rotationAngle = middleAngle + 180

                                    rotate(rotationAngle, x, y)

                                    drawText(item.text, x, y + (wheelItemTextPaint.textSize / 3), wheelItemTextPaint)
                                }
                            }
                            TextOrientation.VERTICAL_TO_CORNER -> {
                                val middleAngle = startAngle + sweepAngle / 2
                                val middleAngleRad = Math.toRadians(middleAngle.toDouble()).toFloat()
                                val textRadius = wheelRadius * textPositionFraction

                                val x = centerOfWheel + textRadius * cos(middleAngleRad)
                                val y = centerOfWheel + textRadius * sin(middleAngleRad)

                                canvas.withSave {
                                    rotate(middleAngle, x, y)

                                    drawText(item.text, x, y + (wheelItemTextPaint.textSize / 3), wheelItemTextPaint)
                                }
                            }
                        }

                        item.icon?.let { icon ->
                            val imgWidth: Int = (resources.getDimensionPixelSize(R.dimen.dp36) * iconSizeMultiplier).toInt()
                            val angle = sweepAngle * wheelData.indexOf(item).toFloat() + sweepAngle / 2
                            val radians = Math.toRadians(angle.toDouble())

                            val sliceCenterX = (centerOfWheel + (wheelRadius * iconPositionFraction) * cos(radians)).toFloat()
                            val sliceCenterY = (centerOfWheel + (wheelRadius * iconPositionFraction) * sin(radians)).toFloat()

                            canvas.withTranslation(sliceCenterX, sliceCenterY) {
                                rotate(angle + 90F)

                                val rect = Rect(
                                    -imgWidth / 2,
                                    -imgWidth / 2,
                                    imgWidth / 2,
                                    imgWidth / 2
                                )

                                drawBitmap(icon, null, rect, null)
                            }
                        }*/

            startAngle += sweepAngle
        }
    }

    /**
     * this function is draw a wheel stroke with given stroke color
     * if wheel stroke color is not given then wheel stroke color be black(default)
     */
    private fun drawWheelStroke(canvas: Canvas) {
        if (drawWheelStroke) {
            val wheelStrokeShader = if (wheelStrokeColor.size == 1) {
                LinearGradient(
                    0F,
                    0F,
                    wheelStrokeRadius,
                    wheelStrokeRadius,
                    intArrayOf(wheelStrokeColor[0], wheelStrokeColor[0]),
                    null,
                    Shader.TileMode.CLAMP
                )
            } else if (wheelStrokeColor.isEmpty()) {
                LinearGradient(
                    0F,
                    0F,
                    wheelStrokeRadius,
                    wheelStrokeRadius,
                    intArrayOf(Color.BLACK, Color.BLACK),
                    null,
                    Shader.TileMode.CLAMP
                )
            } else {
                LinearGradient(
                    0F,
                    0F,
                    wheelStrokeRadius,
                    wheelStrokeRadius,
                    wheelStrokeColor,
                    null,
                    Shader.TileMode.CLAMP
                )
            }

            wheelStrokePaint.shader = wheelStrokeShader
            canvas.drawCircle(centerOfWheel, centerOfWheel, wheelStrokeRadius, wheelStrokePaint)
        }
    }

    private fun drawWheelShadowStroke(canvas: Canvas) {
        if (drawWheelStroke) {
/*            centerOfWheel - wheelRadius + 10f,
            centerOfWheel - wheelRadius + 10f,
            centerOfWheel + wheelRadius - 10f,
            centerOfWheel + wheelRadius - 10f,*/
            canvas.drawCircle(centerOfWheel, centerOfWheel, wheelStrokeRadius, wheelShadowStrokePaint)
        }
    }

    private fun drawWheelOuterStroke(canvas: Canvas) {
        if (drawWheelStroke) {
            canvas.drawCircle(centerOfWheel, centerOfWheel, wheelStrokeRadius - 10f, wheelOuterStrokePaint)
        }
    }

    /**
     * this function is draw a wheel with given wheel color
     * if wheel color is not given then wheel color be black(default)
     */
    private fun drawWheelBackground(canvas: Canvas) {
            val wheelBackgroundPaint = Paint().apply {
                isAntiAlias = true
                isDither = true
                color = "#FF9A24".toColorInt()
                maskFilter = BlurMaskFilter(10f, BlurMaskFilter.Blur.NORMAL)
            }

            setLayerType(View.LAYER_TYPE_SOFTWARE, null)

            canvas.drawCircle(
                centerOfWheel, centerOfWheel, wheelRadius, wheelBackgroundPaint
            )
    }

    /**
     * this function is draw a wheel item separator with given color
     * if wheel item separator color is not given then wheel stroke color be black(default)
     */
    private fun drawItemSeparator(canvas: Canvas) {
        if (drawItemSeparator) {
            val itemSeparatorShader = if (wheelItemSeparatorColor.size == 1) {
                RadialGradient(
                    centerOfWheel,
                    centerOfWheel,
                    wheelRadius,
                    intArrayOf(wheelItemSeparatorColor[0], wheelItemSeparatorColor[0]),
                    null,
                    Shader.TileMode.CLAMP
                )
            } else if (wheelItemSeparatorColor.isEmpty()) {
                RadialGradient(
                    centerOfWheel,
                    centerOfWheel,
                    wheelRadius,
                    intArrayOf(Color.BLACK, Color.BLACK),
                    null,
                    Shader.TileMode.CLAMP
                )
            } else {
                RadialGradient(
                    centerOfWheel,
                    centerOfWheel,
                    wheelRadius,
                    wheelItemSeparatorColor,
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            wheelItemSeparatorPaint.shader = itemSeparatorShader
            wheelItemSeparatorPaint.strokeWidth = itemSeparatorThickness

            spinData.forEachIndexed { index, _ ->
                val angle = index * (360F / spinData.size)
                val radians = Math.toRadians(angle.toDouble())
                val endX = centerOfWheel + wheelRadius * cos(radians).toFloat()
                val endY = centerOfWheel + wheelRadius * sin(radians).toFloat()
                canvas.drawLine(centerOfWheel, centerOfWheel, endX, endY, wheelItemSeparatorPaint)
            }
        }
    }

    /**
     * this function is draw a small point with given color
     * if point color is not given then point color be white(default)
     */
    private fun drawCenterPoint(canvas: Canvas) {
        if (drawCenterPoint) {
            val paint = Paint().apply {
                isAntiAlias = true
                isDither = true
                color = centerPointColor
            }

            canvas.drawCircle(centerOfWheel, centerOfWheel, centerPointRadius, paint)
        }
    }

    /**
     * this function is draw a small points around wheel corners with given color
     */
    private fun drawCornerPoints(canvas: Canvas) {
        if (drawCornerPoints) {
            if (wheelCornerPointColors.isEmpty()) {
                val pointsOnCircle = spinData.size + (spinData.size * cornerPointsEachSlice)
                wheelCornerPointColors = IntArray(pointsOnCircle) { Color.WHITE }
            }

            var finalWheelStrokeThickness = 0f
            if (drawWheelStroke) {
                finalWheelStrokeThickness = wheelStrokeThickness
            }
            val minDimension = min(measuredWidth, measuredHeight)

            val wheelPointsRadius = if (finalWheelStrokeThickness == 0F) {
                (minDimension / 2F - (finalWheelStrokeThickness / 2)) - (cornerPointsRadius * 2)
            } else {
                minDimension / 2F - (finalWheelStrokeThickness / 2)
            }

            val pointsOnCircle = spinData.size + (spinData.size * cornerPointsEachSlice)
            val angleStep = (2 * Math.PI / pointsOnCircle).toFloat()

            val cornerPointsPaint = Paint().apply {
                isAntiAlias = true
                isDither = true
            }

            for (i in 0 until pointsOnCircle) {
                val angle = i * angleStep
                val pointX = centerOfWheel + wheelPointsRadius * cos(angle)
                val pointY = centerOfWheel + wheelPointsRadius * sin(angle)

                if (useCornerPointsGlowEffect) {
                    cornerPointsPaint.color = wheelCornerPointColors[i]
                    cornerPointsPaint.alpha = 77

                    canvas.drawCircle(pointX, pointY, cornerPointsRadius * 1.5F, cornerPointsPaint)
                }

                cornerPointsPaint.color = wheelCornerPointColors[i]
                cornerPointsPaint.alpha = 255
                canvas.drawCircle(pointX, pointY, cornerPointsRadius, cornerPointsPaint)
            }
        }
    }
}