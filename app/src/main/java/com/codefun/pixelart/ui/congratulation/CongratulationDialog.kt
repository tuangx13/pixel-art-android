package com.codefun.pixelart.ui.congratulation

import android.graphics.Color
import androidx.core.graphics.drawable.toDrawable
import androidx.core.net.toUri
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseActivity
import com.codefun.pixelart.base.BaseDialogFragment
import com.codefun.pixelart.customView.GradientStrokeShadowTextView
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.databinding.DialogCongratulationsBinding
import com.codefun.pixelart.utils.Constant.DAILY
import com.codefun.pixelart.utils.Constant.DETAIL
import com.codefun.pixelart.utils.Constant.WORK
import com.codefun.pixelart.utils.DeepLink
import com.codefun.pixelart.utils.LogUtils
import com.codefun.pixelart.utils.MainEvent
import com.codefun.pixelart.utils.MainEventDispatcher
import com.codefun.pixelart.utils.navigateAndRemoveAllStack
import com.codefun.pixelart.utils.safeOnClick
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CongratulationDialog :
    BaseDialogFragment<DialogCongratulationsBinding, CongratulationViewModel>() {

    override val viewModel: CongratulationViewModel by viewModels()
    private val args: CongratulationDialogArgs by navArgs()

    private val puzzleId: Int by lazy { args.puzzleId }
    private val coinReward: Int by lazy { args.coinReward }
    private val userPuzzleId : Int by lazy { args.userPuzzleId }

    override fun initView() {
        super.initView()
        dialog?.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        dialog?.window?.decorView?.systemUiVisibility =
            (android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
                    or android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        setCancelable(false)
        // Title "GOOD JOB"
        binding.tvDialogSetting.setColorGradient("#FFFFFF","#FDDB18")
        binding.tvDialogSetting.isTextAllCaps(true)
        binding.tvDialogSetting.text = getString(R.string.good_job)

        // Button "CLAIM"
        binding.tvClaim.setColorGradient("#FFFFFF","#FFFFFF")
        binding.tvClaim.isTextAllCaps(true)
        binding.tvClaim.setTextGravity(GradientStrokeShadowTextView.TextGravity.LEFT)
        binding.tvClaim.text = getString(R.string.claim)

        // Coin reward text
        binding.tvDailyLogin.setColorGradient("#FFFFFF","#FFFFFF")
        binding.tvDailyLogin.drawShadow(false)
        binding.tvDailyLogin.drawStroke(false)
        binding.tvDailyLogin.text = coinReward.toString()

        // Button "CLAIM X2"
        binding.tvClaimX2.setColorGradient("#FFFFFF","#FFFFFF")
        binding.tvClaimX2.isTextAllCaps(true)
        binding.tvClaimX2.drawShadow(false)
        binding.tvClaimX2.drawStroke(false)
        binding.tvClaimX2.text = getString(R.string.claim_x2)

        binding.tvClaim.safeOnClick {
            LogUtils.e("Puzzle ID CLAIM: ${puzzleId}")
            viewModel.claim(puzzleId)
        }

        // Claim x2 button - now directly claims x2 without ads
        binding.btnClaimDouble.safeOnClick {
            viewModel.claimX2(puzzleId, 0)
        }

        // Close button
        binding.ivClose.safeOnClick {
            dismiss()
        }
    }

    override fun initObserver() {
        super.initObserver()
        viewModel.claimFlow.onEach {
            viewLifecycleOwner.lifecycleScope.launch {
                it?.coins?.let { coins ->
                    MainEventDispatcher.dispatchEvent(MainEvent.UpdateUserCoin(coins))
                }
            }

            showMessage(getString(R.string.claim_success))
            handleDismiss()
        }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    /**
     * Xử lý dismiss dialog và navigate về màn hình phù hợp
     */
    private fun handleDismiss() {
        // Turn on/off sound
        (activity as? BaseActivity<*, *>)?.turnOnAndOffSound(AppPreferences.isEnableSound)

        // Navigate dựa vào startFragment
        val deepLink = when (AppPreferences.startFragment) {
            DETAIL -> DeepLink.DEEPLINK_DETAIL_PACK
            DAILY -> DeepLink.DEEPLINK_DAILY_PIC
            WORK -> DeepLink.DEEPLINK_MY_WORK
            else -> null
        }

        deepLink?.let {
            findNavController().navigateAndRemoveAllStack(it.toUri())
        } ?: run {
            findNavController().navigateUp()
        }
    }
}