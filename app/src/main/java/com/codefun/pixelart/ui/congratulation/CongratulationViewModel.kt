package com.codefun.pixelart.ui.congratulation

import androidx.lifecycle.viewModelScope
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.data.Repository
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.model.ClaimResponse
import com.codefun.pixelart.model.ClaimX2Request
import com.codefun.pixelart.utils.LogUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CongratulationViewModel @Inject constructor(
    private val repository: Repository
) : BaseViewModel() {

    private val _claimFlow = MutableSharedFlow<ClaimResponse?>()
    val claimFlow = _claimFlow.asSharedFlow()


    fun claim(puzzleId : Int){
        showLoading()
        viewModelScope.launch {
            val response = repository.claim(puzzleId)
            if (response.isSuccessful()){
                _claimFlow.emit(response.data)
            }else{
                showError(response)
            }

            hideLoading()
        }
    }

    fun claimX2(puzzleId : Int,adsId : Int){
        LogUtils.e("====> claimX2 current ${AppPreferences.wallet?.coins}")
        val request = ClaimX2Request(adCoinEventId = adsId)
        showLoading()
        viewModelScope.launch {
            val response = repository.claimX2(puzzleId,request)
            LogUtils.e("====> claimX2 response ${response.data?.coins}")
            if (response.isSuccessful()){
                _claimFlow.emit(response.data)
            }else{
                showError(response)
            }

            hideLoading()
        }
    }
}