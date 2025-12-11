/*
package com.codefun.pixelart.customView

import android.animation.Animator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import androidx.core.graphics.toColorInt
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.model.ConfigResponse
import com.codefun.pixelart.model.Item
import com.codefun.pixelart.model.ProbabilitiesResponse
import com.codefun.pixelart.model.Wheel
import com.google.gson.annotations.SerializedName
import kotlin.collections.map
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// =================================================================================================
// 2. CÁC LỚP DATA MODEL VÀ INTERFACE NỘI BỘ
// =================================================================================================

*/
/**
 * Lớp dữ liệu nội bộ được sử dụng để vẽ mỗi phân đoạn (segment) của vòng quay.
 * Bao gồm thông tin góc để vẽ các segment không đồng đều.
 *//*

data class SpinData(
    val itemId: Int, // << ĐÃ THÊM: ID của Item từ API
    val text: String,
    val textColor: IntArray,
    val backgroundColor: IntArray,
    val icon: Bitmap? = null,
    val textFontTypeface: Typeface? = Typeface.DEFAULT_BOLD,
    val startAngle: Float,
    val sweepAngle: Float
)

enum class RotationStatus {
    IDLE, ROTATING, COMPLETED, CANCELED
}

interface SpinViewListener {
    // Truyền lại SpinData nội bộ sau khi hoàn thành
    fun onRotationCompleteListener(wheelData: SpinData)
    fun onRotationStatusListener(status: RotationStatus)
}

// =================================================================================================
// 3. LỚP CUSTOM VIEW: LuckySpin (Đã cập nhật logic quay)
// =================================================================================================

class LuckySpin @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr), View.OnTouchListener, SpinViewListener {

    private var wheelDataList: List<SpinData> = emptyList()
    private var center = PointF(0f, 0f)
    private var radius = 0f
    private var currentRotationAngle = 0f // Góc quay hiện tại của toàn bộ vòng quay (clockwise)
    private var rotationStatus = RotationStatus.IDLE

    // Paints (Không thay đổi)
    private val segmentPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glowPointPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val centerHubPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val centerArrowPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val defaultSegmentColors = intArrayOf("#FFD54F".toColorInt(), "#FFF2D9".toColorInt())
    private val defaultTextColor = "#F72501".toColorInt()
    private val strokeColor = "#FFD488".toColorInt()
    private val glowPointColor = "#FF6F61".toColorInt()
    private val centerHubColor = "#F72501".toColorInt()
    private val wheelStrokeThickness = 45f

    init {
        // ... (phần khởi tạo Paint giữ nguyên)
        strokePaint.color = strokeColor
        strokePaint.style = Paint.Style.STROKE
        strokePaint.strokeWidth = wheelStrokeThickness

        centerHubPaint.color = centerHubColor
        centerHubPaint.style = Paint.Style.FILL

        glowPointPaint.color = glowPointColor
        glowPointPaint.style = Paint.Style.FILL_AND_STROKE
        glowPointPaint.setShadowLayer(8f, 0f, 0f, glowPointColor)
        setLayerType(LAYER_TYPE_SOFTWARE, null)

        centerArrowPaint.color = Color.WHITE
        centerArrowPaint.style = Paint.Style.FILL

        setWillNotDraw(false)
        setOnTouchListener(this)
    }

    */
