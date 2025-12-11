package com.codefun.pixelart.ui.library

import android.text.TextUtils
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.base.BaseModel.Companion.DEFAULT_VIEW_TYPE
import com.codefun.pixelart.customView.GradientStrokeShadowTextView
import com.codefun.pixelart.customView.adapter.SmartContainer
import com.codefun.pixelart.databinding.ItemPaintingBinding
import com.codefun.pixelart.databinding.ItemTitleBinding
import com.codefun.pixelart.model.Pack
import com.codefun.pixelart.model.PackGroup
import com.codefun.pixelart.utils.loadImage
import com.codefun.pixelart.utils.safeOnClick

class NewPackViewHolder(
    viewType: Int = DEFAULT_VIEW_TYPE,
    val onClickItem: ((Int) -> Unit)? = null,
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
//        binding.ivArt.loadImage(pack.coverUrl!!)
        binding.ivArt.loadImage(R.drawable.iv_item2)
        binding.root.safeOnClick {
            onClickItem?.invoke(position)
        }
    }
)