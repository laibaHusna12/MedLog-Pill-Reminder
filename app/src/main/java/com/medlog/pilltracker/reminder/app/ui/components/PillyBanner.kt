package com.medlog.pilltracker.reminder.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medlog.pilltracker.reminder.app.ui.theme.AccentPink
import com.medlog.pilltracker.reminder.app.ui.theme.ButtonGradientEnd
import com.medlog.pilltracker.reminder.app.ui.theme.ButtonGradientStart
import com.medlog.pilltracker.reminder.app.ui.theme.TextPlum

@Composable
fun PillyBanner(
    takenCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val allDone = takenCount >= totalCount && totalCount > 0
    val message = if (allDone) {
        "All done! Amazing 🎉"
    } else {
        "$takenCount of $totalCount taken today, you've got this!"
    }

    Surface(
        shape = RoundedCornerShape(26.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(ButtonGradientStart, ButtonGradientEnd)
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Pilly Mascot Vector Illustration
                Canvas(modifier = Modifier.size(56.dp)) {
                    val width = size.width
                    val height = size.height

                    // White top half of capsule
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(0f, 0f),
                        size = Size(width, height / 2),
                        cornerRadius = CornerRadius(width / 2, width / 2)
                    )
                    // Pink bottom half of capsule
                    drawRoundRect(
                        color = AccentPink,
                        topLeft = Offset(0f, height / 2),
                        size = Size(width, height / 2),
                        cornerRadius = CornerRadius(width / 2, width / 2)
                    )
                    // Eyes
                    drawCircle(color = TextPlum, radius = 3.dp.toPx(), center = Offset(width * 0.35f, height * 0.45f))
                    drawCircle(color = TextPlum, radius = 3.dp.toPx(), center = Offset(width * 0.65f, height * 0.45f))

                    // Smile
                    drawArc(
                        color = TextPlum,
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(width * 0.35f, height * 0.55f),
                        size = Size(width * 0.3f, width * 0.2f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = "Meet Pilly",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = message,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
