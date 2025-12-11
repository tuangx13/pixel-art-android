package com.codefun.pixelart.ui.library

import android.view.View
import android.view.ViewGroup
import androidx.core.view.marginLeft
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.base.BaseModel.Companion.DEFAULT_VIEW_TYPE
import com.codefun.pixelart.customView.adapter.SmartContainer
import com.codefun.pixelart.databinding.ItemLanguageBinding
import com.codefun.pixelart.databinding.ItemPixelArtBinding
import com.codefun.pixelart.model.Language
import com.codefun.pixelart.model.Pack
import com.codefun.pixelart.model.PastChallenge
import com.codefun.pixelart.model.PixelArt
import com.codefun.pixelart.utils.Constant.CREATE
import com.codefun.pixelart.utils.Constant.DAILY
import com.codefun.pixelart.utils.Constant.LIBRARY
import com.codefun.pixelart.utils.Constant.WORK
import com.codefun.pixelart.utils.hide
import com.codefun.pixelart.utils.loadImage
import com.codefun.pixelart.utils.safeOnClick
import com.codefun.pixelart.utils.show
import com.codefun.pixelart.utils.toneDown
import kotlin.text.toInt

class PixelArtViewHolder(
    viewType: Int = DEFAULT_VIEW_TYPE,
    val onClickItem: ((Int, PastChallenge) -> Unit)? = null,
    key: String? = LIBRARY
) : SmartContainer<BaseModel>(
    layoutId = R.layout.item_pixel_art,
    viewType = viewType,
    bind = { item, position ->
//        val art = item as Pack
        val pastChallenge = item as PastChallenge
        val binding = ItemPixelArtBinding.bind(this)
        binding.ivArt.loadImage(pastChallenge.previewUrl!!)
//        binding.ivArt.loadImage(R.drawable.iv_item2)
        when (key) {
            LIBRARY -> {
                val layoutParams = binding.frameContainer.layoutParams as ViewGroup.MarginLayoutParams
                val scale = context.resources.displayMetrics.density
                val marginStart = (10 * scale).toInt()
                layoutParams.marginStart = marginStart
                binding.frameContainer.layoutParams = layoutParams
            }
            CREATE -> {
                val layoutParams = binding.frameContainer.layoutParams as ViewGroup.MarginLayoutParams
                val scale = context.resources.displayMetrics.density
                val marginStart = (10 * scale).toInt()
                layoutParams.marginStart = marginStart
                binding.frameContainer.layoutParams = layoutParams
            }
            WORK -> {
                val layoutParams = binding.frameContainer.layoutParams as ViewGroup.MarginLayoutParams
                val scale = context.resources.displayMetrics.density
                val marginStart = (8 * scale).toInt()
                if (position % 2 == 0) {
                    layoutParams.marginStart = 0
                } else {
                    layoutParams.marginStart = marginStart
                }
                binding.frameContainer.layoutParams = layoutParams
            }
            DAILY -> {
                val layoutParams = binding.frameContainer.layoutParams as ViewGroup.MarginLayoutParams
                val scale = context.resources.displayMetrics.density
                val marginStart = (8 * scale).toInt()
                if (position % 2 == 0) {
                    layoutParams.marginStart = 0
                } else {
                    layoutParams.marginStart = marginStart
                }
                binding.frameContainer.layoutParams = layoutParams
            }
        }

      /*  when (art.type) {
            "free" -> binding.ivType.hide()
            "ads" -> binding.ivType.loadImage(R.drawable.iv_play)
            "complete" -> binding.ivType.loadImage(R.drawable.iv_ok)
            "create" -> {
                binding.ivArt.toneDown()
                binding.ivType.toneDown()
                binding.ivTrash.hide()
                binding.ivCreate.show()
                binding.tvCreate.show()
                binding.ivCreate.loadImage(R.drawable.ic_from_camera)
            }
            else -> {
                binding.ivType.loadImage(R.drawable.iv_play)
            }
        }*/
        /*when(art.create){
            "first" -> binding.ivTrash.hide()
            "create" -> binding.ivTrash.show()
            else -> binding.ivTrash.hide()
        }*/
        binding.root.safeOnClick {
            onClickItem?.invoke(position,pastChallenge)
        }
    }
)
