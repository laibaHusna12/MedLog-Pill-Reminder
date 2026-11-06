package com.medlog.pilltracker.reminder.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medlog.pilltracker.reminder.app.data.entity.Profile
import com.medlog.pilltracker.reminder.app.ui.theme.*

@Composable
fun SettingsScreen(
    profiles: List<Profile>,
    isPro: Boolean,
    alarmSound: String,
    muteDuration: String,
    vibrationEnabled: Boolean,
    onSetAlarmSound: (String) -> Unit,
    onSetMuteDuration: (String) -> Unit,
    onSetVibrationEnabled: (Boolean) -> Unit,
    onAddProfile: (String, String, String) -> Unit,
    onDeleteProfile: (Profile) -> Unit,
    onUpgradePro: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var newProfileName by remember { mutableStateOf("") }
    var profileToDelete by remember { mutableStateOf<Profile?>(null) }
    var showSoundDialog by remember { mutableStateOf(false) }
    var showMuteDialog by remember { mutableStateOf(false) }

    val soundOptions = listOf("Default chime", "Gentle chirp", "Classic bell", "Digital beep")
    val muteOptions = listOf("Off", "1 hour", "2 hours", "Until tomorrow")

    Scaffold(
        containerColor = CreamBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Settings",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPlum
                    )
                    TextButton(onClick = onBack) {
                        Text("Back", color = BubblegumViolet)
                    }
                }
            }

            // Pro Upgrade Banner
            if (!isPro) {
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = CardBackground,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onUpgradePro() }
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(colors = listOf(ButtonGradientStart, ButtonGradientEnd))
                                )
                                .padding(20.dp)
                        ) {
                            Column {
                                Text(
                                    text = "✨ Upgrade to MedLog Pro",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Unlock unlimited profiles & custom pill icons with a one-time purchase.",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            // Profiles Management
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Profiles (${profiles.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPlum
                    )
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Profile", tint = BubblegumViolet)
                    }
                }
            }

            items(profiles) { profile ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = profile.avatarEmoji, fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = profile.name, fontWeight = FontWeight.Bold, color = TextPlum)
                        }
                        IconButton(onClick = { profileToDelete = profile }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Profile", tint = ErrorCoral)
                        }
                    }
                }
            }

            // Reminder Settings Section
            item {
                Text(
                    text = "Reminder Settings",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPlum,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Reminder Sound Picker
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showSoundDialog = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Reminder Sound",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextPlum
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = alarmSound,
                                fontSize = 13.sp,
                                color = TextMuted
                            )
                        }
                        Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "Sound", tint = BubblegumViolet)
                    }
                }
            }

            // Mute Reminders For
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showMuteDialog = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Mute Reminders For",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextPlum
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = muteDuration,
                                fontSize = 13.sp,
                                color = TextMuted
                            )
                        }
                        Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = "Mute", tint = BubblegumViolet)
                    }
                }
            }

            // Vibration Toggle
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Vibration",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextPlum
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Vibrate during medication reminders",
                                fontSize = 13.sp,
                                color = TextMuted
                            )
                        }
                        Switch(
                            checked = vibrationEnabled,
                            onCheckedChange = onSetVibrationEnabled,
                            colors = SwitchDefaults.colors(checkedThumbColor = BubblegumViolet)
                        )
                    }
                }
            }

            // Exact Alarm Permission Button
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            try {
                                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                } else {
                                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                }
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                                context.startActivity(intent)
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Exact Alarm Permission",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextPlum
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Tap to check or enable exact alarms for timely reminders",
                                fontSize = 13.sp,
                                color = TextMuted
                            )
                        }
                        Text("Open", color = BubblegumViolet, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Privacy Policy Link
            item {
                TextButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://sites.google.com/view/dmtprivacypolicy/home"))
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Privacy Policy", color = BubblegumViolet, fontSize = 16.sp)
                }
            }
        }
    }

    // Add Profile Dialog
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Profile") },
            text = {
                OutlinedTextField(
                    value = newProfileName,
                    onValueChange = { newProfileName = it },
                    label = { Text("Profile Name") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newProfileName.isNotBlank()) {
                        onAddProfile(newProfileName, "#FF8FB1", "😊")
                        newProfileName = ""
                        showAddDialog = false
                    }
                }) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Profile Confirmation Dialog
    if (profileToDelete != null) {
        AlertDialog(
            onDismissRequest = { profileToDelete = null },
            title = { Text("Delete Profile") },
            text = { Text("Are you sure you want to delete this profile and all its medications?") },
            confirmButton = {
                TextButton(onClick = {
                    profileToDelete?.let { onDeleteProfile(it) }
                    profileToDelete = null
                }) {
                    Text("Delete", color = ErrorCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { profileToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Reminder Sound Picker Dialog
    if (showSoundDialog) {
        AlertDialog(
            onDismissRequest = { showSoundDialog = false },
            title = { Text("Select Reminder Sound") },
            text = {
                Column {
                    soundOptions.forEach { sound ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetAlarmSound(sound)
                                    showSoundDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = alarmSound == sound,
                                onClick = {
                                    onSetAlarmSound(sound)
                                    showSoundDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = sound, color = TextPlum, fontSize = 16.sp)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSoundDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Mute Duration Picker Dialog
    if (showMuteDialog) {
        AlertDialog(
            onDismissRequest = { showMuteDialog = false },
            title = { Text("Mute Reminders For") },
            text = {
                Column {
                    muteOptions.forEach { duration ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetMuteDuration(duration)
                                    showMuteDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = muteDuration == duration,
                                onClick = {
                                    onSetMuteDuration(duration)
                                    showMuteDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = duration, color = TextPlum, fontSize = 16.sp)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showMuteDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}
