package com.medlog.pilltracker.reminder.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class Profile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val colorHex: String, // e.g. #8B7CF6, #FFB84D, #FF8FB1
    val avatarEmoji: String = "👤"
)
