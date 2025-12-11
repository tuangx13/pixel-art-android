package com.codefun.pixelart.customView.dialog

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.InsetDrawable
import android.view.LayoutInflater
import com.codefun.pixelart.R
import com.codefun.pixelart.databinding.DialogSettingBinding
import com.codefun.pixelart.utils.safeOnClick
import com.codefun.pixelart.utils.toPixel

class SettingDialog(
    private var context: Context,
    private var isCancelAble: Boolean = false,
    private var onSoundClick: (() -> Unit)? = null,
    private var onMusicClick: (() -> Unit)? = null,
    private var onVibrationClick: (() -> Unit)? = null,
    private var onCancelClick: (() -> Unit)? = null,
    private var sound: Int? = null,
    private var music: Int? = null,
    private var vibration: Int? = null,
) {
    private val alertDialog: android.app.AlertDialog by lazy {
        initAlertDialog()
    }

    private fun initAlertDialog(): android.app.AlertDialog {
        val binding = DialogSettingBinding.inflate(LayoutInflater.from(context))
        val builder = AlertDialog.Builder(context).setView(binding.root)
        val inset = InsetDrawable(ColorDrawable(Color.TRANSPARENT), 10f.toPixel().toInt())

        return builder.create().apply {
            window?.setBackgroundDrawable(inset)

            binding.run {
                tvDialogSetting.setColorGradient("#FEE3B1","#FEE3B1")
                tvDialogSetting.isTextAllCaps(true)
                tvSound.setColorGradient("#FFFFFF","#FFFFFF")
                tvSound.drawShadow(false)
                tvMusic.setColorGradient("#FFFFFF","#FFFFFF")
                tvMusic.drawShadow(false)
                tvVibration.setColorGradient("#FFFFFF","#FFFFFF")
                tvVibration.drawShadow(false)
                tvDialogSetting.text = context.getString(R.string.setting)
                tvSound.text = context.getString(R.string.sound)
                tvMusic.text = context.getString(R.string.music)
                tvVibration.text = context.getString(R.string.vibration)

                if (sound == 1) {
                    switchSound.isChecked = true
                } else {
                    switchSound.isChecked = false
                }

                if (music == 1) {
                    switchMusic.isChecked = true
                } else {
                    switchMusic.isChecked = false
                }

                if (vibration == 1) {
                    switchVibration.isChecked = true
                } else {
                    switchVibration.isChecked = false
                }

                switchSound.safeOnClick {
                    onSoundClick?.invoke()
                    dismiss()
                }

                switchMusic.safeOnClick {
                    onMusicClick?.invoke()
                    dismiss()
                }

                switchVibration.safeOnClick {
                    onVibrationClick?.invoke()
                    dismiss()
                }

                ivClose.safeOnClick {
                    onCancelClick?.invoke()
                    dismiss()
                }

                setCancelable(isCancelAble)
                setOnDismissListener { onCancelClick?.invoke() }
            }
        }
    }

    fun show() {
        if (!alertDialog.isShowing) {
            alertDialog.show()
            alertDialog.window?.decorView?.systemUiVisibility =
                (android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
                        or android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        }
    }

    fun dismiss() {
        if (alertDialog.isShowing) {
            alertDialog.dismiss()
        }
    }
}