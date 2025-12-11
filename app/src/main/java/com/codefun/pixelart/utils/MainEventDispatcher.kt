package com.codefun.pixelart.utils

import android.os.SystemClock
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.json.JSONObject

object MainEventDispatcher {

    private const val DISPATCH_THRESHOLD = 2000L
    private var lastTimeDispatched: Long = 0
    private var lastEvent: MainEvent = MainEvent.Undefined

    private val dispatcher = MutableSharedFlow<MainEvent>()
    val listener = dispatcher.asSharedFlow()

    suspend fun dispatchEvent(event: MainEvent) = dispatcher.emit(event)

    suspend fun dispatchSingleEvent(event: MainEvent) {
        if (event::class == lastEvent::class && SystemClock.elapsedRealtime() - lastTimeDispatched < DISPATCH_THRESHOLD) return
        lastTimeDispatched = SystemClock.elapsedRealtime()
        lastEvent = event
        dispatcher.emit(event)
    }
}

sealed class MainEvent {
    /**
     * Navigate deep link from main, also handle cases when link is not a navigation deeplink
     *
     * @param deeplink the link you want to navigate to
     * @param webViewTitle the label display on appbar when navigate to web view screen
     * @param viewPortHandle option to set the html content fit the webview, also allow to zoom
     * @param defaultWebViewTitle Default webview title in case both page title and webViewTitle is empty
     * @param forceOpenExternalHttpLink Force open the http link in external browser
     */
    class MainDeepLinkNavigate(
        val deeplink: String,
        val webViewTitle: String? = null,
        val viewPortHandle: Boolean = false,
        val defaultWebViewTitle: String? = null,
        val forceOpenExternalHttpLink: Boolean = false,
        val linkProperties: JSONObject? = null
    ) : MainEvent()

    class ShowSuccessToast(
        val msg: String,
        val action: () -> Unit = {}
    ) : MainEvent()

    /**
     * Pop all destinations in stack, navigate to home screen and reload bottom bar
     * Using for initialized after login only
     */

    object InitOnboardScreen : MainEvent()
    object InitLanguageScreen : MainEvent()

    object InitLibraryScreen : MainEvent()


    object Logout : MainEvent()

    object ShowConnectionError : MainEvent()

    object Undefined : MainEvent()

    class UpdateUserCoin(
        val coins : Int
    ) : MainEvent()

    class ShowToastMessage(
        val message: String = EMPTY_STRING,
        val action: () -> Unit = {}
    ) : MainEvent()
}
