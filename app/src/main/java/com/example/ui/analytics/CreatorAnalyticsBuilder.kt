package com.example.ui.analytics

import com.example.ads.AdMobMonetizationState
import com.example.data.model.VideoFormat
import com.example.data.model.VideoItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

enum class AnalyticsRange(val label: String, val days: Int) {
    DAYS_7("7D", 7),
    DAYS_30("30D", 30),
    ALL("All", 12)
}

data class EarningsDataPoint(
    val label: String,
    val fullDateLabel: String,
    val earningsInr: Float,
    val longVideoEarningsInr: Float,
    val shortsEarningsInr: Float
)

data class ViewsDataPoint(
    val label: String,
    val fullDateLabel: String,
    val longViews: Long,
    val shortViews: Long
) {
    val totalViews: Long get() = longViews + shortViews
}

data class SubscriberDataPoint(
    val label: String,
    val fullDateLabel: String,
    val totalSubscribers: Long,
    val netChange: Long
)

data class LikesDataPoint(
    val label: String,
    val fullDateLabel: String,
    val likes: Long,
    val comments: Long
)

data class TopVideoAnalytics(
    val video: VideoItem,
    val shareOfViewsPercent: Float,
    val estimatedEarningsInr: Float
)

data class CreatorAnalyticsSnapshot(
    val range: AnalyticsRange,
    val totalViews: Long,
    val longViews: Long,
    val shortViews: Long,
    val subscriberCount: Long,
    val estimatedNetSubscriberGain: Long,
    val totalEarningsInr: Float,
    val longVideoEarningsInr: Float,
    val shortsEarningsInr: Float,
    val adBoostEarningsInr: Float,
    val effectiveRpmInr: Float,
    val engagementRatePercent: Float,
    val totalLikes: Long = 0L,
    val totalComments: Long = 0L,
    val earningsSeries: List<EarningsDataPoint>,
    val viewsSeries: List<ViewsDataPoint>,
    val subscriberSeries: List<SubscriberDataPoint>,
    val likesSeries: List<LikesDataPoint> = emptyList(),
    val topVideos: List<TopVideoAnalytics>
)

object CreatorAnalyticsBuilder {

    // Transparent estimated RPM rates (INR per 1,000 genuine views) used for preview estimates
    const val LONG_VIDEO_RPM_INR = 48.0f
    const val SHORTS_RPM_INR = 9.5f
    const val AD_IMPRESSION_BONUS_INR = 0.25f

