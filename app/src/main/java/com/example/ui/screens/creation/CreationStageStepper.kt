package com.example.ui.screens.creation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Compact 5-stage horizontal progress stepper used across the entire creation flow.
 * Supports both dark camera/editor surfaces and light studio screens.
 */
@Composable
fun CreationStageStepper(
    currentStep: CreationStep,
    darkSurface: Boolean = false,
    onStepClick: ((CreationStep) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val activeAccent = MaterialTheme.colorScheme.primary
    val completedColor = if (darkSurface) Color(0xFF00C28C) else MaterialTheme.colorScheme.tertiary
    val inactiveNodeBg = if (darkSurface) Color.White.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant
    val inactiveNodeText = if (darkSurface) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant
    val activeLabelColor = if (darkSurface) Color.White else MaterialTheme.colorScheme.onBackground
    val inactiveLabelColor = if (darkSurface) Color.White.copy(alpha = 0.56f) else MaterialTheme.colorScheme.onSurfaceVariant
    val trackColor = if (darkSurface) Color.White.copy(alpha = 0.18f) else MaterialTheme.colorScheme.outlineVariant
    val containerColor = if (darkSurface) Color.Black.copy(alpha = 0.42f) else MaterialTheme.colorScheme.surface

    Surface(
        shape = if (darkSurface) RoundedCornerShape(18.dp) else RoundedCornerShape(0.dp),
        color = containerColor,
        modifier = modifier
            .fillMaxWidth()
            .testTag("creation_stage_stepper")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = if (darkSurface) 6.dp else 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                CreationStep.entries.forEachIndexed { index, step ->
                    val isCompleted = step.number < currentStep.number
                    val isActive = step == currentStep
                    val canTap = onStepClick != null && step.number <= currentStep.number

                    val nodeColor by animateColorAsState(
                        targetValue = when {
                            isCompleted -> completedColor
                            isActive -> activeAccent
                            else -> inactiveNodeBg
                        },
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "step_node_color"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (canTap) {
                                    Modifier.clickable { onStepClick?.invoke(step) }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(vertical = 2.dp)
                            .testTag("creation_step_${step.number}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(if (isActive) 26.dp else 22.dp)
                                .clip(CircleShape)
                                .background(nodeColor)
                        ) {
                            if (isCompleted) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "${step.label} complete",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            } else {
                                Text(
                                    text = "${step.number}",
                                    color = if (isActive) Color.White else inactiveNodeText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = step.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            color = if (isActive || isCompleted) activeLabelColor else inactiveLabelColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (index < CreationStep.entries.lastIndex) {
                        val lineColor by animateColorAsState(
                            targetValue = if (step.number < currentStep.number) completedColor else trackColor,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "step_line_color"
                        )
                        Box(
                            modifier = Modifier
                                .height(2.dp)
                                .weight(0.32f)
                                .padding(bottom = 14.dp)
                                .clip(RoundedCornerShape(50))
                                .background(lineColor)
                        )
                    }
                }
            }
        }
    }
}
