package com.codefun.pixelart.ui.player

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseFragment
import com.codefun.pixelart.databinding.FragmentPlayerBinding
import com.codefun.pixelart.model.ControlPlayer
import com.codefun.pixelart.ui.onboard.OnboardPagerAdapter
import com.codefun.pixelart.utils.DeepLink
import com.codefun.pixelart.utils.safeDeepLinkNavigate
import com.codefun.pixelart.utils.safeOnClick
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.graphics.createBitmap

@AndroidEntryPoint
class PlayerFragment: BaseFragment<FragmentPlayerBinding, PlayerViewModel>() {
    override val viewModel: PlayerViewModel by lazy {
        ViewModelProvider(this)[PlayerViewModel::class.java]
    }

    private var listPlayer = mutableListOf<ControlPlayer>()

    private lateinit var currentPlayerSelected: ControlPlayer
    private var currentPage = 0
    private var pages = mutableListOf<Fragment>()

    @SuppressLint("ResourceType")
    override fun initData() {
        super.initData()
        listPlayer = viewModel.getListFrame()
//        currentPlayerSelected = listPlayer[0]
        pages.apply {
            add(PagerPlayerControlFragment(listPlayer, onClickItem = {
/*                if (listPlayer[it].type == "default") {
                    binding.pixelView.useBackGround(false)
                    return@PagerPlayerControlFragment
                }
                val bitmap = BitmapFactory.decodeResource(resources, listPlayer[it].content!!)
                binding.pixelView.useBackGround(true)
                binding.pixelView.setBackground(bitmap)*/
            }))
            add(PagerPlayerControlFragment(listPlayer))
            add(PagerPlayerControlFragment(listPlayer))
        }
    }

    override fun initView() {
        super.initView()
        initPager()
        val bitmap = BitmapFactory.decodeResource(resources, R.drawable.iv_item2)
/*        binding.pixelView.setBitmap(bitmap)
        binding.pixelView.setSelectedColor(Color.RED)
        binding.pixelView.setFillRange(60)*/
        binding.tvFrame.isSelected = true
        binding.ivSetting.safeOnClick {
            findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_MY_WORK.toUri())
        }
        binding.tvFrame.safeOnClick {
            binding.viewPager.currentItem = 0
            binding.tvFrame.isSelected = true
            binding.tvBackground.isSelected = false
            binding.tvSticker.isSelected = false
        }
        binding.tvBackground.safeOnClick {
            binding.viewPager.currentItem = 1
            binding.tvFrame.isSelected = false
            binding.tvBackground.isSelected = true
            binding.tvSticker.isSelected = false
        }
        binding.tvSticker.safeOnClick {
            binding.viewPager.currentItem = 2
            binding.tvFrame.isSelected = false
            binding.tvBackground.isSelected = false
            binding.tvSticker.isSelected = true
        }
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

    fun drawableToBitmap(drawable: Drawable): Bitmap {
        if (drawable is BitmapDrawable) {
            return drawable.bitmap
        }

        val width = drawable.intrinsicWidth.takeIf { it > 0 } ?: 1
        val height = drawable.intrinsicHeight.takeIf { it > 0 } ?: 1

        val bitmap = createBitmap(width, height)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)

        return bitmap
    }

}