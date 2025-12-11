package com.codefun.pixelart.ui.coloring

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.ViewGroup
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.base.BaseModel.Companion.DEFAULT_VIEW_TYPE
import com.codefun.pixelart.customView.GradientStrokeShadowTextView
import com.codefun.pixelart.customView.adapter.SmartContainer
import com.codefun.pixelart.databinding.ItemColorBinding
import com.codefun.pixelart.databinding.ItemPixelArtBinding
import com.codefun.pixelart.model.ItemColor
import com.codefun.pixelart.model.Puzzle
import com.codefun.pixelart.utils.Constant.CREATE
import com.codefun.pixelart.utils.Constant.DAILY
import com.codefun.pixelart.utils.Constant.LIBRARY
import com.codefun.pixelart.utils.Constant.WORK
import com.codefun.pixelart.utils.loadImage
import com.codefun.pixelart.utils.safeOnClick
import androidx.core.graphics.toColorInt
import com.codefun.pixelart.utils.hide
import com.codefun.pixelart.utils.show

class PixelColorViewHolder(
    viewType: Int = DEFAULT_VIEW_TYPE,
    val onClickItem: ((Int) -> Unit)? = null,
) : SmartContainer<BaseModel>(
    layoutId = R.layout.item_color,
    viewType = viewType,
    bind = { item, position ->
        val item = item as ItemColor
        val binding = ItemColorBinding.bind(this)

        if (item.progress == 0) {
            binding.sbColor.hide()
            binding.frameSelected.hide()
        } else if (item.progress == 100) {
            binding.sbColor.hide()
            binding.sbColor.progress = item.progress
            binding.frameSelected.show()
        } else {
            binding.frameSelected.hide()
            binding.sbColor.show()
            binding.sbColor.progress = item.progress
        }

        if (item.isComplete) {
            binding.frameSelected.show()
            binding.sbColor.hide()
        } else {
            binding.frameSelected.hide()
            binding.sbColor.show()
        }

        // Chuyển đổi màu hex sang màu Int
        val colorInt = item.color.toColorInt()

        // Kiểm tra xem màu có phải là màu sáng không
        if (isColorLight(colorInt)) {
            // Nếu màu sáng (gần trắng), đặt text màu đen
            binding.tvNumber.setColorGradient("#000000","#000000")
        } else {
            // Ngược lại, đặt text màu trắng
            binding.tvNumber.setColorGradient("#ffffff","#ffffff")
        }

        binding.tvNumber.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
        binding.tvNumber.drawShadow(false)
        binding.tvNumber.drawStroke(false)
        binding.tvNumber.isTextAllCaps(true)
        binding.tvNumber.text = item.id.toString()
        binding.frameColorBackground.backgroundTintList = ColorStateList.valueOf(colorInt)
        if (item.isSelected) {
            binding.frameColorBorder.isSelected = true
        } else {
            binding.frameColorBorder.isSelected = false
        }
        binding.root.safeOnClick {
            onClickItem?.invoke(position)
        }
    }
)

/**
 * Kiểm tra xem một màu có phải là màu sáng không.
 * @param colorInt Màu dưới dạng số nguyên (Int).
 * @return True nếu màu là màu sáng, ngược lại là False.
 */
private fun isColorLight(colorInt: Int): Boolean {
    val r = Color.red(colorInt)
    val g = Color.green(colorInt)
    val b = Color.blue(colorInt)
    val luminance = (0.299 * r + 0.587 * g + 0.114 * b)
    // Ngưỡng 180 được chọn để đảm bảo độ tương phản tốt với text đen
    return luminance > 180
}