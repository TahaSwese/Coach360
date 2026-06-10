package com.example.coach360.ui.food

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.base.BaseActivity
import com.example.coach360.database.AppDatabase
import com.example.coach360.language.AppTextLayout
import com.example.coach360.language.appstrings
import com.example.coach360.ui.components.FoodSearchScreenLayout
import com.example.coach360.utils.app.UserStore


class FavoriteFoodsActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(this)
        val userStore = UserStore(this)
        val factory = FoodViewModelFactory(database.foodDao(), userStore)

        setContent {
            AppTextLayout {
                val viewModel: FoodViewModel = viewModel(factory = factory)

                // 1. Collect all favorites from the DB
                val allFavorites by viewModel.favoriteFoods.collectAsState()

                // 2. Create a State for the Filter Query
                var localSearchQuery by remember { mutableStateOf("") }

                // 3. Logic: If query is empty, show all. If not, filter by name.
                val displayedList = if (localSearchQuery.isBlank()) {
                    allFavorites
                } else {
                    allFavorites.filter {
                        it.name.contains(localSearchQuery, ignoreCase = true)
                    }
                }
                FoodSearchScreenLayout(
                    screenTitle = appstrings.foodFavoritesTitle,
                    foodList = displayedList,
                    isLoading = false,
                    onSearchTriggered = { query -> localSearchQuery = query },
                    onNavigateBack = { finish() },
                    onFavoriteClick = { food -> viewModel.toggleFavorite(food) },
                    onAddClick = { _ -> }, // Added `_ ->` to clearly mark it expects a parameter
                    onOpenFavorites = { },
                    onConfirmAdd = { food, amount, isUnit ->
                        viewModel.addFoodToLog(food, amount, isUnit)
                        finish()
                    },
                    // Explicitly adding the empty default parameters so the compiler doesn't get confused!
                    onSaveFood = { _ -> },
                    onDeleteFood = { _ -> },
                    onRestoreDefaults = { },
                    isFavorites = true
                )
            }
        }
    }
}
