package com.example.coach360.ui.welcome

import android.content.Intent
import android.os.Bundle
import com.example.coach360.base.BaseActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.coach360.R
import com.example.coach360.language.AppTextLayout
import com.example.coach360.language.appstrings
import com.example.coach360.theme.ThemeColors
import com.example.coach360.ui.components.*
import com.example.coach360.utils.app.UserStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
@Suppress("DEPRECATION")

class WelcomeFour : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTextLayout {
                WelcomeFourScreen(
                    onNext = { selectedGoal ->
                        saveAndContinue(selectedGoal)
                    },
                    onBack = {
                        val intent = Intent(this, WelcomeThree::class.java)
                        startActivity(intent)
                        // Transition: Entering from left (Back behavior)
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                        finish()
                    }
                )
            }
        }
    }

    private fun saveAndContinue(goal: String) {
        val userStore = UserStore(this)
        lifecycleScope.launch {
            userStore.updateUserData { currentUser ->
                currentUser.copy(
                    goal = goal
                )
            }
            val intent = Intent(this@WelcomeFour, WelcomeFive::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
            finish()
        }
    }

    @Composable
    fun WelcomeFourScreen(
        onNext: (String) -> Unit,
        onBack: () -> Unit,
        forceVisible: Boolean = false
    ) {

        var selectedGoal by remember { mutableStateOf("") }

        var startAnim by remember { mutableStateOf(forceVisible) } // Use forceVisible here

        LaunchedEffect(Unit) {
            delay(100)
            startAnim = true
        }

        // 2. Layout
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(V0Background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(25.dp))

                Text(
                    text = appstrings.welcomeStep3Of4,
                    color = ThemeColors.TextSecondary,
                    fontSize = 12.sp,
                    fontFamily = AppFont,
                    fontWeight = FontWeight.Bold
                )

                // --- Logo ---
                StaggeredEnterAnimation(visible = startAnim, index = 0) {
                    Image(
                        painter = painterResource(id = R.drawable.coach360),
                        contentDescription = null,
                        modifier = Modifier
                            .size(200.dp) // Adjusted to fit screen balance
                            .padding(vertical = 24.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                // --- Question Text ---
                StaggeredEnterAnimation(visible = startAnim, index = 1) {
                    Text(
                        text = appstrings.welcomeFourTitle,
                        fontFamily = AppFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        textAlign = TextAlign.Center,
                        color = Color(0xFF00BFA5),
                        modifier = Modifier.padding(bottom = 32.dp)
                    )
                }

                // --- Goal Options ---

                // Index 2: Lose Weight
                StaggeredEnterAnimation(visible = startAnim, index = 2) {
                    SelectionCard(
                        title = appstrings.welcomeLoseWeight,
                        icon = painterResource(id = R.drawable.ic_lose),
                        isSelected = selectedGoal == "Lose Weight",
                        onSelect = { selectedGoal = "Lose Weight" }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Index 3: Bulk Up
                StaggeredEnterAnimation(visible = startAnim, index = 3) {
                    SelectionCard(
                        title = appstrings.welcomeBulkUp,
                        icon = painterResource(id = R.drawable.ic_gain),
                        isSelected = selectedGoal == "Bulk Up",
                        onSelect = { selectedGoal = "Bulk Up" }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Index 4: General Health
                StaggeredEnterAnimation(visible = startAnim, index = 4) {
                    SelectionCard(
                        title = appstrings.welcomeMaintainWeight,
                        icon = painterResource(id = R.drawable.ic_maintain),
                        isSelected = selectedGoal == "Maintain Weight",
                        onSelect = { selectedGoal = "Maintain Weight" }
                    )
                }

                // Fill space so buttons stick to bottom relative to content,
                // but not absolute bottom to avoid overlapping with content on small screens
                Spacer(modifier = Modifier.height(32.dp))

                // --- Index 5: Buttons ---
                StaggeredEnterAnimation(visible = startAnim, index = 5) {
                    Column {
                        PrimaryButton(
                            text = appstrings.welcomeNext,
                            isEnabled = selectedGoal.isNotEmpty(),
                            onClick = { onNext(selectedGoal) }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        SecondaryButton(
                            text = appstrings.welcomeBack,
                            onClick = onBack
                        )
                    }
                }
            }
        }
    }
}