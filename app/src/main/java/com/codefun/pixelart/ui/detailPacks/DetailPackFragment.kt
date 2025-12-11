package com.codefun.pixelart.ui.detailPacks

import androidx.core.net.toUri
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseActivity
import com.codefun.pixelart.base.BaseFragment
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.customView.adapter.SmartAdapter
import com.codefun.pixelart.customView.adapter.smart
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.databinding.FragmentDetailPackBinding
import com.codefun.pixelart.model.Puzzle
import com.codefun.pixelart.ui.MainViewModel
import com.codefun.pixelart.utils.Constant.DETAIL
import com.codefun.pixelart.utils.DeepLink
import com.codefun.pixelart.utils.LogUtils
import com.codefun.pixelart.utils.orZero
import com.codefun.pixelart.utils.safeDeepLinkNavigate
import com.codefun.pixelart.utils.safeOnClick
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class DetailPackFragment: BaseFragment<FragmentDetailPackBinding, DetailPackViewModel>() {
    override val viewModel: DetailPackViewModel by lazy {
        ViewModelProvider(this)[DetailPackViewModel::class.java]
    }

    private val mainViewModel: MainViewModel by activityViewModels()
    private lateinit var adapterPuzzle: SmartAdapter<BaseModel>
    private var currentProgress: Int =  0
    private var claimed: Int =  0
    private var listPuzzle = mutableListOf<Puzzle>()

    override fun initView() {
        super.initView()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(AppPreferences.isEnableMusic)
        (activity as BaseActivity<*,*>).setColorStatusBar(R.color.color_FFF0E0)
        initRcv()
        binding.tvTitle.setColorGradient("#FFFFC7","#FE9D5B")
        binding.tvTitle.drawShadow(false)
        binding.tvTitle.text = AppPreferences.namePack

        binding.btnBack.safeOnClick {
            (activity as BaseActivity<*,*>).turnOnAndOffSound(AppPreferences.isEnableSound)
            findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_LIBRARY.toUri())
        }
        viewModel.getDetailPack(AppPreferences.packId)
    }

    private fun initRcv() {
        adapterPuzzle = smart {
            items = listPuzzle
            itemViewOf = DetailPackViewHolder(onClickItem = { puzzle ->
                (activity as BaseActivity<*,*>).turnOnAndOffSound(AppPreferences.isEnableSound)
                AppPreferences.startFragment = DETAIL
                mainViewModel.playPuzzle(puzzle.id.orZero())
            })
        }
        binding.rcvDetail.adapter = adapterPuzzle
        binding.rcvDetail.layoutManager = GridLayoutManager(context, 2, GridLayoutManager.VERTICAL, false)
    }

    override fun initData() {
        super.initData()
    }

    override fun initObserver() {
        super.initObserver()
        viewModel.detailFlow.onEach {
            LogUtils.e("====> listPacks ${it}")
            listPuzzle.clear()
            listPuzzle.addAll(it.orEmpty())
            adapterPuzzle.update(listPuzzle)
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        mainViewModel.playPuzzleFlow.onEach {
            mainViewModel.playPuzzle(it.id?:0)
            currentProgress = it.process?.percent ?: 0
            claimed = it.process?.claimed ?: 0
            LogUtils.e("Claimed: $claimed")
            if (currentProgress == 100 || claimed == 1) {
                findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_COLORING_COMPLETE.toUri())
            } else {
                findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_COLORING.toUri())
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