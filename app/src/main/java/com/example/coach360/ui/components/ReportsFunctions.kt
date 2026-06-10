package com.example.coach360.ui.components

import android.annotation.SuppressLint
import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coach360.data.food.FoodLogEntry
import com.example.coach360.data.weightlog.DailyLogEntity
import com.example.coach360.language.LanguageManager
import com.example.coach360.language.appstrings
import com.example.coach360.ui.reports.DateRange
import com.example.coach360.ui.reports.ReportsUIState
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.math.cos
import kotlin.math.sin
import com.example.coach360.theme.ThemeColors
import com.example.coach360.theme.ThemeColors.Custom
import com.example.coach360.theme.ThemeColors.TextDarkGray
import com.example.coach360.theme.ThemeColors.TextPrimary
import com.example.coach360.theme.ThemeColors.TextSecondary
import com.example.coach360.ui.reports.label

// ==========================
// SECTION: REPORTS
// ==========================
@Composable
fun ModernWeightLineChart(logs: List<DailyLogEntity>, goalWeight: Double = 0.0) {
    // 1. Filter invalid zero weights and sort by date
    val validLogs = remember(logs) { logs.filter { it.weight > 0.1 }.sortedBy { it.date } }

    if (validLogs.isEmpty()) {
        Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            Text("No Weight Logs Yet", color = Color.LightGray, fontFamily = AppFont)
        }
        return
    }

    // SMART LOGIC: Determine if user is Bulking or Cutting
    val startW = validLogs.first().weight
    val isGainingGoal = goalWeight > startW && goalWeight > 0.1

    // 2. Prepare Min/Max for Scaling
    val weights = validLogs.map { it.weight.toFloat() }
    val maxWeight = (weights.maxOrNull() ?: 100f) + 2f // Padding top
    val minWeight = (weights.minOrNull() ?: 0f) - 2f   // Padding bottom
    val weightRange = (maxWeight - minWeight).coerceAtLeast(1f) // Avoid divide by zero

    // 3. Animation State (Restarts smoothly when data changes)
    val progress = remember { Animatable(0f) }
    LaunchedEffect(validLogs) {
        progress.snapTo(0f) // Reset
        progress.animateTo(1f, animationSpec = tween(1500, easing = androidx.compose.animation.core.FastOutSlowInEasing))
    }

    // 1. HOIST ALL COLORS BEFORE THE CANVAS
    val gridColorInt = TextSecondary.toArgb()
    val primaryTextColorInt = TextPrimary.toArgb()
    val surfaceColor = ThemeColors.Surface
    val textSecondaryColor = TextSecondary

    val chartHeight = 220.dp
    val primaryColor = Color(0xFF1976D2)
    val successColor = Color(0xFF4CAF50)
    val failColor = Color(0xFFE53935)

    val gradientFill = Brush.verticalGradient(
        colors = listOf(primaryColor.copy(alpha = 0.3f), Color.Transparent)
    )

    Canvas(modifier = Modifier.fillMaxWidth().height(chartHeight)) {
        val width = size.width
        val height = size.height
        val paddingBottom = 40f
        val effectiveHeight = height - paddingBottom

        // --- Draw Background Grid Lines ---
        val gridSteps = 3
        val textPaint = Paint().apply {
            color = gridColorInt // Use hoisted int
            textSize = 30f
            textAlign = Paint.Align.RIGHT
        }
        for (i in 0..gridSteps) {
            val ratio = i.toFloat() / gridSteps
            val y = effectiveHeight * ratio
            val wValue = maxWeight - (ratio * weightRange)
            drawLine(
                start = Offset(0f, y),
                end = Offset(width, y),
                color = textSecondaryColor.copy(alpha = 0.5f), // Use hoisted color
                strokeWidth = 1.dp.toPx()
            )
            drawContext.canvas.nativeCanvas.drawText("${wValue.toInt()}", width - 10f, y - 5f, textPaint)
        }

        // --- THE GRAPH LOGIC ---
        if (validLogs.size == 1) {
            // Case A: Single Day Log (Draw a pulsed Point)
            val point = Offset(width / 2, effectiveHeight / 2)
            drawCircle(primaryColor.copy(alpha = 0.2f), radius = 16.dp.toPx() * progress.value, center = point)
            drawCircle(primaryColor, radius = 6.dp.toPx(), center = point)
            drawCircle(surfaceColor, radius = 3.dp.toPx(), center = point)

            val textPaintCenter = Paint().apply {
                color = android.graphics.Color.DKGRAY
                textSize = 36f
                textAlign = Paint.Align.CENTER
            }
            drawContext.canvas.nativeCanvas.drawText(
                "${validLogs[0].weight} kg", point.x, point.y - 40f, textPaintCenter
            )
            drawContext.canvas.nativeCanvas.drawText(
                formatDate(validLogs[0].date), point.x, height - 5f, textPaintCenter
            )

        } else {
            // Case B: Multiple Days (Draw Curved Line)
            val points = validLogs.mapIndexed { index, log ->
                val x = (index.toFloat() / (validLogs.size - 1)) * width
                val normalizedY = (log.weight.toFloat() - minWeight) / weightRange
                val y = effectiveHeight - (normalizedY * effectiveHeight)
                Offset(x, y)
            }

            // Build the full smooth path
            val strokePath = androidx.compose.ui.graphics.Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 0 until points.size - 1) {
                    val p0 = points[i]
                    val p1 = points[i + 1]
                    val controlX1 = (p0.x + p1.x) / 2f
                    val controlX2 = (p0.x + p1.x) / 2f
                    cubicTo(controlX1, p0.y, controlX2, p1.y, p1.x, p1.y)
                }
            }

            // MAGIC: PathMeasure tracks the length of the line so we can draw it over time!
            val pathMeasure = androidx.compose.ui.graphics.PathMeasure()
            pathMeasure.setPath(strokePath, false)

            val animatedPath = androidx.compose.ui.graphics.Path()
            // This grabs a "slice" of the line based on the animation progress (0.0 to 1.0)
            pathMeasure.getSegment(0f, pathMeasure.length * progress.value, animatedPath, true)

            val fillPath = androidx.compose.ui.graphics.Path().apply {
                addPath(strokePath)
                lineTo(points.last().x, effectiveHeight)
                lineTo(points.first().x, effectiveHeight)
                close()
            }

            // Draw Fill (Smoothly fading in)
            drawPath(path = fillPath, brush = gradientFill, alpha = progress.value)

            // Draw Line Stroke (Physically moving left to right, going up and down!)
            drawPath(
                path = animatedPath,
                color = primaryColor,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )

            // Draw Smart Dots (They pop in as the line reaches them)
            points.forEachIndexed { index, point ->
                val dotProgress = (index.toFloat() / (validLogs.size - 1))
                if (progress.value >= dotProgress) { // Only draw if the line has reached this dot!

                    // SMART COLOR LOGIC
                    var dotColor = primaryColor
                    if (index > 0 && goalWeight > 0.1) {
                        val diff = validLogs[index].weight - validLogs[index - 1].weight
                        dotColor = when {
                            diff == 0.0 -> primaryColor
                            isGainingGoal && diff > 0 -> successColor // Bulking & Gained = Green
                            isGainingGoal && diff < 0 -> failColor    // Bulking & Lost = Red
                            !isGainingGoal && diff < 0 -> successColor// Cutting & Lost = Green
                            !isGainingGoal && diff > 0 -> failColor   // Cutting & Gained = Red
                            else -> primaryColor
                        }
                    }

                    drawCircle(surfaceColor, radius = 5.dp.toPx(), center = point)
                    drawCircle(dotColor, radius = 5.dp.toPx(), center = point, style = Stroke(2.dp.toPx()))
                }
            }

            // Draw X-Axis Dates
            val textPaintDate = Paint().apply {
                color = primaryTextColorInt
                textSize = 30f
            }
            textPaintDate.textAlign = Paint.Align.LEFT
            drawContext.canvas.nativeCanvas.drawText(formatDate(validLogs.first().date), 10f, height - 5f, textPaintDate)

            textPaintDate.textAlign = Paint.Align.RIGHT
            drawContext.canvas.nativeCanvas.drawText(formatDate(validLogs.last().date), width - 10f, height - 5f, textPaintDate)
        }
    }
}
@Composable
fun ModernCalorieBarChart(logs: List<DailyLogEntity>, targetCalories: Int = 0) {
    // 1. Prepare Data (Sorted by date)
    val validLogs = remember(logs) { logs.sortedBy { it.date } }

    if (validLogs.isEmpty()) {
        Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            Text("No Calorie Logs Yet", color = Color.LightGray, fontFamily = AppFont)
        }
        return
    }

    // SMART SCALING: Ensure the chart is tall enough to show the Target Line AND the highest bar
    val highestLog = validLogs.maxOfOrNull { it.calories } ?: 0
    val maxScale = maxOf(highestLog, if (targetCalories > 0) targetCalories else 2000).toFloat() * 1.2f
    val maxCalories = maxScale.coerceAtLeast(2000f)

    // Animation restarts smoothly when changing tabs
    val progress = remember { Animatable(0f) }
    LaunchedEffect(validLogs) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(1000, easing = androidx.compose.animation.core.FastOutSlowInEasing))
    }

    val chartHeight = 220.dp
    val primaryColor = Color(0xFF1976D2)
    val normalGradient = Brush.verticalGradient(listOf(primaryColor, primaryColor.copy(alpha = 0.5f)))
    val perfectGradient = Brush.verticalGradient(listOf(Color(0xFF4CAF50), Color(0xFF4CAF50).copy(alpha = 0.5f)))
    val overGradient = Brush.verticalGradient(listOf(Color(0xFFE53935), Color(0xFFE53935).copy(alpha = 0.5f)))

    // 1. HOIST THE NATIVE INT COLORS HERE
    val textPrimaryInt = TextPrimary.toArgb()
    val textSecondaryInt = TextSecondary.toArgb()
    val targetLineColor = TextPrimary
    val gridLineColor = TextDarkGray

    val targetLabel = appstrings.reportCalTarget

    Canvas(modifier = Modifier.fillMaxWidth().height(chartHeight)) {
        val width = size.width
        val height = size.height
        val paddingBottom = 40f
        val effectiveHeight = height - paddingBottom

        // --- BACKGROUND GRID ---
        val gridSteps = 3
        val textPaintGrid = Paint().apply {
            color = textSecondaryInt // Use hoisted int
            textSize = 30f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }

        for (i in 0..gridSteps) {
            val ratio = i.toFloat() / gridSteps
            val y = effectiveHeight * ratio
            val value = maxCalories - (ratio * maxCalories)
            drawLine(
                start = Offset(0f, y),
                end = Offset(width, y),
                color = gridLineColor.copy(alpha = 0.3f),
                strokeWidth = 1.dp.toPx()
            )
            if (i < gridSteps) {
                drawContext.canvas.nativeCanvas.drawText(
                    "${value.toInt()}", width - 10f, y - 5f, textPaintGrid
                )
            }
        }

        // --- SMART TARGET DASHED LINE ---
        if (targetCalories > 0) {
            val targetY = effectiveHeight - ((targetCalories.toFloat() / maxCalories) * effectiveHeight)

            drawLine(
                color = targetLineColor, // Use hoisted compose color
                start = Offset(0f, targetY),
                end = Offset(width, targetY),
                strokeWidth = 2.dp.toPx(),
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
            )

            val targetTextPaint = Paint().apply {
                color = textPrimaryInt // Use hoisted int
                textSize = 32f
                isFakeBoldText = true
                textAlign = Paint.Align.LEFT
                isAntiAlias = true
            }
            drawContext.canvas.nativeCanvas.drawText("$targetLabel :  $targetCalories", 10f, targetY - 24f, targetTextPaint)
        }

        // --- DRAW BARS ---
        val barCount = validLogs.size
        val spacing = 12.dp.toPx()
        val totalSpacing = (barCount - 1) * spacing
        val maxBarWidth = 40.dp.toPx()
        val computedBarWidth = ((width - totalSpacing) / barCount).coerceAtMost(maxBarWidth)

        val totalContentWidth = (computedBarWidth * barCount) + ((barCount - 1) * spacing).coerceAtLeast(0f)
        val startXOffset = (width - totalContentWidth) / 2f

        validLogs.forEachIndexed { index, log ->
            val barHeightRaw = (log.calories.toFloat() / maxCalories) * effectiveHeight
            val barHeight = barHeightRaw * progress.value // Animate height

            val x = startXOffset + index * (computedBarWidth + spacing)
            val y = effectiveHeight - barHeight

            // SMART COLOR LOGIC
            val barBrush = if (targetCalories > 0) {
                when {
                    log.calories > targetCalories + 100 -> overGradient // Exceeded target by 100+ cals -> RED
                    kotlin.math.abs(log.calories - targetCalories) <= 100 -> perfectGradient // Within 100 cals -> GREEN
                    else -> normalGradient // Safely under target -> BLUE
                }
            } else {
                normalGradient
            }

            drawRoundRect(
                brush = barBrush,
                topLeft = Offset(x, y),
                size = androidx.compose.ui.geometry.Size(computedBarWidth, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f)
            )

            if (validLogs.size <= 7) {
                val textPaintVal = Paint().apply {
                    color = textSecondaryInt
                    textSize = 28f
                    textAlign = Paint.Align.CENTER
                    isFakeBoldText = true
                }
                drawContext.canvas.nativeCanvas.drawText(
                    "${log.calories}", x + computedBarWidth / 2, y - 10f, textPaintVal
                )
            }
        }

        // --- DRAW X-AXIS DATES ---
        val textPaintDate = Paint().apply {
            color = textPrimaryInt
            textSize = 30f
            isAntiAlias = true
        }
        textPaintDate.textAlign = Paint.Align.LEFT
        drawContext.canvas.nativeCanvas.drawText(formatDate(validLogs.first().date), 0f, height - 5f, textPaintDate)

        textPaintDate.textAlign = Paint.Align.RIGHT
        drawContext.canvas.nativeCanvas.drawText(formatDate(validLogs.last().date), width, height - 5f, textPaintDate)

        if (validLogs.size > 2) {
            textPaintDate.textAlign = Paint.Align.CENTER
            val midIndex = validLogs.size / 2
            drawContext.canvas.nativeCanvas.drawText(formatDate(validLogs[midIndex].date), width / 2, height - 5f, textPaintDate)
        }
    }
}

