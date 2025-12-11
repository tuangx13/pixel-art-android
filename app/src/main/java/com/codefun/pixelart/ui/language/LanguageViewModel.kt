package com.codefun.pixelart.ui.language

import androidx.lifecycle.viewModelScope
import com.codefun.pixelart.R
import com.codefun.pixelart.base.BaseViewModel
import com.codefun.pixelart.data.Repository
import com.codefun.pixelart.model.Language
import com.codefun.pixelart.model.StartRequest
import com.codefun.pixelart.model.StartResponse
import com.codefun.pixelart.utils.LogUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LanguageViewModel @Inject constructor(
    private val repository: Repository,
) : BaseViewModel() {
    fun getListLanguage(): MutableList<Language> {
        return mutableListOf<Language>().apply {
            add(Language(content = getString(R.string.language_vietnamese), isSelected = false, value = "vi", flags = R.drawable.flag_vi))
            add(Language(content = getString(R.string.language_english), isSelected = false, value = "en", flags = R.drawable.flag_en))
            add(Language(content = getString(R.string.language_chinese_simplified), isSelected = false, value = "zhc", flags = R.drawable.flag_cn))
            add(Language(content = getString(R.string.language_portuguese_portugal), isSelected = false, value = "ptp", flags = R.drawable.flag_pt))
            add(Language(content = getString(R.string.language_chinese_traditional), isSelected = false, value = "zht", flags = R.drawable.flag_tw))
            add(Language(content = getString(R.string.language_hindi), isSelected = false, value = "hi", flags = R.drawable.flag_hi))
            add(Language(content = getString(R.string.language_spanish), isSelected = false, value = "es", flags = R.drawable.flag_es))
            add(Language(content = getString(R.string.language_portuguese_brazil), isSelected = false, value = "ptb", flags = R.drawable.flag_br))
            add(Language(content = getString(R.string.language_arabic), isSelected = false, value = "ar", flags = R.drawable.flag_ar))
            add(Language(content = getString(R.string.language_bengali), isSelected = false, value = "bn", flags = R.drawable.flag_bd))
            add(Language(content = getString(R.string.language_russian), isSelected = false, value = "ru", flags = R.drawable.flag_rs))
            add(Language(content = getString(R.string.language_urdu), isSelected = false, value = "ur", flags = R.drawable.flag_pk))
            add(Language(content = getString(R.string.language_turkish), isSelected = false, value = "tr", flags = R.drawable.flag_tr))
            add(Language(content = getString(R.string.language_indonesian), isSelected = false, value = "id", flags = R.drawable.flag_id))
            add(Language(content = getString(R.string.language_malay), isSelected = false, value = "ms", flags = R.drawable.flag_my))
            add(Language(content = getString(R.string.language_filipino), isSelected = false, value = "fil", flags = R.drawable.flag_ph))
            add(Language(content = getString(R.string.language_dutch), isSelected = false, value = "nl", flags = R.drawable.flag_nl))
            add(Language(content = getString(R.string.language_german), isSelected = false, value = "de", flags = R.drawable.flag_de))
            add(Language(content = getString(R.string.language_korean), isSelected = false, value = "ko", flags = R.drawable.flag_kr))
            add(Language(content = getString(R.string.language_thai), isSelected = false, value = "th", flags = R.drawable.flag_th))
            add(Language(content = getString(R.string.language_french), isSelected = false, value = "fr", flags = R.drawable.flag_fr))
            add(Language(content = getString(R.string.language_japanese), isSelected = false, value = "ja", flags = R.drawable.flag_jp))
        }
    }

    private val _getStartedFlow = MutableSharedFlow<StartResponse?>()
    val getStartedFlow = _getStartedFlow.asSharedFlow()

    fun getStarted(deviceId: String, lang: String) {
        LogUtils.e("====> GetStarted")
        showLoading()
        viewModelScope.launch {
            val response = repository.getStarted(
                StartRequest(deviceId, lang)
            )

            LogUtils.e("====> response $response - isSuccessful ${response.isSuccessful()}")

            if (response.isSuccessful()) {
                _getStartedFlow.emit(response.data)
            } else {
                showError(response)
            }
            hideLoading()
        }
    }
}