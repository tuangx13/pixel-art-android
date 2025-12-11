package com.codefun.pixelart.base

import androidx.annotation.StringRes
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.codefun.pixelart.App
import com.codefun.pixelart.model.Event
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import com.codefun.pixelart.model.Result
import com.codefun.pixelart.utils.LogUtils

open class BaseViewModel : ViewModel() {
    var isLoading = MutableLiveData<Boolean>()
    val errorResult = MutableLiveData<Event<Result<*>>>()

    fun getString(@StringRes strId: Int): String {
        return App.getResources().getString(strId)
    }

    protected fun showLoading() {
        isLoading.value = true
    }

    protected fun hideLoading() {
        isLoading.value = false
    }

    protected fun showError(result: Result<*>){
        errorResult.value = Event(result)
    }

    /**
    *  Apply loading to flow
    * */
    protected fun<T> Flow<T>.applyLoading(): Flow<T> {
        return this.onStart { showLoading() }
            .catch {
                hideLoading()
            }
            .onCompletion { hideLoading() }
    }
}