@SuppressLint("DefaultLocale")
@Composable
fun SummaryStatsCalories(logs: List<DailyLogEntity>) {
    val calorieLogs = logs.filter { it.calories > 0 }
    val totalCals = calorieLogs.sumOf { it.calories }
    val avgCals = if (calorieLogs.isNotEmpty()) totalCals / calorieLogs.size else 0

    Surface(shape = RoundedCornerShape(16.dp), color = V0Surface, shadowElevation = 2.dp) {
        Row(modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(appstrings.reportAvgCal, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary, fontFamily = AppFont)
                Spacer(modifier = Modifier.height(5.dp))
                Text("$avgCals", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2196F3))
            }
        }
    }
}
@SuppressLint("DefaultLocale")
@Composable
fun SummaryStatsWeight(logs: List<DailyLogEntity>, goalWeight: Double) {
    val weightLogs = logs.filter { it.weight > 0.1 }.sortedBy { it.date }
    val isAr = LanguageManager.isArabic

    // 1. Compare the very FIRST weight to the CURRENT weight (Total Progress)
    val startW = weightLogs.firstOrNull()?.weight ?: 0.0
    val endW = weightLogs.lastOrNull()?.weight ?: 0.0

    val diff = if (weightLogs.isNotEmpty()) endW - startW else 0.0

    // 2. Smart Formatting
    val unit = appstrings.unitKg
    val diffStr = when {
        diff > 0 -> "+${String.format("%.1f", diff)} $unit"
        diff < 0 -> "${String.format("%.1f", diff)} $unit"
        else -> "0.0 $unit"
    }

    // 3. Smart Colors (Adapts to Bulking vs Cutting)
    val isGainingGoal = goalWeight > startW && goalWeight > 0.1
    val diffColor = when {
        diff == 0.0 -> TextDarkGray
        goalWeight < 0.1 -> if (diff < 0) Color(0xFF4CAF50) else Color(0xFFE53935)
        isGainingGoal && diff > 0 -> Color(0xFF4CAF50)
        isGainingGoal -> Color(0xFFE53935)
        !isGainingGoal && diff < 0 -> Color(0xFF4CAF50)
        else -> Color(0xFFE53935)
    }

    Surface(shape = RoundedCornerShape(16.dp), color = V0Surface, shadowElevation = 2.dp) {
        Row(modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(appstrings.reportWeightChange, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary, fontFamily = AppFont)
                Spacer(modifier = Modifier.height(5.dp))

                CompositionLocalProvider(LocalLayoutDirection provides if (isAr) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                    if (weightLogs.size < 2) {
                        Text("0.0 $unit", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                    } else {
                        Text(diffStr, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = diffColor)
                    }
                }
            }
        }
    }
}

