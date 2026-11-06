package com.medlog.pilltracker.reminder.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medications")
data class Medication(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val profileId: Long,
    val name: String,
    val dosage: String, // e.g. "50 mg", "5 ml"
    val type: String, // "tablet", "capsule", "liquid", "drops", "inhaler"
    val colorHex: String,
    val scheduleType: String, // "EVERY_DAY", "SPECIFIC_DAYS", "PRN"
    val daysOfWeek: String, // comma separated e.g. "1,2,3,4,5,6,7"
    val times: String, // comma separated e.g. "08:00,20:00"
    val inventory: Int = 30,
    val refillThreshold: Int = 5,
    val active: Boolean = true
)
