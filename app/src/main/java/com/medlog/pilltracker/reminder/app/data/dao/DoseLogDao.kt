package com.medlog.pilltracker.reminder.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.medlog.pilltracker.reminder.app.data.entity.DoseLog
import kotlinx.coroutines.flow.Flow

@Dao
interface DoseLogDao {
    @Query("SELECT * FROM dose_logs WHERE scheduledDate = :date")
    fun getDoseLogsForDate(date: String): Flow<List<DoseLog>>

    @Query("SELECT * FROM dose_logs WHERE medicationId = :medId AND scheduledDate = :date AND scheduledTime = :time LIMIT 1")
    suspend fun getDoseLog(medId: Long, date: String, time: String): DoseLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoseLog(log: DoseLog): Long

    @Update
    suspend fun updateDoseLog(log: DoseLog)

    @Query("SELECT * FROM dose_logs WHERE profileId = :profileId")
    fun getDoseLogsForProfile(profileId: Long): Flow<List<DoseLog>>

    @Query("SELECT * FROM dose_logs ORDER BY id DESC")
    fun getAllDoseLogs(): Flow<List<DoseLog>>

    @Query("DELETE FROM dose_logs WHERE profileId = :profileId")
    suspend fun deleteDoseLogsForProfile(profileId: Long)
}
