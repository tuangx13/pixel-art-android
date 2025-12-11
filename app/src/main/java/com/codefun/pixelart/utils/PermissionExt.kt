package com.codefun.pixelart.utils

import com.codefun.pixelart.R
import com.gun0912.tedpermission.PermissionListener
import com.gun0912.tedpermission.normal.TedPermission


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
        .setDeniedMessage(getStringExt(R.string.permission_denied))
        .setPermissions(*permissions)
        .check()
}