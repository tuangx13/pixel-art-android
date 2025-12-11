package com.codefun.pixelart.ui.shop

import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.base.BaseModel.Companion.DEFAULT_VIEW_TYPE
import com.codefun.pixelart.customView.adapter.SmartContainer
import com.codefun.pixelart.databinding.ItemShopBinding
import com.codefun.pixelart.model.ShopItem
import com.codefun.pixelart.utils.loadImage
import com.codefun.pixelart.utils.orZero
import com.codefun.pixelart.utils.safeOnClick

class ShopItemViewHolder(
    viewType: Int = DEFAULT_VIEW_TYPE,
    val onClickItem: ((ShopItem) -> Unit)? = null
) : SmartContainer<BaseModel>(
    layoutId = R.layout.item_shop,
    viewType = viewType,
    bind = { item, _ ->
        item as ShopItem
        val binding = ItemShopBinding.bind(this)
        binding.iv.loadImage(item.getShopIcon())
        binding.tvName.text = item.title
        binding.tvAmount.text = item.amount.orZero().toString()
        binding.itemView.safeOnClick {
            onClickItem?.invoke(item)
        }
    }
)
