package com.example.ui.components

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdsClick
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ads.AdOverlayRequest
import com.example.ui.theme.PaisaGoldSecondary
import com.example.ui.theme.SaffronPrimary
import kotlinx.coroutines.delay

private val AdOverlayBackdrop = Color(0xFF07090E)
private val AdOverlayCardBg = Color(0xFF141923)
private val AdOverlayCardBorder = Color(0xFF2B344A)

@Composable
fun AdMobVideoAdOverlayDialog(
    request: AdOverlayRequest,
    onAdCompleted: () -> Unit
) {
    Dialog(
        onDismissRequest = onAdCompleted,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        AdMobVideoAdOverlay(
            request = request,
            onAdCompleted = onAdCompleted
        )
    }
}

@Composable
fun AdMobVideoAdOverlay(
    request: AdOverlayRequest,
    onAdCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onAdCompleted()
    }

    val initialSeconds = request.countdownSeconds.coerceAtLeast(1)
    var remainingSeconds by remember(request.placement, request.adUnitId) {
        mutableIntStateOf(initialSeconds)
    }

    LaunchedEffect(request.placement, request.adUnitId) {
        while (remainingSeconds > 0) {
            delay(1_000L)
            remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)
        }
        onAdCompleted()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AdOverlayBackdrop.copy(alpha = 0.97f))
            .padding(20.dp)
            .testTag("admob_video_ad_overlay")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = SaffronPrimary.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, PaisaGoldSecondary.copy(alpha = 0.65f))
            ) {
                Text(
                    text = "AD • ${request.placement.badgeLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = PaisaGoldSecondary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("admob_ad_overlay_badge")
                )
            }

            IconButton(
                onClick = onAdCompleted,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .background(Color.White.copy(alpha = 0.10f), CircleShape)
                    .testTag("admob_ad_overlay_close_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Skip ad",
                    tint = Color.White
                )
            }
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = AdOverlayCardBg),
            border = BorderStroke(1.dp, AdOverlayCardBorder),
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .testTag("admob_ad_overlay_card")
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = SaffronPrimary.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, PaisaGoldSecondary.copy(alpha = 0.5f)),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.AdsClick,
                            contentDescription = null,
                            tint = PaisaGoldSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Text(
                    text = request.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("admob_ad_overlay_title")
                )

                Text(
                    text = request.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB7C2D6),
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AdOverlayBackdrop,
                    border = BorderStroke(1.dp, AdOverlayCardBorder)
                ) {
                    Text(
                        text = "Unit ID: ${request.adUnitId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PaisaGoldSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("admob_ad_overlay_unit_id")
                    )
                }

                LinearProgressIndicator(
                    progress = {
                        ((initialSeconds - remainingSeconds).toFloat() / initialSeconds.toFloat())
                            .coerceIn(0f, 1f)
                    },
                    color = SaffronPrimary,
                    trackColor = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                )

                Text(
                    text = "Resuming content automatically in ${remainingSeconds}s",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF9AA6BE)
                )

                Button(
                    onClick = onAdCompleted,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("admob_ad_overlay_resume_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Skip Ad & Resume",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
