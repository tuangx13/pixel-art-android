package com.codefun.pixelart.ui.shop

import androidx.lifecycle.viewModelScope
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.data.Repository
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.model.GrantAdsRequest
import com.codefun.pixelart.model.PurchaseAdsRequest
import com.codefun.pixelart.model.PurchaseAdsResponse
import com.codefun.pixelart.model.ShopItem
import com.codefun.pixelart.model.Wallet
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ShopViewModel @Inject constructor(
    private val repository: Repository
) : BaseViewModel() {

    private val _shopItemsFlow = MutableSharedFlow<List<ShopItem>?>()
    val shopItemsFlow: SharedFlow<List<ShopItem>?> = _shopItemsFlow

    private val _purchaseAdsFlow = MutableSharedFlow<PurchaseAdsResponse?>()
    val purchaseAdsFlow: SharedFlow<PurchaseAdsResponse?> = _purchaseAdsFlow

    private val _userWalletFlow = MutableSharedFlow<Wallet?>()
    val userWalletFlow: SharedFlow<Wallet?> = _userWalletFlow

    fun getShopItems(){
        showLoading()
        viewModelScope.launch {
            val response = repository.getShopItems()
            if (response.isSuccessful()){
                _shopItemsFlow.emit(response.data)
            }else{
                showError(response)
            }
            hideLoading()
        }
    }

    fun purchaseAds(item : ShopItem){
        showLoading()
        viewModelScope.launch {
            val response = repository.purchaseAds(PurchaseAdsRequest(
                itemId = item.id,
                clientOrderId = "ord-${UUID.randomUUID()}"
            ))
            if (response.isSuccessful()){
                _purchaseAdsFlow.emit(response.data)
            }else{
                showError(response)
            }
            hideLoading()
        }
    }
}