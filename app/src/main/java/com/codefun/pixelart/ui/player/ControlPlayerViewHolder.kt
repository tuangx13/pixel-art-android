package com.codefun.pixelart.ui.player

import android.view.ViewGroup
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.base.BaseModel.Companion.DEFAULT_VIEW_TYPE
import com.codefun.pixelart.customView.adapter.SmartContainer
import com.codefun.pixelart.databinding.ItemControlPlayerBinding
import com.codefun.pixelart.databinding.ItemPixelArtBinding
import com.codefun.pixelart.model.ControlPlayer
import com.codefun.pixelart.model.PixelArt
import com.codefun.pixelart.utils.Constant.BACKGROUND
import com.codefun.pixelart.utils.Constant.CREATE
import com.codefun.pixelart.utils.Constant.DAILY
import com.codefun.pixelart.utils.Constant.FRAME
import com.codefun.pixelart.utils.Constant.LIBRARY
import com.codefun.pixelart.utils.Constant.STICKER
import com.codefun.pixelart.utils.Constant.WORK
import com.codefun.pixelart.utils.hide
import com.codefun.pixelart.utils.loadImage
import com.codefun.pixelart.utils.safeOnClick
import com.codefun.pixelart.utils.show
import com.codefun.pixelart.utils.toneDown


class ControlPlayerViewHolder(
    viewType: Int = DEFAULT_VIEW_TYPE,
    val onClickItem: ((Int) -> Unit)? = null,
) : SmartContainer<BaseModel>(
    layoutId = R.layout.item_control_player,
    viewType = viewType,
    bind = { item, position ->
        val controlPlayer = item as ControlPlayer
        val binding = ItemControlPlayerBinding.bind(this)
        binding.ivPlayer.loadImage(controlPlayer.content)
/*        when (controlPlayer.type) {
            "default" -> binding.ivPlayer.loadImage(controlPlayer.content)
            else -> {
                binding.ivPlayer.loadImage(controlPlayer.content)
            }
        }*/
        if(controlPlayer.isSelected){
            if(controlPlayer.type == "default"){
                binding.layoutLayer.setBackgroundResource(R.drawable.bg_item_unselected_control_player)
            }
            else {
                binding.layoutLayer.setBackgroundResource(R.drawable.bg_item_selected_player)
            }
            binding.ivChecked.show()
        } else {
            binding.layoutLayer.setBackgroundResource(R.drawable.bg_item_unselected_control_player)
            binding.ivChecked.hide()
        }
        binding.root.safeOnClick {
            onClickItem?.invoke(position)
        }
    }
)
