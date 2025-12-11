package com.codefun.pixelart.utils

import android.R.id.message
import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.codefun.pixelart.customView.LuckySpin
import com.codefun.pixelart.customView.LuckyWheelView
import com.codefun.pixelart.customView.dialog.AlertDialog
import com.codefun.pixelart.customView.dialog.DailyDialog
import com.codefun.pixelart.customView.dialog.FailCreateDialog
import com.codefun.pixelart.customView.dialog.SettingDialog
import com.codefun.pixelart.ui.shop.ShopDialog
import com.codefun.pixelart.customView.dialog.SpinDialog
import com.codefun.pixelart.customView.dialog.SpinInfoDialog
import com.codefun.pixelart.customView.dialog.SuccessCreateDialog
import com.codefun.pixelart.model.ConfigResponse
import com.codefun.pixelart.model.ProbabilitiesResponse

fun Context.showAlertDialog(
    title: String? = null,
    message: String? = null,
    positiveText: String? = null,
    negativeText: String? = null,
    isCancelAble: Boolean = false,
    onNegativeClick: (() -> Unit)? = null,
    onPositiveClick: (() -> Unit)? = null,
    onMessageClick: (() -> Unit)? = null,
) {
    AlertDialog(
        context = this,
        title = title,
        message = message,
        positiveText = positiveText,
        negativeText = negativeText,
        isCancelAble = isCancelAble,
        onNegativeClick, onPositiveClick, onMessageClick
    ).show()
}

fun Context.showSettingDialog(
    isCancelAble: Boolean = false,
    onSoundClick: (() -> Unit)? = null,
    onMusicClick: (() -> Unit)? = null,
    onVibrationClick: (() -> Unit)? = null,
    onCancelClick: (() -> Unit)? = null,
    sound: Int? = null,
    music: Int? = null,
    vibration: Int? = null,
) {
    SettingDialog(
        context = this,
        isCancelAble = isCancelAble,
        onSoundClick, onMusicClick, onVibrationClick,onCancelClick,
        sound, music, vibration
    ).show()
}

fun Context.showSpinInfoDialog(
    textAward: String,
    isCancelAble: Boolean = false,
    onCancelClick: (() -> Unit)? = null,
) {
    SpinInfoDialog(
        context = this,
        textAward = textAward,
        isCancelAble = isCancelAble,
        onCancelClick = onCancelClick,
    ).show()
}

fun Context.showDailyDialog(
    isCancelAble: Boolean = false,
    textFinishProcess: String? = null,
    textUnlockProcess: String? = null,
    onClaimClick: (() -> Unit)? = null,
    onCancelClick: (() -> Unit)? = null,
) {
    DailyDialog(
        context = this,
        isCancelAble = isCancelAble,
        textFinishProcess,
        textUnlockProcess,
        onClaimClick,
        onCancelClick
    ).show()
}

fun Context.showSuccessDialog(
    isCancelAble: Boolean = false,
    onCancelClick: (() -> Unit)? = null,
) {
    SuccessCreateDialog(
        context = this,
        isCancelAble = isCancelAble,
        onCancelClick = onCancelClick
    ).show()
}

fun Context.showFailDialog(
    title: String? = null,
    message: String? = null,
    isCancelAble: Boolean = false,
    onCancelClick: (() -> Unit)? = null,
) {
    FailCreateDialog(
        title = title,
        message = message,
        context = this,
        isCancelAble = isCancelAble,
        onCancelClick = onCancelClick
    ).show()
}

fun Context.showSpinDialog(
    isCancelAble: Boolean = false,
    cooldownRemaining: Long = 0L,
    config: ConfigResponse? = null,
    probabilities: ProbabilitiesResponse? = null,
    textFinishProcess: String? = null,
    textUnlockProcess: String? = null,
    onClaimClick: (() -> Unit)? = null,
    onRotateWheel: ((LuckyWheelView) -> Unit)? = null,
    onCancelClick: (() -> Unit)? = null,
    onCompleted: ((String) -> Unit)? = null,
) {
    SpinDialog(
        context = this,
        isCancelAble = isCancelAble,
        cooldownRemaining = cooldownRemaining,
        config = config,
        probabilities = probabilities,
        textFinishProcess,
        textUnlockProcess,
        onClaimClick,
        onRotateWheel,
        onCancelClick,
        onCompleted
    ).show()
}