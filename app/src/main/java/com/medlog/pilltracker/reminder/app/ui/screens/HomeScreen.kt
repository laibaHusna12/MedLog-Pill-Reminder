package com.medlog.pilltracker.reminder.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medlog.pilltracker.reminder.app.data.entity.DoseLog
import com.medlog.pilltracker.reminder.app.data.entity.Medication
import com.medlog.pilltracker.reminder.app.data.entity.Profile
import com.medlog.pilltracker.reminder.app.ui.components.PillIcon
import com.medlog.pilltracker.reminder.app.ui.components.PillyBanner
import com.medlog.pilltracker.reminder.app.ui.components.ProfileChip
import com.medlog.pilltracker.reminder.app.ui.components.TakeButton
import com.medlog.pilltracker.reminder.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    profiles: List<Profile>,
    selectedProfileId: Long,
    medications: List<Medication>,
    doseLogs: List<DoseLog>,
    selectedDate: String,
    onSelectProfile: (Long) -> Unit,
    onSelectDate: (String) -> Unit,
    onToggleDose: (Medication, String) -> Unit,
    onAddMedClick: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val selectedProfile = profiles.find { it.id == selectedProfileId } ?: profiles.firstOrNull()
    val profileName = selectedProfile?.name ?: "User"

    val filteredMeds = medications.filter { it.profileId == selectedProfileId }
    val totalDosesCount = filteredMeds.sumOf { it.times.split(",").size }
    val takenDosesCount = doseLogs.count { log -> log.profileId == selectedProfileId && log.status == "TAKEN" }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = CardBackground
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Text("💊", fontSize = 20.sp) },
                    label = { Text("Today") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToHistory,
                    icon = { Text("📊", fontSize = 20.sp) },
                    label = { Text("History") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToSettings,
                    icon = { Text("⚙️", fontSize = 20.sp) },
                    label = { Text("Settings") }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddMedClick,
                shape = CircleShape,
                containerColor = Color.Transparent,
                modifier = Modifier
                    .background(
                        Brush.linearGradient(colors = listOf(AccentPink, ButtonGradientEnd)),
                        shape = CircleShape
                    )
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = Color.White)
            }
        },
        containerColor = CreamBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Hello, $profileName",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPlum
                        )
                        val formattedDate = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())
                        Text(
                            text = formattedDate,
                            fontSize = 14.sp,
                            color = TextMuted
                        )
                    }
                    IconButton(onClick = { }) {
                        Icon(imageVector = Icons.Default.Notifications, contentDescription = "Notifications", tint = TextPlum)
                    }
                }
            }

            // Pilly Mascot Banner
            item {
                PillyBanner(takenCount = takenDosesCount, totalCount = totalDosesCount)
            }

            // Profile Chips Row
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(profiles) { profile ->
                        ProfileChip(
                            profile = profile,
                            isSelected = profile.id == selectedProfileId,
                            onClick = { onSelectProfile(profile.id) }
                        )
                    }
                }
            }

            // Week Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val calendar = Calendar.getInstance()
                    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
                    val numFormat = SimpleDateFormat("d", Locale.getDefault())

                    repeat(7) { i ->
                        val dateString = dateFormat.format(calendar.time)
                        val dayStr = dayFormat.format(calendar.time)
                        val numStr = numFormat.format(calendar.time)
                        val isSelected = dateString == selectedDate

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) BubblegumViolet else CardBackground,
                            modifier = Modifier
                                .clickable { onSelectDate(dateString) }
                                .width(44.dp)
                                .height(64.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text(
                                    text = dayStr,
                                    fontSize = 12.sp,
                                    color = if (isSelected) Color.White else TextMuted
                                );
                                Text(
                                    text = numStr,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else TextPlum
                                )
                            }
                        }
                        calendar.add(Calendar.DAY_OF_YEAR, 1)
                    }
                }
            }

            // Medications grouped by time block headers
            item {
                Text(
                    text = "MORNING",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted
                )
            }

            if (filteredMeds.isEmpty()) {
                item {
                    Text(
                        text = "No medications scheduled. Tap '+' to add one.",
                        color = TextMuted,
                        fontSize = 14.sp
                    )
                }
            } else {
                items(filteredMeds) { med ->
                    val times = med.times.split(",")
                    times.forEach { time ->
                        val isTaken = doseLogs.any { it.medicationId == med.id && it.scheduledDate == selectedDate && it.scheduledTime == time && it.status == "TAKEN" }
                        Surface(
                            shape = RoundedCornerShape(26.dp),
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
                                    PillIcon(colorHex = med.colorHex)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = med.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = TextPlum
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${med.dosage} • $time",
                                            fontSize = 13.sp,
                                            color = TextMuted
                                        )
                                    }
                                }

                                TakeButton(
                                    isTaken = isTaken,
                                    onTakeClick = { onToggleDose(med, time) }
                                )
                            }
                        }
                    }
                }
            }
            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}
