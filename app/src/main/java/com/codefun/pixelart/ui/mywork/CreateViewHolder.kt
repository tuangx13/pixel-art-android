package com.codefun.pixelart.ui.mywork

import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.base.BaseModel.Companion.DEFAULT_VIEW_TYPE
import com.codefun.pixelart.customView.adapter.SmartContainer
import com.codefun.pixelart.databinding.ItemPixelArtBinding
import com.codefun.pixelart.model.CreatePuzzleResponse
import com.codefun.pixelart.model.PixelArt
import com.codefun.pixelart.utils.hide
import com.codefun.pixelart.utils.loadImage
import com.codefun.pixelart.utils.safeOnClick
import com.codefun.pixelart.utils.show
import com.codefun.pixelart.utils.toneDown

class CreateViewHolder(
    viewType: Int = DEFAULT_VIEW_TYPE,
    val onClickItem: ((Int, Int) -> Unit)? = null,
) : SmartContainer<BaseModel>(
    layoutId = R.layout.item_pixel_art,
    viewType = viewType,
    bind = { item, position ->
        val pixel = item as CreatePuzzleResponse
        val binding = ItemPixelArtBinding.bind(this)
//        binding.ivArt.loadImage(pixel.content!!)
        if (pixel.previewUrl == "create") {
            binding.ivArt.toneDown()
            binding.ivType.toneDown()
            binding.ivTrash.hide()
            binding.ivLoading.hide()
            binding.ivCreate.show()
            binding.tvCreate.show()
            binding.ivCreate.loadImage(R.drawable.ic_from_camera)
        } else if (pixel.previewUrl == "loading") {
            binding.ivArt.loadImage(R.drawable.iv_item)
            binding.ivLoading.show()
        } else {
            binding.ivArt.loadImage(pixel.previewUrl!!)
        }
     /*   when (pixel.type) {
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
      /*  when (pixel.create) {
            "first" -> binding.ivTrash.hide()
            "create" -> binding.ivTrash.show()
            else -> binding.ivTrash.hide()
        }*/
        binding.root.safeOnClick {
            onClickItem?.invoke(position, pixel.id?: 0)
        }
    }
)
