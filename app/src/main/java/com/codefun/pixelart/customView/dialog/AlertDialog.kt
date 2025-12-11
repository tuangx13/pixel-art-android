package com.codefun.pixelart.customView.dialog

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.InsetDrawable
import android.view.LayoutInflater
import androidx.core.text.HtmlCompat
import androidx.core.view.isVisible
import com.codefun.pixelart.R
import com.codefun.pixelart.databinding.DialogBaseBinding
import com.codefun.pixelart.utils.safeOnClick
import com.codefun.pixelart.utils.toPixel
import androidx.core.graphics.drawable.toDrawable

class AlertDialog(
    private var context: Context,
    private var title: String? = null,
    private var message: String? = null,
    private var positiveText: String? = null,
    private var negativeText: String? = null,
    private var isCancelAble: Boolean = false,
    private var onNegativeClick: (() -> Unit)? = null,
    private var onPositiveClick: (() -> Unit)? = null,
    private var onMessageClick: (() -> Unit)? = null,
) {
    private val alertDialog: AlertDialog by lazy {
        initAlertDialog()
    }

    private fun initAlertDialog(): AlertDialog {
        val binding = DialogBaseBinding.inflate(LayoutInflater.from(context))
        val builder = AlertDialog.Builder(context).setView(binding.root)
        val inset = InsetDrawable(Color.TRANSPARENT.toDrawable(), 10f.toPixel().toInt())

        return builder.create().apply {
            window?.setBackgroundDrawable(inset)

            binding.run {

                tvMessage.run {
                    isVisible = !message.isNullOrBlank()
                    text = HtmlCompat.fromHtml(message.orEmpty(), HtmlCompat.FROM_HTML_MODE_LEGACY)

                    safeOnClick {
                        dismiss()
                        onMessageClick?.invoke()
                    }
                }

                tvTitle.run {
                    isVisible = !title.isNullOrBlank()
                    text = title
                }

                btnPositive.run {
                    text = positiveText ?: context.getString(R.string.confirm)
                    safeOnClick {
                        dismiss()
                        onPositiveClick?.invoke()
                    }
                }

                btnNegative.run {
                    text = negativeText
                    isVisible = !negativeText.isNullOrBlank()
                    safeOnClick {
                        dismiss()
                        onNegativeClick?.invoke()
                    }
                }

                setCancelable(isCancelAble)
                setOnDismissListener { onNegativeClick?.invoke() }
            }
        }
    }

    fun show() {
        if (!alertDialog.isShowing) {
            alertDialog.show()
        }
    }

    fun dismiss() {
        if (alertDialog.isShowing) {
            alertDialog.dismiss()
        }
    }
}