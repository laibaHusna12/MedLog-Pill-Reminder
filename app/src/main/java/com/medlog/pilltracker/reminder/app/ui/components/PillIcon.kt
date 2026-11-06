package com.medlog.pilltracker.reminder.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.medlog.pilltracker.reminder.app.ui.theme.PrimaryContainer

@Composable
fun PillIcon(
    colorHex: String,
    modifier: Modifier = Modifier
) {
    val tintColor = try {
        Color(android.graphics.Color.parseColor(colorHex))
    } catch (e: Exception) {
        PrimaryContainer
    }

    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(PrimaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Medication,
            contentDescription = "Pill Icon",
            tint = tintColor,
            modifier = modifier.size(24.dp)
        )
    }
}
