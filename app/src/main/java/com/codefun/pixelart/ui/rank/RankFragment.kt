package com.codefun.pixelart.ui.rank

import android.annotation.SuppressLint
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseActivity
import com.codefun.pixelart.base.BaseFragment
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.customView.GradientStrokeShadowTextView
import com.codefun.pixelart.customView.adapter.SmartAdapter
import com.codefun.pixelart.customView.adapter.smart
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.databinding.FragmentOnboardBinding
import com.codefun.pixelart.databinding.FragmentRankBinding
import com.codefun.pixelart.model.LeaderboardResponse
import com.codefun.pixelart.model.Pack
import com.codefun.pixelart.model.PageOnboard
import com.codefun.pixelart.ui.library.PacksViewHolder
import com.codefun.pixelart.ui.onboard.OnboardPagerAdapter
import com.codefun.pixelart.ui.onboard.PageOnBoardFragment
import com.codefun.pixelart.utils.Constant.LIBRARY
import com.codefun.pixelart.utils.DeepLink
import com.codefun.pixelart.utils.LogUtils
import com.codefun.pixelart.utils.MainEvent
import com.codefun.pixelart.utils.MainEventDispatcher
import com.codefun.pixelart.utils.hide
import com.codefun.pixelart.utils.safeDeepLinkNavigate
import com.codefun.pixelart.utils.show
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class RankFragment: BaseFragment<FragmentRankBinding, RankViewModel>() {
    override val viewModel: RankViewModel by lazy {
        ViewModelProvider(this)[RankViewModel::class.java]
    }


    @SuppressLint("ResourceType")
    override fun initData() {
        super.initData()

    }

    private var listRank = mutableListOf<LeaderboardResponse>()
    private lateinit var adapterRank: SmartAdapter<BaseModel>


    override fun initView() {
        super.initView()
        initRcv()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(AppPreferences.isEnableMusic)
        (activity as BaseActivity<*,*>).setColorStatusBar(R.color.color_FFF0E0)
        binding.tvTitle.setColorGradient("#FFFFC7","#FE9D5B")
        binding.tvTitle.drawShadow(false)
        binding.tvTitle.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
        binding.tvTitle.text = getString(R.string.leaderboard)

        binding.tvTop1.setColorGradient("#FFFFFF","#FFFFFF")
        binding.tvTop1.drawShadow(false)
        binding.tvTop1.drawStroke(false)
        binding.tvTop1.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)

        binding.tvPlayerTop1.setColorGradient("#FFFFFF","#FFFFFF")
        binding.tvPlayerTop1.drawShadow(false)
        binding.tvPlayerTop1.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)

        binding.tvTop2.setColorGradient("#FFFFFF","#FFFFFF")
        binding.tvTop2.drawShadow(false)
        binding.tvTop2.drawStroke(false)
        binding.tvTop2.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)

        binding.tvPlayerTop2.setColorGradient("#FFFFFF","#FFFFFF")
        binding.tvPlayerTop2.drawShadow(false)
        binding.tvPlayerTop2.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)

        binding.tvTop3.setColorGradient("#FFFFFF","#FFFFFF")
        binding.tvTop3.drawShadow(false)
        binding.tvTop3.drawStroke(false)
        binding.tvTop3.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)

        binding.tvPlayerTop3.setColorGradient("#FFFFFF","#FFFFFF")
        binding.tvPlayerTop3.drawShadow(false)
        binding.tvPlayerTop3.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)

        viewModel.getLeaderboard()
    }

    private fun initRcv() {
        adapterRank = smart {
            items = listRank
            itemViewOf = RankViewHolder()
        }
        binding.rcvRank.adapter = adapterRank
        binding.rcvRank.layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
    }

    override fun initObserver() {
        super.initObserver()
        viewModel.rankFlow.onEach {
            LogUtils.e("====> listRank ${it}")
            if (it.isNotEmpty()) {
                binding.tvTop1.text = it[0].id.toString()
                binding.tvPlayerTop1.text = it[0].name

                binding.tvTop2.text = it[1].id.toString()
                binding.tvPlayerTop2.text = it[1].name

                binding.tvTop3.text = it[2].id.toString()
                binding.tvPlayerTop3.text = it[2].name

                listRank.clear()
                listRank.addAll(it.orEmpty())
                adapterRank.update(listRank)
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    override fun onResume() {
        super.onResume()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(AppPreferences.isEnableMusic)
    }

    override fun onStop() {
        super.onStop()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(false)
    }

}