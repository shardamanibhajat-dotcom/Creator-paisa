package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdsClick
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.ui.graphics.Color
import com.example.ads.AdMobBannerMode
import com.example.ads.AdMobBannerState
import com.example.ads.AdMobMonetizationManager
import com.example.ads.AdMobMonetizationState
import com.example.data.local.SubscriptionManager
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

@Composable
fun AdMobBannerSlot(
    bannerState: AdMobBannerState,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.background,
    enableLiveSdkBanner: Boolean = true,
    adFreeActive: Boolean = SubscriptionManager.isAdFreeNow()
) {
    if (!bannerState.isVisible || adFreeActive) return

    val isPreviewOrRobolectric = LocalInspectionMode.current || AdMobMonetizationManager.isRobolectricRuntime()
    val resolvedBannerUnitId = bannerState.activeAdUnitId ?: bannerState.bannerAdUnitId
    var isLiveBannerLoaded by remember(resolvedBannerUnitId) { mutableStateOf(false) }
    var adLoadFailed by remember(resolvedBannerUnitId) { mutableStateOf(false) }
    val shouldMountLiveBanner = enableLiveSdkBanner && !isPreviewOrRobolectric

    val statusDescription = when {
        bannerState.mode == AdMobBannerMode.NATIVE_BRIDGE -> "Banner ad active"
        isLiveBannerLoaded -> "Banner ad"
        else -> "Banner ad slot"
    }

    val containerHeightModifier = when {
        !shouldMountLiveBanner -> Modifier.height(1.dp)
        adLoadFailed -> Modifier.height(0.dp)
        else -> Modifier.wrapContentHeight()
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .then(containerHeightModifier)
            .background(containerColor)
            .semantics {
                contentDescription = statusDescription
            }
            .testTag("admob_banner_container")
    ) {
        if (shouldMountLiveBanner && !adLoadFailed) {
            var adViewRef by remember(resolvedBannerUnitId) { mutableStateOf<AdView?>(null) }
            DisposableEffect(resolvedBannerUnitId) {
                onDispose {
                    adViewRef?.destroy()
                    adViewRef = null
                }
            }
            AndroidView(
                factory = { ctx ->
                    AdView(ctx).apply {
                        setAdSize(AdSize.BANNER)
                        adUnitId = resolvedBannerUnitId
                        adListener = object : AdListener() {
                            override fun onAdLoaded() {
                                adLoadFailed = false
                                isLiveBannerLoaded = true
                                AdMobMonetizationManager.recordBottomBannerLoaded()
                            }

                            override fun onAdFailedToLoad(error: LoadAdError) {
                                isLiveBannerLoaded = false
                                adLoadFailed = true
                                AdMobMonetizationManager.recordBottomBannerFailed()
                            }
                        }
                        loadAd(AdRequest.Builder().build())
                    }.also { adViewRef = it }
                },
                onRelease = { view ->
                    view.destroy()
                },
                modifier = Modifier
                    .widthIn(min = 320.dp, max = 468.dp)
                    .height(50.dp)
            )
        }
    }
}

@Composable
fun AdMobInlineFeedCard(
    adUnitId: String,
    modifier: Modifier = Modifier,
    adFreeActive: Boolean = SubscriptionManager.isAdFreeNow()
) {
    if (adFreeActive) return
    val isPreviewOrRobolectric = LocalInspectionMode.current || AdMobMonetizationManager.isRobolectricRuntime()
    var isLiveInlineLoaded by remember(adUnitId) { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("admob_inline_feed_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "SPONSORED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "AdMob In-Feed Placement",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = if (isLiveInlineLoaded) "Live" else "Preview",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
            ) {
                if (!isPreviewOrRobolectric) {
                    var inlineAdView by remember(adUnitId) { mutableStateOf<AdView?>(null) }
                    DisposableEffect(adUnitId) {
                        onDispose {
                            inlineAdView?.destroy()
                            inlineAdView = null
                        }
                    }
                    AndroidView(
                        factory = { ctx ->
                            AdView(ctx).apply {
                                setAdSize(AdSize.LARGE_BANNER)
                                this.adUnitId = adUnitId
                                adListener = object : AdListener() {
                                    override fun onAdLoaded() {
                                        isLiveInlineLoaded = true
                                        AdMobMonetizationManager.recordInlineFeedLoaded()
                                    }

                                    override fun onAdFailedToLoad(error: LoadAdError) {
                                        isLiveInlineLoaded = false
                                        AdMobMonetizationManager.recordInlineFeedFailed()
                                    }
                                }
                                loadAd(AdRequest.Builder().build())
                            }.also { inlineAdView = it }
                        },
                        onRelease = { it.destroy() },
                        modifier = Modifier
                            .width(320.dp)
                            .height(100.dp)
                    )
                }

                if (!isLiveInlineLoaded) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdsClick,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "AdMob In-Feed Banner (320x100) • Test/Preview Mode",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Slot ready • $adUnitId",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdMobMonetizationHubCard(
    monetizationState: AdMobMonetizationState,
    onWatchRewardedAd: () -> Unit,
    onRefreshAds: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("admob_monetization_hub_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Google AdMob Monetization",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = if (monetizationState.isSdkInitialized) "SDK Ready" else "Configuring",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "App ID: ${monetizationState.appId}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Bottom Banner Unit: ${monetizationState.bottomBannerUnitId}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PlacementStatusRow(
                    label = "Bottom Banner (320x50)",
                    status = if (monetizationState.bottomBannerLoaded) "Live Loaded" else "Active Slot",
                    isReady = true
                )
                PlacementStatusRow(
                    label = "In-Feed Banner (320x100)",
                    status = if (monetizationState.inlineFeedLoaded) "Live Loaded" else "Feed Integrated",
                    isReady = true
                )
                PlacementStatusRow(
                    label = "Interstitial (Natural Pause)",
                    status = if (monetizationState.interstitialReady) "Preloaded" else "Preloading / Test ID",
                    isReady = monetizationState.interstitialReady
                )
                PlacementStatusRow(
                    label = "Video Player (Pre / 10m Mid / Post)",
                    status = if (monetizationState.videoAdsServed > 0) {
                        "Active • 30s (${monetizationState.videoAdsServed} served)"
                    } else {
                        "Pre + 10m Mid + Post (30s)"
                    },
                    isReady = true
                )
                PlacementStatusRow(
                    label = "Shorts Ad (Every 10 Swipes)",
                    status = if (monetizationState.shortsAdsServed > 0) {
                        "Active • 30s (${monetizationState.shortsAdsServed} served)"
                    } else {
                        monetizationState.shortsInterstitialUnitId
                    },
                    isReady = true
                )
                PlacementStatusRow(
                    label = "Rewarded Opt-In Boost",
                    status = if (monetizationState.rewardedReady) {
                        "Ready (${monetizationState.rewardedBoostsEarned} earned)"
                    } else {
                        "Preloading / Test ID"
                    },
                    isReady = monetizationState.rewardedReady
                )
                PlacementStatusRow(
                    label = "App Open Resume Ad",
                    status = if (monetizationState.appOpenReady) "Ready" else "Preloading / Test ID",
                    isReady = monetizationState.appOpenReady
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onWatchRewardedAd,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("studio_rewarded_ad_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SmartDisplay,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Rewarded Boost", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onRefreshAds,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("studio_refresh_ads_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Preload Ads", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun PlacementStatusRow(
    label: String,
    status: String,
    isReady: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = if (isReady) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
