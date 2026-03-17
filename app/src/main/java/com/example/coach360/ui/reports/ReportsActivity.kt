package com.example.coach360.ui.reports

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler // Added this import
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coach360.R
import com.example.coach360.data.food.FoodLogEntry
import com.example.coach360.data.weightlog.DailyLogEntity
import com.example.coach360.database.AppDatabase
import com.example.coach360.ui.about.AboutActivity
import com.example.coach360.ui.ai.ChefActivity
import com.example.coach360.ui.coaches.CoachesActivity
import com.example.coach360.ui.components.BottomNavScreen
import com.example.coach360.ui.components.CoachBottomBar
import com.example.coach360.ui.components.Poppins
import com.example.coach360.ui.dashboard.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class DateRange(val label: String, val daysBack: Int) {
    Today("Today", 0),
    ThreeDays("3 Days", 3),
    Week("7 Days", 7),
    Month("30 Days", 30),
    All("All Time", -1)
}

class ReportsActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = AppDatabase.getDatabase(this)
        val logDao = db.dailyLogDao()
        val foodDao = db.foodDao()
        val userStore = com.example.coach360.utils.UserStore(this)

        setContent {
            val context = LocalContext.current
            val userData by userStore.userFlow.collectAsState(initial = com.example.coach360.utils.UserData())

            // --- NAVIGATION LOGIC ---
            fun navToHome() {
                val intent = Intent(context, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                context.startActivity(intent)
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
            }
            fun navToChef() {
                val intent = Intent(context, ChefActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                context.startActivity(intent)
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
            }
            fun navToAbout() {
                val intent = Intent(context, AboutActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                context.startActivity(intent)
                (context as? ComponentActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
            }
            fun navToCoaches() {
                val intent = Intent(context, CoachesActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
            }
            fun navToReports() { /* Already Here */ }

            // --- HANDLE SYSTEM BACK BUTTON ---
            BackHandler {
                navToHome()
            }

            // Data State for DATABASE logs
            var dbDailyLogs by remember { mutableStateOf<List<DailyLogEntity>>(emptyList()) }
            var allFoodHistory by remember { mutableStateOf<List<FoodLogEntry>>(emptyList()) }
            var selectedRange by remember { mutableStateOf(DateRange.Week) }

            // Load data from DB (History)
            LaunchedEffect(Unit) {
                withContext(Dispatchers.IO) {
                    dbDailyLogs = logDao.getAllLogs() // Keep raw DB logs separate
                    allFoodHistory = foodDao.getAllFoodLogs().sortedByDescending { it.date }
                }
            }

            // 3. MERGING LOGIC: Combine DB History + Live UserStore Data
            val allDailyLogs = remember(dbDailyLogs, userData) {
                val todayDate = LocalDate.now().toString()

                // A. Get existing saved data for today (if any)
                val todayInDb = dbDailyLogs.find { it.date == todayDate }

                // B. Calculate Total Values (DB + Live Store)
                val totalCalories = (todayInDb?.calories ?: 0) + userData.consumedCalories
                val totalProtein = (todayInDb?.protein ?: 0.0) + userData.consumedProtein
                val totalCarbs = (todayInDb?.carbs ?: 0.0) + userData.consumedCarbs
                val totalFats = (todayInDb?.fats ?: 0.0) + userData.consumedFats

                // C. Weight Logic
                val currentWeight = if (userData.weight > 0.1) userData.weight else (todayInDb?.weight ?: 0.0)

                // D. Create the "Synthetic" Today Entry
                val liveTodayLog = DailyLogEntity(
                    date = todayDate,
                    weight = currentWeight,
                    calories = totalCalories,
                    protein = totalProtein,
                    carbs = totalCarbs,
                    fats = totalFats
                )

                // E. Return List: (History without Today) + (Live Today)
                val history = dbDailyLogs.filter { it.date != todayDate }
                (history + liveTodayLog).sortedBy { it.date }
            }

            // --- FILTERING LOGIC ---
            val limitDate = remember(selectedRange) {
                if (selectedRange == DateRange.All) LocalDate.MIN
                else LocalDate.now().minusDays(selectedRange.daysBack.toLong())
            }

            val displayedCharts = remember(allDailyLogs, limitDate) {
                if (selectedRange == DateRange.Today) {
                    val today = LocalDate.now().toString()
                    allDailyLogs.filter { it.date == today }
                } else {
                    allDailyLogs.filter {
                        try {
                            val logDate = LocalDate.parse(it.date)
                            !logDate.isBefore(limitDate)
                        } catch (_: Exception) { false }
                    }
                }
            }

            val displayedFoods = remember(allFoodHistory, limitDate) {
                if (selectedRange == DateRange.Today) {
                    val today = LocalDate.now().toString()
                    allFoodHistory.filter { it.date == today }
                } else {
                    allFoodHistory.filter {
                        try {
                            val logDate = LocalDate.parse(it.date)
                            !logDate.isBefore(limitDate)
                        } catch (_: Exception) { false }
                    }
                }
            }

            Scaffold(
                containerColor = Color(0xFFF2F5F8),
                topBar = {
                    TopAppBar(
                        title = { Text("Reports", fontFamily = Poppins, fontWeight = FontWeight.Bold) },
                        navigationIcon = {
                            IconButton(onClick = { navToHome() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                    )
                },
                bottomBar = {
                    CoachBottomBar(
                        currentScreen = BottomNavScreen.REPORTS,
                        onHomeClick = { navToHome() },
                        onReportsClick = { navToReports() },
                        onChefClick = { navToChef() },
                        onCoachesClick = { navToCoaches() },
                        onAboutClick = { navToAbout() }
                    )
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {

                    TimeRangeSelector(selectedRange) { selectedRange = it }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // CALORIE CHART
                        ChartCard(title = "Calorie Intake Log", subtitle = selectedRange.label) {
                            if (displayedCharts.isEmpty()) {
                                EmptyState("No logs available")
                            } else {
                                ModernCalorieBarChart(displayedCharts)
                            }
                        }

                        // WEIGHT CHART
                        ChartCard(title = "Weight Log", subtitle = selectedRange.label) {
                            if (displayedCharts.isEmpty()) {
                                EmptyState("No weight data available")
                            } else {
                                ModernWeightLineChart(displayedCharts)
                            }
                        }

                        // STATS
                        if (displayedCharts.isNotEmpty()) {
                            SummaryStats(displayedCharts)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // FOOD LIST
                        Text(
                            text = "Food History",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.Black
                        )

                        if (displayedFoods.isEmpty()) {
                            EmptyState("No foods recorded for this period")
                        } else {
                            FoodHistoryList(displayedFoods)
                        }

                        Spacer(modifier = Modifier.height(30.dp))
                    }
                }
            }
        }
    }
}

// ----------------------------------------
// CHART COMPONENTS (Weights, Calories, Stats)
// ----------------------------------------
@Composable
fun ModernWeightLineChart(logs: List<DailyLogEntity>) {
    // 1. Filter invalid zero weights and sort by date
    val validLogs = remember(logs) { logs.filter { it.weight > 0.1 }.sortedBy { it.date } }

    if (validLogs.isEmpty()) {
        Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            Text("No Weight Logs Yet", color = Color.LightGray, fontFamily = Poppins)
        }
        return
    }

    // 2. Prepare Min/Max for Scaling
    val weights = validLogs.map { it.weight.toFloat() }
    val maxWeight = (weights.maxOrNull() ?: 100f) + 2f // Padding top
    val minWeight = (weights.minOrNull() ?: 0f) - 2f   // Padding bottom
    val weightRange = (maxWeight - minWeight).coerceAtLeast(1f) // Avoid divide by zero

    // 3. Animation State
    val progress = remember { Animatable(0f) }
    LaunchedEffect(validLogs) {
        progress.animateTo(1f, animationSpec = tween(1000))
    }

    val chartHeight = 220.dp
    val primaryColor = Color(0xFF1976D2)
    val gradientFill = Brush.verticalGradient(
        colors = listOf(primaryColor.copy(alpha = 0.3f), Color.Transparent)
    )

    Canvas(modifier = Modifier.fillMaxWidth().height(chartHeight)) {
        val width = size.width
        val height = size.height
        val paddingBottom = 40f // Space for Date Text
        val effectiveHeight = height - paddingBottom

        // Draw Background Grid Lines (3 lines)
        val gridSteps = 3
        val paintGrid = Paint().apply {
            color = android.graphics.Color.LTGRAY
            strokeWidth = 2f
            isAntiAlias = true
        }
        val textPaint = Paint().apply {
            color = android.graphics.Color.GRAY
            textSize = 30f
            textAlign = Paint.Align.RIGHT
        }

        for (i in 0..gridSteps) {
            val ratio = i.toFloat() / gridSteps
            val y = effectiveHeight * ratio
            val wValue = maxWeight - (ratio * weightRange)

            // Grid Line
            drawLine(
                start = Offset(0f, y),
                end = Offset(width, y),
                color = Color.LightGray.copy(alpha = 0.5f),
                strokeWidth = 1.dp.toPx()
            )
            // Y-Axis Text
            drawContext.canvas.nativeCanvas.drawText(
                "${wValue.toInt()}", width - 10f, y - 5f, textPaint
            )
        }

        // --- THE GRAPH LOGIC ---

        if (validLogs.size == 1) {
            // Case A: Single Day Log (Draw a pulsed Point)
            val point = Offset(width / 2, effectiveHeight / 2)
            drawCircle(primaryColor, radius = 8.dp.toPx() * progress.value, center = point)
            drawCircle(Color.White, radius = 4.dp.toPx(), center = point)

            val textPaintCenter = Paint().apply {
                color = android.graphics.Color.DKGRAY
                textSize = 36f
                textAlign = Paint.Align.CENTER
            }
            drawContext.canvas.nativeCanvas.drawText(
                "${validLogs[0].weight} kg", point.x, point.y - 40f, textPaintCenter
            )

            // Date Label for Single point
            drawContext.canvas.nativeCanvas.drawText(
                formatDate(validLogs[0].date), point.x, height - 5f, textPaintCenter
            )

        } else {
            // Case B: Multiple Days (Draw Curved Line)

            // Calculate coordinates
            val points = validLogs.mapIndexed { index, log ->
                val x = (index.toFloat() / (validLogs.size - 1)) * width
                // Invert Y because canvas 0 is top
                val normalizedY = (log.weight.toFloat() - minWeight) / weightRange
                val y = effectiveHeight - (normalizedY * effectiveHeight)
                Offset(x, y)
            }

            val strokePath = Path().apply {
                moveTo(points.first().x, points.first().y)

                // Logic for Smooth Cubic Bezier Curves
                for (i in 0 until points.size - 1) {
                    val p0 = points[i]
                    val p1 = points[i + 1]
                    // Control points calculation
                    val controlX1 = (p0.x + p1.x) / 2f
                    val controlX2 = (p0.x + p1.x) / 2f

                    cubicTo(controlX1, p0.y, controlX2, p1.y, p1.x, p1.y)
                }
            }

            // Create Fill Path (Close the loop at the bottom)
            val fillPath = Path().apply {
                addPath(strokePath)
                lineTo(points.last().x, effectiveHeight)
                lineTo(points.first().x, effectiveHeight)
                close()
            }

            // Draw Fill (With opacity animation)
            drawPath(
                path = fillPath,
                brush = gradientFill,
                alpha = progress.value
            )

            // Draw Line Stroke
            drawPath(
                path = strokePath,
                color = primaryColor,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                alpha = progress.value
            )

            // Draw Dots on points
            points.forEach { point ->
                drawCircle(Color.White, radius = 4.dp.toPx(), center = point)
                drawCircle(primaryColor, radius = 4.dp.toPx(), center = point, style = Stroke(2.dp.toPx()))
            }

            // Draw X-Axis Dates (Start and End)
            val textPaintDate = Paint().apply {
                color = android.graphics.Color.GRAY
                textSize = 30f
            }
            // First Date
            textPaintDate.textAlign = Paint.Align.LEFT
            drawContext.canvas.nativeCanvas.drawText(
                formatDate(validLogs.first().date), 10f, height - 5f, textPaintDate
            )
            // Last Date
            textPaintDate.textAlign = Paint.Align.RIGHT
            drawContext.canvas.nativeCanvas.drawText(
                formatDate(validLogs.last().date), width - 10f, height - 5f, textPaintDate
            )
        }
    }
}

// Helper to pretty-print dates like "Dec 19"
fun formatDate(dateString: String): String {
    return try {
        val date = LocalDate.parse(dateString)
        date.format(DateTimeFormatter.ofPattern("MMM dd", Locale.getDefault()))
    } catch (e: Exception) {
        ""
    }
}

@Composable
fun ModernCalorieBarChart(logs: List<DailyLogEntity>) {
    // 1. Prepare Data (Sorted by date)
    val validLogs = remember(logs) { logs.sortedBy { it.date } }

    if (validLogs.isEmpty()) {
        Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            Text("No Calorie Logs Yet", color = Color.LightGray, fontFamily = Poppins)
        }
        return
    }

    val maxCalories = (validLogs.maxOfOrNull { it.calories } ?: 2000).toFloat().coerceAtLeast(2000f)
    val progress = remember { Animatable(0f) }
    LaunchedEffect(validLogs) {
        progress.animateTo(1f, animationSpec = tween(1000))
    }

    val chartHeight = 220.dp
    val primaryColor = Color(0xFF1976D2)
    val barGradient = Brush.verticalGradient(
        colors = listOf(primaryColor, primaryColor.copy(alpha = 0.5f))
    )

    Canvas(modifier = Modifier.fillMaxWidth().height(chartHeight)) {
        val width = size.width
        val height = size.height
        val paddingBottom = 40f
        val effectiveHeight = height - paddingBottom

        // --- BACKGROUND GRID ---
        val gridSteps = 3
        val textPaintGrid = Paint().apply {
            color = android.graphics.Color.GRAY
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
                color = Color.LightGray.copy(alpha = 0.5f),
                strokeWidth = 1.dp.toPx()
            )
            if (i < gridSteps) {
                drawContext.canvas.nativeCanvas.drawText(
                    "${value.toInt()}", width - 10f, y - 5f, textPaintGrid
                )
            }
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
            val barHeightRaw = (log.calories / maxCalories) * effectiveHeight
            val barHeight = barHeightRaw * progress.value // Animate height

            val x = startXOffset + index * (computedBarWidth + spacing)
            val y = effectiveHeight - barHeight

            drawRoundRect(
                brush = barGradient,
                topLeft = Offset(x, y),
                size = Size(computedBarWidth, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f)
            )

            if (validLogs.size <= 7) {
                val textPaintVal = Paint().apply {
                    color = android.graphics.Color.DKGRAY
                    textSize = 28f
                    textAlign = Paint.Align.CENTER
                    isFakeBoldText = true
                }
                drawContext.canvas.nativeCanvas.drawText(
                    "${log.calories}", x + computedBarWidth / 2, y - 10f, textPaintVal
                )
            }
        }

        val textPaintDate = Paint().apply {
            color = android.graphics.Color.GRAY
            textSize = 30f
            isAntiAlias = true
        }
        textPaintDate.textAlign = Paint.Align.LEFT
        drawContext.canvas.nativeCanvas.drawText(
            formatDate(validLogs.first().date), 0f, height - 5f, textPaintDate
        )
        textPaintDate.textAlign = Paint.Align.RIGHT
        drawContext.canvas.nativeCanvas.drawText(
            formatDate(validLogs.last().date), width, height - 5f, textPaintDate
        )
        if (validLogs.size > 2) {
            textPaintDate.textAlign = Paint.Align.CENTER
            val midIndex = validLogs.size / 2
            drawContext.canvas.nativeCanvas.drawText(
                formatDate(validLogs[midIndex].date), width / 2, height - 5f, textPaintDate
            )
        }
    }
}

@SuppressLint("DefaultLocale")
@Composable
fun SummaryStats(logs: List<DailyLogEntity>) {
    val weightLogs = logs.filter { it.weight > 0.1 }.sortedBy { it.date }
    val calorieLogs = logs.filter { it.calories > 0 }

    val totalCals = calorieLogs.sumOf { it.calories }
    val avgCals = if (calorieLogs.isNotEmpty()) totalCals / calorieLogs.size else 0

    val startW = weightLogs.firstOrNull()?.weight ?: 0.0
    val endW = weightLogs.lastOrNull()?.weight ?: 0.0
    val diff = if (weightLogs.isNotEmpty()) endW - startW else 0.0

    val diffStr = if(diff > 0) "+${String.format("%.1f", diff)}" else String.format("%.1f", diff)
    val diffColor = if (diff <= 0) Color(0xFF4CAF50) else Color(0xFFE53935)

    Surface(shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp) {
        Row(modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Avg Daily Cals", fontSize = 12.sp, color = Color.Gray, fontFamily = Poppins)
                Text("$avgCals", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
            }
            Box(Modifier.width(1.dp).height(40.dp).background(Color.LightGray))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Weight Change", fontSize = 12.sp, color = Color.Gray, fontFamily = Poppins)
                if (weightLogs.isEmpty()) {
                    Text("--", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                } else {
                    Text("$diffStr kg", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = diffColor)
                }
            }
        }
    }
}
@Composable
fun FoodHistoryList(foods: List<FoodLogEntry>) {
    val grouped = remember(foods) { foods.groupBy { it.date } }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        grouped.forEach { (date, items) ->
            val dateLabel = try {
                when (val parsed = LocalDate.parse(date)) {
                    LocalDate.now() -> "Today"
                    LocalDate.now().minusDays(1) -> "Yesterday"
                    else -> parsed.format(DateTimeFormatter.ofPattern("EEE, MMM dd"))
                }
            } catch (_: Exception) { date }

            Surface(shape = RoundedCornerShape(12.dp), color = Color.White, shadowElevation = 1.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(dateLabel, color = Color(0xFF1976D2), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Color(0xFFF0F0F0))
                    items.forEachIndexed { _, item ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
                            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFE3F2FD)), contentAlignment = Alignment.Center) {
                                val amountStr = if(item.amount % 1.0 == 0.0) item.amount.toInt().toString() else item.amount.toString()
                                val unitLabel = if(item.unitType.length > 3) item.unitType.take(1).uppercase() else item.unitType
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(amountStr, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(unitLabel, fontSize = 8.sp, color = Color.Gray)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.foodName, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                                Text("P:${item.protein.toInt()} C:${item.carbs.toInt()} F:${item.fat.toInt()}", color = Color.Gray, fontSize = 11.sp)
                            }
                            Text("${item.calories} kcal", fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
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
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.weight(1f))
                Text(subtitle, color = Color.Gray, fontSize = 12.sp, fontFamily = Poppins)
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
            .background(Color.White)
            .padding(vertical = 12.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Spacer(modifier = Modifier.width(8.dp))
        DateRange.entries.forEach { range ->
            val isSelected = range == selectedRange
            val bgColor = if (isSelected) Color(0xFF1976D2) else Color(0xFFF0F4F8)
            val txtColor = if (isSelected) Color.White else Color.Gray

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
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
    }
}

@Composable
fun EmptyState(message: String) {
    Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Warning, null, tint = Color.LightGray)
            Spacer(modifier = Modifier.height(8.dp))
            Text(message, color = Color.Gray, fontSize = 14.sp)
        }
    }
}