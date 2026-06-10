package com.example.coach360.ui.components

import android.annotation.SuppressLint
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.coach360.R
import com.example.coach360.theme.ThemeColors
import com.example.coach360.theme.ThemeColors.TextPrimary
import com.example.coach360.theme.ThemeColors.TextSecondary
import com.example.coach360.ui.weight.InBodyActivity
import com.example.coach360.utils.app.UserData
import com.example.coach360.language.appstrings
import java.util.Locale
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// ==========================
// SECTION: Weight Screen
// ==========================

@Composable
fun WeightScreenContent(
    userState: UserData,
    confettiParties: List<Party>,
    showDialog: Boolean,
    onDismissDialog: () -> Unit,
    onBack: () -> Unit,
    onSetGoal: (Double) -> Unit,
    onWeighIn: (Double) -> Unit,
    onEndDay: () -> Unit
) {
    val context = LocalContext.current
    val showGoalInput = remember { mutableStateOf(false) }
    val showWeighInput = remember { mutableStateOf(false) }
    val showEndDayConfirm = remember { mutableStateOf(false) }
    val todayStr = remember { LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.forLanguageTag(if (com.example.coach360.language.LanguageManager.isArabic) "ar" else "en"))) }

    // Box to layer Konfetti on TOP of everything
    Box(modifier = Modifier.fillMaxSize()) {

        Scaffold(
            containerColor = V0Background,
            topBar = {
                AppTopBar(title = appstrings.weightJourneyTitle, onBack = onBack)
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                // DATE
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ThemeColors.Surface,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.DateRange, null, tint = Color(0xFF1976D2), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = todayStr, color = TextSecondary, fontFamily = AppFont, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // STATS CARDS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    WeightStatCard(
                        title = appstrings.weightCurrent,
                        value = userState.weight.toFloat(),
                        subText = appstrings.unitKg,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(150.dp),
                        isAnimated = true,
                        accentColor = Color(0xFF1976D2)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    WeightStatCard(
                        title = appstrings.weightGoal,
                        value = userState.goalWeight.toFloat(),
                        subText = appstrings.weightTarget,
                        modifier = Modifier
                            .weight(1f)
                            .height(150.dp),
                        isAnimated = false,
                        accentColor = Color(0xFF00BFA5)
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))

                // ACTIONS SECTION
                Text(appstrings.weightUpdateLog, fontSize = 15.sp, fontFamily = AppFont,  color = TextSecondary, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                Spacer(modifier = Modifier.height(8.dp))

                ModernActionButton(
                    text = appstrings.weightWeighIn,
                    subtext = appstrings.weightWeighInSub,
                    iconRes = R.drawable.ic_weighin,
                    color = Color(0xFF1976D2),
                    onClick = { showWeighInput.value = true }
                )

                Spacer(modifier = Modifier.height(10.dp))

                ModernActionButton(
                    text = appstrings.weightSetGoal,
                    subtext = appstrings.weightSetGoalSub,
                    iconRes = R.drawable.ic_setgoal,
                    color = Color(0xFFFFA000),
                    onClick = { showGoalInput.value = true }
                )

                Spacer(modifier = Modifier.height(30.dp))

                Text(appstrings.weightYourStats, fontSize = 16.sp, fontFamily = AppFont, color = TextSecondary, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))

                Spacer(modifier = Modifier.height(6.dp))

                ModernActionButton(
                    text = appstrings.weightInBody,
                    subtext = appstrings.weightInBodySub,
                    iconRes = R.drawable.ic_inbody,
                    color = Color(0xFFFFA000),
                    onClick = {
                        val intent = android.content.Intent(context, InBodyActivity::class.java)
                        context.startActivity(intent)
                    }
                )

                Spacer(modifier = Modifier.height(30.dp))

                // === DAY MANAGEMENT ===
                Text(appstrings.weightDayManagement, fontSize = 16.sp, fontFamily = AppFont, color = TextSecondary, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))

                Spacer(modifier = Modifier.height(6.dp))

                EndDayCard(onEndDayClick = { showEndDayConfirm.value = true })

                Spacer(modifier = Modifier.height(30.dp))
            }
        }

        // CONFETTI LAYER
        if (confettiParties.isNotEmpty()) {
            KonfettiView(
                parties = confettiParties,
                modifier = Modifier.fillMaxSize()
            )
        }

        // CELEBRATION POPUP
        if (showDialog) {
            CelebrationDialog(onDismiss = onDismissDialog)
        }
    }

    // --- DIALOGS ---

    // 1. Weigh In
    if (showWeighInput.value) {
        InputFloatDialog(
            title = appstrings.weightCurrentWeightDialog,
            suffix = appstrings.unitKg,
            initialValue = if(userState.weight > 0) userState.weight.toString() else "",
            onDismiss = { showWeighInput.value = false },
            onConfirm = {
                onWeighIn(it)
                showWeighInput.value = false
            }
        )
    }

    // 2. Set Goal
    if (showGoalInput.value) {
        InputFloatDialog(
            title = appstrings.weightSetTargetDialog,
            suffix = appstrings.unitKg,
            initialValue = if(userState.goalWeight > 0) userState.goalWeight.toString() else "",
            onDismiss = { showGoalInput.value = false },
            onConfirm = {
                onSetGoal(it)
                showGoalInput.value = false
            }
        )
    }

    // 3. Confirm End Day (Safety)
    if (showEndDayConfirm.value) {
        AlertDialog(
            onDismissRequest = { showEndDayConfirm.value = false },
            title = { Text(appstrings.weightEndDayTitle, fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = { Text(appstrings.weightEndDayMsg, fontWeight = FontWeight.Bold, color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        onEndDay()
                        showEndDayConfirm.value = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))
                ) { Text(appstrings.weightYesEndDay) }
            },
            dismissButton = {
                TextButton(onClick = { showEndDayConfirm.value = false }) { Text(appstrings.Cancel, color = TextPrimary) }
            },
            containerColor = ThemeColors.Surface
        )
    }
}

