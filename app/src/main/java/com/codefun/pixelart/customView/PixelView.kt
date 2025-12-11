package com.codefun.pixelart.customView

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import com.codefun.pixelart.data.local.ColorPixel
import kotlin.collections.iterator
import kotlin.math.max
import kotlin.math.min

class PixelView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : View(context, attrs, defStyle) {

    private var originalBitmap: Bitmap? = null

    private var isPencilMode = false
    private var pencilBitmap: Bitmap? = null
    private var backgroundBitmap: Bitmap? = null
    private var isUseBackGround: Boolean = false
    private var numColumns: Int = 50
    private var isZoomMode = true
    private var scaleFactor = 1.0f
    private val scaleGestureDetector = ScaleGestureDetector(context, ScaleListener())

    private var paintedPixels = mutableSetOf<Pair<Int, Int>>()
    private val paintHistory = ArrayDeque<Set<Pair<Int, Int>>>()

    private val colorToLabelMap = mutableMapOf<Int, Int>()

    private var pixelColors: Array<IntArray>? = null
    private var selectedColor: Int = Color.RED
    private var fillRange: Int = 10

    private var pixelSize = 0
    private var offsetX = 0
    private var offsetY = 0

    private val emptyPaint = Paint().apply {
        color = Color.TRANSPARENT
        style = Paint.Style.FILL
    }

    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        isFilterBitmap = true
        isDither = true
    }

    private val textPaint = Paint().apply {
        color = Color.BLACK
        textSize = 24f
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
    }

    private fun Canvas.drawPixel(
        x: Int, y: Int, pixelSize: Int, offsetX: Int, offsetY: Int,
        paint: Paint, label: String? = null
    ) {
        val left = (x * pixelSize + offsetX).toFloat()
        val top = (y * pixelSize + offsetY).toFloat()
        val right = ((x + 1) * pixelSize + offsetX).toFloat()
        val bottom = ((y + 1) * pixelSize + offsetY).toFloat()

        drawRect(left, top, right, bottom, paint)

        label?.let {
            drawText(it, (left + right) / 2, (top + bottom) / 2 + textPaint.textSize / 3, textPaint)
        }
    }

    private fun drawPixelArt(canvas: Canvas) {
//        val bitmap = originalBitmap ?: return
        val bitmap = if (isPencilMode) pencilBitmap else originalBitmap ?: return
        val viewWidth = width
        val viewHeight = height

        val aspectRatio = bitmap!!.height.toFloat() / bitmap.width
        val numRows = (numColumns * aspectRatio).toInt()

        val pixelSizeX = (viewWidth / numColumns * scaleFactor).toInt()
        val pixelSizeY = (viewHeight / numRows * scaleFactor).toInt()
        pixelSize = min(pixelSizeX, pixelSizeY)

        offsetX = (viewWidth - numColumns * pixelSize) / 2
        offsetY = (viewHeight - numRows * pixelSize) / 2

        val scaledBitmap = Bitmap.createScaledBitmap(bitmap, numColumns, numRows, false)

        // Khởi tạo mảng 2 chiều
        pixelColors = Array(numRows) { IntArray(numColumns) }

        var labelCounter = 1

        for (y in 0 until numRows) {
            for (x in 0 until numColumns) {
                val pixelColor = scaledBitmap.getPixel(x, y)
                val alpha = Color.alpha(pixelColor)
                if (alpha > 0) {
                    pixelColors!![y][x] = pixelColor
                    if (!colorToLabelMap.containsKey(pixelColor)) {
                        colorToLabelMap[pixelColor] = labelCounter++
                    }
                }
            }
        }


        for (y in 0 until scaledBitmap.height) {
            for (x in 0 until scaledBitmap.width) {
                val pos = x to y
                val pixelColor = scaledBitmap.getPixel(x, y)
                val alpha = Color.alpha(pixelColor)

                val paint = when {
                    paintedPixels.contains(pos) -> Paint().apply { color = selectedColor }
                    alpha == 0 -> emptyPaint
                    else -> Paint().apply { color = pixelColor } // Giữ màu gốc
                }

                val label = if (scaleFactor > 2.0f) {
                    if (Color.alpha(pixelColor) > 0) {
                        // Nếu màu chưa có trong map thì gán label mới
                        val assignedLabel = colorToLabelMap[pixelColor]
                        assignedLabel.toString()
                    } else null
                } else null

                canvas.drawPixel(x, y, pixelSize, offsetX, offsetY, paint, label)
            }
        }

    }


    /*  private fun fillPixels(x: Int, y: Int, range: Int) {
          val bmp = originalBitmap ?: return
          val scaledBitmap =
              Bitmap.createScaledBitmap(bmp, numColumns, (numColumns * bmp.height / bmp.width), false)
          val targetColor = scaledBitmap.getPixel(x, y)

          if (targetColor != selectedColor) return

          val visited = mutableSetOf<Pair<Int, Int>>()
          val queue = ArrayDeque<Pair<Int, Int>>()
          queue.add(x to y)

          while (queue.isNotEmpty() && visited.size < range) {
              val (cx, cy) = queue.removeFirst()
              if (cx !in 0 until scaledBitmap.width || cy !in 0 until scaledBitmap.height) continue
              if ((cx to cy) in visited) continue
              if (scaledBitmap.getPixel(cx, cy) != selectedColor) continue

              visited.add(cx to cy)
              queue.add(cx - 1 to cy)
              queue.add(cx + 1 to cy)
              queue.add(cx to cy - 1)
              queue.add(cx to cy + 1)
          }

          paintedPixels.addAll(visited)
          paintHistory.addLast(visited.toSet())
          invalidate()
      }*/

    private fun fillPixels(x: Int, y: Int) {
        val colors = pixelColors ?: return
        val rows = colors.size
        val cols = colors[0].size

        val targetColor = colors.getOrNull(y)?.getOrNull(x) ?: return
        if (targetColor == selectedColor) return // nếu đã cùng màu thì bỏ

        val visited = mutableSetOf<Pair<Int, Int>>()
        val queue = ArrayDeque<Pair<Int, Int>>()
        queue.add(x to y)

        while (queue.isNotEmpty()) {
            val (cx, cy) = queue.removeFirst()
            if (cx !in 0 until cols || cy !in 0 until rows) continue
            if ((cx to cy) in visited) continue
            if (colors[cy][cx] != targetColor) continue

            visited.add(cx to cy)
            queue.add(cx - 1 to cy)
            queue.add(cx + 1 to cy)
            queue.add(cx to cy - 1)
            queue.add(cx to cy + 1)
        }

        paintedPixels.addAll(visited)
        paintHistory.addLast(visited.toSet())
        invalidate()
    }

    private fun fillPixels(x: Int, y: Int, range: Int) {
        val colors = pixelColors ?: return
        val rows = colors.size
        val cols = colors[0].size

        // Màu gốc tại vị trí click
        val targetColor = colors.getOrNull(y)?.getOrNull(x) ?: return

        if (targetColor != selectedColor) return

        val visited = mutableSetOf<Pair<Int, Int>>()
        val queue = ArrayDeque<Pair<Int, Int>>()
        queue.add(x to y)

        while (queue.isNotEmpty() && visited.size < range) {
            val (cx, cy) = queue.removeFirst()
            if (cx !in 0 until cols || cy !in 0 until rows) continue
            if ((cx to cy) in visited) continue
            if (colors[cy][cx] != selectedColor) continue

            visited.add(cx to cy)
            queue.add(cx - 1 to cy)
            queue.add(cx + 1 to cy)
            queue.add(cx to cy - 1)
            queue.add(cx to cy + 1)
        }

        paintedPixels.addAll(visited)
        paintHistory.addLast(visited.toSet())
        invalidate()
    }


    fun undoPaint() {
        if (paintHistory.isNotEmpty()) {
            val lastPainted = paintHistory.removeLast()
            paintedPixels.removeAll(lastPainted)
            invalidate()
        }
    }

    fun setBitmap(bmp: Bitmap, numColumns: Int = 50) {
        this.originalBitmap = bmp
        this.numColumns = numColumns
        this.paintedPixels.clear()
        this.paintHistory.clear()
        invalidate()
    }

    fun setSelectedColor(color: Int) {
        this.selectedColor = color
    }

    fun setFillRange(range: Int) {
        this.fillRange = range
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (isUseBackGround) {
            if (backgroundBitmap != null) {
                val matrix = Matrix()
                val scaleX = width.toFloat() / backgroundBitmap!!.width
                val scaleY = height.toFloat() / backgroundBitmap!!.height
                val scale = max(scaleX, scaleY)
                matrix.postScale(scale, scale)
                matrix.postTranslate((width - backgroundBitmap!!.width * scale) / 2f, (height - backgroundBitmap!!.height * scale) / 2f)

                canvas.drawBitmap(backgroundBitmap!!, matrix, bitmapPaint)

            }
        }

        drawPixelArt(canvas)
    }

