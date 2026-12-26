package com.example.ads

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.JavascriptInterface
import android.webkit.WebView
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.lang.ref.WeakReference

enum class AdMobBannerMode {
    PREVIEW,
    NATIVE_BRIDGE
}

enum class AdBreakType(val wireName: String, val badgeLabel: String, val headline: String) {
    PRE_ROLL("pre_roll", "Pre-Roll Ad", "Starting Long Video After Ad"),
    MID_ROLL("mid_roll", "Mid-Roll Ad • 10:00", "Mid-Roll Ad Break"),
    POST_ROLL("post_roll", "Post-Roll Ad", "Video Complete • Sponsored Break"),
    SHORTS_FEED("shorts", "Shorts Ad • Every 10 Swipes", "Sponsored Short Break"),
    GENERAL("general", "Interstitial Ad", "Sponsored Ad Break")
}

data class AdOverlayRequest(
    val placement: AdBreakType,
    val adUnitId: String,
    val title: String = placement.headline,
    val subtitle: String = "AdMob Dark Preview Mode • Playback paused until closed",
    val countdownSeconds: Int = CreatorPaisaAdMob.FULLSCREEN_AD_DURATION_SECONDS
)

data class AdMobBannerState(
    val appName: String = CreatorPaisaAdMob.APP_NAME,
    val platform: String = CreatorPaisaAdMob.PLATFORM,
    val appId: String = CreatorPaisaAdMob.APP_ID,
    val bannerAdUnitId: String = CreatorPaisaAdMob.BANNER_AD_UNIT_ID,
    val previewLabel: String = CreatorPaisaAdMob.PREVIEW_LABEL,
    val isVisible: Boolean = true,
    val mode: AdMobBannerMode = AdMobBannerMode.PREVIEW,
    val activeAdUnitId: String? = null,
    val bridgeAvailable: Boolean = false
)

class AdMobController(
    initialState: AdMobBannerState = AdMobBannerState()
) {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<AdMobBannerState> = _state.asStateFlow()

    fun showBanner(
        adUnitId: String = CreatorPaisaAdMob.BANNER_AD_UNIT_ID,
        viaNativeBridge: Boolean = false
    ) {
        val resolvedId = adUnitId.trim().ifBlank { CreatorPaisaAdMob.BANNER_AD_UNIT_ID }
        _state.update { current ->
            current.copy(
                isVisible = true,
                activeAdUnitId = resolvedId,
                bridgeAvailable = current.bridgeAvailable || viaNativeBridge,
                mode = if (viaNativeBridge) AdMobBannerMode.NATIVE_BRIDGE else AdMobBannerMode.PREVIEW
            )
        }
    }

    fun hideBanner() {
        _state.update { it.copy(isVisible = false) }
    }

    fun setNativeBridgeAvailable(available: Boolean) {
        _state.update {
            it.copy(
                bridgeAvailable = available,
                mode = if (available && it.activeAdUnitId != null) {
                    AdMobBannerMode.NATIVE_BRIDGE
                } else {
                    AdMobBannerMode.PREVIEW
                }
            )
        }
    }

    fun resetToPreview() {
        _state.value = AdMobBannerState()
    }
}

