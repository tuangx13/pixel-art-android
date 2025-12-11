package com.codefun.pixelart.ui.mywork

import androidx.lifecycle.viewModelScope
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.data.Repository
import com.codefun.pixelart.model.CreatePuzzleResponse
import com.codefun.pixelart.model.CreateResponse
import com.codefun.pixelart.model.MyWorkResponse
import com.codefun.pixelart.model.PixelArt
import com.codefun.pixelart.model.Puzzle
import com.codefun.pixelart.utils.LogUtils
import com.codefun.pixelart.utils.State
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class MyWorkViewModel @Inject constructor(
    private val repository: Repository,
) : BaseViewModel() {

    fun getListMyWork(): MutableList<PixelArt> {
        return mutableListOf<PixelArt>().apply {
            add(PixelArt(R.drawable.iv_item, "complete"))
            add(PixelArt(R.drawable.iv_item2, "complete"))
            add(PixelArt(R.drawable.iv_item, "complete"))
            add(PixelArt(R.drawable.iv_item2, "complete"))
        }
    }

    private val _myWorkFlow = MutableSharedFlow<List<MyWorkResponse>?>()
    val myWorkFlow = _myWorkFlow.asSharedFlow()

    fun getMyPuzzles() {
        LogUtils.e("====> Get Puzzles")
//        showLoading()
        viewModelScope.launch {
            val response = repository.getMyPuzzles()
            LogUtils.e("====> response $response - isSuccessful ${response.isSuccessful()}")
            if (response.isSuccessful()) {
                _myWorkFlow.emit(response.data!!)
            } else {
                showError(response)
            }
//            hideLoading()
        }
    }

    // New flows for dialog events
    private val _showCreateDialog = MutableSharedFlow<Int>(State.HIDE.value)
    val showCreateDialog: SharedFlow<Int> = _showCreateDialog.asSharedFlow()

    private val _hideCreateDialog = MutableSharedFlow<Int>(State.HIDE.value)
    val hideCreateDialog: SharedFlow<Int> = _hideCreateDialog.asSharedFlow()

    private val _showErrorDialog = MutableSharedFlow<Int>(State.HIDE.value)
    val showErrorDialog: SharedFlow<Int> = _showErrorDialog.asSharedFlow()

    private val _createPuzzleFlow = MutableSharedFlow<CreateResponse>()
    val createPuzzleFlow: SharedFlow<CreateResponse> = _createPuzzleFlow

    fun createPuzzle(imageFile: File) {
        viewModelScope.launch {
            LogUtils.e("====> Create Puzzle")
            _showCreateDialog.emit(State.SUCCESS.value)
//        showLoading()
            viewModelScope.launch {
                val response = repository.createPuzzle(imageFile)
                LogUtils.e("====> response $response - isSuccessful ${response.isSuccessful()}")
                if (response.isSuccessful()) {
                    _createPuzzleFlow.emit(response.data!!)
                } else {
                    _showErrorDialog.emit(State.FAIL.value)
//                showError(response)
                }
//            hideLoading()
            }
        }
    }

    private val _getCreatePuzzleFlow = MutableSharedFlow<List<CreatePuzzleResponse>>()
    val getCreatePuzzleFlow: SharedFlow<List<CreatePuzzleResponse>> = _getCreatePuzzleFlow

    fun getCreatePuzzle() {
        viewModelScope.launch {
            LogUtils.e("====> Get Create Puzzle")
//            showLoading()
            viewModelScope.launch {
                val response = repository.getCreatePuzzle()
                LogUtils.e("====> response $response - isSuccessful ${response.isSuccessful()}")
                if (response.isSuccessful()) {
                    _getCreatePuzzleFlow.emit(response.data!!)
                } else {
                    showError(response)
                }
//                hideLoading()
            }
        }
    }

    private val _isWaitingForPuzzle = MutableStateFlow(false)
    val isWaitingForPuzzle: StateFlow<Boolean> = _isWaitingForPuzzle

    // Thêm hàm để xử lý cả logic delay và gọi API
    fun startWaitingAndFetchingPuzzle() {
        // Nếu đang chờ, không làm gì cả
        if (_isWaitingForPuzzle.value) return

        _isWaitingForPuzzle.value = true

        // Khởi chạy Coroutine trong viewModelScope để tồn tại lâu hơn Fragment
        viewModelScope.launch {
            try {
                // Bước 1: Phát tín hiệu thành công (để Fragment hiển thị dialog)
                _showCreateDialog.emit(State.SUCCESS.value)

                // Bước 2: Chờ 60 giây (delay)
                delay(60L * 1000L)

                // Bước 3: Gọi API tải lại sau khi hết thời gian
                getCreatePuzzle()

            } catch (e: Exception) {
                // Xử lý hủy Coroutine nếu ViewModel bị xóa, hoặc lỗi khác
                LogUtils.e("Delay or Fetching failed: ${e.message}")
            } finally {
                // Đảm bảo reset trạng thái
                _isWaitingForPuzzle.value = false
            }
        }
    }
}