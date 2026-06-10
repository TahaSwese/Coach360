package com.example.coach360.ui.welcome

import android.content.Intent
import android.os.Bundle
import com.example.coach360.base.BaseActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.coach360.R
import com.example.coach360.language.AppTextLayout
import com.example.coach360.language.appstrings
import com.example.coach360.theme.ThemeColors
import com.example.coach360.theme.ThemeColors.Border
import com.example.coach360.ui.components.*
import com.example.coach360.ui.dashboard.MainActivity
import com.example.coach360.utils.app.UserStore
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
@Suppress("DEPRECATION")

class WelcomeFive : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTextLayout {
                WelcomeFiveScreen(
                    onNext = { selectedActivity ->
                        saveAndFinish(selectedActivity) // This now properly points to the function below
                    },
                    onBack = {
                        val intent = Intent(this, WelcomeFour::class.java)
                        startActivity(intent)
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                        finish()
                    }
                )
            }
        }
    }

    // This function must be inside the class, but outside onCreate!
    private fun saveAndFinish(activityLevel: String) {
        val userStore = UserStore(this)
        lifecycleScope.launch {
            // 1. Save the final piece of data locally
            userStore.updateUserData { currentUser ->
                currentUser.copy(
                    activityLevel = activityLevel,
                    isSetupCompleted = true
                )
            }

            // 2. Fetch the fully completed local data
            val finalData = userStore.userFlow.first()

            // 3. Push it ALL to Firestore!
            val uid = FirebaseAuth.getInstance().currentUser?.uid
            if (uid != null) {
                val updates = mapOf(
                    "age" to finalData.age,
                    "weight" to finalData.weight,
                    "height" to finalData.height,
                    "gender" to finalData.gender,
                    "goal" to finalData.goal,
                    "activityLevel" to finalData.activityLevel
                )
                FirebaseFirestore.getInstance()
                    .collection("Users").document(uid).update(updates)
            }

            // 4. Go to Dashboard
            val intent = Intent(this@WelcomeFive, MainActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
            finishAffinity()
        }
    }
}

// Data class to keep UI code clean
data class ActivityOptionData(
    val id: String,
    val title: String,
    val description: String,
    val iconEmoji: String
)

@Composable
fun WelcomeFiveScreen(
    onNext: (String) -> Unit,
    onBack: () -> Unit,
    forceVisible: Boolean = false
) {
    // 1. UI State
    var selectedActivity by remember { mutableStateOf("Sedentary") }

    // 2. Animation Trigger
    var startAnim by remember { mutableStateOf(forceVisible) }
    LaunchedEffect(Unit) {
        delay(100)
        startAnim = true
    }

    // 3. Define Options with Visuals
    val options = listOf(
        ActivityOptionData("Sedentary", appstrings.welcomeActivitySedentary, appstrings.welcomeActivitySedentaryDesc, "🛋️"),
        ActivityOptionData("Light", appstrings.welcomeActivityLight, appstrings.welcomeActivityLightDesc, "🚶"),
        ActivityOptionData("Moderate", appstrings.welcomeActivityModerate, appstrings.welcomeActivityModerateDesc, "🏃"),
        ActivityOptionData("Very Active", appstrings.welcomeActivityVeryActive, appstrings.welcomeActivityVeryActiveDesc, "🔥"),
        ActivityOptionData("Extra Active", appstrings.welcomeActivityExtraActive, appstrings.welcomeActivityExtraActiveDesc, "🚀")
    )

    // 4. Main Layout
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(V0Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // --- Header Section ---
            StaggeredEnterAnimation(visible = startAnim, index = 0) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(30.dp))

                    // Progress Indicator
                    Text(
                        text = appstrings.welcomeStep4Of4,
                        color = ThemeColors.TextSecondary,
                        fontSize = 12.sp,
                        fontFamily = AppFont,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = appstrings.welcomeFiveTitle,
                        fontFamily = AppFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        textAlign = TextAlign.Center,
                        color = Color(0xFF00BFA5)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = appstrings.welcomeFiveSub,
                        fontFamily = AppFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        color = ThemeColors.TextSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Options List ---
            options.forEachIndexed { index, option ->
                StaggeredEnterAnimation(visible = startAnim, index = 1 + index) {
                    ModernActivityCard(
                        data = option,
                        isSelected = selectedActivity == option.id,
                        onClick = { selectedActivity = option.id }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Buttons ---
            StaggeredEnterAnimation(visible = startAnim, index = 6) {
                Column {
                    PrimaryButton(
                        text = appstrings.welcomeFinishSetup,
                        onClick = { onNext(selectedActivity) }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    SecondaryButton(
                        text = appstrings.welcomeBack,
                        onClick = onBack
                    )
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}

@Composable
fun ModernActivityCard(
    data: ActivityOptionData,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isDark = ThemeColors.isDark

    val bluePrimary = if (isDark) Color(0xFF3B82F6) else Color(0xFF1976D2)
    val selectedBg = if (isDark) bluePrimary.copy(alpha = 0.15f) else Color(0xFFEBF3FC)
    val unselectedBg = V0Surface

    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) selectedBg else unselectedBg,
        animationSpec = tween(300),
        label = "bgColor"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) bluePrimary else Border,
        animationSpec = tween(300),
        label = "borderColor"
    )

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .height(85.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Icon Container
            Surface(
                shape = CircleShape,
                color = if (isSelected) V0Surface else Border,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = data.iconEmoji, fontSize = 24.sp)
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 2. Text Content
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = data.title,
                    fontFamily = AppFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = V0TextDark
                )
                Text(
                    text = data.description,
                    fontFamily = AppFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = ThemeColors.TextSecondary,
                    maxLines = 2,
                    lineHeight = 14.sp
                )
            }

            // 3. Selection Indicator
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = bluePrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}