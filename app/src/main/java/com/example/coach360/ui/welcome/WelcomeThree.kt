package com.example.coach360.ui.welcome

import android.content.Intent
import android.os.Bundle
import com.example.coach360.base.BaseActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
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
import com.example.coach360.theme.ThemeColors
import com.example.coach360.ui.components.*
import com.example.coach360.utils.app.UserStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
@Suppress("DEPRECATION")

class WelcomeThree : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AppTextLayout {
                WelcomeThreeScreen(
                    onNext = { gender ->
                        saveAndContinue(gender)
                    },
                    onBack = {
                        val intent = Intent(this, WelcomeTwo::class.java)
                        startActivity(intent)
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                        finish()
                    }
                )
            }
        }

        onBackPressedDispatcher.addCallback(this) {
           // showLeaveConfirmationDialog()
        }
    }

    private fun saveAndContinue(gender: String) {
        val userStore = UserStore(this)
        lifecycleScope.launch {
            userStore.updateUserData { currentUser ->
                currentUser.copy(gender = gender)
            }
            val intent = Intent(this@WelcomeThree, WelcomeFour::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }
/*
    private fun showLeaveConfirmationDialog() {
        AlertDialog.Builder(this, R.style.AnimatedDialog)
            .setMessage("Are you sure you want to leave?")
            .setPositiveButton("Yes") { _, _ -> finishAffinity() }
            .setNegativeButton("No", null)
            .show()
    }*/
}

@Composable
fun WelcomeThreeScreen(
    onNext: (String) -> Unit,
    onBack: () -> Unit,
    forceVisible: Boolean = false // Add this line
) {
    // 1. State
    var selectedGender by remember { mutableStateOf("") }

    // Animation Trigger
    var startAnim by remember { mutableStateOf(forceVisible) } // Use forceVisible here
    LaunchedEffect(Unit) {
        delay(100)
        startAnim = true
    }

    // 2. UI Layout
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(V0Background)
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Step 2 of 4",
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
                text = "What is your gender?",
                fontFamily = AppFont,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                textAlign = TextAlign.Center,
                color = Color(0xFF00BFA5),
                modifier = Modifier.padding(bottom = 32.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))

        // --- Gender Selection Cards ---
        // Replacing simple Radio Buttons with our robust SelectionCard component
        StaggeredEnterAnimation(visible = startAnim, index = 2) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

                SelectionCard(
                    title = "Male",
                    colorOverride = BluePrimary,
                    icon = painterResource(id = R.drawable.ic_male),
                    isSelected = selectedGender == "Male",
                    onSelect = { selectedGender = "Male" }
                )

                SelectionCard(
                    title = "Female",
                    colorOverride = RedPrimary,
                    icon = painterResource(id = R.drawable.ic_female),
                    isSelected = selectedGender == "Female",
                    onSelect = { selectedGender = "Female" }
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Spacer(modifier = Modifier.height(32.dp))

        // --- Navigation Buttons ---
        StaggeredEnterAnimation(visible = startAnim, index = 3) {
            Column {
                PrimaryButton(
                    text = "Next",
                    isEnabled = selectedGender.isNotEmpty(),
                    onClick = { onNext(selectedGender) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                SecondaryButton(
                    text = "Back",
                    onClick = onBack
                )
                Spacer(modifier = Modifier.height(90.dp))
            }
        }
    }
}