package com.codefun.pixelart.ui.login

import androidx.lifecycle.viewModelScope
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.data.Repository
import com.codefun.pixelart.model.LoginGGRequest
import com.codefun.pixelart.model.LoginRequest
import com.codefun.pixelart.model.LoginResponse
import com.codefun.pixelart.utils.LogUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel@Inject constructor(
    private val repository: Repository,
) : BaseViewModel() {

    private val _loginFlow = MutableSharedFlow<LoginResponse?>()
    val loginFlow = _loginFlow.asSharedFlow()

    fun login(userName: String, password: String) {
        LogUtils.e("====> login")
        showLoading()
        viewModelScope.launch {
            val response = repository.login(
                LoginRequest(userName, password)
            )

            LogUtils.e("====> response $response - isSuccessful ${response.isSuccessful()}")

            if (response.isSuccessful()) {
                _loginFlow.emit(response.data)
            } else {
                showError(response)
            }

            hideLoading()
        }
    }

    fun loginWithGoogle(token: String) {
        val request = LoginGGRequest(token)
        viewModelScope.launch {
            val response = repository.loginGG(request)

            if (response.isSuccessful()) {
                _loginFlow.emit(response.data)
            } else {
                showError(response)
            }
        }
    }
}