/*    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (isZoomMode) {
            scaleGestureDetector.onTouchEvent(event)
            return true
        }
        if (event.action == MotionEvent.ACTION_DOWN) {
            val x = ((event.x - offsetX) / pixelSize).toInt()
            val y = ((event.y - offsetY) / pixelSize).toInt()
            fillPixels(x, y, fillRange)
        }
        return true
    }*/

/*    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (isZoomMode) {
            scaleGestureDetector.onTouchEvent(event)
            return true
        }
        if (event.action == MotionEvent.ACTION_DOWN) {
            val x = ((event.x - offsetX) / pixelSize).toInt()
            val y = ((event.y - offsetY) / pixelSize).toInt()
            paintedPixels.add(x to y)
            paintHistory.addLast(setOf(x to y)) // để undo
            invalidate()
        }
        return true

*//*        if (event.action == MotionEvent.ACTION_DOWN) {
            val x = ((event.x - offsetX) / pixelSize).toInt()
            val y = ((event.y - offsetY) / pixelSize).toInt()
            fillPixels(x, y)
        }*//*
    }*/
    private var isScaling = false

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (isZoomMode) {
            scaleGestureDetector.onTouchEvent(event)

            // Nếu đang có từ 2 ngón trở lên thì đang zoom
            if (event.pointerCount > 1) {
                isScaling = true
            }

            // Khi nhấc hết ngón ra thì reset
            if (event.actionMasked == MotionEvent.ACTION_UP ||
                event.actionMasked == MotionEvent.ACTION_CANCEL) {
                isScaling = false
            }
        }

        // Chỉ vẽ khi:
        //  - Có đúng 1 ngón tay
        //  - Không ở trạng thái zoom
        if (!isScaling && event.pointerCount == 1 && event.action == MotionEvent.ACTION_DOWN) {
            val x = ((event.x - offsetX) / pixelSize).toInt()
            val y = ((event.y - offsetY) / pixelSize).toInt()
            paintedPixels.add(x to y)
            paintHistory.addLast(setOf(x to y)) // để undo
            invalidate()
        }

        return true
    }




    private inner class ScaleListener : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            scaleFactor *= detector.scaleFactor
            scaleFactor = scaleFactor.coerceIn(1.0f, 5.0f)
            invalidate()
            return true
        }
    }

    private fun toPencilSketch(bitmap: Bitmap): Bitmap {
        val width = bitmap.width
        val height = bitmap.height

        // 1. Tạo ảnh grayscale
        val grayBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(grayBitmap)
        val paint = Paint()

        // Chuyển về grayscale
        val grayMatrix = ColorMatrix()
        grayMatrix.setSaturation(0f)
        paint.colorFilter = ColorMatrixColorFilter(grayMatrix)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)

        // 2. Tăng độ tương phản mạnh (mô phỏng chì đậm nhạt)
        val contrastBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas2 = Canvas(contrastBitmap)
        val contrastPaint = Paint()
        val contrastMatrix = ColorMatrix()

        // Ma trận tăng contrast: nhân 2, giảm 255 để giữ highlight
        contrastMatrix.set(floatArrayOf(
            2f, 0f, 0f, 0f, -255f,  // R
            0f, 2f, 0f, 0f, -255f,  // G
            0f, 0f, 2f, 0f, -255f,  // B
            0f, 0f, 0f, 1f, 0f      // Alpha
        ))

        contrastPaint.colorFilter = ColorMatrixColorFilter(contrastMatrix)
        canvas2.drawBitmap(grayBitmap, 0f, 0f, contrastPaint)

        return contrastBitmap
    }


    fun setBackground(bmp: Bitmap) {
        backgroundBitmap = bmp
        invalidate()
    }

    fun useBackGround(isUse: Boolean) {
        isUseBackGround = isUse
        invalidate()
    }

    fun setPencilMode(enable: Boolean) {
        if (enable && !isPencilMode) {
            // Chỉ tạo ảnh màu chì 1 lần
            originalBitmap?.let {
                pencilBitmap = toPencilSketch(it)
            }
        }
        isPencilMode = enable
        invalidate()
    }

    fun setZoomMode(enable: Boolean) {
        isZoomMode = enable
    }

    fun isNearWhite(color: Int, threshold: Int = 20): Boolean {
        val r = Color.red(color)
        val g = Color.green(color)
        val b = Color.blue(color)
        return r >= 255 - threshold && g >= 255 - threshold && b >= 255 - threshold
    }

    fun isNearBlack(color: Int, threshold: Int = 20): Boolean {
        val r = Color.red(color)
        val g = Color.green(color)
        val b = Color.blue(color)
        return r <= threshold && g <= threshold && b <= threshold
    }

    fun isNearColorVariants(color: Int, variants: List<Int>, threshold: Int = 50): Boolean {
        return variants.any { target ->
            val dr = Color.red(color) - Color.red(target)
            val dg = Color.green(color) - Color.green(target)
            val db = Color.blue(color) - Color.blue(target)
            val distance = dr * dr + dg * dg + db * db
            distance <= threshold * threshold
        }
    }

    /*    fun simplifyColor(color: Int, tolerance: Int = 16): Int {
            return when {
                isNearWhite(color) ->
                isNearBlack(color) ->
                isNearColorVariants(color,redVariants) ->
                isNearColorVariants(color,orangeVariants) ->
                isNearColorVariants(color,yellowVariants) ->
                isNearColorVariants(color,greenVariants) ->
                isNearColorVariants(color,blueVariants) ->
                isNearColorVariants(color,purpleVariants) ->
                isNearColorVariants(color,pinkVariants) ->
                isNearColorVariants(color,grayVariants) ->
                else -> {
                    val r = (Color.red(color) / tolerance) * tolerance
                    val g = (Color.green(color) / tolerance) * tolerance
                    val b = (Color.blue(color) / tolerance) * tolerance
                    Color.rgb(r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))
                }
            }
        }*/

    val redRange = Triple(
        139..255,
        0..80,
        0..80
    )

    val orangeRange = Triple(
        200..255,
        100..180,
        0..80
    )

    val yellowRange = Triple(
        200..255,
        200..255,
        0..100
    )

    val greenRange = Triple(
        0..150,
        100..255,
        0..150
    )

    val blueRange = Triple(
        0..150,
        0..150,
        100..255
    )

    val purpleRange = Triple(
        75..230,
        0..100,
        130..255
    )

    val pinkRange = Triple(
        199..255,
        20..182,
        133..193
    )

    val grayRange = Triple(
        64..211,
        64..211,
        64..211
    )

    val whiteRange = Triple(
        235..255,
        235..255,
        235..255
    )

    val blackRange = Triple(
        0..30,
        0..30,
        0..30
    )

    fun isInRange(color: Int, range: Triple<IntRange, IntRange, IntRange>): Boolean {
        val r = Color.red(color)
        val g = Color.green(color)
        val b = Color.blue(color)
        return r in range.first && g in range.second && b in range.third
    }


    val colorGroups = mapOf(
        "Đỏ" to listOf(Color.rgb(255, 200, 200), Color.rgb(255, 0, 0), Color.rgb(139, 0, 0)),
        "Cam" to listOf(Color.rgb(255, 220, 180), Color.rgb(255, 165, 0), Color.rgb(255, 100, 0)),
        "Vàng" to listOf(Color.rgb(255, 255, 200), Color.rgb(255, 255, 0), Color.rgb(204, 204, 0)),
        "Xanh lá" to listOf(Color.rgb(200, 255, 200), Color.rgb(0, 255, 0), Color.rgb(0, 100, 0)),
        "Xanh dương" to listOf(Color.rgb(200, 200, 255), Color.rgb(0, 0, 255), Color.rgb(0, 0, 139)),
        "Tím" to listOf(Color.rgb(230, 200, 255), Color.rgb(128, 0, 128), Color.rgb(75, 0, 130)),
        "Hồng" to listOf(Color.rgb(255, 182, 193), Color.rgb(255, 105, 180), Color.rgb(199, 21, 133)),
        "Xám" to listOf(Color.rgb(211, 211, 211), Color.rgb(128, 128, 128), Color.rgb(64, 64, 64)),
        "Trắng" to listOf(Color.rgb(255, 255, 255)),
        "Đen" to listOf(Color.rgb(0, 0, 0))
    )

    fun getNearestColorName(color: Int, threshold: Int = 50): String {
        for ((name, variants) in colorGroups) {
            if (isNearColorVariants(color, variants, threshold)) return name
        }
        return "Khác"
    }



    fun getListColor(): MutableList<ColorPixel> {
        val listColors = mutableListOf<ColorPixel>()
        for ((key, value) in colorToLabelMap) {
            val hexWithAlpha = String.format("#%02X%02X%02X%02X", Color.alpha(key), Color.red(key), Color.green(key), Color.blue(key))
            listColors.add(ColorPixel(hexWithAlpha,value))
        }
        return listColors
    }







}