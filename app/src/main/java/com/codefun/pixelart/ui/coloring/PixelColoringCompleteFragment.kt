package com.codefun.pixelart.ui.coloring

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseActivity
import com.codefun.pixelart.base.BaseFragment
import com.codefun.pixelart.customView.stickerview.DrawableSticker
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.databinding.FragmentPixelColoringCompleteBinding
import com.codefun.pixelart.model.ControlPlayer
import com.codefun.pixelart.model.PixelData
import com.codefun.pixelart.ui.MainActivity
import com.codefun.pixelart.ui.MainViewModel
import com.codefun.pixelart.ui.onboard.OnboardPagerAdapter
import com.codefun.pixelart.ui.player.PagerPlayerControlFragment
import com.codefun.pixelart.ui.player.PlayerViewModel
import com.codefun.pixelart.utils.Constant.DAILY
import com.codefun.pixelart.utils.Constant.DETAIL
import com.codefun.pixelart.utils.Constant.LIBRARY
import com.codefun.pixelart.utils.Constant.WORK
import com.codefun.pixelart.utils.DeepLink
import com.codefun.pixelart.utils.safeDeepLinkNavigate
import com.codefun.pixelart.utils.safeOnClick
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

@AndroidEntryPoint
class PixelColoringCompleteFragment: BaseFragment<FragmentPixelColoringCompleteBinding, PlayerViewModel>() {
    override val viewModel: PlayerViewModel by lazy {
        ViewModelProvider(this)[PlayerViewModel::class.java]
    }

    private val mainViewModel: MainViewModel by activityViewModels()
    private var listFrame = mutableListOf<ControlPlayer>()
    private var listBackground = mutableListOf<ControlPlayer>()
    private var listSticker = mutableListOf<ControlPlayer>()

    private lateinit var currentPlayerSelected: ControlPlayer
    private var currentPage = 0

    private lateinit var pixelData: PixelData
    private var pages = mutableListOf<Fragment>()

