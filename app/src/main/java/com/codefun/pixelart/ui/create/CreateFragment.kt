package com.codefun.pixelart.ui.create

import android.R.attr.path
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseFragment
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.customView.adapter.SmartAdapter
import com.codefun.pixelart.customView.adapter.smart
import com.codefun.pixelart.databinding.FragmentCreateBinding
import com.codefun.pixelart.model.PixelArt
import com.codefun.pixelart.ui.image.ImageTypeBottomSheet
import com.codefun.pixelart.ui.library.PixelArtViewHolder
import com.codefun.pixelart.utils.Constant.CREATE
import com.codefun.pixelart.utils.LogUtils
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import androidx.core.net.toUri

@AndroidEntryPoint
class CreateFragment : BaseFragment<FragmentCreateBinding, CreateViewModel>() {
    override val viewModel: CreateViewModel by lazy {
        ViewModelProvider(this)[CreateViewModel::class.java]
    }

    private var listArt = mutableListOf<PixelArt>()

    private lateinit var adapterPixelArt: SmartAdapter<BaseModel>

    override fun initView() {
        super.initView()
        initMultiItemView()
        initAdapter()
        binding.tvTitle.setColorGradient("#FEE3B1", "#FEE3B1")
        binding.tvTitle.text = context?.getString(R.string.create_image)
    }

    override fun initData() {
        super.initData()
//        listCategory = viewModel.getListCategory()
        listArt = viewModel.getListCreateImage()
    }

    private fun initAdapter() {
        binding.rcvCreate.layoutManager =
            GridLayoutManager(context, 2, GridLayoutManager.VERTICAL, false)
        binding.rcvCreate.adapter = adapterPixelArt
    }

    private fun initMultiItemView() {
        adapterPixelArt = smart {
            items = listArt
            itemViewOf = PixelArtViewHolder(
                key = CREATE,
                onClickItem = { _, _ ->
                    ImageTypeBottomSheet(
                        onMultiImageSelect = {
                            LogUtils.e("====> image path $it")
                        },
                        onImageSelect = {
                            LogUtils.e("====> image path $it")
                            var imageFile: File?
                            // Nếu lỗi, thử chuyển đổi từ Uri
                            val uri = it.toString().toUri()
                            val realPath = getPathFromUri(requireContext(), uri)
                            imageFile = if (realPath != null) File(realPath) else null

                            if (imageFile != null && imageFile.exists()) {
                                viewModel.createPuzzle(imageFile)
                            } else {
                                LogUtils.e("Lỗi: Không thể tìm thấy file hoặc đường dẫn không hợp lệ")
                                // Hiển thị thông báo lỗi cho người dùng
                            }
                        }
                    ).show(childFragmentManager, null)
                })
        }
    }

    fun getPathFromUri(context: Context, uri: Uri): String? {
        var realPath: String? = null
        val projection = arrayOf(MediaStore.Images.Media.DATA)
        val cursor = context.contentResolver.query(uri, projection, null, null, null)
        cursor?.use {
            val columnIndex = it.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            if (it.moveToFirst()) {
                realPath = it.getString(columnIndex)
            }
        }
        return realPath
    }
}