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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.example.coach360.ui.auth.RoleSetupActivity
import com.example.coach360.ui.components.*
import com.example.coach360.utils.app.UserStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
@Suppress("DEPRECATION")

class WelcomeTwo : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AppTextLayout {
                WelcomeTwoScreen(
                    onNext = { age, weight, height ->
                        saveAndContinue(age, weight, height)
                    },
                    onBack = {
                        val intent = Intent(this, RoleSetupActivity::class.java)
                        startActivity(intent)
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                        finish()
                    }
                )
            }
        }

        onBackPressedDispatcher.addCallback(this) {
            //showLeaveConfirmationDialog()
        }
    }

    private fun saveAndContinue(age: Int, weight: Double, height: Double) {
        val userStore = UserStore(this)
        lifecycleScope.launch {
            userStore.updateUserData { current ->
                current.copy(
                    age = age,
                    weight = weight,
                    height = height
                )
            }
            val intent = Intent(this@WelcomeTwo, WelcomeThree::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }
}

@Composable
fun WelcomeTwoScreen(
    onNext: (Int, Double, Double) -> Unit,
    onBack: () -> Unit
) {
    val unitKgVal = appstrings.unitKg
    val unitLbsVal = appstrings.unitLbs
    val unitCmVal = appstrings.unitCm
    val unitFtVal = appstrings.unitFt

    // 1. UI State
    var age by remember { mutableStateOf<Int?>(null) }
    val showAgeDialog = remember { mutableStateOf(false) }

    var weight by remember { mutableStateOf<Double?>(null) } // Upgraded to Double
    var weightUnit by remember { mutableStateOf("Kg") }
    val showWeightDialog = remember { mutableStateOf(false) }
    val showWeightUnitDialog = remember { mutableStateOf(false) }

    var heightVal by remember { mutableDoubleStateOf(0.0) } // Upgraded to Double for CM
    var heightFeet by remember { mutableIntStateOf(5) } // For FT
    var heightInches by remember { mutableIntStateOf(7) } // For IN
    var heightUnit by remember { mutableStateOf("Cm") }
    val showHeightDialog = remember { mutableStateOf(false) }
    val showHeightUnitDialog = remember { mutableStateOf(false) }

    // 2. Animation Trigger
    var startAnim by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(100) // Small buffer
        startAnim = true
    }

    // 3. Validation (Fixed to check > 0.0)
    val isFormValid = age != null && weight != null && (heightVal > 0.0 || (heightFeet > 0 && heightUnit == "Ft"))

    // 4. Main Layout
    Box(modifier = Modifier
        .fillMaxSize()
        .background(V0Background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = appstrings.welcomeStep1Of4,
                color = ThemeColors.TextSecondary,
                fontSize = 12.sp,
                fontFamily = AppFont,
                fontWeight = FontWeight.Bold
            )

            // --- Animated Components ---

            StaggeredEnterAnimation(visible = startAnim, index = 0) {
                Image(
                    painter = painterResource(id = R.drawable.coach360),
                    contentDescription = null,
                    modifier = Modifier
                        .size(140.dp)
                        .padding(top = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            StaggeredEnterAnimation(visible = startAnim, index = 1) {
                Text(
                    text = appstrings.welcomeTwoTitle,
                    fontFamily = AppFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = Color(0xFF00BFA5),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            StaggeredEnterAnimation(visible = startAnim, index = 2) {
                SelectorField(
                    text = age?.toString() ?: appstrings.welcomeSelectAge,
                    onClick = { showAgeDialog.value = true }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            StaggeredEnterAnimation(visible = startAnim, index = 3) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    SelectorField(
                        text = if (weight != null) String.format(java.util.Locale.US, "%.1f", weight) else appstrings.welcomeWeight,
                        onClick = { showWeightDialog.value = true },
                        modifier = Modifier.weight(0.7f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    SelectorField(
                        text = if (weightUnit == "Kg") unitKgVal else unitLbsVal,
                        onClick = { showWeightUnitDialog.value = true },
                        modifier = Modifier.weight(0.3f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            StaggeredEnterAnimation(visible = startAnim, index = 4) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    val heightText = if (heightUnit == "Cm") {
                        if (heightVal > 0.0) String.format(java.util.Locale.US, "%.1f", heightVal) else appstrings.welcomeHeight
                    } else {
                        "$heightFeet' $heightInches\""
                    }

                    SelectorField(
                        text = heightText,
                        onClick = { showHeightDialog.value = true },
                        modifier = Modifier.weight(0.7f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    SelectorField(
                        text = if (heightUnit == "Cm") unitCmVal else unitFtVal,
                        onClick = { showHeightUnitDialog.value = true },
                        modifier = Modifier.weight(0.3f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Navigation Buttons
            StaggeredEnterAnimation(visible = startAnim, index = 5) {
                Column {
                    PrimaryButton(
                        text = appstrings.welcomeNext,
                        isEnabled = isFormValid,
                        onClick = {
                            // Calculate logic before sending up
                            val finalWeight = if (weightUnit == "Lbs") (weight ?: 0.0) * 0.453592 else (weight ?: 0.0)
                            val finalHeight = if (heightUnit == "Ft") ((heightFeet * 30.48) + (heightInches * 2.54)) else heightVal

                            onNext(age ?: 18, finalWeight, finalHeight)
                        }
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    SecondaryButton(text = appstrings.welcomeBack, onClick = onBack)
                }
            }
        }
    }

    // --- Dialogs ---

    if (showAgeDialog.value) {
        NumberPickerDialog(
            title = appstrings.welcomeSelectAge,
            isDecimal = false, // Whole numbers only!
            minValue = 10.0,
            maxValue = 100.0,
            currentValue = (age ?: 25).toDouble(),
            suffix = appstrings.welcomeYrs,
            onDismiss = { showAgeDialog.value = false },
            onConfirm = {
                age = it.toInt()
                showAgeDialog.value = false
            }
        )
    }

    if (showWeightDialog.value) {
        NumberPickerDialog(
            title = appstrings.welcomeSelectWeight,
            isDecimal = true, // Allows 80.5 kg
            minValue = 30.0,
            maxValue = 300.0,
            currentValue = weight ?: 70.0,
            suffix = if (weightUnit == "Kg") unitKgVal else unitLbsVal,
            onDismiss = { showWeightDialog.value = false },
            onConfirm = {
                weight = it
                showWeightDialog.value = false
            }
        )
    }

    // Height Picker logic (Switches between Single picker for CM and Dual for FT)
    if (showHeightDialog.value) {
        if (heightUnit == "Cm") {
            NumberPickerDialog(
                title = appstrings.welcomeSelectHeight,
                isDecimal = true, // Allows 175.5 cm
                minValue = 100.0,
                maxValue = 250.0,
                currentValue = if (heightVal > 0.0) heightVal else 170.0,
                suffix = unitCmVal,
                onDismiss = { showHeightDialog.value = false },
                onConfirm = {
                    heightVal = it
                    showHeightDialog.value = false
                }
            )
        } else {
            // Feet/Inch Dialog
            FeetInchesPickerDialog(
                feet = heightFeet,
                inches = heightInches,
                onDismiss = { showHeightDialog.value = false },
                onConfirm = { f, i ->
                    heightFeet = f
                    heightInches = i
                    showHeightDialog.value = false
                }
            )
        }
    }

    if (showWeightUnitDialog.value) {
        UnitSystemSelectionDialog(
            title = appstrings.welcomeWeightUnit,
            options = listOf(unitKgVal, unitLbsVal),
            onOptionSelected = { selected ->
                weightUnit = if (selected == unitKgVal) "Kg" else "Lbs"
                showWeightUnitDialog.value = false
            },
            onDismiss = { showWeightUnitDialog.value = false }
        )
    }

    if (showHeightUnitDialog.value) {
        UnitSystemSelectionDialog(
            title = appstrings.welcomeHeightUnit,
            options = listOf(unitCmVal, unitFtVal),
            onOptionSelected = { selected ->
                heightUnit = if (selected == unitCmVal) "Cm" else "Ft"
                showHeightUnitDialog.value = false
            },
            onDismiss = { showHeightUnitDialog.value = false }
        )
    }
}