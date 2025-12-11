package com.codefun.pixelart.customView.dialog

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.InsetDrawable
import android.view.LayoutInflater
import com.codefun.pixelart.R
import com.codefun.pixelart.customView.GradientStrokeShadowTextView
import com.codefun.pixelart.databinding.DialogDailyBinding
import com.codefun.pixelart.databinding.DialogSettingBinding
import com.codefun.pixelart.utils.safeOnClick
import com.codefun.pixelart.utils.toPixel
import com.gun0912.tedpermission.provider.TedPermissionProvider.context
import androidx.core.graphics.drawable.toDrawable

class DailyDialog (
    private var context: Context,
    private var isCancelAble: Boolean = false,
    private var textFinishProcess: String? = null,
    private var textUnlockProcess: String? = null,
    private var onClaimClick: (() -> Unit)? = null,
    private var onCancelClick: (() -> Unit)? = null,
){
    private val alertDialog: AlertDialog by lazy {
        initAlertDialog()
    }

    private fun initAlertDialog(): AlertDialog {
        val binding = DialogDailyBinding.inflate(LayoutInflater.from(context))
        val builder = AlertDialog.Builder(context).setView(binding.root)
        val inset = InsetDrawable(Color.TRANSPARENT.toDrawable(), 10f.toPixel().toInt())

        return builder.create().apply {
            window?.setBackgroundDrawable(inset)

            binding.run {
                tvDialogSetting.setColorGradient("#FEE3B1","#FEE3B1")
                tvDialogSetting.isTextAllCaps(true)
                tvDialogSetting.text = context.getString(R.string.daily_quest)
                tvDailyLogin.setColorGradient("#FFFFFF","#FFFFFF")
                tvDailyLogin.drawShadow(false)
                tvDailyLogin.text = context.getString(R.string.daily_login)
                tvFinish.setColorGradient("#FFFFFF","#FFFFFF")
                tvFinish.drawShadow(false)
                tvFinish.text = context.getString(R.string.finish_3_pictures)
                tvUnlock.setColorGradient("#FFFFFF","#FFFFFF")
                tvUnlock.drawShadow(false)
                tvUnlock.text = context.getString(R.string.unlock_2_pictures)
                tvClaim.setColorGradient("#FFFFFF","#FFFFFF")
                tvClaim.drawShadow(false)
                tvClaim.isTextAllCaps(true)
                tvClaim.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)
                tvClaim.text = context.getString(R.string.claim)
                tvProcessFinish.setColorGradient("#F72501","#F72501")
                tvProcessFinish.drawStroke(false)
                tvProcessFinish.drawShadow(false)
                tvProcessFinish.text = "2/3"
                tvProcessUnlock.setColorGradient("#F72501","#F72501")
                tvProcessUnlock.drawStroke(false)
                tvProcessUnlock.drawShadow(false)
                tvProcessUnlock.text = "2/3"

                tvClaim.safeOnClick {
                    dismiss()
                    onClaimClick?.invoke()
                }

                ivClose.safeOnClick {
                    dismiss()
                    onCancelClick?.invoke()
                }

/*                binding.tvProcessFinish.text = textFinishProcess
                binding.tvProcessUnlock.text = textUnlockProcess*/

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