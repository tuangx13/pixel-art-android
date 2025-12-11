package com.codefun.pixelart.ui

import android.os.CountDownTimer
import android.view.MenuItem
import androidx.lifecycle.viewModelScope
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.data.Repository
import com.codefun.pixelart.data.local.AppPreferences
import com.codefun.pixelart.model.ConfigResponse
import com.codefun.pixelart.model.CreatePuzzleResponse
import com.codefun.pixelart.model.CreateResponse
import com.codefun.pixelart.model.DetailProgressResponse
import com.codefun.pixelart.model.PixelData
import com.codefun.pixelart.model.PlayPuzzleResponse
import com.codefun.pixelart.model.ProbabilitiesResponse
import com.codefun.pixelart.model.PurchaseAdsResponse
import com.codefun.pixelart.model.Puzzle
import com.codefun.pixelart.model.SettingRequest
import com.codefun.pixelart.model.SettingResponse
import com.codefun.pixelart.model.SpinRequest
import com.codefun.pixelart.model.SpinResponse
import com.codefun.pixelart.utils.DeepLink.DEEPLINK_CREATE
import com.codefun.pixelart.utils.DeepLink.DEEPLINK_DAILY_PIC
import com.codefun.pixelart.utils.DeepLink.DEEPLINK_HOME
import com.codefun.pixelart.utils.DeepLink.DEEPLINK_LIBRARY
import com.codefun.pixelart.utils.DeepLink.DEEPLINK_MY_WORK
import com.codefun.pixelart.utils.DeepLink.DEEPLINK_RANK
import com.codefun.pixelart.utils.EMPTY_STRING
import com.codefun.pixelart.utils.LogUtils
import com.codefun.pixelart.model.Result
import com.codefun.pixelart.model.StartRequest
import com.codefun.pixelart.model.StartResponse
import com.codefun.pixelart.model.UseToolRequest
import com.codefun.pixelart.model.Wallet
import com.codefun.pixelart.utils.Constant
import com.codefun.pixelart.utils.State
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: Repository,
) : BaseViewModel() {

    fun getTargetUri(menuItem: MenuItem): String {
        return when(menuItem.itemId){
            R.id.libraryFragment -> DEEPLINK_LIBRARY
            R.id.workFragment -> DEEPLINK_MY_WORK
            R.id.dailyFragment -> DEEPLINK_DAILY_PIC
            R.id.createFragment -> DEEPLINK_CREATE
            else -> EMPTY_STRING
        }
    }

    fun getTargetUri(itemId: Int): String {
        return when(itemId){
            R.id.llLibrary -> DEEPLINK_LIBRARY
            R.id.llMyWork -> DEEPLINK_MY_WORK
            R.id.llDailyPic -> DEEPLINK_DAILY_PIC
            R.id.llRank -> DEEPLINK_RANK
            else -> EMPTY_STRING
        }
    }

    private val _pixelDataFlow = MutableStateFlow(Puzzle())
    val pixelDataFlow: StateFlow<Puzzle> = _pixelDataFlow

    fun setPixelData(puzzle: Puzzle) {
        LogUtils.e("====> Set PixelData")
        _pixelDataFlow.value = puzzle
    }

    private val _settingFlow = MutableSharedFlow<SettingResponse>()
    val settingFlow: SharedFlow<SettingResponse> = _settingFlow

    fun getSetting() {
        LogUtils.e("====> Get Setting")
//        showLoading()
        viewModelScope.launch {
            val response = repository.getSetting()
            LogUtils.e("====> response $response - isSuccessful ${response.isSuccessful()}")
            if (response.isSuccessful()) {
                _settingFlow.emit(response.data!!)
            } else {
                showError(response)
            }
//            hideLoading()
        }
    }
    private val _infoSpin = MutableSharedFlow<SpinResponse>()
    val infoSpin: SharedFlow<SpinResponse> = _infoSpin

    fun getInfoSpin(spinRequest: SpinRequest) {
//        showLoading()
        viewModelScope.launch {
            val response = repository.getInfoSpin(spinRequest)
            if (response.isSuccessful()) {
                _infoSpin.emit(response.data!!)
            } else {
                showError(response)
            }
//            hideLoading()
        }
    }

    private val _wheelData = MutableSharedFlow<Pair<ConfigResponse, ProbabilitiesResponse>>()
    val wheelData: SharedFlow<Pair<ConfigResponse, ProbabilitiesResponse>> = _wheelData

    fun loadWheelData() {
        showLoading()
        viewModelScope.launch {
            var configResult: Result<ConfigResponse>
            var probabilitiesResult: Result<ProbabilitiesResponse>
            try {
                // Sử dụng coroutineScope để đảm bảo cả hai tác vụ được quản lý
                val combinedData = coroutineScope {
                    // 1. Khởi tạo tác vụ lấy Config (chạy không chặn)
                    val configDeferred = async { repository.getConfig() }

                    // 2. Khởi tạo tác vụ lấy Probabilities (chạy không chặn)
                    val probabilitiesDeferred = async { repository.getProbabilities() }

                    // 3. Chờ đợi kết quả của cả hai tác vụ
                    configResult = configDeferred.await()
                    probabilitiesResult = probabilitiesDeferred.await()

                    // 4. Xử lý và kiểm tra kết quả
                    if (configResult.isSuccessful() && probabilitiesResult.isSuccessful()) {
                        // Trả về cặp dữ liệu thành công
                        Pair(configResult.data!!, probabilitiesResult.data!!)
                    } else {
                        // Ném lỗi nếu một trong hai thất bại (sẽ bị catch ở block catch bên ngoài)
                        throw Exception("Failed to load wheel config or probabilities.")
                    }
                }

                // ✅ Chỉ emit khi cả hai API thành công
                _wheelData.emit(combinedData)

            } catch (e: Exception) {
                // Xử lý lỗi (ví dụ: hiển thị thông báo)
                LogUtils.e("====> Combined API Error: $e")
//                showError(configResult)
            } finally {
                // Luôn ẩn loading
                hideLoading()
            }
        }
    }

    private val _changeSettingFlow = MutableSharedFlow<String>()
    val changeSettingFlow: SharedFlow<String> = _changeSettingFlow

    fun changeSetting(settingRequest: SettingRequest) {
        LogUtils.e("====> Change Setting")
        viewModelScope.launch {
            val response = repository.changeSetting(settingRequest)
            LogUtils.e("====> settingRequest $settingRequest")
            LogUtils.e("====> response $response - isSuccessful ${response.isSuccessful()}")
            if (response.isSuccessful()) {
                _changeSettingFlow.emit(response.data!!)
            } else {
                showError(response)
            }
        }
    }

    private val _playPuzzleFlow = MutableSharedFlow<PlayPuzzleResponse>()
    val playPuzzleFlow: SharedFlow<PlayPuzzleResponse> = _playPuzzleFlow

    fun playPuzzle(id: Int) {
        viewModelScope.launch {
            val response = repository.playPuzzle(id)
            if (response.isSuccessful()) {
                _playPuzzleFlow.emit(response.data!!)
            } else {
                showError(response)
            }
        }
    }

    private val _getStartedFlow = MutableSharedFlow<StartResponse?>()
    val getStartedFlow = _getStartedFlow.asSharedFlow()

    fun getStarted(deviceId: String, lang: String) {
        showLoading()
        viewModelScope.launch {
            val response = repository.getStarted(
                StartRequest(deviceId, lang)
            )

            if (response.isSuccessful()) {
                _getStartedFlow.emit(response.data)
            } else {
                showError(response)
            }
            hideLoading()
        }
    }

    // Lưu trữ thời gian còn lại cho UI (Long = miligiây)
    private val _cooldownRemaining = MutableStateFlow<Long>(0L)
    val cooldownRemaining: StateFlow<Long> = _cooldownRemaining.asStateFlow()

    // Đối tượng đếm ngược
    private var countdownTimer: CountDownTimer? = null

    fun startCooldownTimer() {
        val lastTime = AppPreferences.lastSpinTime
        val endTime = lastTime + Constant.COOLDOWN_TIME_MILLIS
        val currentTime = System.currentTimeMillis()

        val remainingTime = endTime - currentTime

        if (remainingTime > 0) {
            // Hủy timer cũ (nếu có)
            countdownTimer?.cancel()

            // Khởi tạo timer mới
            countdownTimer = object : CountDownTimer(remainingTime, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    _cooldownRemaining.value = millisUntilFinished
                }

                override fun onFinish() {
                    _cooldownRemaining.value = 0L // Đã hết cooldown
                }
            }.start()

        } else {
            _cooldownRemaining.value = 0L // Sẵn sàng quay
        }
    }

    fun spinCompleted() {
        // 1. Lưu thời điểm quay
        AppPreferences.lastSpinTime = System.currentTimeMillis()
        // 2. Bắt đầu timer mới
        startCooldownTimer()
    }

    private val _userWallet = MutableSharedFlow<Wallet>()
    val userWallet: SharedFlow<Wallet> = _userWallet

    fun getUserWallet() {
        LogUtils.e("====> Get Wallet")
//        showLoading()
        viewModelScope.launch {
            val response = repository.getUserWallet()
            LogUtils.e("====> response $response - isSuccessful ${response.isSuccessful()}")
            if (response.isSuccessful()) {
                _userWallet.emit(response.data!!)
            } else {
                showError(response)
            }
//            hideLoading()
        }
    }

    private val _detailProgress = MutableSharedFlow<DetailProgressResponse>()
    val detailProgress: SharedFlow<DetailProgressResponse> = _detailProgress

    fun getDetailProgress(id: Int) {
        LogUtils.e("====> Get Detail Progress")
//        showLoading()
        viewModelScope.launch {
            val response = repository.getDetailProgress(id)
            LogUtils.e("====> response $response - isSuccessful ${response.isSuccessful()}")
            if (response.isSuccessful()) {
                _detailProgress.emit(response.data!!)
            } else {
                showError(response)
            }
//            hideLoading()
        }
    }

    // Đảm bảo dừng timer khi ViewModel bị clear
    override fun onCleared() {
        countdownTimer?.cancel()
        super.onCleared()
    }

    private val _isWaitingForPuzzle = MutableStateFlow(false)
    val isWaitingForPuzzle: StateFlow<Boolean> = _isWaitingForPuzzle

    // Thêm hàm để xử lý cả logic delay và gọi API
    fun startWaitingAndFetchingPuzzle() {
        // Nếu đang chờ, không làm gì cả
        if (_isWaitingForPuzzle.value) {
            AppPreferences.isLoading = true
        } else {
            AppPreferences.isLoading = false
        }

        _isWaitingForPuzzle.value = true
        AppPreferences.isLoading = _isWaitingForPuzzle.value

        // Khởi chạy Coroutine trong viewModelScope để tồn tại lâu hơn Fragment
        viewModelScope.launch {
            try {
                // Bước 1: Phát tín hiệu thành công (để Fragment hiển thị dialog)
                _showCreateDialog.emit(State.SUCCESS.value)

                // Bước 2: Chờ 60 giây (delay)
                delay(90L * 1000L)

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

    private val _showCreateDialog = MutableSharedFlow<Int>(State.HIDE.value)
    val showCreateDialog: SharedFlow<Int> = _showCreateDialog.asSharedFlow()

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

    private val _showErrorDialog = MutableSharedFlow<Int>(State.HIDE.value)
    val showErrorDialog: SharedFlow<Int> = _showErrorDialog.asSharedFlow()

    private val _createPuzzleFlow = MutableSharedFlow<CreateResponse>()
    val createPuzzleFlow: SharedFlow<CreateResponse> = _createPuzzleFlow

    fun createPuzzle(imageFile: File) {
        viewModelScope.launch {
            LogUtils.e("====> Create Puzzle")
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

    private val _userTool = MutableSharedFlow<String>()
    val userTool: SharedFlow<String> = _userTool

    fun userTool(id: Int, request: UseToolRequest) {
        LogUtils.e("====> User Tool ")
//        showLoading()
        viewModelScope.launch {
            val response = repository.useTool(id,request)
            LogUtils.e("====> response $response - isSuccessful ${response.isSuccessful()}")
            if (response.isSuccessful()) {
                _userTool.emit(response.data!!)
            } else {
                showError(response)
            }
//            hideLoading()
        }
    }
}