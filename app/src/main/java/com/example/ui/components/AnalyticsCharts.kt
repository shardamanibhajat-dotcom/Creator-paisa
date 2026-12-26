package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.formatCompactCount
import com.example.ui.analytics.EarningsDataPoint
import com.example.ui.analytics.LikesDataPoint
import com.example.ui.analytics.SubscriberDataPoint
import com.example.ui.analytics.ViewsDataPoint
import com.example.ui.analytics.formatInr
import kotlin.math.roundToInt

/**
 * Recharts-inspired smooth Area Chart for Estimated Creator Earnings.
 * Supports tap-to-inspect tooltip selection across any data point.
 */
@Composable
fun EarningsAreaChartCard(
    data: List<EarningsDataPoint>,
    totalEarningsInr: Float,
    effectiveRpmInr: Float,
    modifier: Modifier = Modifier
) {
    var selectedIndex by remember(data) {
        mutableIntStateOf((data.size - 1).coerceAtLeast(0))
    }
    val accentColor = MaterialTheme.colorScheme.tertiary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    val maxValue = remember(data) {
        (data.maxOfOrNull { it.earningsInr } ?: 0f).coerceAtLeast(10f) * 1.15f
    }
    val activePoint = data.getOrNull(selectedIndex)

    AnalyticsChartContainer(
        title = "Earnings Analytics",
        subtitle = "Estimated ad revenue trend (RPM ${formatInr(effectiveRpmInr)} / 1K views)",
        headlineValue = formatInr(totalEarningsInr),
        badgeText = "Estimated",
        badgeContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
        badgeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        legend = listOf(accentColor to "Total Earnings"),
        modifier = modifier.testTag("chart_earnings_card")
    ) {
        activePoint?.let { point ->
            ChartTooltipPill(
                dateLabel = point.fullDateLabel,
                metrics = listOf(
                    "Total" to formatInr(point.earningsInr),
                    "Long" to formatInr(point.longVideoEarningsInr),
                    "Shorts" to formatInr(point.shortsEarningsInr)
                ),
                accentColor = accentColor,
                modifier = Modifier.testTag("chart_earnings_tooltip")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Y-axis ticks
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .width(48.dp)
                    .height(168.dp)
            ) {
                Text(formatInr(maxValue), style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = onSurfaceVariant, maxLines = 1)
                Text(formatInr(maxValue * 0.5f), style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = onSurfaceVariant, maxLines = 1)
                Text("₹0", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = onSurfaceVariant, maxLines = 1)
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(168.dp)
                    .semantics {
                        contentDescription = "Earnings area chart showing ${formatInr(totalEarningsInr)} estimated earnings"
                    }
                    .pointerInput(data) {
                        detectTapGestures { offset ->
                            if (data.size > 1) {
                                val stepX = size.width.toFloat() / (data.size - 1).toFloat()
                                selectedIndex = (offset.x / stepX).roundToInt().coerceIn(0, data.lastIndex)
                            }
                        }
                    }
                    .testTag("chart_earnings_canvas")
            ) {
                val h = size.height
                val w = size.width
                val padV = 10.dp.toPx()
                val usableH = (h - padV * 2f).coerceAtLeast(1f)
                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

                listOf(0f, 0.5f, 1f).forEach { frac ->
                    val y = padV + usableH * frac
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash
                    )
                }

                if (data.isEmpty()) return@Canvas

                val stepX = if (data.size > 1) w / (data.size - 1).toFloat() else w / 2f
                val points = data.mapIndexed { idx, p ->
                    val x = if (data.size > 1) idx * stepX else w / 2f
                    val y = padV + usableH * (1f - (p.earningsInr / maxValue).coerceIn(0f, 1f))
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        val prev = points[i - 1]
                        val curr = points[i]
                        val cx = (prev.x + curr.x) / 2f
                        cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                    }
                }

                val areaPath = Path().apply {
                    addPath(linePath)
                    lineTo(points.last().x, padV + usableH)
                    lineTo(points.first().x, padV + usableH)
                    close()
                }

                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(accentColor.copy(alpha = 0.34f), accentColor.copy(alpha = 0.02f)),
                        startY = padV,
                        endY = padV + usableH
                    )
                )

                drawPath(
                    path = linePath,
                    color = accentColor,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                points.getOrNull(selectedIndex)?.let { pt ->
                    drawLine(
                        color = accentColor.copy(alpha = 0.55f),
                        start = Offset(pt.x, padV),
                        end = Offset(pt.x, padV + usableH),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash
                    )
                    drawCircle(color = accentColor.copy(alpha = 0.22f), radius = 10.dp.toPx(), center = pt)
                    drawCircle(color = surfaceColor, radius = 5.5.dp.toPx(), center = pt)
                    drawCircle(color = accentColor, radius = 3.5.dp.toPx(), center = pt)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        XAxisLabels(labels = data.map { it.label }, selectedIndex = selectedIndex, leadingSpacer = 48.dp, textColor = onSurfaceVariant, activeColor = onSurface)
    }
}