/**
     * Hàm chính để truyền dữ liệu cấu hình từ API vào View và tính toán góc.
     *//*

    fun setSpinInfo(config: ConfigResponse?, properties: ProbabilitiesResponse?) {
        val items = config?.items ?: run {
            setupDummyData()
            return
        }

        val totalWeight = items.sumOf { it.weight ?: 0 }.toFloat()
        var currentStartAngle = 0f

        val spinDataList = items.map { item ->
            val weight = item.weight ?: 0
            val sweepAngle = if (totalWeight > 0) (weight / totalWeight) * 360f else 0f

            val bgColorIntArray = try {
                val index = items.indexOf(item)
                if (item.color.isNullOrEmpty()) {
                    intArrayOf(defaultSegmentColors[index % defaultSegmentColors.size])
                } else {
                    intArrayOf(item.color.toColorInt())
                }
            } catch (e: Exception) {
                e.printStackTrace()
                intArrayOf(defaultSegmentColors[items.indexOf(item) % defaultSegmentColors.size])
            }

            val iconBitmap = createIconFromRewardType(item.rewardType, item.rewardValue)

            val spinData = SpinData(
                itemId = item.id ?: -1, // Lưu itemId
                text = item.label ?: "N/A",
                textColor = intArrayOf(defaultTextColor),
                backgroundColor = bgColorIntArray,
                icon = iconBitmap,
                startAngle = currentStartAngle,
                sweepAngle = sweepAngle
            )

            currentStartAngle += sweepAngle

            spinData
        }.filter { it.sweepAngle > 0 }

        this.wheelDataList = spinDataList
        postInvalidate()
    }


    */
/**
     * Logic quay vòng quay.
     *
     * @param winningItemId ID của Item chiến thắng được xác định bởi API.
     *//*

    fun rotateWheel(winningItemId: Int) {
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
    }

    */
/**
     * Hàm này không còn cần thiết vì kết quả được xác định từ bên ngoài.
     * private fun getWinnerSegment(): SpinData { ... }
     *//*


    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        center.set(w / 2f, h / 2f)
        radius = min(w, h) / 2f - wheelStrokeThickness / 2f - 20f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (wheelDataList.isEmpty()) return

        canvas.save()
        // Xoay toàn bộ vòng quay theo góc quay hiện tại
        canvas.rotate(currentRotationAngle, center.x, center.y)

        val rectF = RectF(center.x - radius, center.y - radius, center.x + radius, center.y + radius)

        // 1. Vẽ các phân đoạn (Segments) KHÔNG ĐỒNG ĐỀU
        wheelDataList.forEach { wheelData ->
            val startAngle = wheelData.startAngle
            val sweepAngle = wheelData.sweepAngle

            val segmentColor = wheelData.backgroundColor[0]

            segmentPaint.color = segmentColor
            canvas.drawArc(rectF, startAngle, sweepAngle, true, segmentPaint)
        }

        // 2. Vẽ viền ngoài (Stroke)
        canvas.drawCircle(center.x, center.y, radius, strokePaint)

        // 3. Vẽ văn bản và biểu tượng trên từng phân đoạn
        wheelDataList.forEach { wheelData ->
            val startAngle = wheelData.startAngle
            val sweepAngle = wheelData.sweepAngle
            drawSegmentContent(canvas, wheelData, startAngle, sweepAngle)
        }

        canvas.restore() // Kết thúc xoay vòng quay

        // 4. Vẽ các điểm sáng (Glow Points) ở viền ngoài (Không bị xoay)
        drawGlowPoints(canvas)

        // 5. Vẽ trung tâm và mũi tên (Không bị xoay)
        drawCenterHub(canvas)
        drawPointerArrow(canvas)
    }

    // ... (Các hàm helper drawGlowPoints, drawCenterHub, drawPointerArrow, drawSegmentContent giữ nguyên)

    */
