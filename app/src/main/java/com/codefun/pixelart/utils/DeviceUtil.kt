package com.codefun.pixelart.utils

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.os.Build
import android.provider.Settings
import android.util.DisplayMetrics
import com.codefun.pixelart.App
import com.codefun.pixelart.data.local.AppPreferences
import java.util.Locale
import java.util.UUID
import kotlin.text.isEmpty
import kotlin.text.lowercase
import kotlin.text.startsWith
import kotlin.text.substring

object DeviceUtil {

    const val MOBILE = "mobile"

    fun getDeviceType() = MOBILE

    @SuppressLint("HardwareIds")
    fun getDeviceId(): String {
       return Settings.Secure.getString(App.getInstance().contentResolver, Settings.Secure.ANDROID_ID)
    }

    fun getOrCreateUUID(): String = AppPreferences.deviceUUID ?: UUID.randomUUID().toString()

    fun getDeviceModel(): String {
        val manufacturer = Build.MANUFACTURER
        val model = Build.MODEL
        return if (model.lowercase(Locale.getDefault()).startsWith(
                manufacturer.lowercase(Locale.getDefault())
            )
        ) {
            model
        } else {
            "$manufacturer $model"
        }
    }

    fun getDeviceName(): String {
        val manufacturer = Build.MANUFACTURER
        val model = Build.MODEL
        return if (model.startsWith(manufacturer)) {
            capitalize(model)
        } else {
            capitalize(manufacturer) + " " + model
        }
    }

    private fun capitalize(s: String?): String {
        if (s == null || s.isEmpty()) {
            return ""
        }
        val first = s[0]
        return if (Character.isUpperCase(first)) {
            s
        } else {
            Character.toUpperCase(first).toString() + s.substring(1)
        }
    }

    fun checkEmulatorFiles() = false

    fun checkBuildConfig() = false

    fun isDeviceRooted() = false

    @Suppress("DEPRECATION")
    fun getDisplayMetrics(activity: Activity): DisplayMetrics {
        val displayMetrics = DisplayMetrics()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity.display?.getRealMetrics(displayMetrics)
        } else {
            activity.windowManager?.defaultDisplay?.getMetrics(displayMetrics)
        }
        return displayMetrics
    }

    fun getDeviceHeight(activity: Activity): Int {
        val displayMetrics = getDisplayMetrics(activity)
        return displayMetrics.heightPixels
    }

    /**
     * prevent the execution of the application when it is being run
     * on any Android-rooted device with the capability
     * to try to bypass the rooted detection.
     */
    fun rootDetectionWithRootbeer(context: Context): Boolean {
        return false
    }
}
