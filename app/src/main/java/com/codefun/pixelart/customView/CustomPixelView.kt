package com.codefun.pixelart.customView

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Bitmap
import android.util.AttributeSet
import android.util.Base64
import android.util.Log
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import com.codefun.pixelart.model.PixelData
import com.codefun.pixelart.utils.LogUtils
import java.util.LinkedList
import java.util.Queue
import kotlin.math.max
import kotlin.math.min

class CustomPixelView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : View(context, attrs, defStyle) {

    private companion object {
        private const val BLINK_DURATION_MS = 3000L
        private const val BLINKING_PIXEL_COUNT = 5
        private const val MAX_ZOOM_FACTOR = 5.0f
        private const val TAG = "CustomPixelView"
    }

    interface ProgressListener {
        fun onProgressChanged(progress: Int)
        fun onColorProgressListUpdated(progressList: List<ColorProgress>)
    }

    interface ColorCompletionListener {
        fun onColorCompleted(color: Int)
    }

    interface SweepCompletionListener {
        fun onSweepCompleted()
    }

    data class ColorProgress(
        val color: Int,
        val label: Int,
        val totalCount: Int,
        val filledCount: Int,
        val progress: Int
    )

    private val stopBlinkingRunnable = Runnable {
        stopBlinking()
    }

    private var gridW: Int = 0
    private var gridH: Int = 0
    private var palette: List<Int> = emptyList()
    private var pencilPalette: List<Int> = emptyList()
    private var cells: IntArray = intArrayOf()

    private var selectedColor: Int? = null
    private var isPencilMode = false

    private var pixelSize = 0
    private var offsetX = 0
    private var offsetY = 0
    private var lastX = 0f
    private var lastY = 0f

    private var isFilled: BooleanArray = booleanArrayOf()
    private var filledColors: IntArray = intArrayOf()

    // zoom
    private var scaleFactor = 1.0f
    private val scaleDetector = ScaleGestureDetector(context, ScaleListener())
    private var isZoomMode = true
    private var isScaling = false
    private var isPanning = false

    private var isBombMode = false
    private var isSweepMode = false
    private var isSearchMode = false
    private var isCleanAll = false

    private var backgroundBitmap: android.graphics.Bitmap? = null
    private var backgroundColor: Int = Color.TRANSPARENT
    private val backgroundPaint = android.graphics.Paint().apply {
        shader = null // Shader sẽ được set khi có Bitmap
    }

    private var frameBitmap: android.graphics.Bitmap? = null
    private var drawFrameEnabled: Boolean = true