/**
     * Vẽ nội dung (Text và Icon) cho một phân đoạn.
     *//*

    private fun drawSegmentContent(canvas: Canvas, data: SpinData, startAngle: Float, sweepAngle: Float) {
        // Góc giữa phân đoạn
        val medianAngle = startAngle + sweepAngle / 2f

        // 1. Vẽ Icon
        data.icon?.let { bitmap ->
            val iconRadius = radius * 0.5f
            val iconX = center.x + iconRadius * cos(Math.toRadians(medianAngle.toDouble())).toFloat()
            val iconY = center.y + iconRadius * sin(Math.toRadians(medianAngle.toDouble())).toFloat()

            val iconSize = (radius * 0.2f).toInt()
            val iconRect = Rect(
                (iconX - iconSize / 2).toInt(),
                (iconY - iconSize / 2).toInt(),
                (iconX + iconSize / 2).toInt(),
                (iconY + iconSize / 2).toInt()
            )
            canvas.drawBitmap(bitmap, null, iconRect, segmentPaint)
        }

        // 2. Vẽ Text (Văn bản)
        if (data.text.isNotEmpty()) {
            textPaint.color = data.textColor[0]
            textPaint.textSize = radius * 0.12f
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.typeface = data.textFontTypeface

            val textRadius = radius * 0.75f

            // Xoay canvas để viết text thẳng hàng với segment
            canvas.save()
            // Xoay canvas về vị trí giữa segment (xoay 90 độ để text đứng thẳng)
            canvas.rotate(medianAngle + 90f, center.x, center.y)

            // Vẽ text
            canvas.drawText(data.text, center.x, center.y - textRadius, textPaint)

            canvas.restore()
        }
    }

    private fun drawGlowPoints(canvas: Canvas) {
        val numPoints = 16
        val degreesPerPoint = 360f / numPoints
        val pointRadius = radius + wheelStrokeThickness / 2f
        val dotSize = 8f

        for (i in 0 until numPoints) {
            val angle = i * degreesPerPoint
            val pointX = center.x + pointRadius * cos(Math.toRadians(angle.toDouble())).toFloat()
            val pointY = center.y + pointRadius * sin(Math.toRadians(angle.toDouble())).toFloat()
            canvas.drawCircle(pointX, pointY, dotSize, glowPointPaint)
        }
    }

    private fun drawCenterHub(canvas: Canvas) {
        val hubRadius = radius * 0.2f
        centerHubPaint.color = centerHubColor
        canvas.drawCircle(center.x, center.y, hubRadius, centerHubPaint)

        centerHubPaint.style = Paint.Style.STROKE
        centerHubPaint.strokeWidth = 6f
        centerHubPaint.color = "#FFD54F".toColorInt()
        canvas.drawCircle(center.x, center.y, hubRadius + 3f, centerHubPaint)
    }

    private fun drawPointerArrow(canvas: Canvas) {
        val arrowSize = radius * 0.1f
        val path = Path()
        path.moveTo(center.x, center.y - radius - wheelStrokeThickness / 2f - arrowSize)
        path.lineTo(center.x - arrowSize / 2, center.y - radius - wheelStrokeThickness / 2f)
        path.lineTo(center.x + arrowSize / 2, center.y - radius - wheelStrokeThickness / 2f)
        path.close()

        centerArrowPaint.color = centerHubColor
        canvas.drawPath(path, centerArrowPaint)
    }

    // Hàm helper để tạo Bitmap icon mẫu
    private fun createIconFromRewardType(rewardType: String?, rewardValue: Int?): Bitmap? {
        val color = when (rewardType?.lowercase()) {
            "coin", "currency" -> "#FFC107".toColorInt()
            "premium", "day" -> Color.RED
            "puzzle", "unlock" -> Color.GREEN
            else -> Color.GRAY
        }
        return createSampleIcon(color)
    }

    // Hàm tạo Bitmap icon đơn giản
    private fun createSampleIcon(color: Int): Bitmap {
        val size = 50
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = color
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)
        return bitmap
    }

    // Dữ liệu mẫu (chỉ dùng khi ConfigResponse trống)
    private fun setupDummyData() {
        val dummyItems = listOf(
            Item(id = 1, label = "Ops", weight = 10, color = "#FFD54F", rewardType = "none"),
            Item(id = 2, label = "Unlock 1 puzzle", weight = 20, color = "#FFF2D9", rewardType = "puzzle"),
            Item(id = 3, label = "x10 Coin", weight = 30, color = "#FFD54F", rewardType = "coin"),
            Item(id = 4, label = "1 day premium", weight = 15, color = "#FFF2D9", rewardType = "premium"),
            Item(id = 5, label = "x30 Coin", weight = 5, color = "#FFD54F", rewardType = "coin"),
            Item(id = 6, label = "Premium 1 Day", weight = 20, color = "#FF6F61", rewardType = "premium_day") // Item mẫu 6
        )
        setSpinInfo(ConfigResponse(items = dummyItems), null)
    }

    // Các hàm listener trống
    override fun onTouch(v: View?, event: MotionEvent?): Boolean = false
    override fun onRotationCompleteListener(wheelData: SpinData) {}
    override fun onRotationStatusListener(status: RotationStatus) {}
}*/
package com.codefun.pixelart.customView

