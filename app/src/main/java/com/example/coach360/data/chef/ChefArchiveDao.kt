package com.example.coach360.data.chef

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChefArchiveDao {
    @Insert
    suspend fun insert(archive: ChefArchiveEntity)

    @Delete
    suspend fun delete(archive: ChefArchiveEntity)

    // Get all, newest first
    @Query("SELECT * FROM chef_archives ORDER BY id DESC")
    fun getAllArchives(): Flow<List<ChefArchiveEntity>>
}