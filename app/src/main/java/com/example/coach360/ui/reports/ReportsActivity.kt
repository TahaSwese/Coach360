package com.example.coach360.ui.reports

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.example.coach360.base.BaseActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coach360.R
import com.example.coach360.data.food.FoodLogEntry
import com.example.coach360.data.weightlog.DailyLogEntity
import com.example.coach360.database.AppDatabase
import com.example.coach360.ui.about.AboutActivity
import com.example.coach360.ui.chef.ChefActivity
import com.example.coach360.ui.chat.ChatScreen
import com.example.coach360.ui.components.AppTopBar
import com.example.coach360.ui.components.BottomNavScreen
import com.example.coach360.ui.components.ChartCard
import com.example.coach360.ui.components.EmptyState
import com.example.coach360.ui.components.FoodHistoryList
import com.example.coach360.ui.components.GoalProgressTracker
import com.example.coach360.ui.components.MacrosPieChartTab
import com.example.coach360.ui.components.MainBottomBar
import com.example.coach360.ui.components.ModernCalorieBarChart
import com.example.coach360.ui.components.ModernWeightLineChart
import com.example.coach360.ui.components.SummaryStatsCalories
import com.example.coach360.ui.components.SummaryStatsWeight
import com.example.coach360.ui.components.TimeRangeSelector
import com.example.coach360.ui.dashboard.MainActivity
import com.example.coach360.utils.app.UserData
import com.example.coach360.utils.app.UserStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.core.content.edit
import com.example.coach360.language.AppTextLayout
import com.example.coach360.language.appstrings
import com.example.coach360.theme.ThemeColors
import com.example.coach360.ui.components.AppFont
import com.example.coach360.ui.components.V0Background
import com.example.coach360.utils.app.CalorieEngine


enum class DateRange(val key: String, val daysBack: Int) {
    Today("reportDay0", 0),
    ThreeDays("reportDay1", 3),
    Week("reportDay2", 7),
    All("reportAll", -1)
}
val DateRange.label: String
    @Composable
    get() = when (this.key) {
        "reportDay0" -> appstrings.reportDay0
        "reportDay1" -> appstrings.reportDay1
        "reportDay2" -> appstrings.reportDay2
        "reportAll"  -> appstrings.reportAll
        else -> ""
    }

object ReportsUIState {
    val collapsedDates = mutableSetOf<String>()

    // Loads saved dates from memory
    fun load(context: Context) {
        val prefs = context.getSharedPreferences("reports_prefs", Context.MODE_PRIVATE)
        collapsedDates.clear()
        collapsedDates.addAll(prefs.getStringSet("collapsed_dates", emptySet()) ?: emptySet())
    }

