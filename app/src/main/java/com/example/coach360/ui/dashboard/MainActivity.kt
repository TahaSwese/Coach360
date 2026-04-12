package com.example.coach360.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.coach360.R
import com.example.coach360.database.AppDatabase
import com.example.coach360.ui.about.AboutActivity
import com.example.coach360.ui.ai.ChefActivity
import com.example.coach360.ui.body.BodyActivity
import com.example.coach360.ui.chat.ChatScreen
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        startService(Intent(this, com.example.coach360.utils.PresenceService::class.java))
        val userStore = UserStore(this)
        val database = AppDatabase.getDatabase(this)
        DayCycleManager.checkAutomaticNewDay( this, userStore, database.dailyLogDao())
        val auth = com.google.firebase.auth.FirebaseAuth.getInstance()

        // --- 1. USER LOGIN LISTENER---
        auth.currentUser?.uid?.let { uid ->
            var listenerRegistration: com.google.firebase.firestore.ListenerRegistration? = null

            listenerRegistration = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("Users").document(uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener

                    // SMART CHECK: Ignore local cache events.
                    // This prevents the false "Same Device" kick-out bug during login!
                    if (snapshot != null && snapshot.metadata.isFromCache) return@addSnapshotListener

                    val cloudSessionId = snapshot?.getString("sessionId") ?: return@addSnapshotListener

                    lifecycleScope.launch {
                        // Always get the freshest local session ID
                        val localSessionId = userStore.userFlow.first().sessionId

                        // If local session is empty, we are intentionally logging out, ignore.
                        if (localSessionId.isNotEmpty() && cloudSessionId != localSessionId) {

                            // DIFFERENT DEVICE DETECTED! KICK OUT!
                            listenerRegistration?.remove()
                            auth.signOut()

                            withContext(Dispatchers.IO) {
                                userStore.updateUserData { UserData() } // Wipe local memory
                            }

                            Toast.makeText(this@MainActivity, "Another log in detected. You have been signed out.", Toast.LENGTH_LONG).show()
                            val intent = Intent(this@MainActivity, com.example.coach360.ui.auth.AuthActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                            finish()
                        }
                    }
                }
        }
        // --- 2. GLOBAL DELIVERY LISTENER---
        auth.currentUser?.uid?.let { uid ->
            com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("Chats")
                .whereArrayContains("participants", uid)
                .addSnapshotListener { snapshot, _ ->
                    snapshot?.documents?.forEach { roomDoc ->
                        roomDoc.reference.collection("Messages")
                            .whereEqualTo("status", 0) // Sent but not delivered
                            .get()
                            .addOnSuccessListener { msgSnap ->
                                val batch = com.google.firebase.firestore.FirebaseFirestore.getInstance().batch()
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

        //Remove the annoying deprecation message
        @Suppress("DEPRECATION")

        setContent {
            MaterialTheme {
                val userState by userStore.userFlow.collectAsState(initial = UserData())
                val targets by remember {
                    derivedStateOf { CalorieEngine.calculateTargets(userState) }
                }
                val context = LocalContext.current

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
                            context.startActivity(Intent(context, FoodSearchScreen::class.java))
                            (context as? android.app.Activity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                        }
                    },
                    onWeightClick = {
                        context.startActivity(Intent(context, WeightActivity::class.java))
                        (context as? android.app.Activity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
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
                    onCoachesClick = {
                        val intent = Intent(context, ChatScreen::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        context.startActivity(intent)
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    },
                    onBodyClick = {
                        context.startActivity(Intent(context, BodyActivity::class.java))
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    },
                    onNavClick = {
                        context.startActivity(Intent(context, NavigationActivity::class.java))
                        (context as? android.app.Activity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    },
                    onGalleryClick = {
                        context.startActivity(Intent(context, GalleryActivity::class.java))
                        (context as? android.app.Activity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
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
        containerColor = Color(0xFFF8F9FA),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
                DashboardTopBar(
                    username = username,
                    profileImageUri = profileImageUri,
                    userIconRes = userIconRes,
                    onSettingsClick = onSettingsClick
                )
        },
        bottomBar = {
            Box(modifier = Modifier.navigationBarsPadding()) {
                CoachBottomBar(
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
                        title = "Food Database",
                        subtitle = "Track Calories • Macros",
                        iconRes = R.drawable.ic_food,
                        backgroundRes = R.drawable.img_food,
                        iconColor = Color(0xFFFF6D00),
                        onClick = onFoodClick
                    )

                    ActionCard(
                        title = "Weight Log",
                        subtitle = "Logs • Trends • Chart",
                        iconRes = R.drawable.ic_scale,
                        backgroundRes = R.drawable.img_scale,
                        iconColor = Color(0xFF00BFA5),
                        onClick = onWeightClick
                    )

                    ActionCard(
                        title = "Body Exercise",
                        subtitle = "Workouts • Full Body",
                        iconRes = R.drawable.ic_body,
                        backgroundRes = R.drawable.img_body,
                        iconColor = Color(0xFF7E57C2),
                        onClick = onBodyClick
                    )

                    ActionCard(
                        title = "Navigation",
                        subtitle = "Gyms • Restaurants • Stores",
                        iconRes = R.drawable.ic_map,
                        backgroundRes = R.drawable.img_map,
                        iconColor = Color(0xFF43A047),
                        onClick = onNavClick
                    )

                    ActionCard(
                        title = "My Gallery",
                        subtitle = "Photos • Your Progress • Compare ",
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

@Preview(showBackground = true)
@Composable
fun DashboardPreview() {
    MaterialTheme{
        MainDashboardScreen(
            username = "User",
            profileImageUri = null,
            gender = "Male",
            currentCalories = 1200,
            targetCalories = 2500,
            currentProtein = 70,
            targetProtein = 150,
            currentCarbs = 100,
            targetCarbs = 200,
            currentFats = 30,
            targetFats = 60,
            onFoodClick = {},
            onAboutClick = {},
            onWeightClick = {},
            onSettingsClick = {},
            onReportsClick = {},
            onChefClick = {},
            onBodyClick = {},
            onNavClick = {},
            onGalleryClick = {},
            onCoachesClick = {}
        )
    }
}