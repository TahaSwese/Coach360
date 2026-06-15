package com.example.coach360.ui.chef

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.ui.components.BottomNavScreen
import com.example.coach360.ui.components.MainBottomBar
import com.example.coach360.ui.dashboard.MainActivity
import com.example.coach360.ui.reports.ReportsActivity
import com.example.coach360.R
import com.example.coach360.ui.gyms.GymNfcService
import com.example.coach360.base.BaseActivity
import com.example.coach360.language.AppTextLayout
import com.example.coach360.language.appstrings
import com.example.coach360.ui.components.AppTopBar
import com.example.coach360.ui.components.MainChefScreen
import com.example.coach360.ui.components.SavedRecipesScreen
import com.example.coach360.ui.components.V0Background
import com.example.coach360.ui.components.V0Emerald

class ChefActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AppTextLayout {
                ChefScreenContent(onBack = {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    finish()
                })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("DEPRECATION")
@Composable
fun ChefScreenContent(onBack: () -> Unit) {
    BackHandler { onBack() }
    val viewModel: ChefAIViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Navigation State (False = Main Screen, True = Archive Screen)
    var showArchive by remember { mutableStateOf(false) }

    // --- NAVIGATION LOGIC ---
    fun navToHome() {
        val intent = Intent(context, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        context.startActivity(intent)
        (context as? BaseActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }
    fun navToReports() {
        val intent = Intent(context, ReportsActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        context.startActivity(intent)
        (context as? BaseActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }
    fun navToChef() { /* Already Here */ }
    fun navToAbout() {
        val intent = Intent(context, GymNfcService::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        context.startActivity(intent)
        (context as? BaseActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }

    BackHandler {
        navToHome()
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (showArchive) appstrings.chefSavedRecipes else appstrings.chefSmartAI,
                onBack = { if (showArchive) showArchive = false else navToHome() },
                actions = {
                    if (!showArchive) {
                        IconButton(onClick = { showArchive = true }) {
                            Icon(Icons.Default.Bookmarks, contentDescription = "Saved", tint = V0Emerald) //<- keep this the same
                        }
                    }
                }
            )
        },
        containerColor = V0Background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Box(modifier = Modifier.navigationBarsPadding()) {
                MainBottomBar(
                    currentScreen = BottomNavScreen.CHEF,
                    onHomeClick = { navToHome() },
                    onReportsClick = { navToReports() },
                    onChefClick = { navToChef() },
                    onCoachesClick = {
                        val intent = Intent(context, com.example.coach360.ui.chat.ChatScreen::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        context.startActivity(intent)
                        (context as? android.app.Activity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    },
                    onAboutClick = { navToAbout() }
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (showArchive) {
                // Show Archive Screen
                SavedRecipesScreen(viewModel)
            } else {
                // Show Main AI Screen
                MainChefScreen(viewModel, context, uiState)
            }
        }
    }
}
