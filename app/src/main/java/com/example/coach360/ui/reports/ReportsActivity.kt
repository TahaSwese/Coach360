package com.example.coach360.ui.reports

import android.graphics.Paint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coach360.data.food.FoodDatabase
import com.example.coach360.data.weightlog.DailyLogEntity
import com.example.coach360.ui.components.Poppins
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

// Enum to handle Time Ranges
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
        val dao = FoodDatabase.getDatabase(this).dailyLogDao()

        setContent {
            var allLogs by remember { mutableStateOf<List<DailyLogEntity>>(emptyList()) }
            var selectedRange by remember { mutableStateOf(DateRange.Week) }

            // Load data
            LaunchedEffect(Unit) {
                withContext(Dispatchers.IO) {
                    allLogs = dao.getAllLogs().sortedBy { it.date }
                }
            }

            // Filter data logic
            val displayedLogs = remember(allLogs, selectedRange) {
                if (allLogs.isEmpty()) emptyList()
                else if (selectedRange == DateRange.All) allLogs
                else if (selectedRange == DateRange.Today) {
                    val today = LocalDate.now().toString()
                    allLogs.filter { it.date == today }
                } else {
                    val limitDate = LocalDate.now().minusDays(selectedRange.daysBack.toLong())
                    allLogs.filter {
                        try {
                            val logDate = LocalDate.parse(it.date)
                            !logDate.isBefore(limitDate)
                        } catch (e: Exception) { false }
                    }
                }
            }

            Scaffold(
                containerColor = Color(0xFFF2F5F8),
                topBar = {
                    TopAppBar(
                        title = { Text("Reports", fontFamily = Poppins, fontWeight = FontWeight.Bold) },
                        navigationIcon = {
                            IconButton(onClick = { finish() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                    )
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {

                    // 1. Time Range Selector
                    TimeRangeSelector(
                        selectedRange = selectedRange,
                        onRangeSelected = { selectedRange = it }
                    )

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {

                        // 2. Weight Chart
                        ChartCard(title = "Weight Trend", selectedRange.label) {
                            if (displayedLogs.isEmpty()) EmptyState("No logs in this range")
                            else {
                                if(displayedLogs.size == 1) {
                                    // Show Single Big Value
                                    Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                                        Text("${displayedLogs.first().weight} kg", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFA000))
                                    }
                                } else {
                                    ModernWeightLineChart(displayedLogs)
                                }
                            }
                        }

                        // 3. Calorie Chart
                        ChartCard(title = "Calorie Intake", selectedRange.label) {
                            if (displayedLogs.isEmpty()) EmptyState("No logs in this range")
                            else ModernCalorieBarChart(displayedLogs)
                        }

                        // 4. Summary
                        if (displayedLogs.isNotEmpty()) {
                            SummaryStats(displayedLogs)
                        }
                    }
                }
            }
        }
    }
}

// ================== CUSTOM COMPONENTS ==================

@Composable
fun TimeRangeSelector(selectedRange: DateRange, onRangeSelected: (DateRange) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 12.dp)
            .horizontalScroll(rememberScrollState()), // Make it scrollable if small screen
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

// ================== PURE COMPOSE DRAWING ==================

