package com.codefun.pixelart.ui.mywork

import android.view.ViewGroup
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.base.BaseModel.Companion.DEFAULT_VIEW_TYPE
import com.codefun.pixelart.customView.adapter.SmartContainer
import com.codefun.pixelart.databinding.ItemPixelArtBinding
import com.codefun.pixelart.model.MyWorkResponse
import com.codefun.pixelart.model.PixelArt
import com.codefun.pixelart.model.Puzzle
import com.codefun.pixelart.utils.Constant.CREATE
import com.codefun.pixelart.utils.Constant.DAILY
import com.codefun.pixelart.utils.Constant.LIBRARY
import com.codefun.pixelart.utils.Constant.WORK
import com.codefun.pixelart.utils.hide
import com.codefun.pixelart.utils.loadImage
import com.codefun.pixelart.utils.safeOnClick
import com.codefun.pixelart.utils.show
import com.codefun.pixelart.utils.toneDown

class MyWorkViewHolder(
    viewType: Int = DEFAULT_VIEW_TYPE,
    val onClickItem: ((Int, String) -> Unit)? = null,
) : SmartContainer<BaseModel>(
    layoutId = R.layout.item_pixel_art,
    viewType = viewType,
    bind = { item, position ->
//        val art = item as Pack
        val puzzle = item as MyWorkResponse
        val binding = ItemPixelArtBinding.bind(this)
        if (puzzle.puzzlePreviewUrl == null) {
            binding.ivArt.loadImage(R.drawable.iv_item2)
        }
        else {
            binding.ivArt.loadImage(puzzle.puzzlePreviewUrl!!)
        }
        if (puzzle.percent == 100) {
            binding.ivType.show()
        } else {
            binding.ivType.hide()
        }
        val layoutParams = binding.frameContainer.layoutParams as ViewGroup.MarginLayoutParams
        val scale = context.resources.displayMetrics.density
        val marginStart = (10 * scale).toInt()
        layoutParams.marginStart = marginStart
        binding.frameContainer.layoutParams = layoutParams
        binding.root.safeOnClick {
            onClickItem?.invoke(position,"")
        }
    }
)