// ======================= COMPONENTS =======================
@Composable
fun WeightStatCard(
    title: String,
    value: Float,
    subText: String,
    modifier: Modifier = Modifier,
    isAnimated: Boolean,
    accentColor: Color
) {
    Card(
        modifier = modifier.shadow(8.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ThemeColors.Surface)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Deco Bubble
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 10.dp, y = (-10).dp)
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.3f))
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(title, color = TextPrimary, fontFamily = AppFont, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Column {
                    if (isAnimated) AnimatedWeightCounter(value)
                    else Text(
                        text = if (value > 0) value.toString() else "--",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3FEDFF)
                    )
                    Text(subText, color = accentColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ModernActionButton(
    text: String,
    subtext: String,
    @DrawableRes iconRes: Int,
    color: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = ThemeColors.Surface),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .shadow(4.dp, RoundedCornerShape(20.dp))
    ) {
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.15f))
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text, color = TextPrimary, fontFamily = AppFont, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(subtext, color = TextSecondary, fontFamily = AppFont, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.LightGray, modifier = Modifier.rotate(180f))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EndDayCard(onEndDayClick: () -> Unit) {
    Card(
        onClick = onEndDayClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = V0Surface),
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .shadow(4.dp, RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = Color(0xFFD32F2F),
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFD32F2F).copy(alpha = 0.1f))
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(0.5f)) {
                Text(appstrings.weightEndDayReset, fontWeight = FontWeight.Bold, fontFamily = AppFont, fontSize = 14.sp, color = Color(0xFFC62828))
            }

            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Action",
                tint = TextSecondary.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun CelebrationDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = ThemeColors.Surface),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🎉", fontSize = 60.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(appstrings.weightGoalReachedTitle, fontSize = 24.sp, fontFamily = AppFont, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Text(appstrings.weightGoalReachedMsg, fontFamily = AppFont, textAlign = TextAlign.Center, color = TextSecondary)
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)), shape = RoundedCornerShape(12.dp)) {
                    Text(appstrings.weightAwesomeBtn)
                }
            }
        }
    }
}

@Composable
fun InputFloatDialog(
    title: String,
    suffix: String,
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var text by remember { mutableStateOf(initialValue) }
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = V0Surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { if(it.all { c -> c.isDigit() || c == '.'}) text = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    label = { Text(suffix, color = TextPrimary) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1976D2),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text(appstrings.Cancel, color = Color.Red) }
                    Button(
                        onClick = { val num = text.toDoubleOrNull(); if (num != null) onConfirm(num) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(appstrings.profileSave) }
                }
            }
        }
    }
}
@SuppressLint("DefaultLocale")
@Composable
fun AnimatedWeightCounter(targetValue: Float) {
    val valueToAnimate = if (targetValue <= 0f) 0f else targetValue
    val animatedValue by animateFloatAsState(
        targetValue = valueToAnimate,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "WeightAnim"
    )
    Text(
        text = String.format("%.1f", animatedValue),
        fontSize = 36.sp,
        fontWeight = FontWeight.ExtraBold,
        color = TextPrimary
    )
}
