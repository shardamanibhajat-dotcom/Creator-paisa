package com.example.ads

import android.app.Activity
import android.content.Context
import android.os.Build
import com.example.R
import com.example.data.local.SubscriptionManager
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AdMobPlacementType {
    BOTTOM_BANNER,
    INLINE_FEED,
    INTERSTITIAL,
    SHORTS_INTERSTITIAL,
    REWARDED,
    APP_OPEN
}

data class AdMobMonetizationState(
    val appId: String = CreatorPaisaAdMob.APP_ID,
    val bottomBannerUnitId: String = CreatorPaisaAdMob.BANNER_AD_UNIT_ID,
    val inlineFeedUnitId: String = CreatorPaisaAdMob.INLINE_FEED_AD_UNIT_ID,
    val interstitialUnitId: String = CreatorPaisaAdMob.INTERSTITIAL_AD_UNIT_ID,
    val shortsInterstitialUnitId: String = CreatorPaisaAdMob.SHORTS_INTERSTITIAL_AD_UNIT_ID,
    val rewardedUnitId: String = CreatorPaisaAdMob.REWARDED_AD_UNIT_ID,
    val appOpenUnitId: String = CreatorPaisaAdMob.APP_OPEN_AD_UNIT_ID,
    val isSdkInitialized: Boolean = false,
    val isInitializing: Boolean = false,
    val sdkStatusMessage: String = "AdMob SDK pending initialization",
    val bottomBannerLoaded: Boolean = false,
    val inlineFeedLoaded: Boolean = false,
    val interstitialReady: Boolean = false,
    val shortsInterstitialReady: Boolean = false,
    val rewardedReady: Boolean = false,
    val appOpenReady: Boolean = false,
    val totalImpressions: Int = 0,
    val rewardedBoostsEarned: Int = 0,
    val videoAdsServed: Int = 0,
    val shortsAdsServed: Int = 0
)

object AdMobMonetizationManager {
    private const val INTERSTITIAL_COOLDOWN_MS = 90_000L
    private const val APP_OPEN_EXPIRY_MS = 4L * 60L * 60L * 1000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(AdMobMonetizationState())
    val state: StateFlow<AdMobMonetizationState> = _state.asStateFlow()

    @Volatile
    private var interstitialAd: InterstitialAd? = null

    @Volatile
    private var isLoadingInterstitial = false

    @Volatile
    private var shortsInterstitialAd: InterstitialAd? = null

    @Volatile
    private var isLoadingShortsInterstitial = false

    @Volatile
    private var lastInterstitialShownAtMs = 0L

    @Volatile
    private var rewardedAd: RewardedAd? = null

    @Volatile
    private var isLoadingRewarded = false

    @Volatile
    private var appOpenAd: AppOpenAd? = null

    @Volatile
    private var isLoadingAppOpen = false

    @Volatile
    private var appOpenLoadedAtMs = 0L

    @Volatile
    private var isShowingFullscreenAd = false

    fun isRobolectricRuntime(): Boolean =
        Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

    fun resolveAdUnitId(context: Context, placement: AdMobPlacementType): String {
        val resId = when (placement) {
            AdMobPlacementType.BOTTOM_BANNER -> R.string.admob_banner_ad_unit_id
            AdMobPlacementType.INLINE_FEED -> R.string.admob_inline_banner_ad_unit_id
            AdMobPlacementType.INTERSTITIAL -> R.string.admob_interstitial_ad_unit_id
            AdMobPlacementType.SHORTS_INTERSTITIAL -> R.string.admob_shorts_interstitial_ad_unit_id
            AdMobPlacementType.REWARDED -> R.string.admob_rewarded_ad_unit_id
            AdMobPlacementType.APP_OPEN -> R.string.admob_app_open_ad_unit_id
        }
        return runCatching { context.getString(resId).trim() }
            .getOrDefault("")
            .ifBlank {
                when (placement) {
                    AdMobPlacementType.BOTTOM_BANNER -> CreatorPaisaAdMob.BANNER_AD_UNIT_ID
                    AdMobPlacementType.INLINE_FEED -> CreatorPaisaAdMob.INLINE_FEED_AD_UNIT_ID
                    AdMobPlacementType.INTERSTITIAL -> CreatorPaisaAdMob.INTERSTITIAL_AD_UNIT_ID
                    AdMobPlacementType.SHORTS_INTERSTITIAL -> CreatorPaisaAdMob.SHORTS_INTERSTITIAL_AD_UNIT_ID
                    AdMobPlacementType.REWARDED -> CreatorPaisaAdMob.REWARDED_AD_UNIT_ID
                    AdMobPlacementType.APP_OPEN -> CreatorPaisaAdMob.APP_OPEN_AD_UNIT_ID
                }
            }
    }

