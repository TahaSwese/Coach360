package com.example.coach360.ui.dashboard

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coach360.R
import com.example.coach360.database.AppDatabase
import com.example.coach360.ui.about.AboutActivity
import com.example.coach360.ui.ai.ChefActivity
import com.example.coach360.ui.body.BodyActivity
import com.example.coach360.ui.components.*
import com.example.coach360.ui.food.FoodSearchScreen
import com.example.coach360.ui.gallery.GalleryActivity
import com.example.coach360.ui.navigation.NavigationActivity
import com.example.coach360.ui.reports.ReportsActivity
import com.example.coach360.ui.settings.SettingsActivity
import com.example.coach360.ui.weight.WeightActivity
import com.example.coach360.utils.CalorieEngine
import com.example.coach360.utils.DayCycleManager
import com.example.coach360.utils.UserData
import com.example.coach360.utils.UserStore

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val userStore = UserStore(this)
        val database = AppDatabase.getDatabase(this)
        DayCycleManager.checkAutomaticNewDay(this, userStore, database.dailyLogDao())

        setContent {
            MaterialTheme {
                val userState by userStore.userFlow.collectAsState(initial = UserData())
                val targets = remember(userState) {
                    CalorieEngine.calculateTargets(userState)
                }
                val context = LocalContext.current

                MainDashboardScreen(
                    username = userState.username,
                    gender = userState.gender,
                    currentCalories = userState.consumedCalories,
                    targetCalories = targets.calories,
                    currentProtein = userState.consumedProtein.toInt(),
                    targetProtein = targets.protein,
                    currentCarbs = userState.consumedCarbs.toInt(),
                    targetCarbs = targets.carbs,
                    currentFats = userState.consumedFats.toInt(),
                    targetFats = targets.fats,

                    onFoodClick = {
                        context.startActivity(Intent(context, FoodSearchScreen::class.java))
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    },
                    onWeightClick = {
                        context.startActivity(Intent(context, WeightActivity::class.java))
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    },
                    onSettingsClick = {
                        context.startActivity(Intent(context, SettingsActivity::class.java))
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    },
                    onReportsClick = {
                        val intent = Intent(context, ReportsActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        context.startActivity(intent)
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    },
                    onChefClick = {
                        val intent = Intent(context, ChefActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        context.startActivity(intent)
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    },
                    onBodyClick = {
                        context.startActivity(Intent(context, BodyActivity::class.java))
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    },
                    onNavClick = {
                        context.startActivity(Intent(context, NavigationActivity::class.java))
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    },
                    onGalleryClick = {
                        context.startActivity(Intent(context, GalleryActivity::class.java))
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    },
                    onAboutClick = {
                        val intent = Intent(context, AboutActivity::class.java)
                        context.startActivity(intent)
                        (context as? android.app.Activity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    }
                )
            }
        }
    }
}

// --- COMPOSE SCREEN ---

@Composable
fun MainDashboardScreen(
    username: String,
    gender: String,
    currentCalories: Int,
    targetCalories: Int,
    currentProtein: Int,
    targetProtein: Int,
    currentCarbs: Int,
    targetCarbs: Int,
    currentFats: Int,
    targetFats: Int,
    onFoodClick: () -> Unit,
    onAboutClick: () -> Unit,
    onWeightClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onReportsClick: () -> Unit,
    onChefClick: () -> Unit,
    onBodyClick: () -> Unit,
    onNavClick: () -> Unit,
    onGalleryClick: () -> Unit
) {
    val userIconRes = if (gender.trim().equals("Female", ignoreCase = true))
        R.drawable.ic_female else R.drawable.ic_male

    val calorieProgress = if (targetCalories > 0)
        (currentCalories.toFloat() / targetCalories.toFloat()) * 100f else 0f

        // USE SCAFFOLD (Standardized Layout Structure)
        Scaffold(
            containerColor = Color(0xFFF8F9FA),
            topBar = {
                DashboardTopBar(
                    username = username,
                    userIconRes = userIconRes,
                    onSettingsClick = onSettingsClick
                )
            },
            bottomBar = {
                CoachBottomBar(
                    currentScreen = BottomNavScreen.HOME,
                    onHomeClick = { },
                    onReportsClick = onReportsClick,
                    onChefClick = onChefClick,
                    onAboutClick = onAboutClick
                )
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(top = 16.dp, bottom = 20.dp)
            ) {

                // 1. GAUGE SECTION
                item {
                    Box(
                        contentAlignment = Alignment.BottomCenter,
                        modifier = Modifier.size(280.dp, 160.dp)
                    ) {
                        SemiCircularProgressBar(
                            percentage = calorieProgress.coerceIn(0f, 100f),
                            radius = 144.dp,
                            strokeWidth = 34.dp
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    "$currentCalories",
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 32.sp,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "/ $targetCalories",
                                    fontFamily = Quicksand,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(bottom = 5.dp)
                                )
                            }
                            Text(
                                "Kcal",
                                fontFamily = Quicksand,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = Color(0xFFE65100)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(40.dp))
                }

                // 2. MACROS
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        HorizontalProgressBar(
                            label = "Protein",
                            value = currentProtein,
                            max = targetProtein,
                            baseColor = Color(0xFF3498DB)
                        )
                        HorizontalProgressBar(
                            label = "Carbs",
                            value = currentCarbs,
                            max = targetCarbs,
                            baseColor = Color(0xFF2ECC71)
                        )
                        HorizontalProgressBar(
                            label = "Fats",
                            value = currentFats,
                            max = targetFats,
                            baseColor = Color(0xFFFFD600)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 24.dp),
                        thickness = 2.dp,
                        color = Color.Black.copy(alpha = 0.5f)
                    )
                }

                // 3. ACTION BUTTONS
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Spacer(modifier = Modifier.height(13.dp))
                        ActionCard(
                            "FOOD",
                            R.drawable.ic_food,
                            Color(0xFFF4B79E),
                            Color(0xFFFFF3E0),
                            onFoodClick,
                            Modifier.fillMaxWidth()
                        )
                        ActionCard(
                            "WEIGHT",
                            R.drawable.ic_scale,
                            Color(0xFFF8BBD0),
                            Color(0xFFFFEBEE),
                            onWeightClick,
                            Modifier.fillMaxWidth()
                        )
                        ActionCard(
                            "BODY",
                            R.drawable.ic_body,
                            Color(0xFFA0D2F5),
                            Color(0xFFE3F2FD),
                            onBodyClick,
                            Modifier.fillMaxWidth()
                        )
                        ActionCard(
                            "NAVIGATION",
                            R.drawable.ic_map,
                            Color(0xFFB8DC9E),
                            Color(0xFFE8F5E9),
                            onNavClick,
                            Modifier.fillMaxWidth()
                        )
                        ActionCard(
                            "GALLERY",
                            R.drawable.ic_gallery,
                            Color(0xFFCE93D8),
                            Color(0xFFD1C4E9),
                            onGalleryClick,
                            Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }