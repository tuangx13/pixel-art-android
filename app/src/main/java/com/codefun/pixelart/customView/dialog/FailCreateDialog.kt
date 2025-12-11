package com.codefun.pixelart.customView.dialog

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import com.codefun.pixelart.R
import com.codefun.pixelart.customView.GradientTextDialog
import com.codefun.pixelart.databinding.DialogFailBinding
import com.codefun.pixelart.utils.safeOnClick
import com.codefun.pixelart.utils.toPixel
import androidx.core.graphics.drawable.toDrawable
import com.codefun.pixelart.customView.GradientStrokeShadowTextView

class FailCreateDialog(
    private var title: String? = null,
    private var message: String? = null,
    private var context: Context,
    private var isCancelAble: Boolean = false,
    private var onCancelClick: (() -> Unit)? = null,
) {
    private val alertDialog: AlertDialog by lazy {
        initAlertDialog()
    }

    private fun initAlertDialog(): AlertDialog {
        val binding = DialogFailBinding.inflate(LayoutInflater.from(context))
        val builder = AlertDialog.Builder(context).setView(binding.root)

        return builder.create().apply {
            // Set background trong suốt
            window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

            // Set layout params để dialog wrap_content
            window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

            binding.run {
                tvTitle.setColorGradient("#FFB5B2", "#EC1F21")
                tvTitle.drawShadow(false)
                tvTitle.isEllipsize(true,5)
                tvTitle.text = title ?: context.getString(R.string.title_fail_dialog)
                tvTitle.setTextGravity(GradientStrokeShadowTextView.TextGravity.CENTER)

                tvContent.setColorGradient("#893A26", "#893A26")
                tvContent.drawShadow(false)
                tvContent.setTextGravity(GradientTextDialog.TextGravity.CENTER)
                tvContent.text = message ?: context.getString(R.string.content_fail_dialog)

                ivClose.safeOnClick {
                    dismiss()
                    onCancelClick?.invoke()
                }
            }

            setCancelable(isCancelAble)
            setOnDismissListener { onCancelClick?.invoke() }
        }
    }

    fun show() {
        if (!alertDialog.isShowing) {
            alertDialog.show()

            // Set layout lại sau khi show (quan trọng!)
            alertDialog.window?.apply {
                setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

                // Set system UI flags
                decorView.systemUiVisibility = (
                        android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                or android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
                                or android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        )
            }
        }
    }

    fun dismiss() {
        if (alertDialog.isShowing) {
            alertDialog.dismiss()
        }
    }
}