import android.animation.Animator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.graphics.drawable.BitmapDrawable
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import androidx.core.content.ContextCompat
import androidx.core.graphics.toColorInt
import com.codefun.pixelart.R // Đảm bảo đã import R
import com.codefun.pixelart.model.ConfigResponse
import com.codefun.pixelart.model.Item
import com.codefun.pixelart.model.ProbabilitiesResponse
import com.codefun.pixelart.model.SpinData
import kotlin.collections.find
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// =================================================================================================
// 1. CÁC LỚP DATA MODEL EXTERNAL TỪ API (Được giữ lại cho tính độc lập)
// =================================================================================================

// =================================================================================================
// 2. CÁP LỚP DATA MODEL VÀ INTERFACE NỘI BỘ (Đã thêm itemId để tra cứu)
// =================================================================================================


enum class RotationStatus {
    IDLE, ROTATING, COMPLETED, CANCELED
}

interface SpinViewListener {
    // Truyền lại SpinData nội bộ sau khi hoàn thành
    fun onRotationCompleteListener(wheelData: SpinData)
    fun onRotationStatusListener(status: RotationStatus)
}

// =================================================================================================
// 3. LỚP CUSTOM VIEW: LuckySpin (Đã cập nhật logic quay và vẽ Center Hub)
// =================================================================================================

class LuckySpin @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr), View.OnTouchListener, SpinViewListener {

    private var wheelDataList: List<SpinData> = emptyList()
    private var center = PointF(0f, 0f)
    private var radius = 0f
    private var currentRotationAngle = 0f // Góc quay hiện tại của toàn bộ vòng quay (clockwise)
    private var rotationStatus = RotationStatus.IDLE

    // Paints (Giữ lại một số Paint cơ bản)
    private val segmentPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glowPointPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Paint MỚI cho đường kẻ phân đoạn
    private val segmentDividerPaint = Paint(Paint.ANTI_ALIAS_FLAG) // <-- ĐÃ THÊM

    // Paint cho việc vẽ Bitmap (optional, thường dùng cho hiệu ứng)
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    // BITMAPS MỚI CHO NÚM QUAY VÀ MŨI TÊN CHỈ
    private var centerHubBitmap: Bitmap? = null
    private var pointerArrowBitmap: Bitmap? = null

    // Màu & Kích thước mặc định
    private val defaultSegmentColors = intArrayOf("#FFD54F".toColorInt(), "#FFF2D9".toColorInt())
    private val defaultTextColor = "#F72501".toColorInt()
    private val strokeColor = "#FFD488".toColorInt()
    private val glowPointColor = "#FF6F61".toColorInt()
    private val wheelStrokeThickness = 45f
    // Màu và độ dày cho đường kẻ phân đoạn
    private val dividerColor = "#C0C0C0".toColorInt() // Màu xám nhạt
    private val dividerThickness = 4f // Độ dày đường kẻ

    init {
        // Cấu hình các Paint cơ bản
        strokePaint.color = strokeColor
        strokePaint.style = Paint.Style.STROKE
        strokePaint.strokeWidth = wheelStrokeThickness

        // Paint cho các điểm sáng viền ngoài
        glowPointPaint.color = glowPointColor
        glowPointPaint.style = Paint.Style.FILL_AND_STROKE
        glowPointPaint.setShadowLayer(8f, 0f, 0f, glowPointColor)
        setLayerType(LAYER_TYPE_SOFTWARE, null)

        // Cấu hình Paint cho đường kẻ phân đoạn
        segmentDividerPaint.color = dividerColor
        segmentDividerPaint.style = Paint.Style.STROKE
        segmentDividerPaint.strokeWidth = dividerThickness
        // Thêm Cap và Join để đường kẻ trông đẹp hơn ở các góc
        segmentDividerPaint.strokeCap = Paint.Cap.ROUND
        segmentDividerPaint.strokeJoin = Paint.Join.ROUND


        // TẢI BITMAPS
        centerHubBitmap = loadBitmapFromResource(R.drawable.button_spin)
        pointerArrowBitmap = loadBitmapFromResource(R.drawable.button_spin) // Bạn có thể thay đổi đây là mũi tên thực tế

        setWillNotDraw(false)
        setOnTouchListener(this)
    }

