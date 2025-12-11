package com.codefun.pixelart.ui.coloring

import androidx.lifecycle.viewModelScope
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.data.Repository
import com.codefun.pixelart.model.PixelArt
import com.codefun.pixelart.model.ProcessDB
import com.codefun.pixelart.model.UpdatePuzzleRequest
import com.codefun.pixelart.utils.LogUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PixelColoringViewModel @Inject constructor(
    private val repository: Repository,
): BaseViewModel() {

    fun getListCreateImage(): MutableList<PixelArt> {
        return mutableListOf<PixelArt>().apply {
            add(PixelArt(R.drawable.ic_from_camera, "create", "first"))
            add(PixelArt(R.drawable.iv_item2, create =  "create"))
            add(PixelArt(R.drawable.iv_item, "complete", create = "create"))
            add(PixelArt(R.drawable.iv_item2, create = "create"))
        }
    }

    private val _finishPuzzle = MutableSharedFlow<ProcessDB>()
    val finishPuzzle: SharedFlow<ProcessDB> = _finishPuzzle

    fun finishPuzzle(id: Int) {
        LogUtils.e("====> Finish Puzzle")
//        showLoading()
        viewModelScope.launch {
            val response = repository.finishPuzzle(id)
            if (response.isSuccessful()) {
                LogUtils.e("====> response $response - isSuccessful ${response.isSuccessful()}")
                _finishPuzzle.emit(response.data!!)
            } else {
                showError(response)
            }
//            hideLoading()
        }
    }

    private val _updatePuzzles = MutableSharedFlow<String>()
    val updatePuzzles: SharedFlow<String> = _updatePuzzles

    fun updatePuzzles(userPuzzleId: Int,updatePuzzleRequest: UpdatePuzzleRequest) {
        LogUtils.e("====> Update Puzzle")
//        showLoading()
        viewModelScope.launch {
            val response = repository.updatePuzzles(userPuzzleId,updatePuzzleRequest)
            LogUtils.e("====> response $response - isSuccessful ${response.isSuccessful()}")
            if (response.isSuccessful()) {
                _updatePuzzles.emit(response.data!!)
            } else {
                showError(response)
                LogUtils.e("====> response ${response.error.toString()}")
            }
//            hideLoading()
        }
    }

    private val _puzzleId = MutableStateFlow<Int>(0)
    val puzzleId: StateFlow<Int> = _puzzleId

    fun setPuzzleId(id: Int) {
        LogUtils.e("====> Set Puzzle Id")
        viewModelScope.launch {
            _puzzleId.emit(id)
        }
    }
}