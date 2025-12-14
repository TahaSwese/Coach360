package com.example.coach360.ui.food

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.data.food.FoodDatabase
import com.example.coach360.data.food.FoodEntity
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

@Preview(showBackground = true)
@Composable
fun FavoriteFoodsActivityPreview() {
    // Provide some sample data for the preview
    val sampleFoodList = listOf(
        FoodEntity(id = 1, name = "Apple", calories = 95.00, protein = 0.5, carbs = 25.00, fat = 0.3, isFavorite = true),
        FoodEntity(id = 2, name = "Banana", calories = 105.00, protein = 1.3, carbs = 27.00, fat = 0.3, isFavorite = true),
        FoodEntity(id = 3, name = "Chicken Breast", calories = 165.00, protein = 31.0, carbs = 0.0, fat = 3.6, isFavorite = true),
        FoodEntity(id = 4, name = "Broccoli", calories = 55.00, protein = 3.7, carbs = 11.2, fat = 0.6, isFavorite = true)
    )

    FoodSearchScreenLayout(
        screenTitle = "Favorites",
        foodList = sampleFoodList,
        isLoading = false,
        onSearchTriggered = { query ->
            // In a real scenario, this would filter the list
            println("Search query: $query")
        },
        onNavigateBack = { /* Handle back navigation in preview */ },
        onFavoriteClick = { food ->
            println("Toggled favorite for: ${food.name}")
        },
        onAddClick = { /* Handle add click in preview */ },
        onOpenFavorites = { /* Already on favorites screen */ },
        onConfirmAdd = { food, amount, isUnit ->
            println("Added $amount of ${food.name} to log (isUnit: $isUnit)")
        }
    )
}
