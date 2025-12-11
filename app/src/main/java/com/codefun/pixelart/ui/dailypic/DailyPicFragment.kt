package com.codefun.pixelart.ui.dailypic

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
import com.codefun.pixelart.databinding.FragmentDailyPicBinding
import com.codefun.pixelart.model.PastChallenge
import com.codefun.pixelart.ui.MainViewModel
import com.codefun.pixelart.ui.library.PixelArtViewHolder
import com.codefun.pixelart.utils.Constant.DAILY
import com.codefun.pixelart.utils.Constant.formatStringToDayMonthModern
import com.codefun.pixelart.utils.DeepLink
import com.codefun.pixelart.utils.loadImage
import com.codefun.pixelart.utils.orZero
import com.codefun.pixelart.utils.safeDeepLinkNavigate
import com.codefun.pixelart.utils.safeOnClick
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlin.collections.orEmpty
import kotlin.getValue

@AndroidEntryPoint
class DailyPicFragment : BaseFragment<FragmentDailyPicBinding, DailyPicViewModel>() {
    override val viewModel: DailyPicViewModel by lazy {
        ViewModelProvider(this)[DailyPicViewModel::class.java]
    }

    private var listArt = mutableListOf<PastChallenge>()

    private val mainViewModel: MainViewModel by activityViewModels()

    private var currentProgress: Int = 0

    private var puzzleId: Int = 0

    private lateinit var adapterPixelArt: SmartAdapter<BaseModel>

    override fun initView() {
        super.initView()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(AppPreferences.isEnableMusic)
        (activity as BaseActivity<*,*>).setColorStatusBar(R.color.color_FFF0E0)
        initMultiItemView()
        initAdapter()
        binding.tvTitle.setColorGradient("#FFFFC7","#FE9D5B")
        binding.tvTitle.text = context?.getString(R.string.daily_pictures)
        binding.tvCollection.setColorGradient("#FFFFC7","#FE9D5B")
        binding.tvCollection.text = getString(R.string.previous_day)
        binding.tvPlayNow.setColorGradient("#FFFFFF","#FFFFFF")
        binding.tvPlayNow.text = context?.getString(R.string.play_now)
        binding.tvDay.setColorGradient("#FEE3B1","#FEE3B1")
        binding.tvCurrentDay.setColorGradient("#000000","#000000")
        binding.tvCurrentDay.drawShadow(false)
        binding.tvCurrentDay.drawStroke(false)
        binding.tvCurrentDay.text = getString(R.string.today)
        binding.btnPlay.safeOnClick {
            (activity as BaseActivity<*,*>).turnOnAndOffSound(AppPreferences.isEnableSound)
            AppPreferences.startFragment = DAILY
            mainViewModel.playPuzzle(puzzleId)
            findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_COLORING.toUri())
        }

    }

    override fun initData() {
        super.initData()
//        listCategory = viewModel.getListCategory()
//        listArt = viewModel.getListCreateImage()
        viewModel.getChallengeDaily()
        viewModel.getPastChallengeDaily()
    }

    override fun initObserver() {
        super.initObserver()
      /*  mainViewModel.playPuzzleFlow.onEach {
            mainViewModel.playPuzzle(puzzleId)
            currentProgress = it.process?.percent.orZero()
            if (currentProgress == 100) {
                findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_COLORING_COMPLETE.toUri())
            } else {
                findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_COLORING.toUri())
            }
        }.launchIn(viewLifecycleOwner.lifecycleScope)*/

        viewModel.dailyFlow.onEach {
            puzzleId = it.dailyPuzzle?.id!!
            binding.ivArt.loadImage(it.dailyPuzzle.previewUrl!!)
            binding.tvDay.text = formatStringToDayMonthModern(it.date!!)
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewModel.pastChallengeFlow.onEach { challenges ->
            listArt.clear()
            listArt.addAll(challenges.orEmpty())
            adapterPixelArt.update(listArt)
        }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun initAdapter() {
        binding.rcvCollection.layoutManager =
            GridLayoutManager(context, 2, GridLayoutManager.VERTICAL, false)
        binding.rcvCollection.adapter = adapterPixelArt
    }

    private fun initMultiItemView() {
        adapterPixelArt = smart {
            items = listArt
            itemViewOf = PixelArtViewHolder(key = DAILY, onClickItem = { _, pastChallenge ->
                (activity as BaseActivity<*, *>).turnOnAndOffSound(AppPreferences.isEnableSound)
                AppPreferences.startFragment = DAILY
                mainViewModel.playPuzzle(pastChallenge.puzzleId.orZero())
                findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_COLORING.toUri())
            })
        }
    }

    override fun onResume() {
        super.onResume()
        (activity as BaseActivity<*, *>).turnOnAndOffMusic(AppPreferences.isEnableMusic)
    }

    override fun onStop() {
        super.onStop()
        (activity as BaseActivity<*, *>).turnOnAndOffMusic(false)
    }
}