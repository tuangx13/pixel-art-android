/*
package com.codefun.pixelart.ui.library

import androidx.recyclerview.widget.LinearLayoutManager
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.base.BaseModel.Companion.DEFAULT_VIEW_TYPE
import com.codefun.pixelart.customView.adapter.SmartAdapter
import com.codefun.pixelart.customView.adapter.SmartContainer
import com.codefun.pixelart.databinding.LayoutTitleArtBinding
import com.codefun.pixelart.model.Category
import com.codefun.pixelart.model.PixelArt
import kotlin.math.ceil

class CategoryViewHolder(
    viewType: Int = DEFAULT_VIEW_TYPE,
    adapterBase: SmartAdapter<*>? = null,
    listArt: MutableList<PixelArt>? = null,
    val onClickItem: ((Int) -> Unit)? = null
) : SmartContainer<BaseModel>(
    layoutId = R.layout.item_painting,
    viewType = viewType,
    bind = { item, position ->
        val art = item as Category
        val binding = LayoutTitleArtBinding.bind(this)
        binding.tvTitle.text = art.content
        val totalItem = listArt!!.size
        val numRows = 2
        val numColumns = ceil(totalItem / numRows.toDouble()).toInt()

        binding.rcvPixelArt.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = adapterBase
        }
    }
)*/
