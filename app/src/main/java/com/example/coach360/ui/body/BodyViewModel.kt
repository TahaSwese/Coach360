package com.example.coach360.ui.body

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.coach360.data.body.Exercise
import com.example.coach360.data.body.FavoriteExerciseEntity
import com.example.coach360.database.AppDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class BodyViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).favoriteExerciseDao()

    // This variable holds the list of ALL favorite exercises for the favorites screen

    val allFavorites: Flow<List<FavoriteExerciseEntity>> = dao.getAllFavorites()

    // Function to Toggle Favorite State

    fun toggleFavorite(exercise: Exercise, isCurrentlyFavorite: Boolean) {
        viewModelScope.launch {
            val entity = FavoriteExerciseEntity(
                name = exercise.name,
                description = exercise.description,
                imageRes = exercise.imageRes
            )

            if (isCurrentlyFavorite) {
                dao.deleteFavorite(entity)
            } else {
                dao.insertFavorite(entity)
            }
        }
    }

    // Check if an individual exercise is favorited (used in the Detail list)

    fun isExerciseFavorite(name: String): Flow<Boolean> {
        return dao.isFavorite(name)
    }
}