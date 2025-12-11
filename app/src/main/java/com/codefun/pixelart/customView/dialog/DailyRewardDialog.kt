package com.codefun.pixelart.customView.dialog

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.InsetDrawable
import android.view.LayoutInflater
import com.codefun.pixelart.R
import com.codefun.pixelart.databinding.DialogCongratulationsBinding
import com.codefun.pixelart.databinding.DialogDailyRewardBinding
import com.codefun.pixelart.utils.safeOnClick
import com.codefun.pixelart.utils.toPixel

class DailyRewardDialog (
    private var context: Context,
    private var isCancelAble: Boolean = false,
    private var onClaimClick: (() -> Unit)? = null,
    private var onClaimDoubleClick: (() -> Unit)? = null,
    private var onCancelClick: (() -> Unit)? = null,
){
    private val alertDialog: android.app.AlertDialog by lazy {
        initAlertDialog()
    }

    private fun initAlertDialog(): android.app.AlertDialog {
        val binding = DialogDailyRewardBinding.inflate(LayoutInflater.from(context))
        val builder = AlertDialog.Builder(context).setView(binding.root)
        val inset = InsetDrawable(ColorDrawable(Color.TRANSPARENT), 10f.toPixel().toInt())

        return builder.create().apply {
            window?.setBackgroundDrawable(inset)

            binding.run {
                tvDialogSetting.setColorGradient("#FFFFFF","#FDDB18")
                tvDialogSetting.isTextAllCaps(true)
                tvDialogSetting.text = context.getString(R.string.daily_reward)
                tvClaim.setColorGradient("#FFFFFF","#FFFFFF")
                tvClaim.isTextAllCaps(true)
                tvClaim.text = context.getString(R.string.claim)
                tvDailyLogin.setColorGradient("#FFFFFF","#FFFFFF")
                tvDailyLogin.drawShadow(false)
                tvDailyLogin.drawStroke(false)
                tvDailyLogin.text = "89"
                tvClaimX2.setColorGradient("#FFFFFF","#FFFFFF")
                tvClaimX2.isTextAllCaps(true)
                tvClaimX2.drawShadow(false)
                tvClaimX2.drawStroke(false)
                tvClaimX2.text = context.getString(R.string.claim_x2)

                ivClose.safeOnClick {
                    onCancelClick?.invoke()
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