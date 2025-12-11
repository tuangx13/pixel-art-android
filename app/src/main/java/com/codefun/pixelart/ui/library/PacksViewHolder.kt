package com.codefun.pixelart.ui.library

import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.base.BaseModel.Companion.DEFAULT_VIEW_TYPE
import com.codefun.pixelart.customView.GradientStrokeShadowTextView
import com.codefun.pixelart.customView.adapter.SmartContainer
import com.codefun.pixelart.databinding.ItemPaintingBinding
import com.codefun.pixelart.model.Pack
import com.codefun.pixelart.utils.loadImage
import com.codefun.pixelart.utils.safeOnClick

class PacksViewHolder(
    viewType: Int = DEFAULT_VIEW_TYPE,
    val onClickItem: ((Pack) -> Unit)? = null,
) : SmartContainer<BaseModel>(
    layoutId = R.layout.item_painting,
    viewType = viewType,
    bind = { item, position ->
        val pack = item as Pack
        val binding = ItemPaintingBinding.bind(this)
        binding.tvNamePack.setColorGradient("#FE4525","#EB302D")
        binding.tvNamePack.drawShadow(false)
        binding.tvNamePack.drawStroke(false)
        binding.tvNamePack.isEllipsize(true)
        binding.tvNamePack.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
        binding.tvNamePack.text = pack.name
        if (pack.coverUrl == null) {
            binding.ivArt.loadImage(R.drawable.iv_item2)
        }
        else {
            binding.ivArt.loadImage(pack.coverUrl)
        }

        binding.root.safeOnClick {
            onClickItem?.invoke(item)
        }
    }
)
