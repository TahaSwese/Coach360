package com.example.coach360.data.weightlog

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface DailyLogDao {
    // Check if a log exists for specific date
    @Query("SELECT * FROM daily_logs WHERE date = :dateString LIMIT 1")
    suspend fun getLogByDate(dateString: String): DailyLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: DailyLogEntity)

    @Update
    suspend fun updateLog(log: DailyLogEntity)

    // (Optional) For future Reporting
    @Query("SELECT * FROM daily_logs")
    suspend fun getAllLogs(): List<DailyLogEntity>
}