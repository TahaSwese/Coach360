package com.example.coach360.data.food

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(foods: List<FoodEntity>)

    @Query("SELECT * FROM foods WHERE name LIKE :query LIMIT 50")
    suspend fun searchFoods(query: String): List<FoodEntity>

    @Query("SELECT * FROM foods LIMIT :limit")
    fun getAllFoodsLimit(limit: Int): Flow<List<FoodEntity>>

    // NEW: Get only favorites
    @Query("SELECT * FROM foods WHERE isFavorite = 1")
    fun getFavoriteFoods(): Flow<List<FoodEntity>>

    // NEW: Toggle Favorite Status
    @Query("UPDATE foods SET isFavorite = :isFav WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFav: Boolean)

    @Query("SELECT COUNT(*) FROM foods")
    suspend fun getFoodCount(): Int

    @Query("DELETE FROM foods")
    suspend fun deleteAll()
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(food: FoodEntity)

    @Update
    suspend fun updateFood(food: FoodEntity)

    @Delete
    suspend fun deleteFood(food: FoodEntity)
}