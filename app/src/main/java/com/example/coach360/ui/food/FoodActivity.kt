package com.example.coach360.ui.food

import android.content.Intent
import android.os.Bundle
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.R
import com.example.coach360.base.BaseActivity
import com.example.coach360.database.AppDatabase
import com.example.coach360.language.AppTextLayout
import com.example.coach360.language.appstrings
import com.example.coach360.theme.ThemeColors.TextPrimary
import com.example.coach360.theme.ThemeColors.TextSecondary
import com.example.coach360.components.AppFont
import com.example.coach360.components.FoodSearchScreenLayout
import com.example.coach360.components.V0Surface
import com.example.coach360.utils.app.UserStore
import kotlinx.coroutines.flow.first

class FoodActivity : BaseActivity() {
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
            AppTextLayout {

            val viewModel: FoodViewModel = viewModel(factory = factory)
            val searchResults by viewModel.searchResults.collectAsState()
            val isLoading by viewModel.isLoading.collectAsState()
            val currentLimit by viewModel.currentLimit.collectAsState()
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
                screenTitle = appstrings.foodAddFood,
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
                onRestoreDefaults = { viewModel.restoreDefaultDatabase(context) },
                currentLimit = currentLimit,
                onShowMoreClick = { viewModel.loadMoreFoods() }
            )

            // The one-time welcome popup
            if (showWelcomePopup) {
                AlertDialog(
                    onDismissRequest = {
                        showWelcomePopup = false
                    }, // Allows dismissing by clicking outside
                    title = { Text(appstrings.mainFoodTitle,fontFamily = AppFont, fontWeight = FontWeight.Bold, color = TextPrimary) },
                    text = {
                        Text(
                            appstrings.foodWelcomeText,
                            fontFamily = AppFont,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { showWelcomePopup = false }) {
                            Text(appstrings.chatOk,fontFamily = AppFont, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                        }
                    },
                    containerColor = V0Surface,
                    shape = RoundedCornerShape(16.dp)
                    )
                }
            }
        }
    }
}