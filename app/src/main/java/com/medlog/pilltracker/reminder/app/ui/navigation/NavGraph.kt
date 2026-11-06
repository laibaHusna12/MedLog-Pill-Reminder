package com.medlog.pilltracker.reminder.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.medlog.pilltracker.reminder.app.ui.screens.*
import com.medlog.pilltracker.reminder.app.ui.viewmodel.MedViewModel

@Composable
fun NavGraph(viewModel: MedViewModel) {
    val navController = rememberNavController()

    val profiles by viewModel.profiles.collectAsState()
    val selectedProfileId by viewModel.selectedProfileId.collectAsState()
    val medications by viewModel.medications.collectAsState()
    val doseLogs by viewModel.doseLogs.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val isPro by viewModel.isPro.collectAsState()
    val alarmSound by viewModel.alarmSound.collectAsState()
    val muteDuration by viewModel.muteDuration.collectAsState()
    val vibrationEnabled by viewModel.vibrationEnabled.collectAsState()
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsState()

    val startDest = "splash"

    NavHost(navController = navController, startDestination = startDest) {
        composable("splash") {
            SplashScreen(
                onTimeout = {
                    val dest = if (onboardingCompleted) "home" else "onboarding"
                    navController.navigate(dest) {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }
        composable("onboarding") {
            OnboardingScreen(
                onFinish = {
                    viewModel.setOnboardingCompleted(true)
                    navController.navigate("home") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }
        composable("home") {
            HomeScreen(
                profiles = profiles,
                selectedProfileId = selectedProfileId,
                medications = medications,
                doseLogs = doseLogs,
                selectedDate = selectedDate,
                onSelectProfile = { viewModel.setSelectedProfileId(it) },
                onSelectDate = { viewModel.setSelectedDate(it) },
                onToggleDose = { med, time -> viewModel.toggleDoseStatus(med, time) },
                onAddMedClick = { navController.navigate("add_med") },
                onNavigateToHistory = { navController.navigate("history") },
                onNavigateToSettings = { navController.navigate("settings") }
            )
        }
        composable("add_med") {
            AddMedicationSheet(
                profileId = selectedProfileId,
                onDismiss = { navController.popBackStack() },
                onSave = { name, dosage, type, colorHex, scheduleType, daysOfWeek, times, inventory, threshold ->
                    viewModel.addMedication(
                        profileId = selectedProfileId,
                        name = name,
                        dosage = dosage,
                        type = type,
                        colorHex = colorHex,
                        scheduleType = scheduleType,
                        daysOfWeek = daysOfWeek,
                        times = times,
                        inventory = inventory,
                        refillThreshold = threshold
                    )
                    navController.popBackStack()
                }
            )
        }
        composable("history") {
            val selectedProfile = profiles.find { it.id == selectedProfileId }
            val allDoseLogs by viewModel.allDoseLogs.collectAsState()
            HistoryScreen(
                selectedProfile = selectedProfile,
                allDoseLogs = allDoseLogs,
                medications = medications,
                onBack = { navController.popBackStack() }
            )
        }
        composable("settings") {
            SettingsScreen(
                profiles = profiles,
                isPro = isPro,
                alarmSound = alarmSound,
                muteDuration = muteDuration,
                vibrationEnabled = vibrationEnabled,
                onSetAlarmSound = { viewModel.setAlarmSound(it) },
                onSetMuteDuration = { viewModel.setMuteDuration(it) },
                onSetVibrationEnabled = { viewModel.setVibrationEnabled(it) },
                onAddProfile = { name, color, emoji -> viewModel.addProfile(name, color, emoji) },
                onDeleteProfile = { viewModel.deleteProfile(it) },
                onUpgradePro = { viewModel.setIsPro(true) },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
