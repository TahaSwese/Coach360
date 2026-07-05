package com.example.coach360.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import com.example.coach360.base.BaseActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.coach360.R
import com.example.coach360.utils.app.UserStore
import com.example.coach360.notifications.NotificationScheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material.icons.filled.CheckCircle
import com.example.coach360.language.AppTextLayout
import com.example.coach360.theme.ThemeColors
import com.example.coach360.theme.ThemeColors.TextPrimary
import com.example.coach360.ui.components.AppFont
import com.example.coach360.ui.components.AppTopBar
import com.example.coach360.ui.components.NotificationOptionCard
import com.example.coach360.ui.components.V0TextDark
import com.example.coach360.ui.components.V0TextGray
import kotlinx.coroutines.delay
import com.example.coach360.language.appstrings
import com.example.coach360.language.LanguageManager
import com.example.coach360.ui.components.V0Surface

class NotificationsActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val userStore = UserStore(this)
        @Suppress("DEPRECATION")
        setContent {
            AppTextLayout {
                NotificationsScreen(
                    userStore = userStore,
                    onBack = {
                        finish()
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    }
                )
            }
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

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            val permMsg = if (LanguageManager.isArabic) "الإذن مطلوب لتلقي الإشعارات" else "Permissions required for notifications"
            Toast.makeText(context, permMsg, Toast.LENGTH_SHORT).show()
        }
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
    val showFoodDialog = remember { mutableStateOf(false) }
    val showWeightDialog = remember { mutableStateOf(false) }


    Scaffold(
        topBar = {
            AppTopBar(title = appstrings.notification, onBack = onBack)
        },
        containerColor = ThemeColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
        ) {

            Text(appstrings.notifGeneral, fontSize = 14.sp, color = ThemeColors.TextSecondary, fontFamily = AppFont, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            // 1. FOOD CARD
            NotificationOptionCard(
                title = appstrings.getFoodReminderChannelName(LanguageManager.isArabic),
                subtitle = if (foodNotifEnabled) appstrings.notifActive else appstrings.notifDisabled,
                icon = Icons.Default.Notifications,
                color = Color(0xFFFFA726),
                isOn = foodNotifEnabled,
                onClick = { showFoodDialog.value = true }
            )

            Spacer(modifier = Modifier.height(24.dp))
            Text(appstrings.notifTracking, fontSize = 14.sp, color = ThemeColors.TextSecondary, fontFamily = AppFont, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            // 2. WEIGHT CARD
            NotificationOptionCard(
                title = appstrings.notifWeightCheckIn,
                subtitle = if (weightNotifEnabled) appstrings.notifWeightActiveSub(weightFreq) else appstrings.notifDisabled,
                icon = Icons.Default.MonitorWeight,
                color = Color(0xFF42A5F5),
                isOn = weightNotifEnabled,
                onClick = { showWeightDialog.value = true }
            )

            Spacer(modifier = Modifier.height(40.dp))

            // ============================================
            //        TEST SECTION (DEBUGGING ONLY)
            // ============================================
            HorizontalDivider()
            Spacer(modifier = Modifier.height(20.dp))
            Text(appstrings.notifTestingZone, fontSize = 12.sp, color = Color.Red, fontFamily = AppFont, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        checkPerms()
                        NotificationScheduler.triggerTestNotification(context, "FOOD")
                        val msg = if (LanguageManager.isArabic) "تم إرسال إشعار الطعام" else "Sent Food Notification"
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(appstrings.notifTestFoodMsg, fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        checkPerms()
                        NotificationScheduler.triggerTestNotification(context, "WEIGHT")
                        val msg = if (LanguageManager.isArabic) "تم إرسال إشعار الوزن" else "Sent Weight Notification"
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(appstrings.notifTestWeightMsg, fontSize = 12.sp)
                }
            }
        }
    }

    // --- DIALOGS ---

    // 1. FOOD TOGGLE DIALOG
    if (showFoodDialog.value) {
        Dialog(onDismissRequest = { showFoodDialog.value = false }) {
            Surface(shape = RoundedCornerShape(16.dp), color = V0Surface) {
                Column(Modifier.padding(24.dp)) {
                    Text(appstrings.notifAppNotifications, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = AppFont, color = V0TextDark)
                    Spacer(Modifier.height(20.dp))
                    Text(
                        appstrings.notifFoodReminderDesc,
                        fontSize = 14.sp,
                        fontFamily = AppFont,
                        color = ThemeColors.TextSecondary
                    )
                    Spacer(Modifier.height(20.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(appstrings.notifEnable, modifier = Modifier.weight(1f), fontFamily = AppFont, color = V0TextDark)
                        Switch(
                            checked = foodNotifEnabled,
                            onCheckedChange = { isChecked ->
                                saveFoodPref(isChecked)
                                showFoodDialog.value = false
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF1976D2))
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    TextButton(onClick = { showFoodDialog.value = false }, modifier = Modifier.align(Alignment.End)) {
                        Text(appstrings.notifClose, color = TextPrimary)
                    }
                }
            }
        }
    }

// 2. WEIGHT DIALOG
    if (showWeightDialog.value) {
        var tempDays by remember { mutableStateOf(weightFreq.toString()) }

        // Animation State
        var showSuccessAnim by remember { mutableStateOf(false) }
        var savedDaysValue by remember { mutableIntStateOf(0) }

        Dialog(onDismissRequest = { showWeightDialog.value = false }) {
            Surface(shape = RoundedCornerShape(16.dp), color = V0Surface) {
                Column(Modifier.padding(24.dp)) {
                    Text(appstrings.getWeightReminderChannelName(LanguageManager.isArabic), fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = AppFont, color = V0TextDark)
                    Spacer(Modifier.height(20.dp))
                    Text(appstrings.notifWeightRemindersDesc, fontSize = 14.sp, fontFamily = AppFont, color = ThemeColors.TextSecondary)
                    Spacer(Modifier.height(16.dp))

                    // INPUT FIELD
                    OutlinedTextField(
                        value = tempDays,
                        onValueChange = { if (it.all { c -> c.isDigit() }) tempDays = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(appstrings.notifDaysLabel, color = V0TextGray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = Color(0xFF1976D2),
                            unfocusedBorderColor = Color.LightGray
                        ),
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
                        Text(appstrings.notifSaveAndUpdate)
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
                                text = appstrings.notifUpdatedToDays(savedDaysValue),
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                fontFamily = AppFont
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    Spacer(Modifier.height(20.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(appstrings.notifEnable, modifier = Modifier.weight(1f), fontFamily = AppFont, fontWeight = FontWeight.Bold, color = V0TextDark)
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
                    TextButton(onClick = { showWeightDialog.value = false }, modifier = Modifier.align(Alignment.End)) {
                        Text(appstrings.notifClose, color = TextPrimary)
                    }
                }
            }
        }
    }
}