package com.example.coach360.data.body

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteExerciseDao {

    // Save a favorite (Replace if it already exists)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(exercise: FavoriteExerciseEntity)

    // Remove a favorite
    @Delete
    suspend fun deleteFavorite(exercise: FavoriteExerciseEntity)

    // Get all favorites (For the favorites page)
    @Query("SELECT * FROM favorite_exercises")
    fun getAllFavorites(): Flow<List<FavoriteExerciseEntity>>

    // Check if specific exercise is favorited (For the Heart icon state)
    @Query("SELECT EXISTS(SELECT 1 FROM favorite_exercises WHERE name = :name)")
    fun isFavorite(name: String): Flow<Boolean>
}