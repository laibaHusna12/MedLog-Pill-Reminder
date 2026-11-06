package com.medlog.pilltracker.reminder.app.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.medlog.pilltracker.reminder.app.data.dao.DoseLogDao
import com.medlog.pilltracker.reminder.app.data.dao.MedicationDao
import com.medlog.pilltracker.reminder.app.data.dao.ProfileDao
import com.medlog.pilltracker.reminder.app.data.entity.DoseLog
import com.medlog.pilltracker.reminder.app.data.entity.Medication
import com.medlog.pilltracker.reminder.app.data.entity.Profile

@Database(entities = [Profile::class, Medication::class, DoseLog::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun medicationDao(): MedicationDao
    abstract fun doseLogDao(): DoseLogDao
}
