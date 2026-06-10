package com.example.coach360.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coach360.data.body.WorkoutSession
import com.example.coach360.language.LanguageManager.isArabic
import com.example.coach360.language.appstrings
import com.example.coach360.theme.ThemeColors
import com.example.coach360.utils.api.WorkoutAiService
import com.example.coach360.utils.app.FailDialog
import com.example.coach360.utils.app.SuccessDialog
import com.example.coach360.utils.media.WorkoutExporter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiWorkoutPlannerScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()

    // Configuration states
    var daysCount by remember { mutableIntStateOf(4) }
    var selectedSplit by remember { mutableStateOf("Arnold Split") }
    var exercisesPerDay by remember { mutableIntStateOf(6) }
    val exercisesList = (3..9).toList()
    val showLangDialog = remember { mutableStateOf(false) }
    var isGenerating by remember { mutableStateOf(false) }
    var generatedPlan by remember { mutableStateOf<List<WorkoutSession>?>(null) }
    val showSuccessDialog = remember { mutableStateOf(false) }
    val failMessage = remember { mutableStateOf<String?>(null) }

    val daysList = listOf(3, 4, 5, 6)

    // Split options perfectly matching the screenshot
    val splitOptions = listOf(
        Pair("Arnold Split", "Chest & Back, Shoulders & Arms, Legs"),
        Pair("Push-Pull-Legs (PPL)", "Push muscles, Pull muscles, Legs"),
        Pair("Upper-Lower Split", "Upper body, Lower body alternating"),
        Pair("Full Body Split", "Complete body each session")
    )

    val aiService = remember { WorkoutAiService(apiKey = "AIzaSyC1Fl8ki6-TdO9NhNREo5QZAZi4yWRJp98") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = V0TextDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent
                )
            )
        },
        containerColor = V0Background
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (generatedPlan == null) {
                // --- CONFIGURATION VIEW (Matches Screenshot) ---
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Area
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(Color(0xFF1976D2), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = appstrings.plannerTitle,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AppFont,
                        color = V0TextDark
                    )

                    Spacer(Modifier.height(24.dp))

                    // Large Card Container
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ThemeColors.Surface),
                        border = BorderStroke(1.dp, ThemeColors.Border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            // Smart Variables for Premium Dark/Light mode switching
                            val isDark = ThemeColors.isDark
                            val brandBlue = Color(0xFF1976D2)
                            val selectedBgColor = if (isDark) brandBlue.copy(alpha = 0.15f) else Color(0xFFEBF3FC)

                            // 1. Days Count Selection
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.DateRange,
                                    contentDescription = null,
                                    tint = brandBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    appstrings.plannerTrainingDays,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = AppFont,
                                    color = ThemeColors.TextPrimary // Smart Black/White
                                )
                            }
                            Spacer(Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                daysList.forEach { day ->
                                    val isSelected = daysCount == day
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) selectedBgColor else ThemeColors.Surface)
                                            .border(
                                                1.dp,
                                                if (isSelected) brandBlue else ThemeColors.Border, // Smart Border
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { daysCount = day }
                                            .padding(vertical = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = day.toString(),
                                                fontSize = 22.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) brandBlue else ThemeColors.TextPrimary
                                            )
                                            Text(
                                                text = appstrings.plannerDaysSuffix,
                                                fontSize = 12.sp,
                                                color = if (isSelected) brandBlue else ThemeColors.TextSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(24.dp))
                            HorizontalDivider(color = ThemeColors.Border, thickness = 1.dp) // Smart Divider
                            Spacer(Modifier.height(24.dp))

                            // 2. Exercises Per Day Selection
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.FitnessCenter,
                                    contentDescription = null,
                                    tint = brandBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    appstrings.plannerExercisesPerDay,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = AppFont,
                                    color = ThemeColors.TextPrimary // Smart Black/White
                                )
                            }
                            Spacer(Modifier.height(16.dp))

                            androidx.compose.foundation.lazy.LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(exercisesList.size) { index ->
                                    val count = exercisesList[index]
                                    val isSelected = exercisesPerDay == count

                                    Box(
                                        modifier = Modifier
                                            .width(76.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) selectedBgColor else ThemeColors.Surface)
                                            .border(
                                                1.dp,
                                                if (isSelected) brandBlue else ThemeColors.Border, // Smart Border
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { exercisesPerDay = count }
                                            .padding(vertical = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = count.toString(),
                                                fontSize = 22.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) brandBlue else ThemeColors.TextPrimary
                                            )
                                            Text(
                                                text = appstrings.plannerExercisesSuffix,
                                                fontSize = 11.sp,
                                                color = if (isSelected) brandBlue else ThemeColors.TextSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(24.dp))
                            HorizontalDivider(color = ThemeColors.Border, thickness = 1.dp) // Smart Divider
                            Spacer(Modifier.height(24.dp))

                            // 3. Routine Split Selection
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Layers,
                                    contentDescription = null,
                                    tint = brandBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    appstrings.plannerRoutineSplit,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = AppFont,
                                    color = ThemeColors.TextPrimary // Smart Black/White
                                )
                            }
                            Spacer(Modifier.height(16.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                splitOptions.forEach { split ->
                                    val isSelected = selectedSplit == split.first
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) selectedBgColor else ThemeColors.Surface)
                                            .border(
                                                1.dp,
                                                if (isSelected) brandBlue else ThemeColors.Border, // Smart Border
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { selectedSplit = split.first }
                                            .padding(vertical = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = appstrings.getSplitName(split.first),
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) brandBlue else ThemeColors.TextPrimary // Highlight Title
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = appstrings.getSplitDescription(split.first),
                                                fontSize = 13.sp,
                                                color = ThemeColors.TextSecondary, // Smart Gray
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(24.dp))
                            HorizontalDivider(color = ThemeColors.Border, thickness = 1.dp) // Smart Divider
                            Spacer(Modifier.height(24.dp))

                            // 4. Generate Button
                            Button(
                                onClick = {
                                    if (!isOnline(context)) {
                                        failMessage.value = "CHEF_NO_INTERNET"
                                        return@Button
                                    }
                                    showLangDialog.value = true
                                },
                                enabled = !isGenerating,
                                modifier = Modifier.fillMaxWidth().height(54.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F91E6)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                if (isGenerating) {
                                    CircularProgressIndicator(
                                        color = V0TextDark,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(appstrings.Processing, fontFamily = AppFont, color = V0TextDark)
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                            tint = Color.White
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            appstrings.plannerGenerateWorkout,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Extra padding at the bottom of the scroll
                    Spacer(Modifier.height(24.dp))
                }
            } else {
                // --- GENERATED TABLE VIEW ---
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        WorkoutTableUi(
                            workoutSessions = generatedPlan ?: emptyList(),
                            graphicsLayer = graphicsLayer
                        )
                    }

                    // Action Row: Export & Start Over
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { generatedPlan = null },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(appstrings.plannerResetPlan, color = ThemeColors.TextSecondary)
                        }

                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    val success = WorkoutExporter.saveTableToStorage(context, graphicsLayer)
                                    if (success) {
                                        showSuccessDialog.value = true
                                    } else {
                                        val msg = if (isArabic) "فشل التصدير. يرجى المحاولة مرة أخرى." else "Export failed. Please try again."
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(appstrings.plannerSaveTable, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
    // Show the Success Dialog when triggered
    if (showSuccessDialog.value) {
        SuccessDialog(
            message = appstrings.plannerImageSaved,
            onDismiss = { showSuccessDialog.value = false }
        )
    }
    if (failMessage.value != null) {
        val displayMsg = when (failMessage.value) {
            "CHEF_NO_INTERNET" -> appstrings.chefNoInternet
            "GENERATE_FAILED" -> appstrings.plannerGeneratePlanFailed
            else -> failMessage.value!!
        }
        FailDialog(message = displayMsg) { failMessage.value = null }
    }
    if (showLangDialog.value) {
        AiLanguageSelectionDialog(
            onDismiss = { showLangDialog.value = false },
            onLanguageSelected = { lang ->
                showLangDialog.value = false // Close the popup

                isGenerating = true // Start generating with the chosen language
                coroutineScope.launch {
                    val response = aiService.generateWorkoutPlan(daysCount, selectedSplit, exercisesPerDay, lang)
                    isGenerating = false
                    if (response != null) {
                        generatedPlan = response.plan
                    } else {
                        failMessage.value = "GENERATE_FAILED"
                    }
                }
            }
        )
    }
}