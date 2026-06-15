package com.example.coach360.ui.dashboard

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.BackHandler
import com.example.coach360.base.BaseActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.coach360.R
import com.example.coach360.database.AppDatabase
import com.example.coach360.language.AppTextLayout
import com.example.coach360.language.appstrings
import com.example.coach360.theme.ThemeColors
import com.example.coach360.theme.ThemeColors.TextPrimary
import com.example.coach360.ui.gyms.GymNfcService
import com.example.coach360.ui.chef.ChefActivity
import com.example.coach360.ui.body.BodyActivity
import com.example.coach360.ui.chat.ChatScreen
import com.example.coach360.ui.components.*
import com.example.coach360.ui.food.FoodActivity
import com.example.coach360.ui.gallery.GalleryActivity
import com.example.coach360.ui.navigation.NavigationActivity
import com.example.coach360.ui.reports.ReportsActivity
import com.example.coach360.ui.settings.SettingsActivity
import com.example.coach360.ui.weight.WeightActivity
import com.example.coach360.utils.calls.CallManager
import com.example.coach360.utils.app.CalorieEngine
import com.example.coach360.utils.app.DayCycleManager
import com.example.coach360.utils.app.UserData
import com.example.coach360.utils.app.UserStore
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
class MainActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val userStore = UserStore(this)
        val database = AppDatabase.getDatabase(this)
        DayCycleManager.checkAutomaticNewDay(this, userStore, database.dailyLogDao())
        val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
        CallManager.listenForCalls()

        // GLOBAL DELIVERY LISTENER
        auth.currentUser?.uid?.let { uid ->
                FirebaseFirestore.getInstance().collection("Chats")
                .whereArrayContains("participants", uid)
                .addSnapshotListener { snapshot, _ ->
                    snapshot?.documents?.forEach { roomDoc ->
                        roomDoc.reference.collection("Messages")
                            .whereEqualTo("status", 0) // Sent but not delivered
                            .get()
                            .addOnSuccessListener { msgSnap ->
                                val batch = FirebaseFirestore.getInstance().batch()
                                msgSnap.documents.forEach { msgDoc ->
                                    if (msgDoc.getString("senderId") != uid) { // If I received it
                                        batch.update(msgDoc.reference, "status", 1) // Mark Delivered!
                                    }
                                }
                                batch.commit()
                            }
                        }
                    }
                }
        // Remove the annoying deprecation message
        @Suppress("DEPRECATION")

        setContent {
            AppTextLayout {
                    val userState by userStore.userFlow.collectAsState(initial = UserData())
                    val targets by remember {
                        derivedStateOf {
                            CalorieEngine.calculateTargets(
                                userState
                            )
                        }
                    }
                    val context = LocalContext.current
                val showExitDialog = remember { mutableStateOf(false) }

                // Intercept the physical back button
                BackHandler {
                    showExitDialog.value = true
                }

                MainDashboardScreen(
                        username = userState.username,
                        profileImageUri = userState.profileImageUri,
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
                            CoroutineScope(Dispatchers.Main).launch {
                                delay(50)
                                context.startActivity(Intent(context, FoodActivity::class.java))
                                (context as? android.app.Activity)?.overridePendingTransition(
                                    R.anim.fade_in,
                                    R.anim.fade_out
                                )
                            }
                        },
                        onWeightClick = {
                            context.startActivity(Intent(context, WeightActivity::class.java))
                            (context as? android.app.Activity)?.overridePendingTransition(
                                R.anim.fade_in,
                                R.anim.fade_out
                            )
                        },
                        onSettingsClick = {
                            val intent = Intent(context, SettingsActivity::class.java)
                            context.startActivity(intent)
                            (context as? BaseActivity)?.overridePendingTransition(
                                R.anim.slide_in_right,
                                R.anim.stay_still
                            )
                        },
                        onReportsClick = {
                            val intent = Intent(context, ReportsActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                            context.startActivity(intent)
                            (context as? BaseActivity)?.overridePendingTransition(
                                R.anim.fade_in,
                                R.anim.fade_out
                            )
                        },
                        onChefClick = {
                            val intent = Intent(context, ChefActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                            context.startActivity(intent)
                            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                        },
                        onCoachesClick = {
                            val intent = Intent(context, ChatScreen::class.java)
                            intent.flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            context.startActivity(intent)
                            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                        },
                        onBodyClick = {
                            context.startActivity(Intent(context, BodyActivity::class.java))
                            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                        },
                        onNavClick = {
                            context.startActivity(Intent(context, NavigationActivity::class.java))
                            (context as? android.app.Activity)?.overridePendingTransition(
                                R.anim.fade_in,
                                R.anim.fade_out
                            )
                        },
                        onGalleryClick = {
                            context.startActivity(Intent(context, GalleryActivity::class.java))
                            (context as? android.app.Activity)?.overridePendingTransition(
                                R.anim.fade_in,
                                R.anim.fade_out
                            )
                        },
                        onAboutClick = {
                            val intent = Intent(context, GymNfcService::class.java)
                            context.startActivity(intent)
                            (context as? android.app.Activity)?.overridePendingTransition(
                                R.anim.fade_in,
                                R.anim.fade_out
                            )
                        }
                    )
                // --- EXIT CONFIRMATION DIALOG ---
                if (showExitDialog.value) {
                    Dialog(onDismissRequest = { showExitDialog.value = false }) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth(0.95f)
                                .wrapContentHeight(),
                            shape = RoundedCornerShape(20.dp),
                            color = ThemeColors.Surface
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ExitToApp,
                                        contentDescription = null,
                                        tint = Color.Red,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = appstrings.mainLeaveTitle,
                                        fontFamily = AppFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp,
                                        color = TextPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = appstrings.mainLeaveSub,
                                    fontSize = 14.sp,
                                    fontFamily = AppFont,
                                    fontWeight = FontWeight.Medium,
                                    color = ThemeColors.TextDarkGray
                                )
                                Spacer(modifier = Modifier.height(20.dp))

                                // Action Buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = { showExitDialog.value = false }
                                    ) {
                                        Text(appstrings.Cancel, color = TextPrimary, fontFamily = AppFont, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    TextButton(
                                        onClick = {
                                            showExitDialog.value = false
                                            (context as? android.app.Activity)?.finishAffinity()
                                        }
                                    ) {
                                        Text(appstrings.Exit, color = Color.Red, fontFamily = AppFont, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                }
            }
        }
    }

// --- MAIN SCREEN ---
@Composable
fun MainDashboardScreen(
    username: String,
    profileImageUri: String?,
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
    onCoachesClick: () -> Unit,
    onBodyClick: () -> Unit,
    onNavClick: () -> Unit,
    onGalleryClick: () -> Unit
) {
    val userIconRes = if (gender.trim().equals("Female", ignoreCase = true))
        R.drawable.ic_female else R.drawable.ic_male

    val calorieProgress = if (targetCalories > 0)
        (currentCalories.toFloat() / targetCalories.toFloat()) * 100f else 0f

    Scaffold(
        containerColor = V0Background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            MainDashboardTopBar(
                username = username,
                profileImageUri = profileImageUri,
                userIconRes = userIconRes,
                onSettingsClick = onSettingsClick
            )
        },
        bottomBar = {
            Box(modifier = Modifier.navigationBarsPadding()) {
                MainBottomBar(
                    currentScreen = BottomNavScreen.HOME,
                    onHomeClick = { },
                    onReportsClick = onReportsClick,
                    onChefClick = onChefClick,
                    onCoachesClick = onCoachesClick,
                    onAboutClick = onAboutClick
                )
            }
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
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    "$currentCalories",
                                    fontFamily = AppFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 32.sp,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "/ $targetCalories",
                                    fontFamily = AppFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = ThemeColors.TextSecondary,
                                    modifier = Modifier.padding(bottom = 5.dp)
                                )
                            }
                        }
                        Text(
                            appstrings.mainKcal,
                            fontFamily = AppFont,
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    HorizontalProgressBar(
                        label = appstrings.mainProtien,
                        value = currentProtein,
                        max = targetProtein,
                        baseColor = Color(0xFF3498DB)
                    )
                    HorizontalProgressBar(
                        label = appstrings.mainCarbs,
                        value = currentCarbs,
                        max = targetCarbs,
                        baseColor = Color(0xFF2ECC71)
                    )
                    HorizontalProgressBar(
                        label = appstrings.mainFats,
                        value = currentFats,
                        max = targetFats,
                        baseColor = Color(0xFFFFD600)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    thickness = 2.dp,
                    color = TextPrimary.copy(alpha = 0.5f)
                )
            }

            // 3. ACTION BUTTONS
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Spacer(modifier = Modifier.height(20.dp))

                    ActionCard(
                        title = appstrings.mainFoodTitle,
                        subtitle = appstrings.mainFoodSub,
                        iconRes = R.drawable.ic_food,
                        backgroundRes = R.drawable.img_food,
                        iconColor = Color(0xFFFF6D00),
                        onClick = onFoodClick
                    )

                    ActionCard(
                        title = appstrings.mainWeightTitle,
                        subtitle = appstrings.mainWeightSub,
                        iconRes = R.drawable.ic_scale,
                        backgroundRes = R.drawable.img_scale,
                        iconColor = Color(0xFF00BFA5),
                        onClick = onWeightClick
                    )

                    ActionCard(
                        title = appstrings.mainExerciseTitle,
                        subtitle = appstrings.mainExerciseSub,
                        iconRes = R.drawable.ic_body,
                        backgroundRes = R.drawable.img_body,
                        iconColor = Color(0xFFB388FF),
                        onClick = onBodyClick
                    )

                    ActionCard(
                        title = appstrings.mainNavigationTitle,
                        subtitle = appstrings.mainNavigationSub,
                        iconRes = R.drawable.ic_map,
                        backgroundRes = R.drawable.img_map,
                        iconColor = Color(0xFF43A047),
                        onClick = onNavClick
                    )

                    ActionCard(
                        title = appstrings.mainGalleryTitle,
                        subtitle = appstrings.mainGallerySub,
                        iconRes = R.drawable.ic_gallery,
                        backgroundRes = R.drawable.img_gallery,
                        iconColor = Color(0xFF2979FF),
                        onClick = onGalleryClick
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                }
            }
        }
    }
}