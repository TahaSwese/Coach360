package com.example.coach360.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.coach360.R
import com.example.coach360.database.AppDatabase
import com.example.coach360.ui.ai.ChefActivity
import com.example.coach360.ui.components.*
import com.example.coach360.ui.food.FoodSearchScreen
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
        WindowCompat.setDecorFitsSystemWindows(window, false)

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
                // 4. Render Dashboard
                MainDashboardScreen(
                    username = userState.username,
                    gender = userState.gender,
                    currentCalories = userState.consumedCalories,
                    targetCalories = targets.calories, // Gets value from Engine
                    currentProtein = userState.consumedProtein.toInt(),
                    targetProtein = targets.protein,   // Gets value from Engine
                    currentCarbs = userState.consumedCarbs.toInt(),
                    targetCarbs = targets.carbs,       // Gets value from Engine
                    currentFats = userState.consumedFats.toInt(),
                    targetFats = targets.fats,         // Gets value from Engine

                    //    --- ON CLICKS ---

                    onFoodClick = {
                        val intent = Intent(context, FoodSearchScreen::class.java)
                        context.startActivity(intent)
                        overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_top)
                    },
                    onWeightClick = {
                        val intent = Intent(context, WeightActivity::class.java)
                        context.startActivity(intent)
                        overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_top)
                    },
                    onSettingsClick = {
                        val intent = Intent(context, SettingsActivity::class.java)
                        context.startActivity(intent)
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    },
                    onReportsClick = {
                        val intent = Intent(context, ReportsActivity::class.java)
                        context.startActivity(intent)
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    },
                    onChefClick = {
                        val intent = Intent(context, ChefActivity::class.java)
                        context.startActivity(intent)
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    },
                    onBodyClick = {
                        val intent = Intent(context, com.example.coach360.ui.body.BodyActivity::class.java)
                        context.startActivity(intent)
                    },
                    onOtherClick = {
                        Toast.makeText(context, "Feature coming soon!", Toast.LENGTH_SHORT).show()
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
    onOtherClick: () -> Unit,
    onWeightClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onReportsClick: () -> Unit,
    onChefClick: () -> Unit,
    onBodyClick: () -> Unit
) {
    // Determine icon based on gender
    val userIconRes = if (gender.trim().equals("Female", ignoreCase = true))
        R.drawable.ic_female else R.drawable.ic_male

    // Calculate main gauge percentage
    val calorieProgress = if (targetCalories > 0)
        (currentCalories.toFloat() / targetCalories.toFloat()) * 100f
    else 0f

    // Root container
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
    ) {

        // --- SCROLLABLE CONTENT ---
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 100.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                // 1. TOP BAR (Profile & Settings)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 35.dp, start = 24.dp, end = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Profile Image
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = userIconRes),
                                contentDescription = "Profile",
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Welcome Text
                    Column {
                        Text(
                            text = "Welcome",
                            fontFamily = Poppins,
                            fontSize = 16.sp,
                            color = Color.Black
                        )
                        Text(
                            text = username.ifEmpty { "User" },
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color.Black
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Settings Icon
                    IconButton(onClick = onSettingsClick) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_settings),
                            contentDescription = "Settings",
                            modifier = Modifier.size(50.dp)
                        )
                    }
                }

                // Divider
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    thickness = 2.dp,
                    color = Color.Black.copy(alpha = 0.5f)
                )

                // 2. CIRCULAR GAUGE SECTION
                Spacer(modifier = Modifier.height(16.dp))

                // Box wrapping the semicircular gauge
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier.size(280.dp, 160.dp)
                ) {
                    // The Gauge
                    SemiCircularProgressBar(
                        percentage = calorieProgress.coerceIn(0f, 100f),
                        radius = 144.dp,
                        strokeWidth = 34.dp
                    )

                    // Text inside the gauge
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$currentCalories",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 32.sp,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "/ $targetCalories",
                                fontFamily = Quicksand,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }
                        Text(
                            text = "Kcal",
                            fontFamily = Quicksand,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color(0xFFE65100)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                // 3. MACROS BARS
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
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




// 4. ACTION BUTTONS LIST
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(modifier = Modifier.height(13.dp))

                    ActionCard(
                        title = "FOOD",
                        iconRes = R.drawable.ic_food,
                        color = Color(0xFFF4B79E),
                        backgroundColor = Color(0xFFFFF3E0),
                        onClick = onFoodClick,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ActionCard(
                        title = "WEIGHT",
                        iconRes = R.drawable.ic_scale,
                        color = Color(0xFFF8BBD0),
                        backgroundColor = Color(0xFFFFEBEE),
                        onClick = onWeightClick,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ActionCard(
                        title = "BODY",
                        iconRes = R.drawable.ic_body,
                        color = Color(0xFFA0D2F5),
                        backgroundColor = Color(0xFFE3F2FD),
                        onClick = onBodyClick,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ActionCard(
                        title = "NAVIGATION",
                        iconRes = R.drawable.ic_map,
                        color = Color(0xFFB8DC9E),
                        backgroundColor = Color(0xFFE8F5E9),
                        onClick = onOtherClick,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ActionCard(
                        title = "GALLERY",
                        iconRes = R.drawable.ic_gallery,
                        color = Color(0xFFCE93D8),
                        backgroundColor = Color(0xFFD1C4E9),
                        onClick = onOtherClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }


        // 5. BOTTOM NAVIGATION BAR
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp)
                .height(65.dp),
            shadowElevation = 12.dp,
            shape = RoundedCornerShape(20.dp),
            color = Color.White
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavIcon(R.drawable.ic_reports, onReportsClick)
                BottomNavIcon(R.drawable.ic_chef, onChefClick)
                BottomNavIcon(R.drawable.ic_about, onOtherClick)
            }
        }
    }
}



// Preview
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MainDashboardPreview() {
    MainDashboardScreen(
        username = "Ismail",
        gender = "Male",
        currentCalories = 600,
        targetCalories = 2500,
        currentProtein = 8,
        targetProtein = 10,
        currentCarbs = 160,
        targetCarbs = 280,
        currentFats = 40,
        targetFats = 80,
        onFoodClick = {},
        onOtherClick = {},
        onWeightClick = {},
        onSettingsClick = {},
        onReportsClick = {},
        onChefClick = {},
        onBodyClick = {}
    )
}
