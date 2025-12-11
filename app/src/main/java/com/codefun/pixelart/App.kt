package com.codefun.pixelart

import android.content.Context
import android.content.res.Resources
import android.os.Bundle
import androidx.annotation.StringRes
import com.akexorcist.localizationactivity.ui.LocalizationApplication
import com.codefun.pixelart.utils.LogUtils
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.ktx.Firebase
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@HiltAndroidApp
class App : LocalizationApplication() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun getDefaultLanguage(context: Context): Locale = Locale.ENGLISH

    override fun onCreate() {
        super.onCreate()
        instance = this
        initFirebaseAnalytics()
    }

    private fun initFirebaseAnalytics() {
        try {
            val bundle = Bundle().apply {
                putString("app_open", "app_open")
            }
            Firebase.analytics.logEvent(FirebaseAnalytics.Event.APP_OPEN, bundle)
        } catch (e: Exception) {
            LogUtils.e("Failed to log Firebase event: ${e.message}")
        }
    }

    override fun onTerminate() {
        super.onTerminate()
        applicationScope.cancel()
    }

    companion object {
        @Volatile
        private var instance: App? = null

        fun getResources(): Resources = getInstance().resources

        fun getString(@StringRes stringRes: Int): String = getInstance().getString(stringRes)

        @JvmStatic
        fun getInstance(): App {
            return instance ?: throw IllegalStateException("Application not initialized")
        }
    }
}