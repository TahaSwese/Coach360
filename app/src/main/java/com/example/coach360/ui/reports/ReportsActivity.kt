package com.example.coach360.ui.reports

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import com.example.coach360.base.BaseActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import com.example.coach360.ui.chat.ChatScreen
import com.example.coach360.ui.components.AppTopBar
import com.example.coach360.ui.components.BottomNavScreen
import com.example.coach360.ui.components.MainBottomBar
import com.example.coach360.ui.components.Poppins
import com.example.coach360.ui.dashboard.MainActivity
import com.example.coach360.utils.app.UserData
import com.example.coach360.utils.app.UserStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

enum class DateRange(val label: String, val daysBack: Int) {
    Today("Today", 0),
    ThreeDays("3 Days", 3),
    Week("7 Days", 7),
    Month("30 Days", 30),
    All("All Time", -1)
}

object ReportsUIState {
    val collapsedDates = mutableSetOf<String>()
}

class ReportsActivity : BaseActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val db = AppDatabase.getDatabase(this)
        val logDao = db.dailyLogDao()
        val foodDao = db.foodDao()
        val userStore = UserStore(this)
        @Suppress("DEPRECATION")

        setContent {
            MaterialTheme {
                SessionExpiredHandler()
                val context = LocalContext.current
                val userData by userStore.userFlow.collectAsState(initial = UserData())

                // --- NAVIGATION LOGIC ---
                fun navToHome() {
                    val intent = Intent(context, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    context.startActivity(intent)
                    (context as? BaseActivity)?.overridePendingTransition(
                        R.anim.fade_in,
                        R.anim.fade_out
                    )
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
                    (context as? BaseActivity)?.overridePendingTransition(
                        R.anim.fade_in,
                        R.anim.fade_out
                    )
                }

                fun navToCoaches() {
                    val intent = Intent(context, ChatScreen::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                }

                fun navToReports() { /* Already Here */
                }

                // --- HANDLE SYSTEM BACK BUTTON ---
                BackHandler {
                    navToHome()
                }

                // TABS STATE
                var selectedTab by remember { mutableIntStateOf(0) }
                val tabs = listOf("Calories", "Weight", "Macros")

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
                    val currentWeight =
                        if (userData.weight > 0.1) userData.weight else (todayInDb?.weight ?: 0.0)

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
                            } catch (_: Exception) {
                                false
                            }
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
                            } catch (_: Exception) {
                                false
                            }
                        }
                    }
                }

                Scaffold(
                    containerColor = Color(0xFFF2F5F8),
                    topBar = {
                        AppTopBar(title = "Reports", onBack = { navToHome() })
                    },
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        Box(modifier = Modifier.navigationBarsPadding()) {
                            MainBottomBar(
                                currentScreen = BottomNavScreen.REPORTS,
                                onHomeClick = { navToHome() },
                                onReportsClick = { navToReports() },
                                onChefClick = { navToChef() },
                                onCoachesClick = { navToCoaches() },
                                onAboutClick = { navToAbout() }
                            )
                        }
                    }
                ) { paddingValues ->
                    Column(
                        modifier = Modifier
                            .padding(paddingValues)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {

                        if (selectedTab != 2) {
                            TimeRangeSelector(selectedRange) { selectedRange = it }
                        }

                        // Custom TabRow
                        TabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = Color.White,
                            contentColor = Color(0xFF1976D2),
                            indicator = { tabPositions ->
                                TabRowDefaults.Indicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                    color = Color(0xFF1976D2),
                                    height = 3.dp
                                )
                            }
                        ) {
                            tabs.forEachIndexed { index, title ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    text = {
                                        Text(
                                            title,
                                            fontFamily = Poppins,
                                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    unselectedContentColor = Color.Gray,
                                    selectedContentColor = Color(0xFF1976D2)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            when (selectedTab) {
                                0 -> { // CALORIES TAB
                                    ChartCard(
                                        title = "Calorie Intake Log",
                                        subtitle = selectedRange.label
                                    ) {
                                        if (displayedCharts.isEmpty()) {
                                            EmptyState("No logs available")
                                        } else {
                                            ModernCalorieBarChart(displayedCharts)
                                        }
                                    }

                                    if (displayedCharts.isNotEmpty()) {
                                        SummaryStatsCalories(displayedCharts)
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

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
                                }

                                1 -> { // WEIGHT TAB
                                    ChartCard(
                                        title = "Weight Log",
                                        subtitle = selectedRange.label
                                    ) {
                                        if (displayedCharts.isEmpty()) {
                                            EmptyState("No weight data available")
                                        } else {
                                            ModernWeightLineChart(displayedCharts)
                                        }
                                    }

                                    if (displayedCharts.isNotEmpty()) {
                                        SummaryStatsWeight(displayedCharts)
                                    }
                                }

                                2 -> { // MACROS TAB
                                    // 1. Calculate Valid Dates (Today, Yesterday, and any day with food logged)
                                    val validDates = remember(allDailyLogs) {
                                        val today = LocalDate.now()
                                        val yesterday = today.minusDays(1)
                                        val logsDates = allDailyLogs
                                            .filter { it.carbs > 0 || it.protein > 0 || it.fats > 0 }
                                            .mapNotNull {
                                                try {
                                                    LocalDate.parse(it.date)
                                                } catch (_: Exception) {
                                                    null
                                                }
                                            }

                                        (logsDates + listOf(today, yesterday)).distinct()
                                            .sortedDescending()
                                    }

                                    var currentDateIndex by remember { mutableIntStateOf(0) }
                                    val macroSelectedDate =
                                        validDates.getOrElse(currentDateIndex) { LocalDate.now() }

                                    val dateStr = when (macroSelectedDate) {
                                        LocalDate.now() -> "Today"
                                        LocalDate.now().minusDays(1) -> "Yesterday"
                                        else -> macroSelectedDate.format(
                                            DateTimeFormatter.ofPattern(
                                                "MMM dd, yyyy",
                                                Locale.getDefault()
                                            )
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White,
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth()
                                                .padding(vertical = 12.dp, horizontal = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            IconButton(
                                                onClick = { currentDateIndex++ },
                                                enabled = currentDateIndex < validDates.size - 1
                                            ) {
                                                Icon(
                                                    Icons.Default.KeyboardArrowLeft,
                                                    contentDescription = "Previous Day",
                                                    tint = if (currentDateIndex < validDates.size - 1) Color.Gray else Color.LightGray
                                                )
                                            }

                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        "Day View",
                                                        color = Color.Gray,
                                                        fontSize = 12.sp,
                                                        fontFamily = Poppins
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Icon(
                                                        Icons.Default.KeyboardArrowDown,
                                                        contentDescription = null,
                                                        tint = Color.Gray,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                                Text(
                                                    dateStr,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp,
                                                    fontFamily = Poppins,
                                                    color = Color.Black
                                                )
                                            }

                                            IconButton(
                                                onClick = { currentDateIndex-- },
                                                enabled = currentDateIndex > 0
                                            ) {
                                                Icon(
                                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                    contentDescription = "Next Day",
                                                    tint = if (currentDateIndex > 0) Color.Gray else Color.LightGray
                                                )
                                            }
                                        }
                                    }

                                    val logForDate =
                                        allDailyLogs.find { it.date == macroSelectedDate.toString() }
                                    if (logForDate != null && (logForDate.carbs > 0 || logForDate.protein > 0 || logForDate.fats > 0)) {
                                        MacrosPieChartTab(logForDate)
                                    } else {
                                        EmptyState("No macro data available for $dateStr")
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(30.dp))
                        }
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
        Paint().apply {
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

                // Logic for Smooth Cubic Bézier curves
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
    } catch (_: Exception) {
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
fun SummaryStatsCalories(logs: List<DailyLogEntity>) {
    val calorieLogs = logs.filter { it.calories > 0 }
    val totalCals = calorieLogs.sumOf { it.calories }
    val avgCals = if (calorieLogs.isNotEmpty()) totalCals / calorieLogs.size else 0

    Surface(shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp) {
        Row(modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Avg Daily Cals", fontSize = 12.sp, color = Color.Gray, fontFamily = Poppins)
                Text("$avgCals", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
            }
        }
    }
}

@SuppressLint("DefaultLocale")
@Composable
fun SummaryStatsWeight(logs: List<DailyLogEntity>) {
    val weightLogs = logs.filter { it.weight > 0.1 }.sortedBy { it.date }
    val startW = weightLogs.firstOrNull()?.weight ?: 0.0
    val endW = weightLogs.lastOrNull()?.weight ?: 0.0
    val diff = if (weightLogs.isNotEmpty()) endW - startW else 0.0

    val diffStr = if(diff > 0) "+${String.format("%.1f", diff)}" else String.format("%.1f", diff)
    val diffColor = if (diff <= 0) Color(0xFF4CAF50) else Color(0xFFE53935)

    Surface(shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp) {
        Row(modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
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

// ----------------------------------------
// MACROS PIE CHART TAB
// ----------------------------------------
@Composable
fun MacrosPieChartTab(log: DailyLogEntity) {
    val carbs = log.carbs
    val fat = log.fats
    val protein = log.protein
    val total = carbs + fat + protein

    // Safety check
    if (total <= 0) {
        EmptyState("Log meals to start calculating macros")
        return
    }

    val carbsPct = (carbs / total).toFloat() * 100f
    val fatPct = (fat / total).toFloat() * 100f
    val proteinPct = (protein / total).toFloat() * 100f

    val carbsColor = Color(0xFF4A7EAE) // Muted Blue from image
    val fatColor = Color(0xFFE55D52)    // Muted Red from image
    val proteinColor = Color(0xFFA1CA47) // Muted Green from image

    Column(
        modifier = Modifier.fillMaxWidth().background(Color.White).padding(vertical = 30.dp),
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
                        color = android.graphics.Color.WHITE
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
                Spacer(modifier = Modifier.weight(1f))
                Text("Total", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.weight(0.3f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                Text("Goal", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.weight(0.3f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
            }
            
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFFF1F5F9))

        // Carbs Row
            MacroListRow("Carbohydrates", carbs, carbsPct.toInt(), "45%", carbsColor)
            HorizontalDivider(color = Color(0xFFF1F5F9))

        // Fat Row
            MacroListRow("Fat", fat, fatPct.toInt(), "25%", fatColor)
            HorizontalDivider(color = Color(0xFFF1F5F9))

        // Protein Row
            MacroListRow("Protein", protein, proteinPct.toInt(), "30%", proteinColor)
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
            Text(name, fontSize = 14.sp, color = Color(0xFF333333))
            Spacer(modifier = Modifier.width(4.dp))
            Text("(${amount.toInt()}g)", fontSize = 12.sp, color = Color.Gray)
        }
        
        // Total %
        Text("$actualPct%", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.weight(0.3f).padding(top=2.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)
        
        // Goal %
        Text(goalPct, fontSize = 14.sp, color = Color(0xFF5CA3D3), modifier = Modifier.weight(0.3f).padding(top=2.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}
@Composable
fun FoodHistoryList(foods: List<FoodLogEntry>) {
    val grouped = remember(foods) { foods.groupBy { it.date } }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        grouped.forEach { (date, items) ->
            // 1. STATE: Track if this specific date is expanded (defaults to true)
            var isExpanded by remember { mutableStateOf(!ReportsUIState.collapsedDates.contains(date)) }

            val dateLabel = try {
                when (val parsed = LocalDate.parse(date)) {
                    LocalDate.now() -> "Today"
                    LocalDate.now().minusDays(1) -> "Yesterday"
                    else -> parsed.format(DateTimeFormatter.ofPattern("EEE, MMM dd"))
                }
            } catch (_: Exception) { date }

            Surface(shape = RoundedCornerShape(12.dp), color = Color.White, shadowElevation = 1.dp) {
                Column(modifier = Modifier.padding(16.dp)) {

                    // 2. HEADER: Clickable row to toggle expansion
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                // Removes the gray ripple block so it feels cleaner
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null,
                                onClick = { isExpanded = !isExpanded
                                    if (isExpanded) ReportsUIState.collapsedDates.remove(date)
                                    else ReportsUIState.collapsedDates.add(date)
                                }
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(dateLabel, color = Color(0xFF1976D2), fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        // Arrow Icon that changes based on state
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = Color(0xFF1976D2)
                        )
                    }

                    // 3. CONTENT: Animated Expand/Collapse
                    androidx.compose.animation.AnimatedVisibility(visible = isExpanded) {
                        Column {
                            HorizontalDivider(Modifier.padding(top = 12.dp, bottom = 8.dp), color = Color(0xFFF0F0F0))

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
                    fontWeight = FontWeight.Bold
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