@file:Suppress("DEPRECATION")
package com.example.coach360.ui.gyms

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.coach360.R
import com.example.coach360.base.BaseActivity
import com.example.coach360.language.AppTextLayout
import com.example.coach360.language.appstrings
import com.example.coach360.theme.ThemeColors
import com.example.coach360.ui.chef.ChefActivity
import com.example.coach360.ui.chat.ChatScreen
import com.example.coach360.ui.components.AppFont
import com.example.coach360.ui.components.AppTopBar
import com.example.coach360.ui.components.BottomNavScreen
import com.example.coach360.ui.components.MainBottomBar
import com.example.coach360.ui.components.V0Background
import com.example.coach360.ui.dashboard.MainActivity
import com.example.coach360.ui.reports.ReportsActivity
import com.google.firebase.auth.FirebaseAuth
import androidx.core.content.edit

class GymNfcService : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AppTextLayout {
                GymsScreenContent(onBack = {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    finish()
                })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GymsScreenContent(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("GymPrefs", Context.MODE_PRIVATE)

    // Navigation Helpers (Restored your original navigation!)
    fun safeNav(action: () -> Unit) {
        try { action() } catch (_: Exception) { }
    }

    fun navToHome() {
        safeNav {
            val intent = Intent(context, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            context.startActivity(intent)
            (context as? BaseActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }

    fun navToReports() {
        safeNav {
            val intent = Intent(context, ReportsActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            context.startActivity(intent)
            (context as? BaseActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }

    fun navToChef() {
        safeNav {
            val intent = Intent(context, ChefActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            context.startActivity(intent)
            (context as? BaseActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }

    fun navToCoaches() {
        safeNav {
            val intent = Intent(context, ChatScreen::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            context.startActivity(intent)
            (context as? BaseActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }

    // Safely check if user has an active pass without crashing
    var hasMembership by remember { mutableStateOf(prefs.getString("NFC_TOKEN", "")?.isNotEmpty() == true) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = appstrings.navGyms,
                onBack = { navToHome() }
            )
        },
        containerColor = V0Background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            // Restored your Bottom Bar so the UI looks normal!
            Box(modifier = Modifier.navigationBarsPadding()) {
                MainBottomBar(
                    currentScreen = BottomNavScreen.GYMS,
                    onHomeClick = { navToHome() },
                    onReportsClick = { navToReports() },
                    onChefClick = { navToChef() },
                    onCoachesClick = { navToCoaches() },
                    onAboutClick = { /* Already here */ }
                )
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
            Spacer(modifier = Modifier.height(30.dp))

            if (hasMembership) {
                // --- ACTIVE MEMBERSHIP UI ---
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1976D2).copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    // Safe icon using your existing project resources so it doesn't crash
                    Icon(
                        painter = painterResource(id = R.drawable.ic_map),
                        contentDescription = "NFC Active",
                        tint = Color(0xFF1976D2),
                        modifier = Modifier.size(60.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    appstrings.gyms1,
                    fontFamily = AppFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = ThemeColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    appstrings.gyms2,
                    fontFamily = AppFont,
                    fontSize = 14.sp,
                    color = ThemeColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
            } else {
                // --- PURCHASE MEMBERSHIP UI ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ThemeColors.Surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            appstrings.gyms3,
                            fontFamily = AppFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = ThemeColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            appstrings.gyms4,
                            fontFamily = AppFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 32.sp,
                            color = Color(0xFF4CAF50)
                        )
                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                // MOCK PURCHASE: This saves the fake token to the phone
                                val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: "user_123"
                                val expiration = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000) // +30 Days
                                val mockToken = "$myUid|$expiration|MOCK_BASE64_SIGNATURE_FROM_VERCEL"

                                prefs.edit { putString("NFC_TOKEN", mockToken) }
                                hasMembership = true
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.CreditCard, null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text("Purchase & Activate NFC", fontFamily = AppFont, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}