class AndroidAdMobBridge(
    private val controller: AdMobController = CreatorPaisaAdMob.controller,
    private val onShowNativeBanner: (String) -> Unit = {},
    private val onHideNativeBanner: () -> Unit = {},
    private val onShowNativeInterstitial: (
        adUnitId: String,
        placement: AdBreakType,
        requestId: String?,
        onCompleted: () -> Unit
    ) -> Unit = { _, _, _, onCompleted -> onCompleted() }
) {
    private var attachedWebViewRef: WeakReference<WebView>? = null

    @JavascriptInterface
    fun showBanner(adUnitId: String?) {
        val resolvedId = adUnitId?.trim().orEmpty().ifBlank { CreatorPaisaAdMob.BANNER_AD_UNIT_ID }
        controller.showBanner(adUnitId = resolvedId, viaNativeBridge = true)
        onShowNativeBanner(resolvedId)
    }

    @JavascriptInterface
    fun hideBanner() {
        controller.hideBanner()
        onHideNativeBanner()
    }

    @JavascriptInterface
    fun showInterstitial(adUnitId: String?) {
        showInterstitial(adUnitId, AdBreakType.GENERAL.wireName, null)
    }

    @JavascriptInterface
    fun showInterstitial(adUnitId: String?, placement: String?, requestId: String?) {
        val breakType = parsePlacement(placement)
        val fallbackUnit = if (breakType == AdBreakType.SHORTS_FEED) {
            CreatorPaisaAdMob.SHORTS_INTERSTITIAL_AD_UNIT_ID
        } else {
            CreatorPaisaAdMob.INTERSTITIAL_AD_UNIT_ID
        }
        val resolvedId = adUnitId?.trim().orEmpty().ifBlank { fallbackUnit }
        dispatchJsAdEvent(
            eventType = "opened",
            requestId = requestId,
            placement = breakType.wireName,
            adUnitId = resolvedId
        )
        onShowNativeInterstitial(resolvedId, breakType, requestId) {
            dispatchJsAdEvent(
                eventType = "completed",
                requestId = requestId,
                placement = breakType.wireName,
                adUnitId = resolvedId
            )
        }
    }

    @JavascriptInterface
    fun showShortsAd(requestId: String?) {
        showInterstitial(
            CreatorPaisaAdMob.SHORTS_INTERSTITIAL_AD_UNIT_ID,
            AdBreakType.SHORTS_FEED.wireName,
            requestId
        )
    }

    @JavascriptInterface
    fun getAppId(): String = CreatorPaisaAdMob.APP_ID

    @JavascriptInterface
    fun getBannerAdUnitId(): String = CreatorPaisaAdMob.BANNER_AD_UNIT_ID

    @JavascriptInterface
    fun getShortsAdUnitId(): String = CreatorPaisaAdMob.SHORTS_INTERSTITIAL_AD_UNIT_ID

    @JavascriptInterface
    fun getConfigJson(): String =
        """{"appName":"${CreatorPaisaAdMob.APP_NAME}","platform":"${CreatorPaisaAdMob.PLATFORM}","appId":"${CreatorPaisaAdMob.APP_ID}","bannerAdUnitId":"${CreatorPaisaAdMob.BANNER_AD_UNIT_ID}","shortsAdUnitId":"${CreatorPaisaAdMob.SHORTS_INTERSTITIAL_AD_UNIT_ID}","midRollIntervalSeconds":${CreatorPaisaAdMob.MID_ROLL_INTERVAL_MS / 1000L},"shortsSwipeInterval":${CreatorPaisaAdMob.SHORTS_SWIPE_AD_INTERVAL},"fullscreenAdDurationSeconds":${CreatorPaisaAdMob.FULLSCREEN_AD_DURATION_SECONDS}}"""

    fun dispatchJsAdEvent(
        eventType: String,
        requestId: String?,
        placement: String,
        adUnitId: String,
        errorMessage: String? = null
    ) {
        if (requestId.isNullOrBlank()) return
        val webView = attachedWebViewRef?.get() ?: return
        val safeEvent = escapeJs(eventType)
        val safeRequestId = escapeJs(requestId)
        val safePlacement = escapeJs(placement)
        val safeUnitId = escapeJs(adUnitId)
        val errorJson = if (errorMessage.isNullOrBlank()) {
            ""
        } else {
            ""","error":"${escapeJs(errorMessage)}""""
        }
        val script =
            """window.CreatorPaisaAdMob&&window.CreatorPaisaAdMob.notifyAdEvent("$safeEvent","$safeRequestId",{"placement":"$safePlacement","adUnitId":"$safeUnitId"$errorJson});"""
        webView.post {
            runCatching { webView.evaluateJavascript(script, null) }
        }
    }

    @SuppressLint("JavascriptInterface")
    fun attachToWebView(webView: WebView) {
        attachedWebViewRef = WeakReference(webView)
        controller.setNativeBridgeAvailable(true)
        webView.addJavascriptInterface(this, BRIDGE_JS_NAME)
    }

    private fun parsePlacement(raw: String?): AdBreakType = when (raw?.trim()?.lowercase()) {
        "pre_roll", "preroll" -> AdBreakType.PRE_ROLL
        "mid_roll", "midroll" -> AdBreakType.MID_ROLL
        "post_roll", "postroll" -> AdBreakType.POST_ROLL
        "shorts", "shorts_feed" -> AdBreakType.SHORTS_FEED
        else -> AdBreakType.GENERAL
    }

    private fun escapeJs(value: String): String = value
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", " ")

    companion object {
        const val BRIDGE_JS_NAME = "AndroidAdMob"
    }
}

object CreatorPaisaAdMob {
    const val APP_NAME = "Creator Paisa"
    const val PLATFORM = "Android"
    const val APP_ID = "ca-app-pub-5121903007168406~6217655940"
    const val BANNER_AD_UNIT_ID = "ca-app-pub-5121903007168406/6026087253"
    const val SHORTS_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-5121903007168406/9876543210"
    const val INLINE_FEED_AD_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"
    const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    const val REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
    const val APP_OPEN_AD_UNIT_ID = "ca-app-pub-3940256099942544/9257395921"
    const val MID_ROLL_INTERVAL_MS = 10L * 60L * 1000L
    const val SHORTS_SWIPE_AD_INTERVAL = 10
    const val FULLSCREEN_AD_DURATION_SECONDS = 30
    const val PREVIEW_LABEL = "AdMob Banner Preview (320x50) • Test/Preview Mode"
    const val JS_ASSET_NAME = "creator_paisa_admob.js"

    val controller: AdMobController = AdMobController()

    fun readControllerScript(context: Context): String = runCatching {
        context.assets.open(JS_ASSET_NAME).bufferedReader().use { it.readText() }
    }.getOrDefault("")
}
