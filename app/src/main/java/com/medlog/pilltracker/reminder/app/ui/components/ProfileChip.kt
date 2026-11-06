package com.medlog.pilltracker.reminder.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medlog.pilltracker.reminder.app.data.entity.Profile
import com.medlog.pilltracker.reminder.app.ui.theme.CardBackground
import com.medlog.pilltracker.reminder.app.ui.theme.TextPlum

@Composable
fun ProfileChip(
    profile: Profile,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) {
        try { Color(android.graphics.Color.parseColor(profile.colorHex)) } catch (e: Exception) { TextPlum }
    } else {
        Color.Transparent
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardBackground,
        modifier = Modifier
            .border(2.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val dotColor = try { Color(android.graphics.Color.parseColor(profile.colorHex)) } catch (e: Exception) { TextPlum }
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = profile.avatarEmoji, fontSize = 16.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = profile.name,
                color = TextPlum,
                fontSize = 14.sp
            )
        }
    }
}
