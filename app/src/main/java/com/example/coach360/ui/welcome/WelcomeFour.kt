package com.example.coach360.ui.welcome

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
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
import com.example.coach360.ui.components.*
import com.example.coach360.utils.UserStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class WelcomeFour : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                WelcomeFourScreen(
                    onNext = { selectedGoal ->
                        saveAndContinue(selectedGoal)
                    },
                    onBack = {
                        val intent = Intent(this, WelcomeThree::class.java)
                        startActivity(intent)
                        // Transition: Entering from left (Back behavior)
                        overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_top)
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
            overridePendingTransition(R.anim.slide_in_top, R.anim.slide_out_bottom)
            finish() // Optional: keeping it in stack allows "Back" from WelcomeFive to work
        }
    }

    @Composable
    fun WelcomeFourScreen(
        onNext: (String) -> Unit,
        onBack: () -> Unit,
        forceVisible: Boolean = false
    ) {

        var selectedGoal by remember { mutableStateOf("General Health") }

        var startAnim by remember { mutableStateOf(forceVisible) } // Use forceVisible here

        LaunchedEffect(Unit) {
            delay(100)
            startAnim = true
        }

        // 2. Layout
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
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
                    text = "Step 3 of 4",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold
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
                        text = "What is your Goal?",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        textAlign = TextAlign.Center,
                        color = Color(0xFF1976D2),
                        modifier = Modifier.padding(bottom = 32.dp)
                    )
                }

                // --- Goal Options ---

                // Index 2: Lose Weight
                StaggeredEnterAnimation(visible = startAnim, index = 2) {
                    SelectionCard(
                        title = "Lose Weight",
                        icon = painterResource(id = R.drawable.ic_lose),
                        isSelected = selectedGoal == "Lose Weight",
                        onSelect = { selectedGoal = "Lose Weight" }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Index 3: Bulk Up
                StaggeredEnterAnimation(visible = startAnim, index = 3) {
                    SelectionCard(
                        title = "Bulk Up",
                        icon = painterResource(id = R.drawable.ic_gain),
                        isSelected = selectedGoal == "Bulk Up",
                        onSelect = { selectedGoal = "Bulk Up" }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Index 4: General Health
                StaggeredEnterAnimation(visible = startAnim, index = 4) {
                    SelectionCard(
                        title = "Maintain Weight",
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
                            text = "Next",
                            onClick = { onNext(selectedGoal) }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        SecondaryButton(
                            text = "Back",
                            onClick = onBack
                        )
                    }
                }
            }
        }
    }
}