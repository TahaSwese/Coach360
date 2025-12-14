package com.example.coach360.ui.food

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.coach360.data.food.FoodDao
import com.example.coach360.data.food.FoodEntity
import com.example.coach360.utils.UserStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class FoodViewModel(
    private val foodDao: FoodDao,
    private val userStore: UserStore
) : ViewModel() {

    private val _searchResults = MutableStateFlow<List<FoodEntity>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _favoriteFoods = MutableStateFlow<List<FoodEntity>>(emptyList())
    val favoriteFoods = _favoriteFoods.asStateFlow()

    private var defaultListJob: Job? = null

    // Track what the user is currently searching
    private var currentQuery: String = ""

    init {
        loadInitialFoods()

        // Listen to Favorites Database updates live
        viewModelScope.launch {
            foodDao.getFavoriteFoods().collectLatest { favList ->
                _favoriteFoods.value = favList
            }
        }
    }

    private fun loadInitialFoods() {
        defaultListJob?.cancel()
        currentQuery = "" // Reset query

        defaultListJob = viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            foodDao.getAllFoodsLimit(50).collect { list ->
                _searchResults.value = list
                _isLoading.value = false
            }
        }
    }

    // --- Search Logic ---

    fun searchFoods(query: String) {
        currentQuery = query

        if (query.isBlank()) {
            if (defaultListJob?.isActive != true) {
                loadInitialFoods()
            }
            return
        }

        defaultListJob?.cancel()

        viewModelScope.launch(Dispatchers.IO) {
            val results = foodDao.searchFoods("%$query%")
            _searchResults.value = results
        }
    }

    // --- Actions ---

    fun toggleFavorite(food: FoodEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val newStatus = !food.isFavorite
            foodDao.updateFavorite(food.id, newStatus)

            // Manual UI Update to turn heart red immediately
            val currentList = _searchResults.value.toMutableList()
            val index = currentList.indexOfFirst { it.id == food.id }
            if (index != -1) {
                currentList[index] = currentList[index].copy(isFavorite = newStatus)
                _searchResults.value = currentList
            }
        }
    }

    fun saveOrUpdateFood(food: FoodEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            if (food.id == 0) {
                foodDao.insertFood(food)
            } else {
                foodDao.updateFood(food)
            }
            // Reload the list
            refreshAfterChange()
        }
    }

    fun deleteFood(food: FoodEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            // 1. Delete from DB
            foodDao.deleteFood(food)

            // 2. Remove from screen immediately (Visual Speedup)
            val currentList = _searchResults.value.toMutableList()
            currentList.removeAll { it.id == food.id }
            _searchResults.value = currentList

            // 3. Ensure logic is synced
            refreshAfterChange()
        }
    }
    private suspend fun refreshAfterChange() {
        if (currentQuery.isNotBlank()) {
            // Re-run the active search
            val updatedList = foodDao.searchFoods("%$currentQuery%")
            _searchResults.value = updatedList
        } else {
            // Check if default list is running
            if (defaultListJob?.isActive != true) {
                loadInitialFoods()
            }
        }
    }

    // --- Adding Calories Logic ---
    fun addFoodToLog(food: FoodEntity, amount: Double, isUnitMode: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val multiplier: Double = if (isUnitMode && food.unitWeight != null) {
                (amount * food.unitWeight) / 100.0
            } else {
                amount / 100.0
            }

            val addedCalories = (food.calories * multiplier).toInt()
            val addedProtein = (food.protein * multiplier)
            val addedCarbs = (food.carbs * multiplier)
            val addedFat = (food.fat * multiplier)

            userStore.updateUserData { currentUser ->
                currentUser.copy(
                    consumedCalories = currentUser.consumedCalories + addedCalories,
                    consumedProtein = currentUser.consumedProtein + addedProtein,
                    consumedCarbs = currentUser.consumedCarbs + addedCarbs,
                    consumedFats = currentUser.consumedFats + addedFat
                )
            }
        }
    }
}

class FoodViewModelFactory(
    private val foodDao: FoodDao,
    private val userStore: UserStore
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FoodViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FoodViewModel(foodDao, userStore) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}