@SuppressLint("DefaultLocale")
@Composable
fun GoalProgressTracker(logs: List<DailyLogEntity>, goalWeight: Double, currentWeight: Double) {
    if (goalWeight < 0.1) return

    val validLogs = logs.filter { it.weight > 0.1 }.sortedBy { it.date }
    val startWeight = validLogs.firstOrNull()?.weight ?: currentWeight

    // 1. Smartly determine goal direction (Bulking vs Cutting)
    val isGaining = goalWeight > startWeight

    val distanceRemaining = kotlin.math.abs(currentWeight - goalWeight)
    val totalDistance = kotlin.math.abs(startWeight - goalWeight)

    // 2. Check if surpassed/reached
    val isReached = if (isGaining) currentWeight >= goalWeight else currentWeight <= goalWeight
    val isSurpassed = if (isGaining) currentWeight > goalWeight else currentWeight < goalWeight

    // 3. Calculate Progress Bar Math (0.0 to 1.0)
    val progressPct = if (isReached) 1f else if (totalDistance > 0) {
        ((totalDistance - distanceRemaining) / totalDistance).toFloat().coerceIn(0f, 1f)
    } else 0f

    // 4. Dynamic Smart Text
    val statusTitle = when {
        isSurpassed && distanceRemaining >= 0.5 -> appstrings.goalSurpassed
        isReached -> appstrings.goalReached
        distanceRemaining <= 2.0 -> appstrings.goalAlmost
        progressPct >= 0.5f -> appstrings.goalOnTrack
        else -> appstrings.goalKeepPushing
    }

    val subtitle = when {
        isSurpassed && distanceRemaining >= 0.5 -> appstrings.goalPastTarget(String.format("%.1f", distanceRemaining))
        isReached -> appstrings.goalHitTarget
        else -> {
            val formattedWeight = String.format("%.1f", distanceRemaining)
            if (isGaining) appstrings.goalLeftToGain(formattedWeight) else appstrings.goalLeftToLose(formattedWeight)
        }
    }

    // 5. UI
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = V0Surface,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isReached) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = if (isReached) Color(0xFF4CAF50) else Color(0xFFFF9800)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(statusTitle, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary, fontFamily = AppFont)
                    Text(subtitle, fontSize = 13.sp, color = TextPrimary, fontFamily = AppFont)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Progress Bar Header
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${appstrings.goalStart}: ${String.format("%.1f", startWeight)} ${appstrings.unitKg}", fontSize = 14.sp, color = TextPrimary, fontFamily = AppFont)
                Text("${appstrings.goalTarget}: $goalWeight ${appstrings.unitKg}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (isReached) Color(0xFF4CAF50) else Color(0xFF1976D2), fontFamily = AppFont)
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Animated Progress Bar
            LinearProgressIndicator(
                progress = { progressPct },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = if (isReached) Color(0xFF4CAF50) else Color(0xFF1976D2),
                trackColor = Color(0xFFE3F2FD)
            )
        }
    }
}
@Composable
fun MacrosPieChartTab(log: DailyLogEntity) {
    val carbs = log.carbs
    val fat = log.fats
    val protein = log.protein
    val total = carbs + fat + protein

    // Safety check
    if (total <= 0) {
        EmptyState(appstrings.macroLogMeals)
        return
    }

    val carbsPct = (carbs / total).toFloat() * 100f
    val fatPct = (fat / total).toFloat() * 100f
    val proteinPct = (protein / total).toFloat() * 100f

    val carbsColor = Color(0xFF4A7EAE)
    val fatColor = Color(0xFFE55D52)
    val proteinColor = Color(0xFFA1CA47)

    val surfaceColorInt = ThemeColors.Surface.toArgb()

    Column(
        modifier = Modifier.fillMaxWidth().background(ThemeColors.Surface).padding(vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Pie Chart
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val startAngle = -90f // Start from top
                var currentAngle = startAngle

                // Carbs arc
                val carbsSweep = (carbsPct / 100f) * 360f
                drawArc(color = carbsColor, startAngle = currentAngle, sweepAngle = carbsSweep, useCenter = true)
                currentAngle += carbsSweep

                // Protein arc (In the image, protein comes after carbs clockwise)
                val proteinSweep = (proteinPct / 100f) * 360f
                drawArc(color = proteinColor, startAngle = currentAngle, sweepAngle = proteinSweep, useCenter = true)
                currentAngle += proteinSweep

                // Fat arc
                val fatSweep = (fatPct / 100f) * 360f
                drawArc(color = fatColor, startAngle = currentAngle, sweepAngle = fatSweep, useCenter = true)

                // Draw text labels on the pie chart
                val radius = size.width / 4 // Middle of the arc

                fun drawTextLabel(percentage: Int, startAngle: Float, sweepAngle: Float) {
                    if (percentage < 3) return // Don't draw if too small
                    val angleInRadians = (startAngle + sweepAngle / 2) * (Math.PI / 180)
                    val x = center.x + radius * cos(angleInRadians).toFloat()
                    val y = center.y + radius * sin(angleInRadians).toFloat()

                    val textPaint = Paint().apply {
                        color = surfaceColorInt
                        textSize = 36f
                        textAlign = Paint.Align.CENTER
                        isFakeBoldText = true
                    }
                    drawContext.canvas.nativeCanvas.drawText("${percentage}%", x, y + 10f, textPaint)
                }

                var labelAngle = startAngle
                drawTextLabel(carbsPct.toInt(), labelAngle, carbsSweep)
                labelAngle += carbsSweep
                drawTextLabel(proteinPct.toInt(), labelAngle, proteinSweep)
                labelAngle += proteinSweep
                drawTextLabel(fatPct.toInt(), labelAngle, fatSweep)
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Legend and List Rows
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {

            // Header Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Spacer(modifier = Modifier.weight(1.1f))
                Text(appstrings.macroTotal, fontSize = 12.sp, color = V0TextDark, modifier = Modifier.weight(0.3f), textAlign = TextAlign.End)
                Text(appstrings.macroGoal, fontSize = 12.sp, color = V0TextDark, modifier = Modifier.weight(0.3f), textAlign = TextAlign.End)
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFFF1F5F9))

            // Carbs Row
            MacroListRow(appstrings.macroCarbs, carbs, carbsPct.toInt(), "45%", carbsColor)
            HorizontalDivider(color = Color(0xFFF1F5F9))

            // Fat Row
            MacroListRow(appstrings.macroFat, fat, fatPct.toInt(), "25%", fatColor)
            HorizontalDivider(color = Color(0xFFF1F5F9))

            // Protein Row
            MacroListRow(appstrings.macroProtein, protein, proteinPct.toInt(), "30%", proteinColor)
            HorizontalDivider(color = Color(0xFFF1F5F9))
        }
    }
}
@Composable
fun MacroListRow(name: String, amount: Double, actualPct: Int, goalPct: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Color Square
        Box(modifier = Modifier.size(14.dp).background(color))
        Spacer(modifier = Modifier.width(12.dp))

        // Name & Grams
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text(name, fontSize = 14.sp, color = TextPrimary)
            Spacer(modifier = Modifier.width(4.dp))
            Text("(${amount.toInt()}g)", fontSize = 12.sp, color = TextSecondary)
        }

        // Total %
        Text("$actualPct%", fontSize = 14.sp, color = TextPrimary, modifier = Modifier.weight(0.3f).padding(top=2.dp), textAlign = TextAlign.End)

        // Goal %
        Text(goalPct, fontSize = 14.sp, color = Color(0xFF5CA3D3), modifier = Modifier.weight(0.3f).padding(top=2.dp), textAlign = TextAlign.End)
    }
}
@Composable
fun FoodHistoryList(foods: List<FoodLogEntry>) {
    val context = LocalContext.current
    val grouped = remember(foods) { foods.groupBy { it.date } }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            grouped.forEach { (date, items) ->
                // 1. STATE: Track if this specific date is expanded (defaults to true)
                var isExpanded by remember {
                    mutableStateOf(
                        !ReportsUIState.collapsedDates.contains(
                            date
                        )
                    )
                }


                val isAr = LanguageManager.isArabic // Access the state
                @Suppress("DEPRECATION")
                val locale = if (isAr) Locale("ar") else Locale.ENGLISH

                val dateLabel = try {
                    val parsed = LocalDate.parse(date)
                    val today = LocalDate.now()

                    when (parsed) {
                        today -> if (isAr) "اليوم" else "Today"
                        today.minusDays(1) -> if (isAr) "أمس" else "Yesterday"
                        else -> {
                            val formatter = DateTimeFormatter.ofPattern("EEE, MMM dd", locale)
                            parsed.format(formatter)
                        }
                    }
                } catch (_: Exception) {
                    date
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = V0Surface,
                    shadowElevation = 1.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        // 2. HEADER: Clickable row to toggle expansion
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    // Removes the gray ripple block so it feels cleaner
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        isExpanded = !isExpanded
                                        if (isExpanded) ReportsUIState.collapsedDates.remove(date)
                                        else ReportsUIState.collapsedDates.add(date)

                                        // Save the new state instantly!
                                        ReportsUIState.save(context)
                                    }
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                dateLabel,
                                color = Color(0xFF2196F3),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )

                            // Arrow Icon that changes based on state
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isExpanded) "Collapse" else "Expand",
                                tint = Color(0xFF2196F3)
                            )
                        }

                        // 3. CONTENT: Animated Expand/Collapse
                        androidx.compose.animation.AnimatedVisibility(visible = isExpanded) {
                            Column {
                                HorizontalDivider(
                                    Modifier.padding(top = 12.dp, bottom = 8.dp),
                                    color = TextPrimary
                                )

                                items.forEachIndexed { _, item ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(Custom),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            val amountStr =
                                                if (item.amount % 1.0 == 0.0) item.amount.toInt()
                                                    .toString() else item.amount.toString()
                                            val unitLabel =
                                                if (item.unitType.length > 3) item.unitType.take(1)
                                                    .uppercase() else item.unitType

                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy((-1).dp)
                                            ) {
                                                Text(
                                                    text = amountStr,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    lineHeight = 12.sp,
                                                    color = TextPrimary,
                                                    fontFamily = Poppins
                                                )
                                                Text(
                                                    text = unitLabel,
                                                    fontSize = 9.sp,
                                                    color = TextPrimary,
                                                    lineHeight = 9.sp,
                                                    fontFamily = Poppins
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            val isArabic =
                                                item.foodName.any { it.code in 0x0600..0x06FF }

                                            Text(
                                                text = item.foodName,
                                                fontFamily = if (isArabic) Tajawal else Poppins,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = TextPrimary
                                            )
                                            Text(
                                                "P:${item.protein.toInt()} C:${item.carbs.toInt()} F:${item.fat.toInt()}",
                                                color = TextSecondary,
                                                fontSize = 12.sp,
                                                fontFamily = Poppins
                                            )
                                        }
                                        Text(
                                            text = "${item.calories} ${appstrings.reportFoodCard}",
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF4CAF50),
                                            fontSize = 13.sp,
                                            fontFamily = Poppins
                                        )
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
@Composable
fun ChartCard(title: String, subtitle: String, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = V0Surface,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                Spacer(modifier = Modifier.weight(1f))
                Text(subtitle, color = TextSecondary, fontSize = 12.sp, fontFamily = AppFont)
            }
            Spacer(modifier = Modifier.height(20.dp))
            content()
        }
    }
}
@Composable
fun TimeRangeSelector(selectedRange: DateRange, onRangeSelected: (DateRange) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(V0Surface)
            .padding(vertical = 12.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Spacer(modifier = Modifier.width(8.dp))
        DateRange.entries.forEach { range ->
            val isSelected = range == selectedRange
            val bgColor = if (isSelected) Color(0xFF2196F3) else Custom
            val txtColor = TextPrimary

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(bgColor)
                    .clickable { onRangeSelected(range) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = range.label,
                    color = txtColor,
                    fontSize = 13.sp,
                    fontFamily = AppFont,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
    }
}
fun formatDate(dateString: String): String {
    return try {
        val date = LocalDate.parse(dateString)
        date.format(DateTimeFormatter.ofPattern("MMM dd", Locale.getDefault()))
    } catch (_: Exception) {
        ""
    }
}
@Composable
fun EmptyState(message: String) {
    Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Warning, null, tint = Color.LightGray)
            Spacer(modifier = Modifier.height(8.dp))
            Text(message, color = TextSecondary, fontSize = 14.sp)
        }
    }
}