    private val paint = android.graphics.Paint().apply { style = android.graphics.Paint.Style.FILL }
    private val textPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        textAlign = android.graphics.Paint.Align.CENTER
    }

    private val colorToLabelMap = mutableMapOf<Int, Int>()

    // Biến để đếm số pixel đã tô cho mỗi màu
    private val totalPixelsPerColor = mutableMapOf<Int, Int>()
    private val filledPixelsPerColor = mutableMapOf<Int, Int>()

    private var progressListener: ProgressListener? = null
    private var completionListener: ColorCompletionListener? = null
    private var sweepCompletionListener: SweepCompletionListener? = null

    fun setProgressListener(listener: ProgressListener) {
        this.progressListener = listener
    }

    fun setCompletionListener(listener: ColorCompletionListener) {
        this.completionListener = listener
    }

    fun setSweepCompletionListener(listener: SweepCompletionListener) {
        this.sweepCompletionListener = listener
    }

    fun setFrameBitmap(bitmap: android.graphics.Bitmap?) {
        this.frameBitmap = bitmap
        invalidate()
    }

    fun setBackgroundBitmap(bitmap: android.graphics.Bitmap?) {
        this.backgroundBitmap = bitmap
        if (bitmap != null) {
            // Sử dụng BitmapShader để lặp lại Bitmap nếu cần (TileMode.REPEAT)
            val shader = android.graphics.BitmapShader(bitmap,
                android.graphics.Shader.TileMode.REPEAT,
                android.graphics.Shader.TileMode.REPEAT)
            backgroundPaint.shader = shader
        } else {
            backgroundPaint.shader = null
        }
        invalidate()
    }

    fun setSelectedColor(color: Int) {
        selectedColor = color

        removeCallbacks(stopBlinkingRunnable)

        if (isSearchMode) {
            zoomToUnfilledPixel(color)
        } else {
            // Tự động kích hoạt Sweep Mode nếu đang bật
            if (isSweepMode) {
                fillWithTargetColor()
            }

            // Luôn bắt đầu nháy lại khi chọn màu mới
            val hasPixelsToBlink = startColorBlinking(color)

            if (hasPixelsToBlink) {
                postDelayed(stopBlinkingRunnable, BLINK_DURATION_MS)
            } else {
                // Nếu màu đã hoàn thành, dừng nháy ngay lập tức
                stopBlinking()
            }
        }
    }

    fun setPixelData(pixelData: PixelData) {
        this.gridW = pixelData.gridW ?: 0
        this.gridH = pixelData.gridH ?: 0
        this.palette = pixelData.paletteJson?.map { Color.parseColor(it) } ?: emptyList()
        this.cells = decodeCells(pixelData.cellData?.data)!!
        this.pencilPalette = palette.map { toPencilColor(it) }
        this.isFilled = BooleanArray(cells.size) { false }
        this.filledColors = IntArray(cells.size) { Color.TRANSPARENT }

        LogUtils.e("setPixelData processDB paintedBitset: ${pixelData.processDB?.paintedBitset}")
        LogUtils.e("setPixelData userPuzzle paintedBitset: ${pixelData.userPuzzle?.paintedBitset}")
        if (pixelData.processDB?.paintedBitset != null) {
            val paintedDataArray = decodeCells(pixelData.processDB.paintedBitset.data)
            if (paintedDataArray != null && paintedDataArray.isNotEmpty()) {
                applyPaintedBitset(paintedDataArray)
            }
        }

        if (pixelData.userPuzzle?.paintedBitset != null) {
            val paintedDataArray = decodeCells(pixelData.userPuzzle.paintedBitset.data)
            if (paintedDataArray != null && paintedDataArray.isNotEmpty()) {
                applyPaintedBitset(paintedDataArray)
            }
        }

        buildColorLabelMap()
        invalidate()
        updateProgress()
    }

    fun getPaintedBitsetBase64(): String {
        if (cells.isEmpty()) return ""

        val byteData = ByteArray(cells.size)
        for (i in cells.indices) {
            if (isFilled[i]) {
                val filledColor = filledColors[i]
                val colorIndexZeroBased = palette.indexOf(filledColor)
                val colorIndexOneBased = colorIndexZeroBased + 1

                byteData[i] = colorIndexOneBased.toByte()
            } else {
                byteData[i] = 0
            }
        }

        return Base64.encodeToString(byteData, Base64.NO_WRAP)
    }

    fun decodeCells(cellsData: List<Int>?): IntArray? {
        val base64String = cellsData?.map { it.toChar() }?.joinToString("")
        return Base64.decode(base64String, Base64.DEFAULT).map { it.toInt() and 0xFF }.toIntArray()
    }

    private fun applyPaintedBitset(paintedDataArray: IntArray) {
        try {
            val dataSize = min(paintedDataArray.size, cells.size)

            for (i in 0 until dataSize) {
                val colorIndexOneBased = paintedDataArray[i]

                if (colorIndexOneBased > 0 && colorIndexOneBased <= palette.size) {
                    isFilled[i] = true
                    val color = palette[colorIndexOneBased - 1]
                    filledColors[i] = color
                } else {
                    isFilled[i] = false
                    filledColors[i] = Color.TRANSPARENT
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi áp dụng painted_bitset: ${e.message}")
        }
    }

    private fun buildColorLabelMap() {
        colorToLabelMap.clear()

        totalPixelsPerColor.clear()
        filledPixelsPerColor.clear()

        // BƯỚC 1: Gán nhãn 1-based cho MỖI MÀU trong palette
        // Điều này đảm bảo màu đầu tiên trong palette luôn là nhãn 1, v.v.
        var currentLabel = 1
        for (color in palette) {
            colorToLabelMap[color] = currentLabel++
        }

        // BƯỚC 2: Đếm tổng số pixel và số pixel đã tô cho mỗi màu
        cells.forEachIndexed { index, colorIndex ->
            // cells[index] là index 0-based vào mảng palette
            if (colorIndex in palette.indices) {
                val color = palette[colorIndex]

                totalPixelsPerColor[color] = (totalPixelsPerColor[color] ?: 0) + 1

                // Cập nhật số pixel đã tô
                if (isFilled[index]) {
                    filledPixelsPerColor[color] = (filledPixelsPerColor[color] ?: 0) + 1
                }
            }
        }
    }

    private fun getColorProgressList(): List<ColorProgress> {
        val progressList = mutableListOf<ColorProgress>()

        // Lặp qua palette để đảm bảo thứ tự
        for (color in palette) {
            val total = totalPixelsPerColor[color] ?: 0
            val filled = filledPixelsPerColor[color] ?: 0
            val label = colorToLabelMap[color] ?: 0

            if (total > 0) {
                val progressPercent =
                    ((filled.toFloat() / total.toFloat()) * 100).toInt().coerceIn(0, 100)

                progressList.add(
                    ColorProgress(
                        color = color,
                        label = label,
                        totalCount = total,
                        filledCount = filled,
                        progress = progressPercent
                    )
                )
            }
        }

        // Sắp xếp theo label (thứ tự 1, 2, 3...)
        return progressList.sortedBy { it.label }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (gridW == 0 || gridH == 0 || palette.isEmpty() || cells.isEmpty()) return

        // BƯỚC 1: VẼ NỀN (BACKGROUND)
        if (backgroundBitmap != null && backgroundPaint.shader != null) {
            // Nếu có Bitmap làm nền (cho hiệu ứng texture lặp lại)
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)
        } else {
            // Nếu không có Bitmap, dùng màu nền đơn sắc cũ (nếu bạn vẫn muốn giữ)
            canvas.drawColor(backgroundColor)
        }

        // Tính toán pixelSize dựa trên kích thước gốc (scaleFactor = 1.0f)
        pixelSize = min((width.toFloat() / gridW), (height.toFloat() / gridH)).toInt()

        val totalWidth = gridW * pixelSize
        val totalHeight = gridH * pixelSize

        if (scaleFactor == 1.0f) {
            // Khi không zoom, căn giữa
            offsetX = (width - totalWidth) / 2
            offsetY = (height - totalHeight) / 2
        }

        // Tính toán pixelSize và scale cho chế độ Zoom
        val scaledPixelSize = (pixelSize * scaleFactor).toInt().coerceAtLeast(1)

        for (y in 0 until gridH) {
            for (x in 0 until gridW) {
                val index = y * gridW + x
                if (index < cells.size) {
                    val colorIndex = cells[index] // Chỉ mục 0-based của màu gốc trong mảng palette
                    if (colorIndex in palette.indices) {

                        // Quyết định màu nền
                        val rawColor = if (isFilled[index]) {
                            filledColors[index]
                        } else if (isBlinking && blinkingPixels.contains(index)) {
                            blinkColor
                        } else {
                            pencilPalette[colorIndex] // Màu xám pencil
                        }

                        paint.color = rawColor
                        val left = offsetX + x * scaledPixelSize
                        val top = offsetY + y * scaledPixelSize
                        val right = left + scaledPixelSize
                        val bottom = top + scaledPixelSize

                        canvas.drawRect(
                            left.toFloat(),
                            top.toFloat(),
                            right.toFloat(),
                            bottom.toFloat(),
                            paint
                        )

                        // VẼ NHÃN SỐ (chỉ cho pixel chưa tô và khi đã zoom)
                        if (!isFilled[index] && scaleFactor > 1.1f) {
                            // Lấy màu gốc từ palette bằng colorIndex, sau đó tra cứu nhãn 1-based
                            val label = colorToLabelMap[palette[colorIndex]]?.toString() ?: ""
                            if (label.isNotEmpty()) {
                                // Sử dụng màu nền tối để đảm bảo chữ số luôn nổi bật trên nền xám
                                val textColor = Color.BLACK
                                textPaint.color = textColor
                                textPaint.textSize = scaledPixelSize * 0.5f
                                canvas.drawText(
                                    label,
                                    (left + right) / 2f,
                                    (top + bottom) / 2f + textPaint.textSize / 3,
                                    textPaint
                                )
                            }
                        }
                    }
                }
            }
        }
        // BƯỚC CUỐI CÙNG: VẼ KHUNG ẢNH NGHỆ THUẬT (BITMAP FRAME)
        if (drawFrameEnabled) {
            frameBitmap?.let { bitmap ->
                // Tạo Rect đích để vẽ Bitmap khung khớp với kích thước View
                val destRect = android.graphics.Rect(0, 0, width, height)
                // Dùng paint mặc định (vì chúng ta đã chuyển paint về FILL trước đó)
                paint.style = android.graphics.Paint.Style.FILL
                paint.shader = null

                canvas.drawBitmap(bitmap, null, destRect, paint)
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        val isScaling = event.pointerCount > 1

        if (!isScaling && scaleFactor > 1.0f) {
            // Logic pan
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    isPanning = true
                    lastX = event.x
                    lastY = event.y
                }

                MotionEvent.ACTION_MOVE -> {
                    if (isPanning) {
                        val dx = event.x - lastX
                        val dy = event.y - lastY

                        offsetX += dx.toInt()
                        offsetY += dy.toInt()

                        val totalWidth = (gridW * pixelSize * scaleFactor)
                        val totalHeight = (gridH * pixelSize * scaleFactor)

                        // Giới hạn offset để đảm bảo toàn bộ hình ảnh luôn được hiển thị trong tầm nhìn khi pan
                        // Giới hạn chỉ áp dụng khi ảnh sau khi zoom lớn hơn view
                        val minOffsetX = (width - totalWidth).coerceAtMost(0f)
                        val maxOffsetX = max(0f, width.toFloat() - totalWidth)

                        val minOffsetY = (height - totalHeight).coerceAtMost(0f)
                        val maxOffsetY = max(0f, height.toFloat() - totalHeight)

                        offsetX = offsetX.coerceIn(minOffsetX.toInt(), maxOffsetX.toInt())
                        offsetY = offsetY.coerceIn(minOffsetY.toInt(), maxOffsetY.toInt())

                        lastX = event.x
                        lastY = event.y
                        invalidate()
                    }
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    isPanning = false
                }
            }
        } else {
            isPanning = false
        }

        // Logic tô màu khi chạm
        if (!isScaling && event.action == MotionEvent.ACTION_DOWN) {
            // Tính toán vị trí pixel DỰA TRÊN scaleFactor VÀ offset HIỆN TẠI
            val scaledPixelSize = (pixelSize * scaleFactor).toInt().coerceAtLeast(1)
            val x = ((event.x - offsetX) / scaledPixelSize).toInt()
            val y = ((event.y - offsetY) / scaledPixelSize).toInt()

            val index = y * gridW + x

            if (x in 0 until gridW && y in 0 until gridH && index < cells.size) {
                if (isBombMode) {
                    // Kích hoạt Bomb Mode (tô 50 pixel gần nhất bằng màu GỐC của chúng)
                    fillWithBomb(x, y)
                } else if (isSweepMode) {
                    // Kích hoạt Sweep Mode (Chế độ này đã tự động tô khi bật, nhưng nếu người dùng chạm lần nữa, ta vẫn gọi nó)
                    fillWithTargetColor()
                } else {
                    selectedColor?.let { color ->
                        val paletteIndex = palette.indexOf(color)
                        val pixelMatchesSelectedColor = cells[index] == paletteIndex

                        // Kiểm tra xem pixel này có phải là pixel mục tiêu của màu đang chọn hay không
                        if (paletteIndex != -1 && !isFilled[index] && pixelMatchesSelectedColor) {
                            // Logic tô màu 1 pixel
                            isFilled[index] = true
                            filledColors[index] = color

                            val colorKey = color
                            filledPixelsPerColor[colorKey] =
                                (filledPixelsPerColor[colorKey] ?: 0) + 1

                            // 1. Kiểm tra hoàn thành sau khi cập nhật đếm
                            checkColorCompletion(color)

                            // 2. Cập nhật tiến trình và UI
                            updateProgress()
                            invalidate()

                            // 3. Xử lý logic nháy
                            if (isSearchMode) {
                                blinkingPixels = blinkingPixels.minus(index)
                                if (blinkingPixels.isEmpty()) {
                                    // Tìm pixel tiếp theo nếu hết
                                    zoomToUnfilledPixel(selectedColor)
                                } else {
                                    invalidate()
                                }
                            } else {
                                // Tự động bắt đầu nháy lại các pixel còn lại của màu đang chọn
                                stopBlinking()
                                val hasPixelsToBlink = startColorBlinking(selectedColor)
                                if (hasPixelsToBlink) {
                                    postDelayed(stopBlinkingRunnable, BLINK_DURATION_MS)
                                }
                            }
                        } else if (!isFilled[index]) {
                            // Khi ấn vào pixel khác màu đang chọn, DỪNG nháy
                            stopBlinking()
                            // Khởi động lại nháy cho màu đã chọn
                            val hasPixelsToBlink = startColorBlinking(selectedColor)
                            if (hasPixelsToBlink) {
                                postDelayed(stopBlinkingRunnable, BLINK_DURATION_MS)
                            }
                        }
                    }
                }
            }
        }
        return true
    }

    private fun checkColorCompletion(color: Int) {
        val filledCount = filledPixelsPerColor[color] ?: 0
        val totalCount = totalPixelsPerColor[color] ?: 0
        // Chỉ gọi listener nếu đã hoàn thành 100%
        if (totalCount > 0 && filledCount >= totalCount) {
            completionListener?.onColorCompleted(color)
        }
    }

    /**
     * Cập nhật logic Clamping:
     * - Nếu ảnh lớn hơn view, ta sử dụng offset lý tưởng (center pixel) và bỏ qua clamping
     * để đạt được hiệu ứng căn giữa tuyệt đối theo yêu cầu.
     * - Nếu ảnh nhỏ hơn view, ta bắt buộc căn giữa tuyệt đối.
     */
    private fun zoomToUnfilledPixel(targetColor: Int?) {
        if (targetColor == null) {
            Log.d(TAG, "Không có màu nào được chọn để tìm kiếm.")
            stopBlinking()
            return
        }

        val targetColorIndex = palette.indexOf(targetColor)
        if (targetColorIndex == -1) {
            Log.d(TAG, "Màu đã chọn không có trong palette để tìm kiếm.")
            stopBlinking()
            return
        }

        var targetIndex = -1
        for (i in cells.indices) {
            if (!isFilled[i] && cells[i] == targetColorIndex) {
                targetIndex = i
                break
            }
        }

        if (targetIndex == -1) {
            Log.d(TAG, "Không tìm thấy pixel chưa tô nào với màu này. Dừng nháy.")
            stopBlinking()
            return
        }

        val targetX = targetIndex % gridW
        val targetY = targetIndex / gridW

        // Xác định các pixel lân cận để nháy
        val pixelsToBlink = mutableListOf(targetIndex)
        val adjacentIndices = listOf(
            (targetY - 1) * gridW + targetX,
            (targetY + 1) * gridW + targetX,
            targetY * gridW + (targetX - 1),
            targetY * gridW + (targetX + 1)
        )

        adjacentIndices.forEach { index ->
            if (index in cells.indices && !isFilled[index] && cells[index] == targetColorIndex) {
                pixelsToBlink.add(index)
            }
        }

        val finalPixelsToBlink = pixelsToBlink.distinct().take(BLINKING_PIXEL_COUNT)

        val newScaleFactor = MAX_ZOOM_FACTOR
        val basePixelSize = min(width.toFloat() / gridW, height.toFloat() / gridH)

        val scaledPixelSize = basePixelSize * newScaleFactor
        val totalScaledWidth = gridW * scaledPixelSize
        val totalScaledHeight = gridH * scaledPixelSize

        // 1. Tính toán tâm pixel mục tiêu trong hệ tọa độ canvas (với scale mới và offset=0)
        val targetCenterXScreenSpace = targetX * scaledPixelSize + scaledPixelSize / 2f
        val targetCenterYScreenSpace = targetY * scaledPixelSize + scaledPixelSize / 2f

        // 2. Tính toán offset LÝ TƯỞNG để căn giữa pixel đó (View Center - Target Center)
        val newOffsetX_ideal = (width / 2f) - targetCenterXScreenSpace
        val newOffsetY_ideal = (height / 2f) - targetCenterYScreenSpace

        // 3. QUYẾT ĐỊNH OFFSET CUỐI CÙNG (Ưu tiên căn giữa)
        val finalOffsetX: Int
        val finalOffsetY: Int

        if (totalScaledWidth <= width) {
            // Nếu ảnh nhỏ hơn view, bắt buộc phải căn giữa tuyệt đối
            finalOffsetX = ((width - totalScaledWidth) / 2f).toInt()
        } else {
            // Nếu ảnh lớn hơn view: Dùng offset lý tưởng để căn giữa pixel.
            // Điều này sẽ làm pixel mục tiêu nằm ngay trung tâm View
            finalOffsetX = newOffsetX_ideal.toInt()
        }

        if (totalScaledHeight <= height) {
            finalOffsetY = ((height - totalScaledHeight) / 2f).toInt()
        } else {
            finalOffsetY = newOffsetY_ideal.toInt()
        }

        // Bắt đầu Animation
        val animator = ValueAnimator.ofFloat(0f, 1f)
        animator.duration = 500
        val startScale = scaleFactor
        val startOffsetX = offsetX.toFloat()
        val startOffsetY = offsetY.toFloat()

        // Sử dụng finalOffsetX/Y đã tính
        val finalTargetOffsetX = finalOffsetX
        val finalTargetOffsetY = finalOffsetY

        animator.addUpdateListener { animation ->
            val fraction = animation.animatedValue as Float
            scaleFactor = startScale + (newScaleFactor - startScale) * fraction

            offsetX = (startOffsetX + (finalTargetOffsetX - startOffsetX) * fraction).toInt()
            offsetY = (startOffsetY + (finalTargetOffsetY - startOffsetY) * fraction).toInt()

            invalidate()
        }
        animator.addListener(object : android.animation.Animator.AnimatorListener {
            override fun onAnimationStart(animation: android.animation.Animator) {}
            override fun onAnimationEnd(animation: android.animation.Animator) {
                scaleFactor = newScaleFactor
                offsetX = finalTargetOffsetX
                offsetY = finalTargetOffsetY
                startBlinking(finalPixelsToBlink, targetColor)
            }

            override fun onAnimationCancel(animation: android.animation.Animator) {}
            override fun onAnimationRepeat(animation: android.animation.Animator) {}
        })
        animator.start()
    }

    private fun fillWithTargetColor() {
        val targetColor = selectedColor
        if (targetColor == null) return
        val targetColorIndex = palette.indexOf(targetColor)
        if (targetColorIndex == -1) return

        var pixelsFilledCount = 0
        for (i in cells.indices) {
            // Kiểm tra: 1. Chưa tô và 2. Màu mục tiêu trùng với màu của pixel
            if (!isFilled[i] && cells[i] == targetColorIndex) {
                isFilled[i] = true
                filledColors[i] = targetColor
                pixelsFilledCount++
            }
        }

        if (pixelsFilledCount > 0) {
            // Cập nhật số lượng pixel đã tô cho màu đó
            filledPixelsPerColor[targetColor] =
                (filledPixelsPerColor[targetColor] ?: 0) + pixelsFilledCount

            // Kiểm tra xem màu đó đã hoàn thành chưa (chỉ 1 lần)
            checkColorCompletion(targetColor)

            // Cập nhật tiến trình
            updateProgress()
        }

        // Cần dừng nháy sau khi dùng Sweep/Clean Mode
        stopBlinking()
        // Bắt đầu nháy lại nếu còn pixel chưa tô của màu đó
        val hasPixelsToBlink = selectedColor?.let { startColorBlinking(it) } ?: false
        if (hasPixelsToBlink) {
            postDelayed(stopBlinkingRunnable, BLINK_DURATION_MS)
        }

        invalidate()
    }

    /**
     * Chức năng Bomb Mode (đã sửa): Tô tối đa 50 pixel chưa tô gần nhất bằng ĐÚNG MÀU GỐC của chúng,
     * lan truyền (BFS) mà không cần kiểm tra màu.
     */
    private fun fillWithBomb(startX: Int, startY: Int) {
        // Không cần dùng selectedColor nữa, vì ta dùng màu gốc của pixel để tô.
        val targetIndex = startY * gridW + startX
        if (targetIndex >= cells.size || isFilled[targetIndex]) return

        // Map để theo dõi số lượng pixel đã tô cho MỖI MÀU GỐC của bức tranh
        val originalColorsAffected = mutableMapOf<Int, Int>()

        val queue: Queue<Int> = LinkedList()
        queue.add(targetIndex)
        var pixelsFilled = 0
        val MAX_BOMB_PIXELS = 50 // Giới hạn 50 pixel như yêu cầu
        val visited = BooleanArray(cells.size) { false }
        visited[targetIndex] = true // Đánh dấu điểm bắt đầu là đã ghé thăm

        while (queue.isNotEmpty() && pixelsFilled < MAX_BOMB_PIXELS) {
            val currentIndex = queue.poll()

            // 1. Xử lý tô màu pixel hiện tại (chỉ tô nếu pixel chưa được tô)
            if (!isFilled[currentIndex]) {

                // Lấy màu mục tiêu ban đầu của pixel (quan trọng để tô đúng màu)
                val originalColorIndex = cells[currentIndex]
                // Đảm bảo index hợp lệ trước khi truy cập palette
                if (originalColorIndex !in palette.indices) continue

                val originalTargetColor = palette[originalColorIndex]

                // TÔ MÀU PIXEL BẰNG MÀU GỐC CỦA NÓ
                isFilled[currentIndex] = true
                filledColors[currentIndex] = originalTargetColor
                pixelsFilled++

                // Cập nhật đếm cho MÀU GỐC của pixel
                originalColorsAffected[originalTargetColor] =
                    (originalColorsAffected[originalTargetColor] ?: 0) + 1
            }


            // 2. Thêm các pixel lân cận chưa được tô vào hàng đợi
            val currentX = currentIndex % gridW
            val currentY = currentIndex / gridH

            val directions = arrayOf(
                Pair(0, 1), Pair(0, -1), Pair(1, 0), Pair(-1, 0)
            )

            for ((dx, dy) in directions) {
                val nextX = currentX + dx
                val nextY = currentY + dy
                val nextIndex = nextY * gridW + nextX

                // Điều kiện: Chỉ kiểm tra ranh giới, chưa ghé thăm, và chưa được tô.
                // KHÔNG KIỂM TRA MÀU.
                if (nextX in 0 until gridW && nextY in 0 until gridH &&
                    nextIndex in cells.indices && !visited[nextIndex] && !isFilled[nextIndex]
                ) {

                    visited[nextIndex] = true
                    queue.add(nextIndex)
                }
            }
        }

        // Cập nhật số lượng đã tô cho TẤT CẢ các màu bị ảnh hưởng
        originalColorsAffected.forEach { (color, count) ->
            filledPixelsPerColor[color] = (filledPixelsPerColor[color] ?: 0) + count
            checkColorCompletion(color)
        }

        if (pixelsFilled > 0) {
            updateProgress()
        }

        // Dừng nháy và khởi động lại cho màu đang chọn nếu còn
        stopBlinking()
        // Dù Bomb Mode tô đúng màu, ta vẫn muốn nháy màu đang được chọn trong palette để chỉ dẫn
        val hasPixelsToBlink = selectedColor?.let { startColorBlinking(it) } ?: false
        if (hasPixelsToBlink) {
            postDelayed(stopBlinkingRunnable, BLINK_DURATION_MS)
        }

        invalidate()
    }

    private fun startColorBlinking(targetColor: Int?): Boolean {
        // Dừng nháy hiện tại để tránh xung đột
        stopBlinking()
        if (targetColor == null) return false

        val targetColorIndex = palette.indexOf(targetColor)
        if (targetColorIndex == -1) return false

        val unfilledIndices = mutableListOf<Int>()
        for (i in cells.indices) {
            if (!isFilled[i] && cells[i] == targetColorIndex) {
                unfilledIndices.add(i)
            }
        }

        if (unfilledIndices.isNotEmpty()) {
            startBlinking(unfilledIndices, targetColor)
            return true
        }
        return false
    }

    private var blinkingPixels: List<Int> = emptyList()
    private var blinkAnimator: ValueAnimator? = null
    private var isBlinking = false
    private var blinkColor: Int = Color.TRANSPARENT

    private fun startBlinking(indices: List<Int>, color: Int) {
        blinkAnimator?.cancel()
        if (indices.isEmpty()) return

        blinkingPixels = indices.toMutableList()
        isBlinking = true

        val firstIndex = indices.firstOrNull() ?: return
        val originalPencilColor = pencilPalette[cells[firstIndex]]
        val darkerPencilColor = darkenColor(originalPencilColor, 0.7f)

        blinkAnimator = ValueAnimator.ofInt(0, 1).apply {
            duration = 500
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener { animation ->
                val fraction = animation.animatedFraction
                val r = Color.red(originalPencilColor) + ((Color.red(darkerPencilColor) - Color.red(
                    originalPencilColor
                )) * fraction).toInt()
                val g =
                    Color.green(originalPencilColor) + ((Color.green(darkerPencilColor) - Color.green(
                        originalPencilColor
                    )) * fraction).toInt()
                val b =
                    Color.blue(originalPencilColor) + ((Color.blue(darkerPencilColor) - Color.blue(
                        originalPencilColor
                    )) * fraction).toInt()

                blinkColor = Color.rgb(r, g, b)
                invalidate()
            }
        }
        blinkAnimator?.start()
    }

    private fun darkenColor(color: Int, factor: Float): Int {
        val a = Color.alpha(color)
        val r = (Color.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(color) * factor).toInt().coerceIn(0, 255)
        return Color.argb(a, r, g, b)
    }

    private fun stopBlinking() {
        removeCallbacks(stopBlinkingRunnable)

        blinkAnimator?.cancel()
        isBlinking = false
        blinkingPixels = emptyList()
        invalidate()
    }

    private inner class ScaleListener : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            scaleFactor *= detector.scaleFactor
            scaleFactor = scaleFactor.coerceIn(1.0f, MAX_ZOOM_FACTOR)

            invalidate()
            return true
        }
    }

    private fun toPencilColor(color: Int): Int {
        val r = Color.red(color)
        val g = Color.green(color)
        val b = Color.blue(color)
        val gray = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
        val adjustedGray = gray.coerceIn(80, 200)
        return Color.rgb(adjustedGray, adjustedGray, adjustedGray)
    }

    private fun isColorDark(color: Int): Boolean {
        val darkness = 1 - (0.299 * Color.red(color) +
                0.587 * Color.green(color) +
                0.114 * Color.blue(color)) / 255
        return darkness >= 0.5
    }

    fun setPencilMode(enable: Boolean) {
        isPencilMode = enable
    }

    fun setZoomMode(enable: Boolean) {
        isZoomMode = enable
    }
    fun setBombMode(enable: Boolean) {
        isBombMode = enable
    }
    fun setSweepMode(enable: Boolean) {
        isSweepMode = enable
    }
    fun setCleanAll(enable: Boolean) {
        isCleanAll = enable
        if (enable) {
            fillWithTargetColor()
//            sweepCompletionListener?.onSweepCompleted()
        }
    }
    fun isSweepMode(): Boolean {
        return isSweepMode
    }

    fun setSearchMode(enable: Boolean) {
        isSearchMode = enable
        removeCallbacks(stopBlinkingRunnable)

        if (enable) {
            selectedColor?.let { color ->
                zoomToUnfilledPixel(color)
            }
        } else {
            stopBlinking()
            // Giữ lại mức zoom/pan hiện tại khi tắt chế độ tìm kiếm
            invalidate()
        }
    }

    /**
     * Hàm công khai để reset zoom/pan thủ công
     */
    fun resetZoomAndPan() {
        if (scaleFactor > 1.0f) {
            scaleFactor = 1.0f
            offsetX = 0
            offsetY = 0
            invalidate()
        }
    }

    fun getProgress(): Int {
        if (cells.isEmpty()) return 0
        val filledCount = isFilled.count { it }
        val totalPixels = cells.size
        return ((filledCount.toFloat() / totalPixels.toFloat()) * 100).toInt()
    }

    private fun updateProgress() {
        // 1. Cập nhật Tổng tiến trình
        val totalProgress = getProgress()
        progressListener?.onProgressChanged(totalProgress) // ĐÃ SỬA TÊN METHOD TRONG INTERFACE

        // 2. Cập nhật Tiến trình từng màu
        val colorProgressList = getColorProgressList()
        progressListener?.onColorProgressListUpdated(colorProgressList)
    }

    /**
     * Xuất ảnh Bitmap từ nội dung hiện tại của CustomPixelView.
     * @param includeFrame true để kèm khung trang trí, false để chỉ xuất phần tranh pixel.
     */
    fun toBitmap(includeFrame: Boolean = true): Bitmap {
        if (measuredWidth == 0 || measuredHeight == 0) {
            // Đảm bảo view đã đo kích thước, nếu chưa thì dùng width/height hiện có (có thể là 0)
            measure(
                MeasureSpec.makeMeasureSpec(width.coerceAtLeast(1), MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(height.coerceAtLeast(1), MeasureSpec.EXACTLY)
            )
            layout(left, top, right, bottom)
        }

        val bitmap = Bitmap.createBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val previous = drawFrameEnabled
        drawFrameEnabled = includeFrame
        draw(canvas)
        drawFrameEnabled = previous

        return bitmap
    }
}
