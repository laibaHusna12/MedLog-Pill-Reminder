package com.medlog.pilltracker.reminder.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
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
import com.medlog.pilltracker.reminder.app.ui.theme.*

@Composable
fun AddMedicationSheet(
    profileId: Long,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, Int, Int) -> Unit
) {
    var step by remember { mutableStateOf(1) }
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("50 mg") }
    var type by remember { mutableStateOf("tablet") }
    var colorHex by remember { mutableStateOf("#8B7CF6") }
    var scheduleType by remember { mutableStateOf("EVERY_DAY") }
    var timeInput by remember { mutableStateOf("08:00") }
    var inventory by remember { mutableStateOf("30") }
    var refillThreshold by remember { mutableStateOf("5") }

    val types = listOf("tablet", "capsule", "liquid", "drops", "inhaler")
    val colors = listOf("#8B7CF6", "#FFB84D", "#FF8FB1", "#34C79A", "#FF6B81")
    val stepTitles = listOf("Details", "Appearance", "Schedule", "Refill")

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = CreamBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                // Top Bar with Title & Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Add Medication",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPlum
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .background(CardBackground, CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextPlum)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Step Indicator Bars
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (i in 1..4) {
                        val isCurrent = step == i
                        val isPassed = step > i
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (isCurrent || isPassed) {
                                        Brush.linearGradient(colors = listOf(ButtonGradientStart, ButtonGradientEnd))
                                    } else {
                                        androidx.compose.ui.graphics.SolidColor(PrimaryContainer)
                                    }
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Step $step of 4: ${stepTitles[step - 1]}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BubblegumViolet
                )

                Spacer(modifier = Modifier.height(24.dp))

                val textFieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BubblegumViolet,
                    unfocusedBorderColor = CardBorder,
                    focusedLabelColor = BubblegumViolet,
                    cursorColor = BubblegumViolet,
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground
                )

                when (step) {
                    1 -> {
                        Text("Medication Details", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPlum)
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Medication Name (e.g. Vitamin D)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = textFieldColors
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = dosage,
                            onValueChange = { dosage = it },
                            label = { Text("Dosage (e.g. 50 mg, 5 ml)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = textFieldColors
                        )
                    }
                    2 -> {
                        Text("Appearance & Color", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPlum)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Select Type:", fontWeight = FontWeight.Medium, color = TextMuted)
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(types) { t ->
                                val selected = type == t
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (selected) BubblegumViolet else CardBackground,
                                    modifier = Modifier.clickable { type = t },
                                    shadowElevation = if (selected) 4.dp else 0.dp
                                ) {
                                    Text(
                                        text = t.replaceFirstChar { it.uppercase() },
                                        color = if (selected) Color.White else TextPlum,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text("Select Color:", fontWeight = FontWeight.Medium, color = TextMuted)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            colors.forEach { hex ->
                                val c = try { Color(android.graphics.Color.parseColor(hex)) } catch (e: Exception) { BubblegumViolet }
                                val selected = colorHex == hex
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(c)
                                        .clickable { colorHex = hex },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(Color.White)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    3 -> {
                        Text("Schedule & Time", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPlum)
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            listOf("EVERY_DAY" to "Every day", "PRN" to "As needed").forEach { (key, label) ->
                                val selected = scheduleType == key
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (selected) BubblegumViolet else CardBackground,
                                    modifier = Modifier.clickable { scheduleType = key },
                                    shadowElevation = if (selected) 4.dp else 0.dp
                                ) {
                                    Text(
                                        text = label,
                                        color = if (selected) Color.White else TextPlum,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        OutlinedTextField(
                            value = timeInput,
                            onValueChange = { timeInput = it },
                            label = { Text("Time (HH:mm, e.g. 08:00)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = textFieldColors
                        )
                    }
                    4 -> {
                        Text("Refill & Inventory Tracking", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPlum)
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = inventory,
                            onValueChange = { inventory = it },
                            label = { Text("Current Inventory Count") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = textFieldColors
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = refillThreshold,
                            onValueChange = { refillThreshold = it },
                            label = { Text("Remind when X left") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = textFieldColors
                        )
                    }
                }
            }

            // Bottom Navigation Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 1) {
                    Button(
                        onClick = { step-- },
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryContainer),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Text("Back", color = TextPlum, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Button(
                    onClick = {
                        if (step < 4) {
                            step++
                        } else {
                            onSave(
                                name,
                                dosage,
                                type,
                                colorHex,
                                scheduleType,
                                "1,2,3,4,5,6,7",
                                timeInput,
                                inventory.toIntOrNull() ?: 30,
                                refillThreshold.toIntOrNull() ?: 5
                            )
                        }
                    },
                    modifier = Modifier
                        .height(50.dp)
                        .clip(RoundedCornerShape(28.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .background(
                                Brush.linearGradient(colors = listOf(ButtonGradientStart, ButtonGradientEnd)),
                                shape = RoundedCornerShape(28.dp)
                            )
                            .padding(horizontal = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (step == 4) "Save Medication" else "Next",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}