/**
 * Recharts-inspired stacked Bar Chart for Total Video Views (Long-form vs Shorts).
 */
@Composable
fun ViewsBarChartCard(
    data: List<ViewsDataPoint>,
    totalViews: Long,
    longViews: Long,
    shortViews: Long,
    modifier: Modifier = Modifier
) {
    var selectedIndex by remember(data) {
        mutableIntStateOf((data.size - 1).coerceAtLeast(0))
    }
    val longColor = MaterialTheme.colorScheme.primary
    val shortColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    val maxTotal = remember(data) {
        (data.maxOfOrNull { it.totalViews } ?: 0L).coerceAtLeast(10L).toFloat() * 1.18f
    }
    val activePoint = data.getOrNull(selectedIndex)

    AnalyticsChartContainer(
        title = "Total Video Views",
        subtitle = "Long-form ${formatCompactCount(longViews)} · Shorts ${formatCompactCount(shortViews)}",
        headlineValue = formatCompactCount(totalViews),
        badgeText = "Views",
        badgeContainerColor = MaterialTheme.colorScheme.primaryContainer,
        badgeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        legend = listOf(longColor to "Long Videos", shortColor to "Shorts"),
        modifier = modifier.testTag("chart_views_card")
    ) {
        activePoint?.let { point ->
            ChartTooltipPill(
                dateLabel = point.fullDateLabel,
                metrics = listOf(
                    "Total" to formatCompactCount(point.totalViews),
                    "Long" to formatCompactCount(point.longViews),
                    "Shorts" to formatCompactCount(point.shortViews)
                ),
                accentColor = longColor,
                modifier = Modifier.testTag("chart_views_tooltip")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .width(44.dp)
                    .height(168.dp)
            ) {
                Text(formatCompactCount(maxTotal.toLong()), style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = onSurfaceVariant, maxLines = 1)
                Text(formatCompactCount((maxTotal * 0.5f).toLong()), style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = onSurfaceVariant, maxLines = 1)
                Text("0", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = onSurfaceVariant, maxLines = 1)
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(168.dp)
                    .semantics {
                        contentDescription = "Video views stacked bar chart showing ${formatCompactCount(totalViews)} total views"
                    }
                    .pointerInput(data) {
                        detectTapGestures { offset ->
                            if (data.isNotEmpty()) {
                                val slotW = size.width.toFloat() / data.size.toFloat()
                                selectedIndex = (offset.x / slotW).toInt().coerceIn(0, data.lastIndex)
                            }
                        }
                    }
                    .testTag("chart_views_canvas")
            ) {
                val h = size.height
                val w = size.width
                val padV = 10.dp.toPx()
                val usableH = (h - padV * 2f).coerceAtLeast(1f)
                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

                listOf(0f, 0.5f, 1f).forEach { frac ->
                    val y = padV + usableH * frac
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash
                    )
                }

                if (data.isEmpty()) return@Canvas

                val slotW = w / data.size.toFloat()
                val barW = (slotW * 0.52f).coerceIn(10.dp.toPx(), 28.dp.toPx())
                val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())

                data.forEachIndexed { idx, point ->
                    val xCenter = idx * slotW + slotW / 2f
                    val isSelected = idx == selectedIndex
                    val alpha = if (isSelected) 1f else 0.72f

                    val longH = ((point.longViews.toFloat() / maxTotal) * usableH).coerceAtLeast(0f)
                    val shortH = ((point.shortViews.toFloat() / maxTotal) * usableH).coerceAtLeast(0f)

                    if (isSelected) {
                        drawRoundRect(
                            color = gridColor.copy(alpha = 0.25f),
                            topLeft = Offset(xCenter - barW * 0.72f, padV),
                            size = Size(barW * 1.44f, usableH),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )
                    }

                    val baselineY = padV + usableH
                    if (longH > 0f) {
                        drawRoundRect(
                            color = longColor.copy(alpha = alpha),
                            topLeft = Offset(xCenter - barW / 2f, baselineY - longH),
                            size = Size(barW, longH),
                            cornerRadius = if (shortH <= 0f) radius else CornerRadius(2.dp.toPx(), 2.dp.toPx())
                        )
                    }
                    if (shortH > 0f) {
                        drawRoundRect(
                            color = shortColor.copy(alpha = alpha),
                            topLeft = Offset(xCenter - barW / 2f, baselineY - longH - shortH),
                            size = Size(barW, shortH),
                            cornerRadius = radius
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        XAxisLabels(labels = data.map { it.label }, selectedIndex = selectedIndex, leadingSpacer = 44.dp, textColor = onSurfaceVariant, activeColor = onSurface)
    }
}

/**
 * Recharts-inspired Line Chart for Subscriber growth trend with data point markers.
 */
@Composable
fun SubscribersLineChartCard(
    data: List<SubscriberDataPoint>,
    subscriberCount: Long,
    netGain: Long,
    modifier: Modifier = Modifier
) {
    var selectedIndex by remember(data) {
        mutableIntStateOf((data.size - 1).coerceAtLeast(0))
    }
    val lineColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    val minVal = remember(data) {
        ((data.minOfOrNull { it.totalSubscribers } ?: 0L) * 0.92f).coerceAtLeast(0f)
    }
    val maxVal = remember(data, minVal) {
        val rawMax = (data.maxOfOrNull { it.totalSubscribers } ?: 0L).toFloat()
        if (rawMax <= minVal) minVal + 10f else rawMax * 1.08f
    }
    val activePoint = data.getOrNull(selectedIndex)

    AnalyticsChartContainer(
        title = "Subscriber Analytics",
        subtitle = "Estimated net growth across selected period",
        headlineValue = formatCompactCount(subscriberCount),
        badgeText = "+${formatCompactCount(netGain)}",
        badgeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
        badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        legend = listOf(lineColor to "Total Subscribers"),
        modifier = modifier.testTag("chart_subscribers_card")
    ) {
        activePoint?.let { point ->
            ChartTooltipPill(
                dateLabel = point.fullDateLabel,
                metrics = listOf(
                    "Subscribers" to formatCompactCount(point.totalSubscribers),
                    "Change" to "+${formatCompactCount(point.netChange)}"
                ),
                accentColor = lineColor,
                modifier = Modifier.testTag("chart_subscribers_tooltip")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .width(44.dp)
                    .height(160.dp)
            ) {
                Text(formatCompactCount(maxVal.toLong()), style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = onSurfaceVariant, maxLines = 1)
                Text(formatCompactCount(((maxVal + minVal) / 2f).toLong()), style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = onSurfaceVariant, maxLines = 1)
                Text(formatCompactCount(minVal.toLong()), style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = onSurfaceVariant, maxLines = 1)
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(160.dp)
                    .semantics {
                        contentDescription = "Subscribers line chart showing ${formatCompactCount(subscriberCount)} total subscribers"
                    }
                    .pointerInput(data) {
                        detectTapGestures { offset ->
                            if (data.size > 1) {
                                val stepX = size.width.toFloat() / (data.size - 1).toFloat()
                                selectedIndex = (offset.x / stepX).roundToInt().coerceIn(0, data.lastIndex)
                            }
                        }
                    }
                    .testTag("chart_subscribers_canvas")
            ) {
                val h = size.height
                val w = size.width
                val padV = 12.dp.toPx()
                val usableH = (h - padV * 2f).coerceAtLeast(1f)
                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

                listOf(0f, 0.5f, 1f).forEach { frac ->
                    val y = padV + usableH * frac
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash
                    )
                }

                if (data.isEmpty()) return@Canvas

                val stepX = if (data.size > 1) w / (data.size - 1).toFloat() else w / 2f
                val span = (maxVal - minVal).coerceAtLeast(1f)
                val points = data.mapIndexed { idx, p ->
                    val x = if (data.size > 1) idx * stepX else w / 2f
                    val frac = ((p.totalSubscribers.toFloat() - minVal) / span).coerceIn(0f, 1f)
                    val y = padV + usableH * (1f - frac)
                    Offset(x, y)
                }

                val path = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        lineTo(points[i].x, points[i].y)
                    }
                }

                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                points.forEachIndexed { idx, pt ->
                    val isSelected = idx == selectedIndex
                    if (isSelected) {
                        drawLine(
                            color = lineColor.copy(alpha = 0.5f),
                            start = Offset(pt.x, padV),
                            end = Offset(pt.x, padV + usableH),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dash
                        )
                        drawCircle(color = lineColor.copy(alpha = 0.24f), radius = 10.dp.toPx(), center = pt)
                    }
                    drawCircle(color = surfaceColor, radius = if (isSelected) 5.dp.toPx() else 3.5.dp.toPx(), center = pt)
                    drawCircle(color = lineColor, radius = if (isSelected) 3.dp.toPx() else 2.2.dp.toPx(), center = pt)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        XAxisLabels(labels = data.map { it.label }, selectedIndex = selectedIndex, leadingSpacer = 44.dp, textColor = onSurfaceVariant, activeColor = onSurface)
    }
}

/**
 * Smooth Area Chart for Total Likes & Comments engagement trends.
 * Supports tap-to-inspect tooltip selection across any data point.
 */
@Composable
fun LikesAreaChartCard(
    data: List<LikesDataPoint>,
    totalLikes: Long,
    totalComments: Long,
    modifier: Modifier = Modifier
) {
    var selectedIndex by remember(data) {
        mutableIntStateOf((data.size - 1).coerceAtLeast(0))
    }
    val accentColor = Color(0xFFE11D48)
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    val maxValue = remember(data) {
        (data.maxOfOrNull { it.likes } ?: 0L).coerceAtLeast(10L).toFloat() * 1.18f
    }
    val activePoint = data.getOrNull(selectedIndex)

    AnalyticsChartContainer(
        title = "Total Likes Trend",
        subtitle = "${formatCompactCount(totalLikes)} likes · ${formatCompactCount(totalComments)} comments",
        headlineValue = formatCompactCount(totalLikes),
        badgeText = "Likes",
        badgeContainerColor = accentColor.copy(alpha = 0.14f),
        badgeContentColor = accentColor,
        legend = listOf(accentColor to "Likes"),
        modifier = modifier.testTag("chart_likes_card")
    ) {
        activePoint?.let { point ->
            ChartTooltipPill(
                dateLabel = point.fullDateLabel,
                metrics = listOf(
                    "Likes" to formatCompactCount(point.likes),
                    "Comments" to formatCompactCount(point.comments)
                ),
                accentColor = accentColor,
                modifier = Modifier.testTag("chart_likes_tooltip")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .width(44.dp)
                    .height(160.dp)
            ) {
                Text(formatCompactCount(maxValue.toLong()), style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = onSurfaceVariant, maxLines = 1)
                Text(formatCompactCount((maxValue * 0.5f).toLong()), style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = onSurfaceVariant, maxLines = 1)
                Text("0", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = onSurfaceVariant, maxLines = 1)
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(160.dp)
                    .semantics {
                        contentDescription = "Likes area chart showing ${formatCompactCount(totalLikes)} total likes"
                    }
                    .pointerInput(data) {
                        detectTapGestures { offset ->
                            if (data.size > 1) {
                                val stepX = size.width.toFloat() / (data.size - 1).toFloat()
                                selectedIndex = (offset.x / stepX).roundToInt().coerceIn(0, data.lastIndex)
                            }
                        }
                    }
                    .testTag("chart_likes_canvas")
            ) {
                val h = size.height
                val w = size.width
                val padV = 12.dp.toPx()
                val usableH = (h - padV * 2f).coerceAtLeast(1f)
                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

                listOf(0f, 0.5f, 1f).forEach { frac ->
                    val y = padV + usableH * frac
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash
                    )
                }

                if (data.isEmpty()) return@Canvas

                val stepX = if (data.size > 1) w / (data.size - 1).toFloat() else w / 2f
                val points = data.mapIndexed { idx, p ->
                    val x = if (data.size > 1) idx * stepX else w / 2f
                    val y = padV + usableH * (1f - (p.likes.toFloat() / maxValue).coerceIn(0f, 1f))
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        val prev = points[i - 1]
                        val curr = points[i]
                        val cx = (prev.x + curr.x) / 2f
                        cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                    }
                }

                val areaPath = Path().apply {
                    addPath(linePath)
                    lineTo(points.last().x, padV + usableH)
                    lineTo(points.first().x, padV + usableH)
                    close()
                }

                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(accentColor.copy(alpha = 0.30f), accentColor.copy(alpha = 0.02f)),
                        startY = padV,
                        endY = padV + usableH
                    )
                )

                drawPath(
                    path = linePath,
                    color = accentColor,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                points.getOrNull(selectedIndex)?.let { pt ->
                    drawLine(
                        color = accentColor.copy(alpha = 0.55f),
                        start = Offset(pt.x, padV),
                        end = Offset(pt.x, padV + usableH),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash
                    )
                    drawCircle(color = accentColor.copy(alpha = 0.20f), radius = 10.dp.toPx(), center = pt)
                    drawCircle(color = surfaceColor, radius = 5.5.dp.toPx(), center = pt)
                    drawCircle(color = accentColor, radius = 3.5.dp.toPx(), center = pt)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        XAxisLabels(labels = data.map { it.label }, selectedIndex = selectedIndex, leadingSpacer = 44.dp, textColor = onSurfaceVariant, activeColor = onSurface)
    }
}

@Composable
private fun AnalyticsChartContainer(
    title: String,
    subtitle: String,
    headlineValue: String,
    badgeText: String,
    badgeContainerColor: Color,
    badgeContentColor: Color,
    legend: List<Pair<Color, String>>,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeContainerColor
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeContentColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = headlineValue,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))
            content()
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                legend.forEach { (dotColor, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(dotColor, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartTooltipPill(
    dateLabel: String,
    metrics: List<Pair<String, String>>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 8.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                metrics.forEach { (label, value) ->
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = value,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun XAxisLabels(
    labels: List<String>,
    selectedIndex: Int,
    leadingSpacer: androidx.compose.ui.unit.Dp,
    textColor: Color,
    activeColor: Color
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.width(leadingSpacer))
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.weight(1f)
        ) {
            labels.forEachIndexed { idx, label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = if (idx == selectedIndex) FontWeight.Bold else FontWeight.Normal,
                    color = if (idx == selectedIndex) activeColor else textColor,
                    maxLines = 1
                )
            }
        }
    }
}
