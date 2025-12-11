package com.codefun.pixelart.ui.onboard

import android.annotation.SuppressLint
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseActivity
import com.codefun.pixelart.base.BaseFragment
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.databinding.FragmentOnboardBinding
import com.codefun.pixelart.model.PageOnboard
import com.codefun.pixelart.ui.MainViewModel
import com.codefun.pixelart.utils.DeviceUtil
import com.codefun.pixelart.utils.MainEvent
import com.codefun.pixelart.utils.MainEventDispatcher
import com.codefun.pixelart.utils.orZero
import com.codefun.pixelart.utils.safeOnClick
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@AndroidEntryPoint
class OnboardFragment : BaseFragment<FragmentOnboardBinding, BaseViewModel>() {
    override val viewModel: BaseViewModel by viewModels()

    private val mainViewModel: MainViewModel by activityViewModels()

    private var currentPage = 0
    private var pages = mutableListOf<Fragment>()


    @SuppressLint("ResourceType")
    override fun initData() {
        super.initData()
        pages.apply {
            add(
                PageOnBoardFragment(
                    PageOnboard(
                        pos = 0,
                        imageDrawable = ContextCompat.getDrawable(
                            requireContext(),
                            R.drawable.ic_bg_onboard_1
                        ),
                        title = getString(R.string.onboard_title_1),
                        content = getString(R.string.onboard_content_1)
                    )
                )
            )
            add(
                PageOnBoardFragment(
                    PageOnboard(
                        pos = 1,
                        imageDrawable = ContextCompat.getDrawable(
                            requireContext(),
                            R.drawable.ic_bg_onboard_2
                        ),
                        title = getString(R.string.onboard_title_2),
                        content = getString(R.string.onboard_content_2)
                    )
                )
            )
            add(
                PageOnBoardFragment(
                    PageOnboard(
                        pos = 2,
                        imageDrawable = ContextCompat.getDrawable(
                            requireContext(),
                            R.drawable.ic_bg_onboard_3
                        ),
                        title = getString(R.string.onboard_title_3),
                        content = getString(R.string.onboard_content_3)
                    )
                )
            )
        }
    }

    override fun initView() {
        super.initView()
        initPager()
        (activity as BaseActivity<*, *>).turnOnAndOffMusic(false)
        (activity as BaseActivity<*, *>).setColorStatusBar(R.color.color_FFF0E0)
        binding.tvNext.text = getString(R.string.next)
        binding.tvNext.safeOnClick {
            if (currentPage < pages.size - 1) {
                currentPage++
                binding.viewPager.currentItem = currentPage
            } else {
                mainViewModel.getStarted(
                    deviceId = DeviceUtil.getDeviceId(),
                    lang = AppPreferences.currentLanguage?.value ?: "en"
                )
            }
        }
    }

    override fun initObserver() {
        super.initObserver()
        mainViewModel.getStartedFlow.onEach { it ->
            AppPreferences.accessToken = it?.accessToken
            AppPreferences.refreshToken = it?.refreshToken
            AppPreferences.user = it?.user
            viewLifecycleOwner.lifecycleScope.launch {
                MainEventDispatcher.dispatchEvent(MainEvent.UpdateUserCoin(it?.user?.wallet?.coins.orZero()))
            }
            gotoMainFlow()
        }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun initPager() {
        binding.viewPager.run {
            adapter = OnboardPagerAdapter(pages, childFragmentManager, lifecycle)
            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    currentPage = position
                    when (currentPage) {
                        0 -> {// Màn ob 1
                            binding.viewAdsNative.isVisible = false
                            binding.tvNext.text = getString(R.string.next)
                        }

                        1 -> {// Màn ob 2
                            binding.viewAdsNative.isVisible = false
                            binding.tvNext.text = getString(R.string.next)
                        }

                        else -> {// Màn ob 3
                            binding.viewAdsNative.isVisible = false
                            binding.tvNext.text = getString(R.string.started)
                        }
                    }
                }
            })
        }
    }

    private fun gotoMainFlow() {
        AppPreferences.isShowOnboard = false
        lifecycleScope.launch {
            MainEventDispatcher.dispatchEvent(MainEvent.InitLibraryScreen)
        }
    }

    override fun onResume() {
        super.onResume()
        (activity as BaseActivity<*, *>).turnOnAndOffMusic(false)
    }
}