    // Saves dates to memory instantly
    fun save(context: Context) {
        val prefs = context.getSharedPreferences("reports_prefs", Context.MODE_PRIVATE)
        // Creating a HashSet copy ensures Android saves the Set correctly
        prefs.edit { putStringSet("collapsed_dates", HashSet(collapsedDates)) }
    }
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
            AppTextLayout {
                val context = LocalContext.current
                val userData by userStore.userFlow.collectAsState(initial = UserData())

                // Add Calorie Targets Calculator
                val targets by remember {
                    derivedStateOf {
                        CalorieEngine.calculateTargets(userData)
                    }
                }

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
                val tabs = listOf(appstrings.reportCal, appstrings.reportWei, appstrings.reportMac)

                // 1. Initialize persistent UI states
                val prefs = context.getSharedPreferences("reports_prefs", MODE_PRIVATE)
                val savedRangeName = prefs.getString("selected_range", DateRange.Week.name) ?: DateRange.Week.name
                val initialRange = DateRange.entries.find { it.name == savedRangeName } ?: DateRange.Week

                LaunchedEffect(Unit) { ReportsUIState.load(context) } // Load collapsed dates on start

                // Data State for DATABASE logs
                var dbDailyLogs by remember { mutableStateOf<List<DailyLogEntity>>(emptyList()) }
                var allFoodHistory by remember { mutableStateOf<List<FoodLogEntry>>(emptyList()) }
                var selectedRange by remember { mutableStateOf(initialRange) }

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
                    containerColor = V0Background,
                    topBar = {
                        AppTopBar(title = appstrings.reportTop, onBack = { navToHome() })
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
                            TimeRangeSelector(selectedRange) {
                                selectedRange = it
                                // Save the selection instantly to memory!
                                prefs.edit { putString("selected_range", it.name) }
                            }
                        }

                        // Custom TabRow
                        TabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = ThemeColors.Surface,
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
                                            fontFamily = AppFont,
                                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Bold
                                        )
                                    },
                                    unselectedContentColor = ThemeColors.TextSecondary,
                                    selectedContentColor = Color(0xFF2196F3)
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
                                        title = appstrings.reportCalorie,
                                        subtitle = selectedRange.label
                                    ) {
                                        if (displayedCharts.isEmpty()) {
                                            EmptyState(appstrings.reportNoCal)
                                        } else {
                                            ModernCalorieBarChart(displayedCharts, targets.calories)
                                        }
                                    }

                                    if (displayedCharts.isNotEmpty()) {
                                        SummaryStatsCalories(displayedCharts)
                                    }

                                    Text(
                                        text = appstrings.reportFoodHistory,
                                        fontFamily = AppFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = ThemeColors.TextPrimary
                                    )

                                    if (displayedFoods.isEmpty()) {
                                        EmptyState(appstrings.reportNoFood)
                                    } else {
                                        FoodHistoryList(displayedFoods)
                                    }
                                }

                                1 -> { // WEIGHT TAB
                                    ChartCard(
                                        title = appstrings.reportWeight,
                                        subtitle = selectedRange.label
                                    ) {
                                        if (displayedCharts.isEmpty()) {
                                            EmptyState(appstrings.reportNoWeight)
                                        } else {
                                            ModernWeightLineChart(displayedCharts, userData.goalWeight)
                                        }
                                    }

                                    if (displayedCharts.isNotEmpty()) {
                                        SummaryStatsWeight(displayedCharts, userData.goalWeight)

                                        if (userData.goalWeight > 0.1) {
                                            GoalProgressTracker(
                                                logs = displayedCharts,
                                                goalWeight = userData.goalWeight,
                                                currentWeight = userData.weight
                                            )
                                        }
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
                                        color = ThemeColors.Surface,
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
                                                    tint = if (currentDateIndex < validDates.size - 1) ThemeColors.TextSecondary else Color.LightGray
                                                )
                                            }

                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        "Day View",
                                                        color = ThemeColors.TextSecondary,
                                                        fontSize = 12.sp,
                                                        fontFamily = AppFont
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Icon(
                                                        Icons.Default.KeyboardArrowDown,
                                                        contentDescription = null,
                                                        tint = ThemeColors.TextSecondary,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                                Text(
                                                    dateStr,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp,
                                                    fontFamily = AppFont,
                                                    color = ThemeColors.TextPrimary
                                                )
                                            }
                                            IconButton(
                                                onClick = { currentDateIndex-- },
                                                enabled = currentDateIndex > 0
                                            ) {
                                                Icon(
                                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                    contentDescription = "Next Day",
                                                    tint = if (currentDateIndex > 0) ThemeColors.TextSecondary else Color.LightGray
                                                )
                                            }
                                        }
                                    }
                                    val logForDate =
                                        allDailyLogs.find { it.date == macroSelectedDate.toString() }
                                    if (logForDate != null && (logForDate.carbs > 0 || logForDate.protein > 0 || logForDate.fats > 0)) {
                                        MacrosPieChartTab(logForDate)
                                    } else {
                                        EmptyState("No data available for $dateStr")
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
            }
        }
    }
}