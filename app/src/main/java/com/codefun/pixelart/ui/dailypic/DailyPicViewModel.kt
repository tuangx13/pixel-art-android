package com.codefun.pixelart.ui.dailypic

import androidx.lifecycle.viewModelScope
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.data.Repository
import com.codefun.pixelart.model.ChallengeDaily
import com.codefun.pixelart.model.PastChallenge
import com.codefun.pixelart.model.PixelArt
import com.codefun.pixelart.model.Puzzle
import com.codefun.pixelart.utils.LogUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DailyPicViewModel @Inject constructor(
    private val repository: Repository,
) : BaseViewModel() {

    fun getListCreateImage(): MutableList<PixelArt> {
        return mutableListOf<PixelArt>().apply {
            add(PixelArt(R.drawable.iv_item, "free"))
            add(PixelArt(R.drawable.iv_item2, "complete"))
        }
    }

    private val _dailyFlow = MutableSharedFlow<ChallengeDaily>()
    val dailyFlow = _dailyFlow.asSharedFlow()

    fun getChallengeDaily() {
//        showLoading()
        viewModelScope.launch {
            val response = repository.getChallengeDaily()
            if (response.isSuccessful()) {
                _dailyFlow.emit(response.data!!)
            } else {
                showError(response)
            }
//            hideLoading()
        }
    }

    private val _pastChallengeFlow = MutableSharedFlow<List<PastChallenge>?>()
    val pastChallengeFlow = _pastChallengeFlow.asSharedFlow()

    fun getPastChallengeDaily() {
        LogUtils.e("====> Get Past Challenge Daily")
//        showLoading()
        viewModelScope.launch {
            val response = repository.getPastChallengeDaily()
            LogUtils.e("====> response $response - isSuccessful ${response.isSuccessful()}")
            if (response.isSuccessful()) {
                _pastChallengeFlow.emit(response.data!!)
            } else {
                showError(response)
            }
//            hideLoading()
        }
    }
}
