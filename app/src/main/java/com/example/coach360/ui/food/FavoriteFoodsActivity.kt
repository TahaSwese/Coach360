package com.example.coach360.ui.food

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.data.food.FoodDatabase
import com.example.coach360.utils.UserStore


class FavoriteFoodsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = FoodDatabase.getDatabase(this)
        val userStore = UserStore(this)
        val factory = FoodViewModelFactory(database.foodDao(), userStore)

        setContent {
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
                screenTitle = "Favorites",
                foodList = displayedList, // Pass the Filtered List
                isLoading = false,
                // 4. Update the local query when user types
                onSearchTriggered = { query ->
                    localSearchQuery = query
                },
                onNavigateBack = { finish() },
                onFavoriteClick = { food -> viewModel.toggleFavorite(food) },
                onAddClick = {},
                onOpenFavorites = { /* Already here */ },
                onConfirmAdd = { food, amount, isUnit ->
                    viewModel.addFoodToLog(food, amount, isUnit)
                    finish()
                }
            )
        }
    }
}