@Composable
fun ModernWeightLineChart(logs: List<DailyLogEntity>) {
    val weights = logs.map { it.weight.toFloat() }
    val maxW = (weights.maxOrNull() ?: 100f) + 2f
    val minW = (weights.minOrNull() ?: 50f) - 2f
    val range = maxW - minW
    val chartHeight = 200.dp

    // Theme Colors
    val lineColor = Color(0xFFFFA000)
    val dotColor = Color.White
    val fillColor = Brush.verticalGradient(
        colors = listOf(lineColor.copy(alpha = 0.3f), Color.Transparent)
    )

    Canvas(modifier = Modifier.fillMaxWidth().height(chartHeight)) {
        val width = size.width
        val height = size.height
        val pointSpacing = width / (weights.size - 1).coerceAtLeast(1)

        val path = Path()
        val fillPath = Path()

        // 1. Calculate Points
        val points = weights.mapIndexed { index, weight ->
            val x = index * pointSpacing
            // Invert Y because canvas 0,0 is top-left
            val y = height - ((weight - minW) / range * height)
            Offset(x, y)
        }

        // 2. Draw Curve
        if (points.isNotEmpty()) {
            path.moveTo(points.first().x, points.first().y)
            fillPath.moveTo(points.first().x, height) // Start bottom-left
            fillPath.lineTo(points.first().x, points.first().y)

            points.forEachIndexed { index, point ->
                if (index > 0) {
                    path.lineTo(point.x, point.y) // Linear connection (safer than Bezier for disparate data)
                    fillPath.lineTo(point.x, point.y)
                }
            }

            fillPath.lineTo(points.last().x, height) // Close loop at bottom-right
            fillPath.close()

            // Draw Gradient Area
            drawPath(
                path = fillPath,
                brush = fillColor
            )

            // Draw Line
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )

            // Draw Dots
            points.forEach { point ->
                drawCircle(color = lineColor, center = point, radius = 6.dp.toPx())
                drawCircle(color = dotColor, center = point, radius = 3.dp.toPx())
            }

            // Draw Min/Max Labels directly on canvas (Manual Text Rendering)
            // (We assume max is top, min is bottom)
            drawContext.canvas.nativeCanvas.apply {
                val paint = Paint().apply {
                    color = android.graphics.Color.GRAY
                    textSize = 10.sp.toPx()
                    textAlign = Paint.Align.RIGHT
                }
                drawText("${maxW.toInt()}kg", width, 20f, paint)
                drawText("${minW.toInt()}kg", width, height - 10f, paint)
            }
        }
    }
}

@Composable
fun ModernCalorieBarChart(logs: List<DailyLogEntity>) {
    val calories = logs.map { it.calories.toFloat() }
    val maxC = calories.maxOrNull()?.coerceAtLeast(1f) ?: 2000f

    Canvas(modifier = Modifier.fillMaxWidth().height(180.dp)) {
        val width = size.width
        val height = size.height

        // Dynamic bar calculation
        val gap = 8.dp.toPx() // Gap between bars
        val availableWidth = width - ((calories.size - 1) * gap)
        val barWidth = (availableWidth / calories.size).coerceAtMost(50.dp.toPx()) // Max width constraint

        // Start drawing from center if few items
        val totalChartWidth = (calories.size * barWidth) + ((calories.size - 1) * gap)
        val startOffset = (width - totalChartWidth) / 2

        val paintText = Paint().apply {
            color = android.graphics.Color.DKGRAY
            textSize = 10.sp.toPx()
            textAlign = Paint.Align.CENTER
        }

        logs.forEachIndexed { index, log ->
            val cals = log.calories.toFloat()
            val barHeight = (cals / maxC) * height

            val x = startOffset + (index * (barWidth + gap))
            val y = height - barHeight

            // Draw Bar
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF42A5F5), Color(0xFF1976D2))),
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f)
            )

            // Draw Label (Day Name) under the bar?
            // We draw Date
            val dateLabel = try {
                LocalDate.parse(log.date).format(DateTimeFormatter.ofPattern("dd/MM"))
            } catch(e: Exception) { "" }

            // Draw Text underneath bar (requires pushing chart up slightly or text is cut)
            // Or simpler: Draw value ON TOP of bar if fits
            if (barHeight > 30) {
                val textY = y + 20
                paintText.color = android.graphics.Color.WHITE
                drawContext.canvas.nativeCanvas.drawText(
                    "${cals.toInt()}",
                    x + barWidth / 2,
                    textY + 10,
                    paintText
                )
            }
        }
    }
}

// ================== HELPER STATS ==================

@Composable
fun SummaryStats(logs: List<DailyLogEntity>) {
    val totalCals = logs.sumOf { it.calories }
    val avgCals = totalCals / logs.size

    // For weight change: Last - First
    val startW = logs.first().weight
    val endW = logs.last().weight
    val diff = endW - startW
    val diffStr = if(diff > 0) "+${String.format("%.1f", diff)}" else String.format("%.1f", diff)
    val color = if (diff <= 0) Color(0xFF4CAF50) else Color(0xFFE53935) // Green if lost/same, Red if gained

    Surface(shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp) {
        Row(
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Avg Daily Cals", fontSize = 12.sp, color = Color.Gray, fontFamily = Poppins)
                Text("$avgCals", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
            }
            Box(Modifier.width(1.dp).height(40.dp).background(Color.LightGray))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Weight Change", fontSize = 12.sp, color = Color.Gray, fontFamily = Poppins)
                Text("$diffStr kg", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = color)
            }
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