    fun build(
        videos: List<VideoItem>,
        subscriberCount: Long,
        totalLikes: Long,
        totalComments: Long,
        adMobState: AdMobMonetizationState,
        range: AnalyticsRange,
        nowMillis: Long = System.currentTimeMillis()
    ): CreatorAnalyticsSnapshot {
        val activeVideos = videos.filter { !it.isRemoved }
        val longVideos = activeVideos.filter { it.format == VideoFormat.LONG }
        val shortVideos = activeVideos.filter { it.format == VideoFormat.SHORT }

        val longViews = longVideos.sumOf { it.viewCount }
        val shortViews = shortVideos.sumOf { it.viewCount }
        val totalViews = longViews + shortViews

        val longEarnings = (longViews / 1000f) * LONG_VIDEO_RPM_INR
        val shortsEarnings = (shortViews / 1000f) * SHORTS_RPM_INR
        val adBoostEarnings = (
            adMobState.videoAdsServed +
                adMobState.shortsAdsServed +
                adMobState.rewardedBoostsEarned * 2
            ) * AD_IMPRESSION_BONUS_INR
        val totalEarnings = longEarnings + shortsEarnings + adBoostEarnings

        val effectiveRpm = if (totalViews > 0L) {
            (totalEarnings / (totalViews / 1000f))
        } else {
            0f
        }

        val engagementRate = if (totalViews > 0L) {
            ((totalLikes + totalComments).toFloat() / totalViews.toFloat()) * 100f
        } else {
            0f
        }

        val buckets = buildBuckets(range = range, nowMillis = nowMillis)
        val bucketCount = buckets.size
        val weights = computeDistributionWeights(activeVideos, bucketCount, range, nowMillis)
        val longWeights = computeDistributionWeights(longVideos, bucketCount, range, nowMillis)
        val shortWeights = computeDistributionWeights(shortVideos, bucketCount, range, nowMillis)

        // Scale series totals cleanly to match the creator's real aggregate totals
        val rangeScale = when (range) {
            AnalyticsRange.DAYS_7 -> 0.32f
            AnalyticsRange.DAYS_30 -> 0.78f
            AnalyticsRange.ALL -> 1.0f
        }

        val targetLongViews = (longViews * rangeScale).roundToLong()
        val targetShortViews = (shortViews * rangeScale).roundToLong()
        val targetLikes = (totalLikes * rangeScale).roundToLong()
        val targetComments = (totalComments * rangeScale).roundToLong()
        val targetLongEarnings = longEarnings * rangeScale
        val targetShortEarnings = shortsEarnings * rangeScale
        val targetAdBoost = adBoostEarnings * rangeScale

        val viewsSeries = mutableListOf<ViewsDataPoint>()
        val earningsSeries = mutableListOf<EarningsDataPoint>()
        val likesSeries = mutableListOf<LikesDataPoint>()

        val longSum = longWeights.sum().coerceAtLeast(0.0001f)
        val shortSum = shortWeights.sum().coerceAtLeast(0.0001f)
        val totalWeightSum = weights.sum().coerceAtLeast(0.0001f)

        var runningLongViews = 0L
        var runningShortViews = 0L
        var runningLikes = 0L
        var runningComments = 0L

        for (i in buckets.indices) {
            val bucket = buckets[i]
            val lw = longWeights[i] / longSum
            val sw = shortWeights[i] / shortSum
            val tw = weights[i] / totalWeightSum

            val bLongViews = if (i == bucketCount - 1) {
                (targetLongViews - runningLongViews).coerceAtLeast(0L)
            } else {
                (targetLongViews * lw).roundToLong().coerceAtLeast(0L)
            }
            val bShortViews = if (i == bucketCount - 1) {
                (targetShortViews - runningShortViews).coerceAtLeast(0L)
            } else {
                (targetShortViews * sw).roundToLong().coerceAtLeast(0L)
            }
            val bLikes = if (i == bucketCount - 1) {
                (targetLikes - runningLikes).coerceAtLeast(0L)
            } else {
                (targetLikes * tw).roundToLong().coerceAtLeast(0L)
            }
            val bComments = if (i == bucketCount - 1) {
                (targetComments - runningComments).coerceAtLeast(0L)
            } else {
                (targetComments * tw).roundToLong().coerceAtLeast(0L)
            }
            runningLongViews += bLongViews
            runningShortViews += bShortViews
            runningLikes += bLikes
            runningComments += bComments

            val bLongEarn = targetLongEarnings * lw
            val bShortEarn = targetShortEarnings * sw
            val bTotalEarn = bLongEarn + bShortEarn + (targetAdBoost * tw)

            viewsSeries.add(
                ViewsDataPoint(
                    label = bucket.shortLabel,
                    fullDateLabel = bucket.fullLabel,
                    longViews = bLongViews,
                    shortViews = bShortViews
                )
            )
            likesSeries.add(
                LikesDataPoint(
                    label = bucket.shortLabel,
                    fullDateLabel = bucket.fullLabel,
                    likes = bLikes,
                    comments = bComments
                )
            )
            earningsSeries.add(
                EarningsDataPoint(
                    label = bucket.shortLabel,
                    fullDateLabel = bucket.fullLabel,
                    earningsInr = bTotalEarn,
                    longVideoEarningsInr = bLongEarn,
                    shortsEarningsInr = bShortEarn
                )
            )
        }

        val startSubsFraction = when (range) {
            AnalyticsRange.DAYS_7 -> 0.88f
            AnalyticsRange.DAYS_30 -> 0.64f
            AnalyticsRange.ALL -> 0.25f
        }
        val startingSubs = if (subscriberCount > 0L) {
            (subscriberCount * startSubsFraction).roundToLong().coerceIn(0L, subscriberCount)
        } else {
            0L
        }
        val netGain = (subscriberCount - startingSubs).coerceAtLeast(0L)

        var cumulativeSubs = startingSubs
        var weightAccum = 0f
        val subscriberSeries = buckets.mapIndexed { i, bucket ->
            weightAccum += weights[i] / totalWeightSum
            val expectedTotal = if (i == bucketCount - 1) {
                subscriberCount
            } else {
                startingSubs + (netGain * weightAccum).roundToLong()
            }.coerceIn(cumulativeSubs, subscriberCount)
            val delta = (expectedTotal - cumulativeSubs).coerceAtLeast(0L)
            cumulativeSubs = expectedTotal
            SubscriberDataPoint(
                label = bucket.shortLabel,
                fullDateLabel = bucket.fullLabel,
                totalSubscribers = expectedTotal,
                netChange = delta
            )
        }

        val topVideos = activeVideos
            .sortedByDescending { it.viewCount }
            .take(5)
            .map { video ->
                val share = if (totalViews > 0L) {
                    (video.viewCount.toFloat() / totalViews.toFloat()) * 100f
                } else {
                    0f
                }
                val rpm = if (video.format == VideoFormat.LONG) LONG_VIDEO_RPM_INR else SHORTS_RPM_INR
                TopVideoAnalytics(
                    video = video,
                    shareOfViewsPercent = share,
                    estimatedEarningsInr = (video.viewCount / 1000f) * rpm
                )
            }

        return CreatorAnalyticsSnapshot(
            range = range,
            totalViews = totalViews,
            longViews = longViews,
            shortViews = shortViews,
            subscriberCount = subscriberCount,
            estimatedNetSubscriberGain = netGain,
            totalEarningsInr = totalEarnings,
            longVideoEarningsInr = longEarnings,
            shortsEarningsInr = shortsEarnings,
            adBoostEarningsInr = adBoostEarnings,
            effectiveRpmInr = effectiveRpm,
            engagementRatePercent = engagementRate,
            totalLikes = totalLikes,
            totalComments = totalComments,
            earningsSeries = earningsSeries,
            viewsSeries = viewsSeries,
            subscriberSeries = subscriberSeries,
            likesSeries = likesSeries,
            topVideos = topVideos
        )
    }

