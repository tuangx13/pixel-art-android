package com.codefun.pixelart.ui.onboard

import androidx.fragment.app.viewModels
import com.codefun.pixelart.base.BaseFragment
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.databinding.FragmentPageOnboardBinding
import com.codefun.pixelart.model.PageOnboard

class PageOnBoardFragment(
    private var pageOnboard : PageOnboard
): BaseFragment<FragmentPageOnboardBinding, BaseViewModel>() {
    override val viewModel: BaseViewModel by viewModels()

    override fun initView() {
        super.initView()
        binding.run {
                if (pageOnboard.pos != 0) {
                    tvTitle.setColorGradient("#FE9D5B","#FFFFC7")
                } else {
                    tvTitle.setColorGradient("#FFFFC7","#FE9D5B")
                }
                tvContent.setColorGradient("#FFFFC7","#FE9D5B")
                ivOnboard.setImageDrawable(pageOnboard.imageDrawable)
                tvTitle.text = pageOnboard.title
                tvContent.text =  pageOnboard.content
        }
    }
}