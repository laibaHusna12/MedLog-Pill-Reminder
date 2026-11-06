package com.medlog.pilltracker.reminder.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dose_logs")
data class DoseLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val medicationId: Long,
    val profileId: Long,
    val scheduledDate: String, // "YYYY-MM-DD"
    val scheduledTime: String, // "HH:mm"
    val status: String, // "TAKEN", "MISSED", "SKIPPED", "PENDING"
    val takenAtTimestamp: Long? = null
)