    fun initialize(context: Context) {
        val appContext = context.applicationContext
        val current = _state.value
        if (current.isSdkInitialized || current.isInitializing) return

        val resolvedBottom = resolveAdUnitId(appContext, AdMobPlacementType.BOTTOM_BANNER)
        val resolvedInline = resolveAdUnitId(appContext, AdMobPlacementType.INLINE_FEED)
        val resolvedInterstitial = resolveAdUnitId(appContext, AdMobPlacementType.INTERSTITIAL)
        val resolvedShortsInterstitial = resolveAdUnitId(appContext, AdMobPlacementType.SHORTS_INTERSTITIAL)
        val resolvedRewarded = resolveAdUnitId(appContext, AdMobPlacementType.REWARDED)
        val resolvedAppOpen = resolveAdUnitId(appContext, AdMobPlacementType.APP_OPEN)

        _state.update {
            it.copy(
                bottomBannerUnitId = resolvedBottom,
                inlineFeedUnitId = resolvedInline,
                interstitialUnitId = resolvedInterstitial,
                shortsInterstitialUnitId = resolvedShortsInterstitial,
                rewardedUnitId = resolvedRewarded,
                appOpenUnitId = resolvedAppOpen,
                isInitializing = true,
                sdkStatusMessage = "Initializing Google Mobile Ads SDK..."
            )
        }

        if (isRobolectricRuntime()) {
            _state.update {
                it.copy(
                    isInitializing = false,
                    isSdkInitialized = true,
                    sdkStatusMessage = "AdMob SDK configured (Test/Preview Mode)"
                )
            }
            return
        }

        scope.launch {
            runCatching {
                MobileAds.initialize(appContext) {
                    _state.update { state ->
                        state.copy(
                            isInitializing = false,
                            isSdkInitialized = true,
                            sdkStatusMessage = "Google Mobile Ads SDK Ready"
                        )
                    }
                    scope.launch(Dispatchers.Main) {
                        preloadAll(appContext)
                    }
                }
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isInitializing = false,
                        isSdkInitialized = false,
                        sdkStatusMessage = "Preview fallback (${err.message ?: "SDK unavailable"})"
                    )
                }
            }
        }
    }

    fun preloadAll(context: Context) {
        if (isRobolectricRuntime()) return
        val appContext = context.applicationContext
        preloadInterstitial(appContext)
        preloadShortsInterstitial(appContext)
        preloadRewarded(appContext)
        preloadAppOpen(appContext)
    }

    fun preloadInterstitial(context: Context) {
        if (isRobolectricRuntime() || isLoadingInterstitial || interstitialAd != null) return
        val appContext = context.applicationContext
        val unitId = resolveAdUnitId(appContext, AdMobPlacementType.INTERSTITIAL)
        isLoadingInterstitial = true
        runCatching {
            InterstitialAd.load(
                appContext,
                unitId,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        isLoadingInterstitial = false
                        interstitialAd = ad
                        _state.update { it.copy(interstitialReady = true) }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingInterstitial = false
                        interstitialAd = null
                        _state.update { it.copy(interstitialReady = false) }
                    }
                }
            )
        }.onFailure {
            isLoadingInterstitial = false
            interstitialAd = null
            _state.update { it.copy(interstitialReady = false) }
        }
    }

    fun preloadShortsInterstitial(context: Context) {
        if (isRobolectricRuntime() || isLoadingShortsInterstitial || shortsInterstitialAd != null) return
        val appContext = context.applicationContext
        val unitId = resolveAdUnitId(appContext, AdMobPlacementType.SHORTS_INTERSTITIAL)
        isLoadingShortsInterstitial = true
        runCatching {
            InterstitialAd.load(
                appContext,
                unitId,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        isLoadingShortsInterstitial = false
                        shortsInterstitialAd = ad
                        _state.update { it.copy(shortsInterstitialReady = true) }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingShortsInterstitial = false
                        shortsInterstitialAd = null
                        _state.update { it.copy(shortsInterstitialReady = false) }
                    }
                }
            )
        }.onFailure {
            isLoadingShortsInterstitial = false
            shortsInterstitialAd = null
            _state.update { it.copy(shortsInterstitialReady = false) }
        }
    }

    fun showAdBreak(
        activity: Activity?,
        placement: AdBreakType,
        adUnitId: String? = null,
        onAdOpened: () -> Unit = {},
        onAdClosed: () -> Unit = {},
        onFallbackToMockOverlay: (AdOverlayRequest) -> Unit
    ) {
        if (SubscriptionManager.isAdFreeNow()) {
            onAdClosed()
            return
        }
        val resolvedUnitId = adUnitId?.trim()?.takeIf { it.isNotBlank() } ?: when (placement) {
            AdBreakType.SHORTS_FEED -> _state.value.shortsInterstitialUnitId
            else -> _state.value.interstitialUnitId
        }

        if (isShowingFullscreenAd) {
            onAdClosed()
            return
        }

        val nativeAd = if (placement == AdBreakType.SHORTS_FEED) {
            shortsInterstitialAd
        } else {
            interstitialAd
        }

        onAdOpened()

        if (!isRobolectricRuntime() && activity != null && !activity.isFinishing && nativeAd != null) {
            isShowingFullscreenAd = true
            nativeAd.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdShowedFullScreenContent() {
                    recordBreakImpression(placement)
                }

                override fun onAdDismissedFullScreenContent() {
                    isShowingFullscreenAd = false
                    clearAndPreload(activity.applicationContext, placement)
                    onAdClosed()
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    isShowingFullscreenAd = false
                    clearAndPreload(activity.applicationContext, placement)
                    onFallbackToMockOverlay(
                        AdOverlayRequest(
                            placement = placement,
                            adUnitId = resolvedUnitId
                        )
                    )
                }
            }
            nativeAd.show(activity)
            return
        }

        // Preload for next break on real devices while presenting safe dark-themed preview overlay now
        if (!isRobolectricRuntime() && activity != null) {
            if (placement == AdBreakType.SHORTS_FEED) {
                preloadShortsInterstitial(activity.applicationContext)
            } else {
                preloadInterstitial(activity.applicationContext)
            }
        }
        recordBreakImpression(placement)
        onFallbackToMockOverlay(
            AdOverlayRequest(
                placement = placement,
                adUnitId = resolvedUnitId
            )
        )
    }

    private fun recordBreakImpression(placement: AdBreakType) {
        _state.update { state ->
            when (placement) {
                AdBreakType.SHORTS_FEED -> state.copy(
                    totalImpressions = state.totalImpressions + 1,
                    shortsAdsServed = state.shortsAdsServed + 1
                )
                AdBreakType.PRE_ROLL, AdBreakType.MID_ROLL, AdBreakType.POST_ROLL -> state.copy(
                    totalImpressions = state.totalImpressions + 1,
                    videoAdsServed = state.videoAdsServed + 1
                )
                AdBreakType.GENERAL -> state.copy(totalImpressions = state.totalImpressions + 1)
            }
        }
    }

    private fun clearAndPreload(appContext: Context, placement: AdBreakType) {
        if (placement == AdBreakType.SHORTS_FEED) {
            shortsInterstitialAd = null
            _state.update { it.copy(shortsInterstitialReady = false) }
            preloadShortsInterstitial(appContext)
        } else {
            interstitialAd = null
            _state.update { it.copy(interstitialReady = false) }
            preloadInterstitial(appContext)
        }
    }

    fun showInterstitialIfReady(
        activity: Activity?,
        forceBypassCooldown: Boolean = false,
        onFinished: () -> Unit = {}
    ): Boolean {
        if (SubscriptionManager.isAdFreeNow()) {
            onFinished()
            return false
        }
        val ad = interstitialAd
        if (activity == null || activity.isFinishing || ad == null || isShowingFullscreenAd) {
            onFinished()
            return false
        }
        val now = System.currentTimeMillis()
        if (!forceBypassCooldown && now - lastInterstitialShownAtMs < INTERSTITIAL_COOLDOWN_MS) {
            onFinished()
            return false
        }

        isShowingFullscreenAd = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastInterstitialShownAtMs = System.currentTimeMillis()
                _state.update { it.copy(totalImpressions = it.totalImpressions + 1) }
            }

            override fun onAdDismissedFullScreenContent() {
                isShowingFullscreenAd = false
                interstitialAd = null
                _state.update { it.copy(interstitialReady = false) }
                preloadInterstitial(activity.applicationContext)
                onFinished()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowingFullscreenAd = false
                interstitialAd = null
                _state.update { it.copy(interstitialReady = false) }
                preloadInterstitial(activity.applicationContext)
                onFinished()
            }
        }
        ad.show(activity)
        return true
    }

    fun preloadRewarded(context: Context) {
        if (isRobolectricRuntime() || isLoadingRewarded || rewardedAd != null) return
        val appContext = context.applicationContext
        val unitId = resolveAdUnitId(appContext, AdMobPlacementType.REWARDED)
        isLoadingRewarded = true
        runCatching {
            RewardedAd.load(
                appContext,
                unitId,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        isLoadingRewarded = false
                        rewardedAd = ad
                        _state.update { it.copy(rewardedReady = true) }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingRewarded = false
                        rewardedAd = null
                        _state.update { it.copy(rewardedReady = false) }
                    }
                }
            )
        }.onFailure {
            isLoadingRewarded = false
            rewardedAd = null
            _state.update { it.copy(rewardedReady = false) }
        }
    }

    fun showRewardedAd(
        activity: Activity?,
        onRewardEarned: (amount: Int, type: String) -> Unit,
        onUnavailable: () -> Unit = {}
    ): Boolean {
        val ad = rewardedAd
        if (activity == null || activity.isFinishing || ad == null || isShowingFullscreenAd) {
            if (activity != null && !isRobolectricRuntime()) {
                preloadRewarded(activity.applicationContext)
            }
            onUnavailable()
            return false
        }

        isShowingFullscreenAd = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                _state.update { it.copy(totalImpressions = it.totalImpressions + 1) }
            }

            override fun onAdDismissedFullScreenContent() {
                isShowingFullscreenAd = false
                rewardedAd = null
                _state.update { it.copy(rewardedReady = false) }
                preloadRewarded(activity.applicationContext)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowingFullscreenAd = false
                rewardedAd = null
                _state.update { it.copy(rewardedReady = false) }
                preloadRewarded(activity.applicationContext)
                onUnavailable()
            }
        }
        ad.show(activity) { rewardItem ->
            _state.update { it.copy(rewardedBoostsEarned = it.rewardedBoostsEarned + 1) }
            onRewardEarned(rewardItem.amount, rewardItem.type)
        }
        return true
    }

    fun preloadAppOpen(context: Context) {
        if (isRobolectricRuntime() || isLoadingAppOpen || isAppOpenAvailable()) return
        val appContext = context.applicationContext
        val unitId = resolveAdUnitId(appContext, AdMobPlacementType.APP_OPEN)
        isLoadingAppOpen = true
        runCatching {
            AppOpenAd.load(
                appContext,
                unitId,
                AdRequest.Builder().build(),
                object : AppOpenAd.AppOpenAdLoadCallback() {
                    override fun onAdLoaded(ad: AppOpenAd) {
                        isLoadingAppOpen = false
                        appOpenAd = ad
                        appOpenLoadedAtMs = System.currentTimeMillis()
                        _state.update { it.copy(appOpenReady = true) }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingAppOpen = false
                        appOpenAd = null
                        _state.update { it.copy(appOpenReady = false) }
                    }
                }
            )
        }.onFailure {
            isLoadingAppOpen = false
            appOpenAd = null
            _state.update { it.copy(appOpenReady = false) }
        }
    }

    fun isAppOpenAvailable(): Boolean {
        val ad = appOpenAd ?: return false
        val fresh = (System.currentTimeMillis() - appOpenLoadedAtMs) < APP_OPEN_EXPIRY_MS
        if (!fresh) {
            appOpenAd = null
            _state.update { it.copy(appOpenReady = false) }
            return false
        }
        return ad != null
    }

    fun showAppOpenIfAvailable(activity: Activity?, onComplete: () -> Unit = {}): Boolean {
        if (SubscriptionManager.isAdFreeNow()) {
            onComplete()
            return false
        }
        if (activity == null || activity.isFinishing || isShowingFullscreenAd || !isAppOpenAvailable()) {
            onComplete()
            return false
        }
        val ad = appOpenAd ?: run {
            onComplete()
            return false
        }
        isShowingFullscreenAd = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                _state.update { it.copy(totalImpressions = it.totalImpressions + 1) }
            }

            override fun onAdDismissedFullScreenContent() {
                isShowingFullscreenAd = false
                appOpenAd = null
                _state.update { it.copy(appOpenReady = false) }
                preloadAppOpen(activity.applicationContext)
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowingFullscreenAd = false
                appOpenAd = null
                _state.update { it.copy(appOpenReady = false) }
                preloadAppOpen(activity.applicationContext)
                onComplete()
            }
        }
        ad.show(activity)
        return true
    }

    fun recordBottomBannerLoaded() {
        _state.update {
            it.copy(
                bottomBannerLoaded = true,
                totalImpressions = it.totalImpressions + 1
            )
        }
    }

    fun recordBottomBannerFailed() {
        _state.update { it.copy(bottomBannerLoaded = false) }
    }

    fun recordInlineFeedLoaded() {
        _state.update {
            it.copy(
                inlineFeedLoaded = true,
                totalImpressions = it.totalImpressions + 1
            )
        }
    }

    fun recordInlineFeedFailed() {
        _state.update { it.copy(inlineFeedLoaded = false) }
    }

    fun resetForTests() {
        interstitialAd = null
        shortsInterstitialAd = null
        rewardedAd = null
        appOpenAd = null
        isLoadingInterstitial = false
        isLoadingShortsInterstitial = false
        isLoadingRewarded = false
        isLoadingAppOpen = false
        isShowingFullscreenAd = false
        lastInterstitialShownAtMs = 0L
        appOpenLoadedAtMs = 0L
        _state.value = AdMobMonetizationState()
    }
}
