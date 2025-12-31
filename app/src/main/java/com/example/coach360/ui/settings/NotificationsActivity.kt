package com.example.coach360.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.coach360.R
import com.example.coach360.ui.components.Poppins
import com.example.coach360.utils.UserStore
import com.example.coach360.notifications.NotificationScheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material.icons.filled.CheckCircle
import kotlinx.coroutines.delay

class NotificationsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val userStore = UserStore(this)

        setContent {
            NotificationsScreen(
                userStore = userStore,
                onBack = {
                    finish()
                    overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_top)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(userStore: UserStore, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // --- STATE ---
    var foodNotifEnabled by remember { mutableStateOf(false) }
    var weightNotifEnabled by remember { mutableStateOf(false) }
    var weightFreq by remember { mutableIntStateOf(3) }

    // Load initial prefs
    LaunchedEffect(Unit) {
        val data = userStore.userFlow.first()
        foodNotifEnabled = data.notificationsEnabled
        weightNotifEnabled = data.weightReminderEnabled
        weightFreq = if (data.weightReminderFreq > 0) data.weightReminderFreq else 3
    }

    // --- PERMISSIONS ---
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) Toast.makeText(context, "Permissions required for notifications", Toast.LENGTH_SHORT).show()
    }

    fun checkPerms() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // --- LOGIC HANDLERS ---
    fun saveFoodPref(enabled: Boolean) {
        foodNotifEnabled = enabled
        checkPerms()
        // 1. Schedule Worker
        NotificationScheduler.scheduleFoodReminder(context, enabled)
        // 2. Save to DataStore
        scope.launch { userStore.updateUserData { it.copy(notificationsEnabled = enabled) } }
    }

    fun saveWeightPref(enabled: Boolean, days: Int) {
        weightNotifEnabled = enabled
        weightFreq = days
        checkPerms()
        // 1. Schedule Worker
        NotificationScheduler.scheduleWeightReminder(context, enabled, days)
        // 2. Save to DataStore
        scope.launch {
            userStore.updateUserData { it.copy(weightReminderEnabled = enabled, weightReminderFreq = days) }
        }
    }

    // Dialog States
    var showFoodDialog by remember { mutableStateOf(false) }
    var showWeightDialog by remember { mutableStateOf(false) }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications", fontFamily = Poppins, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF8F9FB)
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
        ) {

            Text("General", fontSize = 14.sp, color = Color.Gray, fontFamily = Poppins, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(10.dp))

            // 1. FOOD CARD
            NotificationOptionCard(
                title = "Food Reminders",
                subtitle = if (foodNotifEnabled) "Active" else "Disabled",
                icon = Icons.Default.Notifications,
                color = Color(0xFFFFA726),
                isOn = foodNotifEnabled,
                onClick = { showFoodDialog = true }
            )

            Spacer(modifier = Modifier.height(24.dp))
            Text("Tracking", fontSize = 14.sp, color = Color.Gray, fontFamily = Poppins, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(10.dp))

            // 2. WEIGHT CARD
            NotificationOptionCard(
                title = "Weight Check-in",
                subtitle = if (weightNotifEnabled) "Active (Every $weightFreq day)" else "Disabled",
                icon = Icons.Default.MonitorWeight,
                color = Color(0xFF42A5F5),
                isOn = weightNotifEnabled,
                onClick = { showWeightDialog = true }
            )

            Spacer(modifier = Modifier.height(40.dp))

            // ============================================
            //        TEST SECTION (DEBUGGING ONLY)
            // ============================================
            HorizontalDivider()
            Spacer(modifier = Modifier.height(20.dp))
            Text("Testing Zone", fontSize = 12.sp, color = Color.Red, fontFamily = Poppins, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        checkPerms()
                        NotificationScheduler.triggerTestNotification(context, "FOOD")
                        Toast.makeText(context, "Sent Food Notification", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Test Food Msg", fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        checkPerms()
                        NotificationScheduler.triggerTestNotification(context, "WEIGHT")
                        Toast.makeText(context, "Sent Weight Notification", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Test Weight Msg", fontSize = 12.sp)
                }
            }
        }
    }

    // --- DIALOGS ---

    // 1. FOOD TOGGLE DIALOG
    if (showFoodDialog) {
        Dialog(onDismissRequest = { showFoodDialog = false }) {
            Surface(shape = RoundedCornerShape(16.dp), color = Color.White) {
                Column(Modifier.padding(24.dp)) {
                    Text("App Notifications", fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = Poppins)
                    Spacer(Modifier.height(20.dp))
                    Text(
                        "Making the app remind you to resume your food intake.",
                        fontSize = 14.sp,
                        fontFamily = Poppins,
                        color = Color.Gray
                    )
                    Spacer(Modifier.height(20.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Enable", modifier = Modifier.weight(1f), fontFamily = Poppins)
                        Switch(
                            checked = foodNotifEnabled,
                            onCheckedChange = { isChecked ->
                                saveFoodPref(isChecked)
                                showFoodDialog = false
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF1976D2))
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    TextButton(onClick = { showFoodDialog = false }, modifier = Modifier.align(Alignment.End)) {
                        Text("Close", color = Color.Black)
                    }
                }
            }
        }
    }

// 2. WEIGHT DIALOG
    if (showWeightDialog) {
        var tempDays by remember { mutableStateOf(weightFreq.toString()) }

        // Animation State
        var showSuccessAnim by remember { mutableStateOf(false) }
        var savedDaysValue by remember { mutableIntStateOf(0) }

        Dialog(onDismissRequest = { showWeightDialog = false }) {
            Surface(shape = RoundedCornerShape(16.dp), color = Color.White) {
                Column(Modifier.padding(24.dp)) {
                    Text("Weight Reminders", fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = Poppins)
                    Spacer(Modifier.height(20.dp))
                    Text("Remind you to weight yourself, Choose after how many days you want to be reminded", fontSize = 14.sp, fontFamily = Poppins, color = Color.Gray)
                    Spacer(Modifier.height(16.dp))

                    // INPUT FIELD
                    OutlinedTextField(
                        value = tempDays,
                        onValueChange = { if (it.all { c -> c.isDigit() }) tempDays = it },
                        label = { Text("Days") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(12.dp))

                    // SAVE BUTTON
                    Button(
                        onClick = {
                            val daysInt = tempDays.toIntOrNull() ?: 1
                            if (daysInt > 0) {
                                // Update Logic
                                saveWeightPref(enabled = true, days = daysInt) // Ensure enabled when saving new time
                                savedDaysValue = daysInt
                                showSuccessAnim = true // Trigger Animation
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Save & Update")
                    }
                    // ANIMATED SUCCESS MESSAGE
                    AnimatedVisibility(
                        visible = showSuccessAnim,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        LaunchedEffect(Unit) {
                            delay(2500)
                            showSuccessAnim = false
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Updated to $savedDaysValue days",
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                fontFamily = Poppins
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    Spacer(Modifier.height(20.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Enable", modifier = Modifier.weight(1f), fontFamily = Poppins, fontWeight = FontWeight.SemiBold)
                        Switch(
                            checked = weightNotifEnabled,
                            onCheckedChange = { isChecked ->
                                val daysInt = tempDays.toIntOrNull() ?: 3
                                saveWeightPref(isChecked, daysInt)
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF1976D2))
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    TextButton(onClick = { showWeightDialog = false }, modifier = Modifier.align(Alignment.End)) {
                        Text("Close", color = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    isOn: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.1f))
            ) {
                Icon(icon, null, tint = color)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = Poppins)
                Text(subtitle, fontSize = 12.sp, color = Color.Gray, fontFamily = Poppins)
            }
            // Status Indicator
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (isOn) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (isOn) "ON" else "OFF",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isOn) Color(0xFF4CAF50) else Color(0xFFE53935)
                )
            }
        }
    }
}