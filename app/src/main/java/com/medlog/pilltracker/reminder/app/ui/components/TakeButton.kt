package com.medlog.pilltracker.reminder.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medlog.pilltracker.reminder.app.ui.theme.ButtonGradientEnd
import com.medlog.pilltracker.reminder.app.ui.theme.ButtonGradientStart
import com.medlog.pilltracker.reminder.app.ui.theme.SuccessMint
import com.medlog.pilltracker.reminder.app.ui.theme.TextPlum

@Composable
fun TakeButton(
    isTaken: Boolean,
    onTakeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (isTaken) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "takeScale"
    )

    val bgColor = if (isTaken) SuccessMint else ButtonGradientStart
    val textColor = if (isTaken) Color.White else Color.White

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(50))
            .background(
                brush = if (isTaken) Brush.linearGradient(colors = listOf(SuccessMint, SuccessMint)) else Brush.linearGradient(
                    colors = listOf(ButtonGradientStart, ButtonGradientEnd)
                )
            )
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onTakeClick()
            }
            .padding(horizontal = 24.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isTaken) "Yay! ✓" else "TAKE",
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}
