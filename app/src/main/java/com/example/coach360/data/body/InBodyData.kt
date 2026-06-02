package com.example.coach360.data.body

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "inbody_records")
data class InBodyEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val filePath: String,
    val dateAdded: String,
    val timestamp: Long,
    val userId: String
)

@Dao
interface InBodyDao {
    @Query("SELECT * FROM inbody_records WHERE userId = :userId ORDER BY timestamp DESC")
    fun getUserRecords(userId: String): Flow<List<InBodyEntity>>

    @Insert
    suspend fun insertRecord(record: InBodyEntity): Long

    @Query("UPDATE inbody_records SET filePath = :newPath WHERE id = :id")
    suspend fun updateFilePath(id: Int, newPath: String)

    @Delete
    suspend fun deleteRecord(record: InBodyEntity)
}