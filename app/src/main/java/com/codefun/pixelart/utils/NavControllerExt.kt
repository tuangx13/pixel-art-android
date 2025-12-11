package com.codefun.pixelart.utils

import android.net.Uri
import android.os.Bundle
import androidx.annotation.IdRes
import androidx.navigation.NavController
import androidx.navigation.NavDirections
import androidx.navigation.NavOptions
import androidx.navigation.Navigator
import com.codefun.pixelart.R


fun NavController.navigateMiniAppScreen(
    directions: NavDirections,
    setExtraOptions: (NavOptions.Builder.() -> Unit)? = null
) {
    val navOptions = NavOptions.Builder().apply {
        setEnterAnim(R.anim.utility_right_in)
        setExitAnim(R.anim.utility_left_out)
        setPopEnterAnim(R.anim.utility_left_in)
        setPopExitAnim(R.anim.utility_right_out)
        setExtraOptions?.invoke(this)
    }.build()
    safeNavigate(directions, navOptions)
}

fun NavController.openMiniApp(uri: Uri, setExtraOptions: (NavOptions.Builder.() -> Unit)? = null) {
    val navOptions = NavOptions.Builder().apply {
        setEnterAnim(R.anim.utility_fade_navigate)
        setPopEnterAnim(R.anim.utility_fade_pop)
        setExtraOptions?.invoke(this)
    }.build()
    safeDeepLinkNavigate(uri, navOptions)
}

/**
 * Jetpack Navigation's deeplink navigate in safety way
 */
fun NavController.safeDeepLinkNavigate(
    uri: Uri,
    navOptions: NavOptions? = getNavOptionAnimation()
) {
    if (graph.hasDeepLink(uri)) {
        navigate(uri, navOptions)
    }
}

fun NavController.safeNavigate(
    @IdRes actionId: Int,
    args: Bundle? = null,
    navOptions: NavOptions? = getNavOptionAnimation()
) {

    currentDestination?.getAction(actionId)?.let {
        navigate(actionId, args, navOptions)
    }
}

fun NavController.safeNavigate(
    navDirections: NavDirections,
    navOptions: NavOptions? = getNavOptionAnimation()
) {
    currentDestination?.getAction(navDirections.actionId)?.let {
        navigate(navDirections, navOptions)
    }
}

fun NavController.safeNavigate(
    navDirections: NavDirections,
    navigatorExtras: Navigator.Extras
) {
    currentDestination?.getAction(navDirections.actionId)?.let {
        navigate(navDirections, navigatorExtras)
    }
}

fun getNavOptionAnimation(): NavOptions {
    return NavOptions.Builder().apply {
        setEnterAnim(R.anim.utility_fade_navigate)
        setPopEnterAnim(R.anim.utility_fade_pop)
    }.build()
}

fun NavController.navigateAndRemoveAllStack(uri: Uri) {
    val navOptions = NavOptions.Builder().apply {
        setPopUpTo(R.id.nav_graph, false)
        setLaunchSingleTop(true)
    }.build()
    safeDeepLinkNavigate(
        uri,
        navOptions
    )
}
