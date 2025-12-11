package com.codefun.pixelart.ui.detailPacks

import androidx.lifecycle.viewModelScope
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.data.Repository
import com.codefun.pixelart.model.Category
import com.codefun.pixelart.model.Pack
import com.codefun.pixelart.model.PixelArt
import com.codefun.pixelart.model.PackGroup
import com.codefun.pixelart.model.Puzzle
import com.codefun.pixelart.utils.LogUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailPackViewModel @Inject constructor(
    private val repository: Repository,
) : BaseViewModel() {

    private val _detailFlow = MutableSharedFlow<List<Puzzle>?>()
    val detailFlow = _detailFlow.asSharedFlow()

    fun getDetailPack(id: Int) {
        LogUtils.e("====> Get Detail Packs")
//        showLoading()
        viewModelScope.launch {
            val response = repository.getDetailPack(id)
            LogUtils.e("====> response $response - isSuccessful ${response.isSuccessful()}")
            if (response.isSuccessful()) {
                _detailFlow.emit(response.data!!)
            } else {
                showError(response)
            }
//            hideLoading()
        }
    }
}