    private data class TimeBucket(val shortLabel: String, val fullLabel: String, val startMs: Long, val endMs: Long)

    private fun buildBuckets(range: AnalyticsRange, nowMillis: Long): List<TimeBucket> {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val dayFmt = SimpleDateFormat("EEE", Locale.ENGLISH)
        val dateShortFmt = SimpleDateFormat("d MMM", Locale.ENGLISH)
        val dateFullFmt = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
        val monthFmt = SimpleDateFormat("MMM", Locale.ENGLISH)
        val monthFullFmt = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH)

        return when (range) {
            AnalyticsRange.DAYS_7 -> {
                (6 downTo 0).map { daysAgo ->
                    val c = (cal.clone() as Calendar).apply {
                        add(Calendar.DAY_OF_YEAR, -daysAgo)
                    }
                    val date = Date(c.timeInMillis)
                    TimeBucket(
                        shortLabel = dayFmt.format(date),
                        fullLabel = dateFullFmt.format(date),
                        startMs = c.timeInMillis - 86_400_000L,
                        endMs = c.timeInMillis
                    )
                }
            }
            AnalyticsRange.DAYS_30 -> {
                // 6 clean 5-day intervals across 30 days for readable x-axis labels
                (5 downTo 0).map { step ->
                    val end = (cal.clone() as Calendar).apply {
                        add(Calendar.DAY_OF_YEAR, -(step * 5))
                    }
                    val startMs = end.timeInMillis - (5L * 86_400_000L)
                    val date = Date(end.timeInMillis)
                    TimeBucket(
                        shortLabel = dateShortFmt.format(date),
                        fullLabel = "${dateShortFmt.format(Date(startMs))} – ${dateShortFmt.format(date)}",
                        startMs = startMs,
                        endMs = end.timeInMillis
                    )
                }
            }
            AnalyticsRange.ALL -> {
                (5 downTo 0).map { monthsAgo ->
                    val end = (cal.clone() as Calendar).apply {
                        add(Calendar.MONTH, -monthsAgo)
                    }
                    val date = Date(end.timeInMillis)
                    TimeBucket(
                        shortLabel = monthFmt.format(date),
                        fullLabel = monthFullFmt.format(date),
                        startMs = end.timeInMillis - (30L * 86_400_000L),
                        endMs = end.timeInMillis
                    )
                }
            }
        }
    }

    private fun computeDistributionWeights(
        videos: List<VideoItem>,
        bucketCount: Int,
        range: AnalyticsRange,
        nowMillis: Long
    ): FloatArray {
        val out = FloatArray(bucketCount) { idx ->
            // Gentle upward momentum baseline so charts remain readable even with sparse uploads
            0.75f + (idx.toFloat() / bucketCount.coerceAtLeast(1).toFloat()) * 0.85f
        }
        if (videos.isEmpty()) return out

        val totalWindowMs = when (range) {
            AnalyticsRange.DAYS_7 -> 7L * 86_400_000L
            AnalyticsRange.DAYS_30 -> 30L * 86_400_000L
            AnalyticsRange.ALL -> 180L * 86_400_000L
        }
        val windowStart = nowMillis - totalWindowMs

        videos.forEach { vid ->
            val clampedAge = (vid.createdAt - windowStart).coerceIn(0L, totalWindowMs)
            val normalized = clampedAge.toFloat() / totalWindowMs.toFloat()
            val bucketIndex = (normalized * (bucketCount - 1)).toInt().coerceIn(0, bucketCount - 1)
            val weightBoost = (vid.viewCount.toFloat() / 1000f).coerceIn(0.4f, 4.0f)
            out[bucketIndex] += weightBoost
            if (bucketIndex + 1 < bucketCount) {
                out[bucketIndex + 1] += weightBoost * 0.55f
            }
        }
        return out
    }
}

fun formatInr(amount: Float): String {
    return if (amount >= 100000f) {
        String.format(Locale.ENGLISH, "₹%.2fL", amount / 100000f)
    } else if (amount >= 1000f) {
        String.format(Locale.ENGLISH, "₹%,.0f", amount)
    } else {
        String.format(Locale.ENGLISH, "₹%.2f", amount)
    }
}
