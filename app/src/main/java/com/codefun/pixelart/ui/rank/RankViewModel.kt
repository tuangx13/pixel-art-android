package com.codefun.pixelart.ui.rank

import androidx.lifecycle.viewModelScope
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.data.Repository
import com.codefun.pixelart.model.LeaderboardResponse
import com.codefun.pixelart.utils.LogUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RankViewModel @Inject constructor(
    private val repository: Repository,
): BaseViewModel() {

    private val _rankFlow = MutableSharedFlow<List<LeaderboardResponse>>()
    val rankFlow: SharedFlow<List<LeaderboardResponse>> = _rankFlow

    fun getLeaderboard() {
        LogUtils.e("====> Get Leaderboard")
//        showLoading()
        viewModelScope.launch {
//            showLoading()
            val response = repository.getLeaderboard()
            LogUtils.e("====> response $response - isSuccessful ${response.isSuccessful()}")
            if (response.isSuccessful()) {
                _rankFlow.emit(response.data!!)
            } else {
                showError(response)
            }
//            hideLoading()
        }

    }

}