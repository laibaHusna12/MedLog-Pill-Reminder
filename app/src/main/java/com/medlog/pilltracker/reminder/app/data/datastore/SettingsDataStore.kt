package com.medlog.pilltracker.reminder.app.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore by preferencesDataStore(name = "settings")

@Singleton
class SettingsDataStore @Inject constructor(@ApplicationContext private val context: Context) {

    object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val ALARM_SOUND = stringPreferencesKey("alarm_sound")
        val MUTE_DURATION = stringPreferencesKey("mute_duration")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val IS_PRO = booleanPreferencesKey("is_pro")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val SELECTED_PROFILE_ID = longPreferencesKey("selected_profile_id")
    }

    val darkModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[Keys.DARK_MODE] ?: false }
    val alarmSoundFlow: Flow<String> = context.dataStore.data.map { prefs -> prefs[Keys.ALARM_SOUND] ?: "Default chime" }
    val muteDurationFlow: Flow<String> = context.dataStore.data.map { prefs -> prefs[Keys.MUTE_DURATION] ?: "Off" }
    val vibrationEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[Keys.VIBRATION_ENABLED] ?: true }
    val isProFlow: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[Keys.IS_PRO] ?: false }
    val onboardingCompletedFlow: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[Keys.ONBOARDING_COMPLETED] ?: false }
    val selectedProfileIdFlow: Flow<Long> = context.dataStore.data.map { prefs -> prefs[Keys.SELECTED_PROFILE_ID] ?: 1L }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.DARK_MODE] = enabled }
    }

    suspend fun setAlarmSound(sound: String) {
        context.dataStore.edit { prefs -> prefs[Keys.ALARM_SOUND] = sound }
    }

    suspend fun setMuteDuration(duration: String) {
        context.dataStore.edit { prefs -> prefs[Keys.MUTE_DURATION] = duration }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setIsPro(isPro: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.IS_PRO] = isPro }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setSelectedProfileId(id: Long) {
        context.dataStore.edit { prefs -> prefs[Keys.SELECTED_PROFILE_ID] = id }
    }
}
