package com.codefun.pixelart.customView.dialog

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.InsetDrawable
import android.view.LayoutInflater
import com.codefun.pixelart.R
import com.codefun.pixelart.customView.GradientStrokeShadowTextView
import com.codefun.pixelart.customView.GradientTextDialog
import com.codefun.pixelart.databinding.DialogCongratulationsBinding
import com.codefun.pixelart.databinding.DialogSuccessBinding
import com.codefun.pixelart.utils.safeOnClick
import com.codefun.pixelart.utils.toPixel

class SuccessCreateDialog (
    private var context: Context,
    private var isCancelAble: Boolean = false,
    private var onCancelClick: (() -> Unit)? = null,
){
    private val alertDialog: android.app.AlertDialog by lazy {
        initAlertDialog()
    }

    private fun initAlertDialog(): android.app.AlertDialog {
        val binding = DialogSuccessBinding.inflate(LayoutInflater.from(context))
        val builder = AlertDialog.Builder(context).setView(binding.root)
        val inset = InsetDrawable(ColorDrawable(Color.TRANSPARENT), 10f.toPixel().toInt())

        return builder.create().apply {
            window?.setBackgroundDrawable(inset)

            binding.run {
                tvDialogSetting.setColorGradient("#FFFFFF","#FDDB18")
                tvDialogSetting.isTextAllCaps(true)
                tvDialogSetting.text = context.getString(R.string.successful)
                tvContent.setColorGradient("#893A26","#893A26")
                tvContent.drawShadow(false)
                tvContent.setTextGravity(GradientTextDialog.TextGravity.CENTER)
                tvContent.text = context.getString(R.string.content_success_dialog)

                ivClose.safeOnClick {
                    dismiss()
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