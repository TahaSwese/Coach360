package com.example.coach360.ui.food

import android.content.Intent
import android.os.Bundle
import com.example.coach360.base.BaseActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.database.AppDatabase
import com.example.coach360.ui.components.Poppins
import com.example.coach360.utils.app.UserStore
import com.example.coach360.R
import kotlinx.coroutines.flow.first
import com.example.coach360.ui.components.FoodSearchScreenLayout

class FoodSearchScreen : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this) {
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        val database = AppDatabase.getDatabase(this)
        val userStore = UserStore(this)
        val factory = FoodViewModelFactory(database.foodDao(), userStore)

        setContent {
            MaterialTheme {

            val viewModel: FoodViewModel = viewModel(factory = factory)
            val searchResults by viewModel.searchResults.collectAsState()
            val isLoading by viewModel.isLoading.collectAsState()
            val context = LocalContext.current
            var showWelcomePopup by remember { mutableStateOf(false) }

            // LaunchedEffect to check the preference and show the popup once
            LaunchedEffect(Unit) {
                val hasShown = userStore.hasShownFoodWelcomePopup.first()
                if (!hasShown) {
                    showWelcomePopup = true
                    userStore.setHasShownFoodWelcomePopup(true)
                }
            }
            FoodSearchScreenLayout(
                screenTitle = "Add Food",
                foodList = searchResults,
                isLoading = isLoading,
                onSearchTriggered = { query -> viewModel.searchFoods(query) },
                onNavigateBack = { onBackPressedDispatcher.onBackPressed() },
                onFavoriteClick = { food -> viewModel.toggleFavorite(food) },
                onAddClick = { },
                onOpenFavorites = {
                    val intent = Intent(context, FavoriteFoodsActivity::class.java)
                    context.startActivity(intent)
                },
                onConfirmAdd = { food, amount, isUnit ->
                    viewModel.addFoodToLog(food, amount, isUnit)
                },
                onSaveFood = { food -> viewModel.saveOrUpdateFood(food) },
                onDeleteFood = { food -> viewModel.deleteFood(food) },
                onRestoreDefaults = { viewModel.restoreDefaultDatabase(context) }
            )

            // The one-time welcome popup
            if (showWelcomePopup) {
                AlertDialog(
                    onDismissRequest = {
                        showWelcomePopup = false
                    }, // Allows dismissing by clicking outside
                    title = { Text("Food Database",fontFamily = Poppins, fontWeight = FontWeight.Bold) },
                    text = {
                        Text(
                            "You can click on the 🍗 Icon to make your own custom food.",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { showWelcomePopup = false }) {
                            Text("Ok",fontFamily = Poppins, fontWeight = FontWeight.Bold)
                        }
                    },
                    containerColor = Color.White,
                    shape = RoundedCornerShape(16.dp)
                    )
                }
            }
        }
    }
}