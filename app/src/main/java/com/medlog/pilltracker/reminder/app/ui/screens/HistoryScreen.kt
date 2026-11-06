package com.medlog.pilltracker.reminder.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.medlog.pilltracker.reminder.app.data.entity.DoseLog
import com.medlog.pilltracker.reminder.app.data.entity.Medication
import com.medlog.pilltracker.reminder.app.data.entity.Profile
import com.medlog.pilltracker.reminder.app.ui.components.PillIcon
import com.medlog.pilltracker.reminder.app.ui.theme.*

@Composable
fun HistoryScreen(
    selectedProfile: Profile?,
    allDoseLogs: List<DoseLog>,
    medications: List<Medication>,
    onBack: () -> Unit
) {
    val profileLogs = allDoseLogs.filter { selectedProfile == null || it.profileId == selectedProfile.id }
    val takenCount = profileLogs.count { it.status == "TAKEN" }
    val adherenceRate = if (profileLogs.isNotEmpty()) (takenCount * 100) / profileLogs.size else 100

    Scaffold(
        bottomBar = {
            // AdMob Native Ad Slot at the bottom
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                factory = { context ->
                    AdView(context).apply {
                        setAdSize(AdSize.BANNER)
                        adUnitId = "ca-app-pub-3940256099942544/6300978111" // Test ad unit ID
                        loadAd(AdRequest.Builder().build())
                    }
                }
            )
        },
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
                        text = "History & Reports",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPlum
                    )
                    TextButton(onClick = onBack) {
                        Text("Back", color = BubblegumViolet)
                    }
                }
            }

            // Streak & Adherence Card
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = CardBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "🔥 Adherence Summary",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPlum
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "$takenCount doses taken • $adherenceRate% Adherence",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = SuccessMint
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Profile: ${selectedProfile?.name ?: "All Profiles"}",
                            fontSize = 14.sp,
                            color = TextMuted
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Recent Logs",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPlum
                )
            }

            if (profileLogs.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CardBackground,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier.padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No history recorded yet.\nTake your medications from the home screen to see them here!",
                                color = TextMuted,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(profileLogs) { log ->
                    val med = medications.find { it.id == log.medicationId }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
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
                                PillIcon(colorHex = med?.colorHex ?: "#8B7CF6")
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = med?.name ?: "Medication #${log.medicationId}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = TextPlum
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${log.scheduledDate} at ${log.scheduledTime} (${med?.dosage ?: ""})",
                                        fontSize = 13.sp,
                                        color = TextMuted
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (log.status == "TAKEN") PrimaryContainer else CardBorder
                            ) {
                                Text(
                                    text = log.status,
                                    color = if (log.status == "TAKEN") BubblegumViolet else TextMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
