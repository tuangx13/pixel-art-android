package com.codefun.pixelart.ui.shop

import android.graphics.Color
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.codefun.pixelart.base.BaseDialogFragment
import com.codefun.pixelart.databinding.DialogShopBinding
import com.codefun.pixelart.utils.safeOnClick
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import androidx.core.graphics.drawable.toDrawable
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseModel
import com.codefun.pixelart.customView.adapter.SmartAdapter
import com.codefun.pixelart.customView.adapter.smart
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.model.ShopItem
import com.codefun.pixelart.ui.MainViewModel
import com.codefun.pixelart.utils.LogUtils
import com.codefun.pixelart.utils.MainEvent
import com.codefun.pixelart.utils.MainEventDispatcher
import com.codefun.pixelart.utils.orZero
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ShopDialog : BaseDialogFragment<DialogShopBinding, ShopViewModel>() {
    override val viewModel: ShopViewModel by viewModels()

    private var shopItems = mutableListOf<ShopItem>()
    private lateinit var adapterShop: SmartAdapter<BaseModel>

    private val mainViewModel: MainViewModel by activityViewModels()

    override fun initView() {
        super.initView()
        setCancelable(false)
        dialog?.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        dialog?.window?.decorView?.systemUiVisibility =
            (android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
                    or android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        initRecycleView()

        binding.ivClose.safeOnClick { dismiss() }

        viewModel.getShopItems()
        mainViewModel.getUserWallet()
    }

    override fun initObserver() {
        super.initObserver()
        viewModel.shopItemsFlow.onEach {
            shopItems.clear()
            shopItems.addAll(it.orEmpty())
            adapterShop.update(shopItems)
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewModel.purchaseAdsFlow.onEach {
            showMessage(getString(R.string.payment_success))
        }.launchIn(viewLifecycleOwner.lifecycleScope)

        mainViewModel.userWallet.onEach {
            AppPreferences.wallet = it
            binding.tvUserCoin.text = it.coins.toString()
        }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun initRecycleView() {
        adapterShop = smart {
            items = shopItems
            itemViewOf = ShopItemViewHolder{ shopItem ->
            }
        }

        binding.rcv.apply {
            adapter = adapterShop
            layoutManager = LinearLayoutManager(context)
        }
    }

    private fun updateUserCoin(balance: Int?) {
        viewLifecycleOwner.lifecycleScope.launch {
            MainEventDispatcher.dispatchEvent(MainEvent.UpdateUserCoin(balance.orZero()))
        }
    }
}