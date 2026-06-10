package com.example.coach360.ui.gyms

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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

class GymsActivity : BaseActivity() {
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
@Suppress("DEPRECATION")
@Composable
fun GymsScreenContent(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    // Navigation Helpers
    fun safeNav(action: () -> Unit) {
        try {
            action()
        } catch (_: Exception) {
        }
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
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Coming soon",
                fontFamily = AppFont,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = ThemeColors.TextPrimary
            )
        }
    }
}
