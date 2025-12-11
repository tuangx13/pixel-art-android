package com.codefun.pixelart.ui.library

import androidx.lifecycle.viewModelScope
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.data.Repository
import com.codefun.pixelart.model.Category
import com.codefun.pixelart.model.Pack
import com.codefun.pixelart.model.PixelArt
import com.codefun.pixelart.model.PackGroup
import com.codefun.pixelart.model.SettingResponse
import com.codefun.pixelart.utils.LogUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val repository: Repository,
) : BaseViewModel() {

    private val _LibraryFlow = MutableSharedFlow<List<Pack>?>()
    val libraryFlow = _LibraryFlow.asSharedFlow()

    fun getPacks() {
        viewModelScope.launch {
            val response = repository.getPacks()
            if (response.isSuccessful()) {
                _LibraryFlow.emit(response.data!!)
            } else {
                showError(response)
            }
        }
    }



    fun getListPixelArt(): MutableList<PixelArt> {
        return mutableListOf<PixelArt>().apply {
            add(PixelArt(R.drawable.iv_item, "free"))
            add(PixelArt(R.drawable.iv_item2, "ads"))
            add(PixelArt(R.drawable.iv_item, "free"))
            add(PixelArt(R.drawable.iv_item2, "complete"))
            add(PixelArt(R.drawable.iv_item, "ads"))
            add(PixelArt(R.drawable.iv_item2, "free"))
            add(PixelArt(R.drawable.iv_item, "free"))
            add(PixelArt(R.drawable.iv_item2, "complete"))
            add(PixelArt(R.drawable.iv_item, "ads"))
            add(PixelArt(R.drawable.iv_item2, "free"))
            add(PixelArt(R.drawable.iv_item, "complete"))
        }
    }
}
