package com.codefun.pixelart.ui.home

import androidx.lifecycle.viewModelScope
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.data.Repository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: Repository,
) : BaseViewModel() {


}