    // Hàm helper để tải Bitmap từ resource ID
    private fun loadBitmapFromResource(resourceId: Int): Bitmap? {
        return try {
            val drawable = ContextCompat.getDrawable(context, resourceId)
            if (drawable is BitmapDrawable) {
                drawable.bitmap
            } else {
                val bitmap = Bitmap.createBitmap(drawable!!.intrinsicWidth, drawable.intrinsicHeight, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                bitmap
            }
        } catch (e: Exception) {
            println("Error loading bitmap for resource ID: $resourceId - Please ensure the drawable exists.")
            null
        }
    }


    /**
     * Hàm chính để truyền dữ liệu cấu hình từ API vào View và tính toán góc.
     */
    fun setSpinInfo(config: ConfigResponse?, properties: ProbabilitiesResponse?) {
        val items = config?.items
        if (items.isNullOrEmpty()) {
            return
        }
        val size = items.size
        val totalWeight = items.sumOf { it.weight ?: 0 }.toFloat().coerceAtLeast(1f)
        var currentStartAngle = 0f

        val spinDataList = items.map { item ->
            val weight = item.weight ?: 0
            val sweepAngle = (weight / totalWeight) * 360f

            val bgColorIntArray = try {
                val index = items.indexOf(item)
                if (item.color.isNullOrEmpty()) {
                    intArrayOf(defaultSegmentColors[index % defaultSegmentColors.size])
                } else {
                    intArrayOf(item.color.toColorInt())
                }
            } catch (e: Exception) {
                e.printStackTrace()
                intArrayOf(defaultSegmentColors[items.indexOf(item) % defaultSegmentColors.size])
            }

            val iconBitmap = createIconFromRewardType(item.rewardType?.uppercase())

            val spinData = SpinData(
                itemId = item.id ?: -1, // Lưu itemId
                text = item.label ?: "N/A",
                textColor = intArrayOf(defaultTextColor),
                backgroundColor = bgColorIntArray,
                icon = iconBitmap,
                startAngle = currentStartAngle,
                sweepAngle = sweepAngle,
                textSize = 16f
            )

            currentStartAngle += sweepAngle

            spinData
        }.filter { it.sweepAngle > 0 }

        this.wheelDataList = spinDataList
        postInvalidate()
    }


    /**
     * Logic quay vòng quay. (Giữ nguyên)
     */
    fun rotateWheel(winningItemId: Int) {
        if (wheelDataList.isEmpty() || rotationStatus == RotationStatus.ROTATING) return

        val targetSegment = wheelDataList.find { it.itemId == winningItemId }

        if (targetSegment == null) {
            println("Lỗi: Không tìm thấy segment với itemId: $winningItemId")
            return
        }

        rotationStatus = RotationStatus.ROTATING
        (context as? SpinViewListener)?.onRotationStatusListener(RotationStatus.ROTATING)

        val medianAngleOfTargetSegment = targetSegment.startAngle + targetSegment.sweepAngle / 2f
        val targetPointerAngle = 270f // Mũi tên cố định ở 12 giờ (trên cùng)
        val requiredRotationAngle = targetPointerAngle - medianAngleOfTargetSegment

        val extraRotations = 5 * 360f

        val currentNormalizedAngle = (currentRotationAngle % 360f + 360f) % 360f
        val targetNormalizedAngle = (requiredRotationAngle % 360f + 360f) % 360f

        val angleToMove = if (targetNormalizedAngle >= currentNormalizedAngle) {
            targetNormalizedAngle - currentNormalizedAngle
        } else {
            360f - currentNormalizedAngle + targetNormalizedAngle
        }

        val finalAngle = currentRotationAngle + angleToMove + extraRotations

        val animator = ValueAnimator.ofFloat(currentRotationAngle, finalAngle)
        animator.duration = 4000L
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
                currentRotationAngle = finalAngle % 360f

                rotationStatus = RotationStatus.COMPLETED
                (context as? SpinViewListener)?.onRotationStatusListener(RotationStatus.COMPLETED)

                (context as? SpinViewListener)?.onRotationCompleteListener(targetSegment)
            }
        })

        animator.start()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        center.set(w / 2f, h / 2f)
        radius = min(w, h) / 2f - wheelStrokeThickness / 2f - 40f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (wheelDataList.isEmpty()) return

        canvas.save()
        canvas.rotate(currentRotationAngle, center.x, center.y)

        val rectF = RectF(center.x - radius, center.y - radius, center.x + radius, center.y + radius)

        // 1. Vẽ các phân đoạn (Segments) màu nền
        wheelDataList.forEach { wheelData ->
            val startAngle = wheelData.startAngle
            val sweepAngle = wheelData.sweepAngle

            val segmentColor = wheelData.backgroundColor[0]

            segmentPaint.color = segmentColor
            canvas.drawArc(rectF, startAngle, sweepAngle, true, segmentPaint)
        }

        // 2. Vẽ viền ngoài (Stroke)
        canvas.drawCircle(center.x, center.y, radius, strokePaint)

        // 3. VẼ CÁC ĐƯỜNG KẺ NGĂN CÁCH GIỮA CÁC PHÂN ĐOẠN <-- ĐÃ THÊM
        wheelDataList.forEach { wheelData ->
            // Mỗi đường kẻ sẽ được vẽ ở startAngle của mỗi segment.
            // Để đường kẻ đi từ tâm ra ngoài, chúng ta sẽ vẽ một đường thẳng.
            // Điều chỉnh góc vẽ để nó trùng với đường phân chia.
            val angle = Math.toRadians(wheelData.startAngle.toDouble()).toFloat()

            // Tính toán điểm bắt đầu (tâm) và điểm kết thúc (trên chu vi) của đường kẻ
            val startX = center.x
            val startY = center.y
            val endX = center.x + radius * cos(angle)
            val endY = center.y + radius * sin(angle)

            canvas.drawLine(startX, startY, endX, endY, segmentDividerPaint)
        }


        // 4. Vẽ văn bản và biểu tượng trên từng phân đoạn
        wheelDataList.forEach { wheelData ->
            val startAngle = wheelData.startAngle
            val sweepAngle = wheelData.sweepAngle
            drawSegmentContent(canvas, wheelData, startAngle, sweepAngle)
        }

        canvas.restore()

        drawGlowPoints(canvas)
        drawCenterHub(canvas)
        drawPointerArrow(canvas)
    }

    private fun drawCenterHub(canvas: Canvas) {
        centerHubBitmap?.let { bitmap ->
            val hubSize = (radius * 0.5f).toInt()
            val left = (center.x - hubSize / 2).toInt()
            val top = (center.y - hubSize / 2).toInt()
            val right = (center.x + hubSize / 2).toInt()
            val bottom = (center.y + hubSize / 2).toInt()

            val destRect = Rect(left, top, right, bottom)

            canvas.drawBitmap(bitmap, null, destRect, bitmapPaint)
        }
    }

    private fun drawPointerArrow(canvas: Canvas) {
        pointerArrowBitmap?.let { bitmap ->
            val arrowWidth = (radius * 0.2f).toInt()
            val arrowHeight = (radius * 0.3f).toInt()

            val arrowCenterX = center.x
            val arrowCenterY = center.y - radius - wheelStrokeThickness / 2f - arrowHeight / 2f

            val left = (arrowCenterX - arrowWidth / 2).toInt()
            val top = (arrowCenterY - arrowHeight / 2).toInt()
            val right = (arrowCenterX + arrowWidth / 2).toInt()
            val bottom = (arrowCenterY + arrowHeight / 2).toInt()

            val destRect = Rect(left, top, right, bottom)

            canvas.drawBitmap(bitmap, null, destRect, bitmapPaint)
        }
    }

    private fun drawSegmentContent(canvas: Canvas, data: SpinData, startAngle: Float, sweepAngle: Float) {
        val medianAngle = startAngle + sweepAngle / 2f

        // 1. Vẽ Icon
        data.icon?.let { bitmap ->
            val iconRadius = radius * 0.5f // Đặt icon ở giữa phân đoạn
            val iconX = center.x + iconRadius * cos(Math.toRadians(medianAngle.toDouble())).toFloat()
            val iconY = center.y + iconRadius * sin(Math.toRadians(medianAngle.toDouble())).toFloat()

            val iconSize = (radius * 0.2f).toInt()
            val iconRect = Rect(
                (iconX - iconSize / 2).toInt(),
                (iconY - iconSize / 2).toInt(),
                (iconX + iconSize / 2).toInt(),
                (iconY + iconSize / 2).toInt()
            )
            canvas.drawBitmap(bitmap, null, iconRect, segmentPaint)
        }

        // 2. Vẽ Text (Văn bản)
        if (data.text.isNotEmpty()) {
            textPaint.color = data.textColor[0]
            textPaint.textSize = radius * 0.08f
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.typeface = data.textFontTypeface

            val textDistance = radius * 0.8f

            canvas.save()
            canvas.rotate(medianAngle + 90f, center.x, center.y)
            canvas.drawText(data.text, center.x, center.y - textDistance, textPaint)
            canvas.restore()
        }
    }


    // Các hàm helper khác giữ nguyên
    private fun drawGlowPoints(canvas: Canvas) {
        val numPoints = 16
        val degreesPerPoint = 360f / numPoints
        val pointRadius = radius + wheelStrokeThickness / 2f
        val dotSize = 8f

        for (i in 0 until numPoints) {
            val angle = i * degreesPerPoint
            val pointX = center.x + pointRadius * cos(Math.toRadians(angle.toDouble())).toFloat()
            val pointY = center.y + pointRadius * sin(Math.toRadians(angle.toDouble())).toFloat()
            canvas.drawCircle(pointX, pointY, dotSize, glowPointPaint)
        }
    }

    private fun createIconFromRewardType(rewardType: String?): Bitmap? {
        val resourceId = when (rewardType) {
            "COIN" -> R.drawable.ic_coin
            "PREMIUM_DAY" -> null
            "HINT" -> null
            else -> null
        }
        return resourceId?.let { loadBitmapFromResource(it) }
    }


    private fun setupDummyData() {
        val dummyItems = listOf(
            Item(id = 1, label = "Ops", weight = 10, color = "#FFD54F", rewardType = "none"),
            Item(id = 2, label = "Unlock 1 puzzle", weight = 20, color = "#FFF2D9", rewardType = "HINT"),
            Item(id = 3, label = "x10 Coin", weight = 30, color = "#FFD54F", rewardType = "COIN"),
            Item(id = 4, label = "1 day premium", weight = 15, color = "#FFF2D9", rewardType = "PREMIUM_DAY"),
            Item(id = 5, label = "x30 Coin", weight = 5, color = "#FFD54F", rewardType = "COIN"),
            Item(id = 6, label = "Premium 1 Day", weight = 20, color = "#FF6F61", rewardType = "PREMIUM_DAY")
        )
        setSpinInfo(ConfigResponse(items = dummyItems), null)
    }

    // Các hàm listener trống
    override fun onTouch(v: View?, event: MotionEvent?): Boolean = false
    override fun onRotationCompleteListener(wheelData: SpinData) {}
    override fun onRotationStatusListener(status: RotationStatus) {}
}