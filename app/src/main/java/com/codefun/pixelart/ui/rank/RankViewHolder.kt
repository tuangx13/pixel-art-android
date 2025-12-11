package com.codefun.pixelart.ui.rank

import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.base.BaseModel.Companion.DEFAULT_VIEW_TYPE
import com.codefun.pixelart.customView.GradientStrokeShadowTextView
import com.codefun.pixelart.customView.adapter.SmartContainer
import com.codefun.pixelart.databinding.ItemPaintingBinding
import com.codefun.pixelart.databinding.ItemRankBinding
import com.codefun.pixelart.model.LeaderboardResponse
import com.codefun.pixelart.model.Pack
import com.codefun.pixelart.utils.loadImage
import com.codefun.pixelart.utils.safeOnClick

class RankViewHolder(
    viewType: Int = DEFAULT_VIEW_TYPE,
    val onClickItem: ((Int) -> Unit)? = null,
) : SmartContainer<BaseModel>(
    layoutId = R.layout.item_painting,
    viewType = viewType,
    bind = { item, position ->
        val user = item as LeaderboardResponse
        val binding = ItemRankBinding.bind(this)
        binding.tvRank.setColorGradient("#FFFFFF","#FFFFFF")
        binding.tvRank.drawShadow(false)
        binding.tvRank.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)

        binding.tvUsername.setColorGradient("#FFFFFF","#FFFFFF")
        binding.tvUsername.drawShadow(false)
        binding.tvUsername.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)

        binding.tvTotalPuzzle.setColorGradient("#FFFFFF","#FFFFFF")
        binding.tvTotalPuzzle.drawShadow(false)
        binding.tvTotalPuzzle.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
        if (user.id >= 4) {
            binding.tvRank.text = user.id.toString()
            binding.tvUsername.text = user.name
            binding.tvTotalPuzzle.text = user.score.toString()
        }
        binding.root.safeOnClick {
            onClickItem?.invoke(position)
        }
    }
)
