package com.medlog.pilltracker.reminder.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.medlog.pilltracker.reminder.app.alarm.AlarmScheduler
import com.medlog.pilltracker.reminder.app.data.dao.DoseLogDao
import com.medlog.pilltracker.reminder.app.data.dao.MedicationDao
import com.medlog.pilltracker.reminder.app.data.dao.ProfileDao
import com.medlog.pilltracker.reminder.app.data.datastore.SettingsDataStore
import com.medlog.pilltracker.reminder.app.data.entity.DoseLog
import com.medlog.pilltracker.reminder.app.data.entity.Medication
import com.medlog.pilltracker.reminder.app.data.entity.Profile
import com.medlog.pilltracker.reminder.app.export.PdfExporter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class MedViewModel @Inject constructor(
    application: Application,
    private val profileDao: ProfileDao,
    private val medicationDao: MedicationDao,
    private val doseLogDao: DoseLogDao,
    private val settingsDataStore: SettingsDataStore
) : AndroidViewModel(application) {

    val profiles: StateFlow<List<Profile>> = profileDao.getAllProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedProfileId: StateFlow<Long> = settingsDataStore.selectedProfileIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1L)

    val isPro: StateFlow<Boolean> = settingsDataStore.isProFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val darkMode: StateFlow<Boolean> = settingsDataStore.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val alarmSound: StateFlow<String> = settingsDataStore.alarmSoundFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Default chime")

    val muteDuration: StateFlow<String> = settingsDataStore.muteDurationFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Off")

    val vibrationEnabled: StateFlow<Boolean> = settingsDataStore.vibrationEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val onboardingCompleted: StateFlow<Boolean> = settingsDataStore.onboardingCompletedFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _selectedDate = MutableStateFlow(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    val medications: StateFlow<List<Medication>> = medicationDao.getAllActiveMedications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val doseLogs: StateFlow<List<DoseLog>> = _selectedDate.flatMapLatest { date ->
        doseLogDao.getDoseLogsForDate(date)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDoseLogs: StateFlow<List<DoseLog>> = doseLogDao.getAllDoseLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val alarmScheduler = AlarmScheduler(application)
    private val pdfExporter = PdfExporter(application)

    init {
        viewModelScope.launch {
            // Reset onboarding completion state so onboarding appears for testing/viewing
            settingsDataStore.setOnboardingCompleted(false)
        }
    }

    fun setSelectedProfileId(id: Long) {
        viewModelScope.launch {
            settingsDataStore.setSelectedProfileId(id)
        }
    }

    fun setSelectedDate(date: String) {
        _selectedDate.value = date
    }

    fun setOnboardingCompleted(completed: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setOnboardingCompleted(completed)
        }
    }

    fun resetOnboarding() {
        viewModelScope.launch {
            settingsDataStore.setOnboardingCompleted(false)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setDarkMode(enabled)
        }
    }

    fun setAlarmSound(sound: String) {
        viewModelScope.launch {
            settingsDataStore.setAlarmSound(sound)
        }
    }

    fun setMuteDuration(duration: String) {
        viewModelScope.launch {
            settingsDataStore.setMuteDuration(duration)
        }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setVibrationEnabled(enabled)
        }
    }

    fun setIsPro(isPro: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setIsPro(isPro)
        }
    }

    fun addProfile(name: String, colorHex: String, emoji: String) {
        viewModelScope.launch {
            profileDao.insertProfile(Profile(name = name, colorHex = colorHex, avatarEmoji = emoji))
        }
    }

    fun deleteProfile(profile: Profile) {
        viewModelScope.launch {
            medicationDao.deleteMedicationsForProfile(profile.id)
            doseLogDao.deleteDoseLogsForProfile(profile.id)
            profileDao.deleteProfile(profile)
            val currentProfiles = profiles.value.filter { it.id != profile.id }
            if (currentProfiles.isNotEmpty() && selectedProfileId.value == profile.id) {
                settingsDataStore.setSelectedProfileId(currentProfiles.first().id)
            }
        }
    }

    fun addMedication(
        profileId: Long,
        name: String,
        dosage: String,
        type: String,
        colorHex: String,
        scheduleType: String,
        daysOfWeek: String,
        times: String,
        inventory: Int,
        refillThreshold: Int
    ) {
        viewModelScope.launch {
            val medId = medicationDao.insertMedication(
                Medication(
                    profileId = profileId,
                    name = name,
                    dosage = dosage,
                    type = type,
                    colorHex = colorHex,
                    scheduleType = scheduleType,
                    daysOfWeek = daysOfWeek,
                    times = times,
                    inventory = inventory,
                    refillThreshold = refillThreshold
                )
            )

            // Schedule alarms for each time
            val timeList = times.split(",")
            for ((index, timeStr) in timeList.withIndex()) {
                val parts = timeStr.split(":")
                if (parts.size == 2) {
                    val hour = parts[0].toIntOrNull() ?: 8
                    val minute = parts[1].toIntOrNull() ?: 0
                    val calendar = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, hour)
                        set(Calendar.MINUTE, minute)
                        set(Calendar.SECOND, 0)
                        if (before(Calendar.getInstance())) {
                            add(Calendar.DAY_OF_YEAR, 1)
                        }
                    }
                    alarmScheduler.scheduleAlarm(medId, name, dosage, calendar.timeInMillis, (medId * 100 + index).toInt())
                }
            }
        }
    }

    fun toggleDoseStatus(medication: Medication, time: String) {
        viewModelScope.launch {
            val date = _selectedDate.value
            val existing = doseLogDao.getDoseLog(medication.id, date, time)
            if (existing != null) {
                val newStatus = if (existing.status == "TAKEN") "PENDING" else "TAKEN"
                val updated = existing.copy(status = newStatus, takenAtTimestamp = if (newStatus == "TAKEN") System.currentTimeMillis() else null)
                doseLogDao.updateDoseLog(updated)
            } else {
                doseLogDao.insertDoseLog(
                    DoseLog(
                        medicationId = medication.id,
                        profileId = medication.profileId,
                        scheduledDate = date,
                        scheduledTime = time,
                        status = "TAKEN",
                        takenAtTimestamp = System.currentTimeMillis()
                    )
                )
                // Decrement inventory
                if (medication.inventory > 0) {
                    medicationDao.updateMedication(medication.copy(inventory = medication.inventory - 1))
                }
            }
        }
    }

    fun exportPdfForProfile(profile: Profile) {
        val meds = medications.value.filter { it.profileId == profile.id }
        pdfExporter.exportMedicationReport(profile, meds)
    }
}
