package com.codefun.pixelart.ui.create

import androidx.lifecycle.viewModelScope
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.data.Repository
import com.codefun.pixelart.model.CreateResponse
import com.codefun.pixelart.model.PixelArt
import com.codefun.pixelart.utils.LogUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class CreateViewModel @Inject constructor(
    private val repository: Repository,
): BaseViewModel() {

    fun getListCreateImage(): MutableList<PixelArt> {
        return mutableListOf<PixelArt>().apply {
            add(PixelArt(R.drawable.ic_from_camera, "create", "first"))
            /*            add(PixelArt(R.drawable.iv_item2, create =  "create"))
            add(PixelArt(R.drawable.iv_item, "complete", create = "create"))
            add(PixelArt(R.drawable.iv_item2, create = "create"))*/
        }
    }

    private val _createPuzzleFlow = MutableSharedFlow<CreateResponse>()
    val createPuzzleFlow: SharedFlow<CreateResponse> = _createPuzzleFlow

    fun createPuzzle(imageFile: File) {
        LogUtils.e("====> Create Puzzle")
        showLoading()
        viewModelScope.launch {
            val response = repository.createPuzzle(imageFile)
            LogUtils.e("====> response $response - isSuccessful ${response.isSuccessful()}")
            if (response.isSuccessful()) {
                _createPuzzleFlow.emit(response.data!!)
            } else {
                showError(response)
            }
            hideLoading()
        }
    }
}