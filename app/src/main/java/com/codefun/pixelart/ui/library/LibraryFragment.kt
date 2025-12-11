package com.codefun.pixelart.ui.library

import androidx.core.net.toUri
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseActivity
import com.codefun.pixelart.base.BaseFragment
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.customView.adapter.SmartAdapter
import com.codefun.pixelart.customView.adapter.smart
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.databinding.FragmentLibraryBinding
import com.codefun.pixelart.model.Category
import com.codefun.pixelart.model.Pack
import com.codefun.pixelart.model.PackGroup
import com.codefun.pixelart.model.PixelArt
import com.codefun.pixelart.ui.MainViewModel
import com.codefun.pixelart.utils.Constant
import com.codefun.pixelart.utils.Constant.CLICK
import com.codefun.pixelart.utils.Constant.LIBRARY
import com.codefun.pixelart.utils.DeepLink
import com.codefun.pixelart.utils.LogUtils
import com.codefun.pixelart.utils.orZero
import com.codefun.pixelart.utils.safeDeepLinkNavigate
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class LibraryFragment: BaseFragment<FragmentLibraryBinding, LibraryViewModel>() {
    override val viewModel: LibraryViewModel by lazy {
        ViewModelProvider(this)[LibraryViewModel::class.java]
    }

    private val mainViewModel: MainViewModel by activityViewModels()

    private lateinit var adapterNewPack: SmartAdapter<BaseModel>
    private var listPacks = mutableListOf<Pack>()
    private lateinit var adapterPacks: SmartAdapter<BaseModel>

    override fun initView() {
        super.initView()
        (activity as BaseActivity<*,*>).turnOnAndOffMusic(AppPreferences.isEnableMusic)
        (activity as BaseActivity<*,*>).setColorStatusBar(R.color.color_FFF0E0)
        initRcv()
        binding.tvTitleB.setColorGradient("#FFFFC7","#FE9D5B")
        binding.tvTitleB.drawShadow(false)
        binding.tvTitleB.text = context?.getString(R.string.all_pack)
        viewModel.getPacks()
    }

    private fun initRcv() {
        adapterPacks = smart {
            items = listPacks
            itemViewOf = PacksViewHolder(onClickItem = { pack ->
                (activity as BaseActivity<*,*>).turnOnAndOffSound(AppPreferences.isEnableSound)
                AppPreferences.startFragment = LIBRARY
                AppPreferences.packId = pack.id.orZero()
                AppPreferences.namePack = pack.name.orEmpty()
                findNavController().safeDeepLinkNavigate(DeepLink.DEEPLINK_DETAIL_PACK.toUri())
            })
        }
        binding.rcvCategoryB.adapter = adapterPacks
        binding.rcvCategoryB.layoutManager = GridLayoutManager(context, 2, GridLayoutManager.VERTICAL, false)
    }

    override fun initObserver() {
        super.initObserver()
        viewModel.libraryFlow.onEach {
            listPacks.clear()
            listPacks.addAll(it.orEmpty())
            adapterPacks.update(listPacks)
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