    override fun initView() {
        super.initView()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(AppPreferences.isEnableMusic)
        (activity as BaseActivity<*,*>).setColorStatusBar(R.color.white)
        initPager()
        binding.tvCoin.setColorGradient("#F72501","#F72501")
        binding.tvCoin.drawShadow(false)
        binding.tvCoin.drawStroke(false)
/*        binding.tvCoin.text = if (AppPreferences.balance != AppPreferences.wallet?.coins && AppPreferences.balance != 0) {
            AppPreferences.balance.toString()
        } else {
            AppPreferences.wallet?.coins.toString()
        }*/
        binding.seekbarColoring.thumbOffset = 3
        binding.seekbarColoring.progress = 100
        binding.tvFrame.isSelected = true
        binding.ivSetting.safeOnClick {
            (activity as MainActivity).turnOnAndOffSound(AppPreferences.isEnableSound)
            when(AppPreferences.startFragment) {
                DAILY -> findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_DAILY_PIC.toUri())
                DETAIL -> findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_DETAIL_PACK.toUri())
                LIBRARY -> findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_LIBRARY.toUri())
                WORK -> findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_MY_WORK.toUri())
                else -> findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_LIBRARY.toUri())
            }
        }
        binding.tvFrame.safeOnClick {
            (activity as MainActivity).turnOnAndOffSound(AppPreferences.isEnableSound)
            binding.viewPager.currentItem = 0
            binding.tvFrame.isSelected = true
            binding.tvBackground.isSelected = false
            binding.tvSticker.isSelected = false
        }
        binding.tvBackground.safeOnClick {
            (activity as MainActivity).turnOnAndOffSound(AppPreferences.isEnableSound)
            binding.viewPager.currentItem = 1
            binding.tvFrame.isSelected = false
            binding.tvBackground.isSelected = true
            binding.tvSticker.isSelected = false
        }
        binding.tvSticker.safeOnClick {
            (activity as MainActivity).turnOnAndOffSound(AppPreferences.isEnableSound)
            binding.viewPager.currentItem = 2
            binding.tvFrame.isSelected = false
            binding.tvBackground.isSelected = false
            binding.tvSticker.isSelected = true
        }
        binding.btnDownload.safeOnClick {
            saveDrawingToGallery()
        }
    }

    override fun initData() {
        super.initData()
        listFrame = viewModel.getListFrame()
        listBackground = viewModel.getListBackGround()
        listSticker = viewModel.getListSticker()
//        currentPlayerSelected = listPlayer[0]
        pages.apply {
            add(PagerPlayerControlFragment(listFrame, onClickItem = { position ->
                val frameBmp = BitmapFactory.decodeResource(resources, listFrame[position].content?: R.drawable.iv_frame_1)
                binding.pixelView.setFrameBitmap(frameBmp)
            }))
            add(PagerPlayerControlFragment(listBackground, onClickItem = { position ->
                val backgroundBmp = BitmapFactory.decodeResource(resources, listBackground[position].content?: R.drawable.iv_background_1)
                binding.pixelView.setBackgroundBitmap(backgroundBmp)
            }))
            add(PagerPlayerControlFragment(listSticker, onClickItem = { position ->
//                val sticker = DrawableSticker(requireContext().getResizedDrawable(listSticker[position].content?: R.drawable.iv_sticker_1, 10, 10))
                val sticker = DrawableSticker(ContextCompat.getDrawable(requireContext(), listSticker[position].content?: R.drawable.iv_sticker_1))
                binding.stickerView.addSticker(sticker)
                binding.stickerView.replace(sticker)
/*                binding.stickerView.replace(sticker)
                binding.stickerView.remove(sticker)
                binding.stickerView.removeCurrentSticker()
                binding.stickerView.removeAllStickers()
                binding.stickerView.setLocked(true)*/
            }))
        }

        mainViewModel.playPuzzleFlow.onEach {
            pixelData = PixelData(it.id,it.gridW, it.gridH, it.paletteJson, it.cells,it.process)

            binding.pixelView.apply {
                setPencilMode(false)
                setZoomMode(false)
                setPixelData(pixelData)
            }

        }.launchIn(viewLifecycleOwner.lifecycleScope)

        mainViewModel.detailProgress.onEach {
            binding.seekbarColoring.progress = it.userPuzzle?.percent ?: 0
            pixelData = PixelData(it.userPuzzle?.id, it.puzzle?.gridW, it.puzzle?.gridH, it.puzzle?.paletteJson, it.puzzle?.cells, userPuzzle = it.userPuzzle)

            binding.pixelView.apply {
                setPencilMode(false)
                setZoomMode(false)
                setPixelData(pixelData)
            }

        }.launchIn(viewLifecycleOwner.lifecycleScope)

/*        val bitmap = BitmapFactory.decodeResource(resources, R.drawable.iv_item2)
        binding.pixelView.setBitmap(bitmap)
        binding.pixelView.setSelectedColor(Color.RED)
        binding.pixelView.setFillRange(60)*/
    }

    private fun initPager() {
        binding.viewPager.run {
            isUserInputEnabled = false
            adapter = OnboardPagerAdapter(pages, childFragmentManager,lifecycle)
//            binding.dotsIndicator.attachTo(this)
            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageScrolled(
                    position: Int,
                    positionOffset: Float,
                    positionOffsetPixels: Int
                ) {
                    if (currentPage < pages.size - 1) {

                    } else {

                    }
                }
                override fun onPageSelected(position: Int) {
                    currentPage = position
                }
            })
        }
    }

    override fun onResume() {
        super.onResume()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(AppPreferences.isEnableMusic)
        (activity as BaseActivity<*,*>).setColorStatusBar(R.color.white)
    }

    override fun onStop() {
        super.onStop()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(false)
    }

    /**
     * Xuất bitmap tổng hợp của màn hình hoàn thành: ảnh pixel + frame + sticker.
     * Kích thước sẽ đúng bằng kích thước hiện tại của `stickerView` trong layout.
     */
    fun exportCompositeBitmap(): Bitmap? {
        return try {
            // `StickerView#createBitmap()` sẽ tự set handlingSticker = null trước khi vẽ
            // -> không kèm viền/handle chỉnh sửa, chỉ có ảnh cuối cùng.
            binding.stickerView.createBitmap()
        } catch (e: OutOfMemoryError) {
            Log.e("PixelColoringComplete", "OOM when exporting composite bitmap", e)
            null
        } catch (e: Exception) {
            Log.e("PixelColoringComplete", "Error exporting composite bitmap", e)
            null
        }
    }

    private fun saveDrawingToGallery() {
        val bitmap = exportCompositeBitmap()
        if (bitmap != null) {
            try {
                val filename = "Pixel_${System.currentTimeMillis()}.png"
                var fos: OutputStream?
                var imageUri: Uri?

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val contentValues = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                        put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
                    }
                    val resolver = requireContext().contentResolver
                    imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                    fos = resolver.openOutputStream(imageUri!!)
                } else {
                    val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                    val image = File(imagesDir, filename)
                    fos = FileOutputStream(image)
                    imageUri = Uri.fromFile(image)
                }

                fos?.use {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                    Toast.makeText(requireContext(), getString(R.string.save_toast), Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("HomeFragment", "Error saving drawing", e)
                Toast.makeText(requireContext(), getString(R.string.fail_save), Toast.LENGTH_SHORT).show()
            }
        }
    }
}