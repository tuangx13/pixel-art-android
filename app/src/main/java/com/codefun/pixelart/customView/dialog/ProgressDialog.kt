package com.codefun.pixelart.customView.dialog

import android.animation.ValueAnimator
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import com.codefun.pixelart.databinding.DialogProgressSampleBinding
import androidx.core.graphics.drawable.toDrawable

class ProgressDialog @JvmOverloads constructor(
    private val context: Context,
    private var isCancelable: Boolean = false
) {

    private var binding: DialogProgressSampleBinding? = null
    private var progressDialog: AlertDialog? = null
    private var isShowing = false

    init {
        setupDialog()
    }

    private fun setupDialog() {
        binding = DialogProgressSampleBinding.inflate(LayoutInflater.from(context))
        val builder = AlertDialog.Builder(context).setView(binding?.root)

        progressDialog = builder.create().apply {
            setCancelable(isCancelable)
            window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        }
    }

    fun show() {
        if (progressDialog?.isShowing == true) return
        progressDialog?.show()
        startAnimation()
        isShowing = true
    }

    fun dismiss() {
        binding?.ltLoadingAnimation?.clearAnimation()
        if (progressDialog?.isShowing == true) {
            progressDialog?.dismiss()
        }
        isShowing = false
    }

    fun setupCancelable(cancelable: Boolean) {
        isCancelable = cancelable
        progressDialog?.setCancelable(cancelable)
    }

    fun release() {
        dismiss()
        progressDialog?.setOnDismissListener(null)
        progressDialog = null
        binding = null
    }

    private fun startAnimation() {
        val scale = ScaleAnimation(
            1f, 0.9f, 1f, 0.9f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 1000
            repeatCount = Animation.INFINITE
            repeatMode = ValueAnimator.REVERSE
        }
        binding?.ltLoadingAnimation?.startAnimation(scale)
    }
}
