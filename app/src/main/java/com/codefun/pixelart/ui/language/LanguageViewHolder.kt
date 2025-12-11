package com.codefun.pixelart.ui.language

import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.base.BaseModel.Companion.DEFAULT_VIEW_TYPE
import com.codefun.pixelart.customView.adapter.SmartContainer
import com.codefun.pixelart.databinding.ItemLanguageBinding
import com.codefun.pixelart.model.Language
import com.codefun.pixelart.utils.loadImage
import com.codefun.pixelart.utils.safeOnClick

class LanguageViewHolder(
    viewType: Int = DEFAULT_VIEW_TYPE,
    val onClickItem: ((Int) -> Unit)? = null
) : SmartContainer<BaseModel>(
    layoutId = R.layout.item_language,
    viewType = viewType,
    bind = { item, position ->
        val lang = item as Language
        val binding = ItemLanguageBinding.bind(this)
        binding.tvLanguage.text = lang.content
        binding.iv.loadImage(lang.flags)
        binding.rb.isChecked = lang.isSelected
        binding.itemLanguage.safeOnClick {
            onClickItem?.invoke(position)
        }
    }
)
