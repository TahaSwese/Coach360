@file:Suppress("DEPRECATION")
package com.example.coach360.ui.components

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.example.coach360.R
import com.example.coach360.base.BaseActivity
import com.example.coach360.language.LanguageManager
import com.example.coach360.language.appstrings
import com.example.coach360.theme.ThemeColors
import com.example.coach360.ui.chat.ChatScreen
import com.example.coach360.ui.chef.ChefActivity
import com.example.coach360.ui.dashboard.MainActivity
import com.example.coach360.ui.reports.ReportsActivity
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Data Classes for our Prototype Menus
data class SubOption(val name: String, val price: String, val durationDays: Int)
data class PaymentMethod(val name: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GymsScreenContent(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("GymPrefs", Context.MODE_PRIVATE)

    // Navigation Helpers
    fun safeNav(action: () -> Unit) { try { action() } catch (_: Exception) { } }
    fun navToHome() { safeNav { val intent = Intent(context, MainActivity::class.java); intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP; context.startActivity(intent); (context as? BaseActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out) } }
    fun navToReports() { safeNav { val intent = Intent(context, ReportsActivity::class.java); intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP; context.startActivity(intent); (context as? BaseActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out) } }
    fun navToChef() { safeNav { val intent = Intent(context, ChefActivity::class.java); intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP; context.startActivity(intent); (context as? BaseActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out) } }
    fun navToCoaches() { safeNav { val intent = Intent(context, ChatScreen::class.java); intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP; context.startActivity(intent); (context as? BaseActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out) } }

    // State Variables
    var hasMembership by remember { mutableStateOf(prefs.getString("NFC_TOKEN", "")?.isNotEmpty() == true) }
    var subType by remember { mutableStateOf(prefs.getString("SUB_TYPE", "") ?: "") }
    var subExpiration by remember { mutableLongStateOf(prefs.getLong("SUB_EXPIRATION", 0L)) }
    var isPurchasing by remember { mutableStateOf(false) }

    // Dialog States
    val showPaymentDialog = remember { mutableStateOf(false) }
    var selectedSub by remember { mutableStateOf<SubOption?>(null) }

    // Subscriptions List
    val subscriptions = listOf(
        SubOption("1 Day Pass", "10 LYD", 1),
        SubOption("1 Month Pass", "120 LYD", 30),
        SubOption("3 Months Pass", "320 LYD", 90)
    )

    // Payment Methods
    val paymentMethods = listOf(
        PaymentMethod("Pay with Libyan", Icons.Default.AccountBalanceWallet),
        PaymentMethod("Pay with Almadar", Icons.Default.PhoneAndroid),
        PaymentMethod("Pay with Card", Icons.Default.CreditCard),
        PaymentMethod("Pay with Cash", Icons.Default.Money)
    )

    Scaffold(
        topBar = { AppTopBar(title = appstrings.navGyms, onBack = { navToHome() }) },
        containerColor = V0Background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Box(modifier = Modifier.navigationBarsPadding()) {
                MainBottomBar(BottomNavScreen.GYMS, { navToHome() }, { navToReports() }, { navToChef() }, { navToCoaches() }, { /* Already here */ })
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            if (hasMembership) {
                // ==========================================
                // ACTIVE MEMBERSHIP UI
                // ==========================================

                // Calculate remaining time
                val currentTime = System.currentTimeMillis()
                val remainingMillis = subExpiration - currentTime
                val isExpired = remainingMillis <= 0

                val daysRemaining = (remainingMillis / (1000 * 60 * 60 * 24)).coerceAtLeast(0)
                val hoursRemaining = (remainingMillis / (1000 * 60 * 60)).coerceAtLeast(0)

                val remainingText = if (daysRemaining > 0) {
                    appstrings.gymsRemainingDays(daysRemaining)
                } else {
                    appstrings.gymsRemainingHours(hoursRemaining)
                }
                val statusText = if (isExpired) appstrings.gymsExpired else appstrings.gymsActive
                val statusColor = if (isExpired) Color(0xFFE53935) else Color(0xFF4CAF50)

                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(CircleShape)
                        .background(if (isExpired) Color.Red.copy(alpha = 0.1f) else Color(0xFF1976D2).copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_nfc),
                        contentDescription = "NFC Active",
                        tint = if (isExpired) Color.Red else Color(0xFF1976D2),
                        modifier = Modifier.size(60.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = V0Surface),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(appstrings.gymsSubActive, fontFamily = AppFont, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = ThemeColors.TextPrimary)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Plan Type
                        Text(appstrings.getSubTypeName(subType), fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color(0xFF1976D2))
                        Spacer(modifier = Modifier.height(8.dp))

                        // Days Remaining
                        Text(appstrings.gymsTimeRemaining(remainingText), fontFamily = AppFont, fontSize = 16.sp, color = ThemeColors.TextSecondary)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Status
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(appstrings.gymsStatusLabel, fontFamily = AppFont, fontSize = 16.sp, color = ThemeColors.TextSecondary)
                            Text(statusText, fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = statusColor)
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Cancel Button at the bottom
                OutlinedButton(
                    onClick = {
                        prefs.edit { clear() }
                        hasMembership = false
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    border = BorderStroke(2.dp, Color.Red),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(appstrings.gymsCancelSub, fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

            } else {
                // ==========================================
                // PURCHASE MEMBERSHIP UI
                // ==========================================
                Text(
                    appstrings.gymsChoosePlan,
                    fontFamily = AppFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = ThemeColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    appstrings.gymsSelectSubDesc,
                    fontFamily = AppFont,
                    fontSize = 14.sp,
                    color = ThemeColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(subscriptions) { sub ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedSub = sub
                                    showPaymentDialog.value = true
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = V0Surface),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(appstrings.getSubTypeName(sub.name), fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ThemeColors.TextPrimary)
                                    Text(if (sub.durationDays == 1) appstrings.gymsAccess24h else appstrings.gymsAccessDays(sub.durationDays), fontFamily = AppFont, fontSize = 13.sp, color = ThemeColors.TextSecondary)
                                }
                                Text(appstrings.getSubPrice(sub.price), fontFamily = AppFont, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFF4CAF50))
                            }
                        }
                    }
                }
            }
        }
    }

    // ==========================================
    // PAYMENT DIALOG
    // ==========================================
    if (showPaymentDialog.value && selectedSub != null) {
        AlertDialog(
            onDismissRequest = { showPaymentDialog.value = false },
            containerColor = V0Surface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(appstrings.gymsSelectPaymentMethod, fontFamily = AppFont, fontWeight = FontWeight.Bold, color = ThemeColors.TextPrimary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    paymentMethods.forEach { method ->
                        Button(
                            onClick = {
                                if (isPurchasing) return@Button
                                isPurchasing = true

                                val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: "user_123"
                                val duration = selectedSub!!.durationDays

                                // Make the real network call to Vercel!
                                CoroutineScope(Dispatchers.IO).launch {
                                    try {
                                        val url = java.net.URL("https://coach360-livekit-api.vercel.app/api/nfc")
                                        val connection = url.openConnection() as java.net.HttpURLConnection
                                        connection.requestMethod = "POST"
                                        connection.setRequestProperty("Content-Type", "application/json")
                                        connection.doOutput = true

                                        // Send UID and Duration to Vercel
                                        val jsonPayload = org.json.JSONObject().apply {
                                            put("uid", myUid)
                                            put("durationDays", duration)
                                        }
                                        connection.outputStream.write(jsonPayload.toString().toByteArray())

                                        // If Vercel replies with success (200 OK)
                                        if (connection.responseCode == 200) {
                                            val response = connection.inputStream.bufferedReader().use { it.readText() }
                                            val jsonResponse = org.json.JSONObject(response)

                                            // GET THE REAL CRYPTOGRAPHIC TOKEN!
                                            val realToken = jsonResponse.getString("token")

                                            val expiration = System.currentTimeMillis() + (duration * 24L * 60L * 60L * 1000L)

                                            withContext(Dispatchers.Main) {
                                                prefs.edit {
                                                    putString("NFC_TOKEN", realToken)
                                                    putString("SUB_TYPE", selectedSub!!.name)
                                                    putLong("SUB_EXPIRATION", expiration)
                                                }

                                                // Update UI
                                                subType = selectedSub!!.name
                                                subExpiration = expiration
                                                hasMembership = true
                                                showPaymentDialog.value = false
                                                isPurchasing = false

                                                android.widget.Toast.makeText(context, appstrings.getGymsPurchaseSuccess(LanguageManager.isArabic), android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        } else {
                                            withContext(Dispatchers.Main) {
                                                isPurchasing = false
                                                android.widget.Toast.makeText(context, appstrings.getGymsServerError(connection.responseCode, LanguageManager.isArabic), android.widget.Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    } catch (_: Exception) {
                                        withContext(Dispatchers.Main) {
                                            isPurchasing = false
                                            android.widget.Toast.makeText(context, appstrings.getGymsNetworkError(LanguageManager.isArabic), android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = V0Background)
                        ) {
                            if (isPurchasing) {
                                CircularProgressIndicator(color = Color(0xFF1976D2), modifier = Modifier.size(24.dp))
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(method.icon, contentDescription = null, tint = Color(0xFF1976D2))
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(appstrings.getPaymentMethodName(method.name), fontFamily = AppFont, fontWeight = FontWeight.Bold, color = ThemeColors.TextPrimary, fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPaymentDialog.value = false }) {
                    Text(appstrings.Cancel, fontFamily = AppFont, color = Color.Red, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}