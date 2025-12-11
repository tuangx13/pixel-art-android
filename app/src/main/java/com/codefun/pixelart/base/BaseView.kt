package com.codefun.pixelart.base

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.view.View
import android.widget.Toast
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.afollestad.materialdialogs.MaterialDialog
import com.codefun.pixelart.R
import com.codefun.pixelart.customView.dialog.ProgressDialog
import com.codefun.pixelart.model.MessageState
import com.codefun.pixelart.ui.MainActivity
import com.codefun.pixelart.utils.MainEvent
import com.codefun.pixelart.utils.MainEventDispatcher
import com.codefun.pixelart.utils.hideKeyboard
import com.codefun.pixelart.utils.showKeyBoard
import com.google.android.material.snackbar.Snackbar
import com.gun0912.tedpermission.PermissionListener
import com.gun0912.tedpermission.normal.TedPermission
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject


interface BaseView {
    private val uiScope: CoroutineScope
        get() = CoroutineScope(Dispatchers.Main + SupervisorJob())

    fun provideRootView(): View?

    fun provideContext(): Context?

    fun provideLoading(): ProgressDialog?

    /**
     *  Receiver data and setup default value
     * */
    fun initData()

    /**
     *  Set up UI of tool bar , recycle view , button etc....
     * */
    fun initView()

    fun initObserver()

    /**
     *  Show loading
     * */
    fun showLoading() {
        provideLoading()?.show()
    }


    /**
     *  Hide loading
     * */
    fun hideLoading() {
        provideLoading()?.dismiss()
    }


    /**
     *  Show message with show type
     * */
    fun showMessage(
        message: String,
        showType: MessageState.ShowType? = MessageState.ShowType.TOAST,
        action: () -> Unit = {}
    ) {
        when (showType) {
            MessageState.ShowType.CUSTOM -> {
                uiScope.launch {
                    MainEventDispatcher.dispatchEvent(MainEvent.ShowToastMessage(message, action))
                }
            }

            MessageState.ShowType.POP_UP -> {
                provideContext()?.let {
                    MaterialDialog(it).show {
                        message(text = message)
                    }.show()
                }
            }

            MessageState.ShowType.SNACK_BAR -> {
                provideRootView()?.let {
                    Snackbar.make(it, message, Snackbar.LENGTH_LONG).show()
                }
            }

            else -> {
                provideContext()?.let {
                    Toast.makeText(it, message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun getMainActivity(): MainActivity? {
        val mainActivity = try {
            (provideContext() as ContextWrapper).baseContext as MainActivity
        } catch (e: Exception) {
            null
        }
        return mainActivity
    }

    /**
     *  Hide key board
     * */
    fun hideKeyboard() {
        provideRootView().hideKeyboard()
    }

    /**
     *  Show key board
     * */
    fun showKeyBoard() {
        provideRootView().showKeyBoard()
    }

    /**
     *  Check and request permission
     * */
    fun requestPermission(
        vararg permissions: String,
        onPermissionGranted: (() -> Unit)? = null,
        onPermissionDenied: (() -> Unit)? = null
    ) {
        val permissionListener: PermissionListener = object : PermissionListener {
            override fun onPermissionGranted() {
                onPermissionGranted?.invoke()
            }

            override fun onPermissionDenied(deniedPermissions: List<String>) {
                onPermissionDenied?.invoke()
            }
        }

        TedPermission.create()
            .setPermissionListener(permissionListener)
            .setDeniedMessage(provideContext()?.getString(R.string.permission_denied))
            .setPermissions(*permissions)
            .check()
    }

    fun deepLinkNavigate(
        deepLink: String,
        webViewTitle: String? = null,
        viewPortHandle: Boolean = false,
        defaultWebViewTitle: String? = null,
        forceOpenExternalHttpLink: Boolean = false,
        linkProperties: JSONObject? = null
    ) {
        provideRootView()?.findViewTreeLifecycleOwner()?.lifecycleScope?.launch {
            MainEventDispatcher.dispatchEvent(
                MainEvent.MainDeepLinkNavigate(
                    deepLink,
                    webViewTitle,
                    viewPortHandle,
                    defaultWebViewTitle,
                    forceOpenExternalHttpLink,
                    linkProperties
                )
            )
        }
    }

    fun copyToClipBoard(text: String) {
        val clipboard =
            provideContext()?.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = ClipData.newPlainText("Copied Text", text)
        clipboard?.setPrimaryClip(clip)
    }
}