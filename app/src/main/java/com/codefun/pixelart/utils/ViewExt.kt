package com.codefun.pixelart.utils

import android.content.Context
import android.content.ContextWrapper
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.fragment.app.FragmentActivity

fun View.safeOnClick(listener: () -> Unit) {
    setOnClickListener {
        if (debounce()) {
            listener()
        }
    }
}

private fun View.debounce(): Boolean {
    val DELAY_IN_MS: Long = 900
    if (!isClickable) {
        return false
    }
    isClickable = false
    postDelayed({ isClickable = true }, DELAY_IN_MS)
    return true
}

/**
 *  Hide key board
 * */
fun View?.hideKeyboard() {
    val context = this?.context
    context?.let {
        val inputMethodManager =
            it.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(this?.windowToken, 0)
    }
}

/**
 *  Show key board
 * */
fun View?.showKeyBoard() {
    val imm =
        this?.context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0)
}

fun Context.getFragmentActivity(): FragmentActivity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is FragmentActivity) {
            return context
        }
        context = context.baseContext
    }
    return null
}

fun View.visibleExt() {
    this.visibility = View.VISIBLE
}

fun View.invisibleExt() {
    this.visibility = View.INVISIBLE
}

fun View.goneExt() {
    this.visibility = View.GONE
}


