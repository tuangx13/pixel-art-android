package com.codefun.pixelart.ui.splash

import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseActivity
import com.codefun.pixelart.base.BaseFragment
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.customView.GradientStrokeShadowTextView
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.databinding.FragmentSplashBinding
import com.codefun.pixelart.model.EdgeToEdgePaddingFlags
import com.codefun.pixelart.utils.MainEvent
import com.codefun.pixelart.utils.MainEventDispatcher
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SplashFragment : BaseFragment<FragmentSplashBinding, BaseViewModel>() {

    override val viewModel: BaseViewModel by viewModels()

    override fun getEdgeToEdgePaddingFlags() = EdgeToEdgePaddingFlags(useTopPadding = false)

    override fun initView() {
        super.initView()
        (activity as BaseActivity<*, *>).turnOnAndOffMusic(false)
        (activity as BaseActivity<*, *>).setColorStatusBar(R.color.color_FFF0E0)

        binding.lottieView.post {
            binding.tvLogo.setColorGradient("#FFFFC7", "#FE9D5B")
            binding.tvLogo.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
            binding.tvLogo.isTextAllCaps(true)
            binding.tvLogo.text = context?.getString(R.string.pixel_art)
        }

        // Navigate directly without ads
        binding.lottieView.postDelayed({
            (activity as BaseActivity<*, *>).setColorStatusBar(R.color.color_FFF0E0)
            if (AppPreferences.isShowOnboard) {
                navigateToOnboardFlow()
            } else {
                navigateToHomeFlow()
            }
        }, 2000)
    }

    private fun navigateToOnboardFlow() {
        lifecycleScope.launch {
            MainEventDispatcher.dispatchEvent(MainEvent.InitOnboardScreen)
        }
    }

    private fun navigateToHomeFlow() {
        lifecycleScope.launch {
            MainEventDispatcher.dispatchEvent(MainEvent.InitLibraryScreen)
        }
    }

    override fun onResume() {
        super.onResume()
        (activity as BaseActivity<*, *>).turnOnAndOffMusic(false)
    }
}