package com.codefun.pixelart.customView

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatSeekBar

class SeekbarColor @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : AppCompatSeekBar(context, attrs, defStyle) {

    // --- Các hằng số định nghĩa kiểu dáng ---
    // Đã sửa lại: trackHeight = 6dp (chiều cao track)
    private val trackHeight = dpToPx(6f)
    // cornerRadius = 3dp (ĐÚNG bằng một nửa trackHeight để bo tròn hoàn hảo)
    private val cornerRadius = dpToPx(3f)
    private val borderWidth = dpToPx(2f)    // Độ dày viền đen (2dp)
    // Thumb Radius = 3dp (Đường kính 6dp, bằng trackHeight, nằm vừa vặn)
    private val thumbRadius = dpToPx(3f)

    // --- Màu sắc (Sẽ được thiết lập từ XML hoặc giá trị mặc định) ---
    private val progressColor = Color.parseColor("#FFFFFF") // Màu trắng (Progress)
    private val unfilledColor = Color.parseColor("#4DFFFFFF") // Màu nền (Unfilled Track)
    private val borderColor = Color.parseColor("#2D0000")   // Màu viền đen

    // --- Các đối tượng Paint ---
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trackRect = RectF()

    init {
        // Rất quan trọng: Bỏ thumb và progressDrawable mặc định
        this.thumb = null
        this.progressDrawable = null

        /*  // Bật lại OnSeekBarChangeListener để cập nhật hiển thị (invalidate) khi kéo
          this.setOnSeekBarChangeListener(object : OnSeekBarChangeListener {
              // Cần import android.widget.SeekBar
              override fun onProgressChanged(seekBar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                  invalidate()
              }
              override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
              override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {}
          })*/
    }

    // Ghi đè phương thức onDraw để tự vẽ seekbar
    override fun onDraw(canvas: Canvas) {
        // Không gọi super.onDraw(canvas) vì chúng ta tự vẽ tất cả

        val availableWidth = width - paddingLeft - paddingRight
        val availableHeight = height - paddingTop - paddingBottom
        val top = (availableHeight - trackHeight) / 2f + paddingTop
        val bottom = top + trackHeight

        // 1. Tính toán vị trí của Thumb và Progress
        val progressRatio = progress.toFloat() / max.toFloat()
        val progressEnd = paddingLeft + availableWidth * progressRatio
        val thumbCenterX = progressEnd

        // ĐÃ SỬA LỖI: Tâm Y phải là top + trackHeight / 2f
        val thumbCenterY = top + trackHeight / 2f

        // --- 2. Vẽ Track (Phần chưa đạt - Màu nền/Background) ---
        // Vẽ toàn bộ Track trước (FILL)
        trackRect.set(paddingLeft.toFloat(), top, (width - paddingRight).toFloat(), bottom)

        paint.style = Paint.Style.FILL
        paint.color = unfilledColor // Sử dụng màu nền
        canvas.drawRoundRect(trackRect, cornerRadius, cornerRadius, paint)

        // --- 3. Vẽ Progress (Phần đã đạt - Màu trắng) ---
        // Progress đi từ bên trái đến progressEnd (FILL)
        trackRect.set(paddingLeft.toFloat(), top, progressEnd, bottom)

        paint.color = progressColor // Sử dụng màu Progress
        canvas.drawRoundRect(trackRect, cornerRadius, cornerRadius, paint)


/*        // --- 4. Vẽ Viền cho Track/Progress (Màu đen) ---
        // Đã bật lại Viền (STROKE)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = borderWidth
        paint.color = borderColor

        // Viền cho toàn bộ chiều rộng (từ paddingLeft đến width - paddingRight)
        trackRect.set(
            paddingLeft.toFloat() + borderWidth / 2f,
            top + borderWidth / 2f,
            (width - paddingRight).toFloat() - borderWidth / 2f,
            bottom - borderWidth / 2f
        )
        // Vẽ viền xung quanh cả track
        canvas.drawRoundRect(trackRect, cornerRadius, cornerRadius, paint)*/


        // --- 5. Vẽ Thumb (Hình tròn trắng có viền đen) ---
/*        // Vẽ Thumb tại vị trí thumbCenterX (FILL)
        paint.style = Paint.Style.FILL
        paint.color = progressColor // Màu nền trắng (trùng với progress)
        canvas.drawCircle(thumbCenterX, thumbCenterY, thumbRadius, paint)*/

/*        // Viền cho Thumb (STROKE)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = borderWidth
        paint.color = borderColor
        canvas.drawCircle(thumbCenterX, thumbCenterY, thumbRadius, paint) // Vẽ viền thumb*/
    }

    // Hàm tiện ích chuyển đổi dp sang pixel
    private fun dpToPx(dp: Float): Float {
        return dp * resources.displayMetrics.density
    }

    // Chúng ta không cần ghi đè setThumb vì chúng ta đã tự vẽ thumb.
}
