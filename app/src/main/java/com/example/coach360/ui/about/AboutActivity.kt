package com.example.coach360.ui.about

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.coach360.R
import com.example.coach360.ui.ai.ChefActivity
import com.example.coach360.ui.components.BottomNavScreen
import com.example.coach360.ui.components.CoachBottomBar
import com.example.coach360.ui.components.Poppins
import com.example.coach360.ui.dashboard.MainActivity
import com.example.coach360.ui.reports.ReportsActivity

private const val TAG = "COACH_DEBUG"

class AboutActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AboutScreenContent(onBack = {
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                finish()
            })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreenContent(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    // Navigation Helper
    fun safeNav(target: String, action: () -> Unit) {
        try {
            action()
        } catch (e: Exception) {
            Log.e(TAG, "Nav Error: ${e.message}")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About", fontFamily = Poppins, fontWeight = FontWeight.Bold,fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF8F9FB))
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Box(modifier = Modifier.navigationBarsPadding()) {
                CoachBottomBar(
                    currentScreen = BottomNavScreen.ABOUT,
                    onHomeClick = {
                        safeNav("Home") {
                            val intent = Intent(context, MainActivity::class.java)
                            intent.flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            context.startActivity(intent)
                            (context as? ComponentActivity)?.overridePendingTransition(
                                R.anim.fade_in,
                                R.anim.fade_out
                            )
                        }
                    },
                    onReportsClick = {
                        safeNav("Reports") {
                            val intent = Intent(context, ReportsActivity::class.java)
                            intent.flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            context.startActivity(intent)
                            (context as? ComponentActivity)?.overridePendingTransition(
                                R.anim.fade_in,
                                R.anim.fade_out
                            )
                        }
                    },
                    onChefClick = {
                        safeNav("Chef") {
                            val intent = Intent(context, ChefActivity::class.java)
                            intent.flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            context.startActivity(intent)
                            (context as? ComponentActivity)?.overridePendingTransition(
                                R.anim.fade_in,
                                R.anim.fade_out
                            )
                        }
                    },
                    onCoachesClick = {
                        safeNav("Coaches") {
                            val intent =
                                Intent(context, com.example.coach360.ui.chat.ChatScreen::class.java)
                            intent.flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            context.startActivity(intent)
                            (context as? ComponentActivity)?.overridePendingTransition(
                                R.anim.fade_in,
                                R.anim.fade_out
                            )
                        }
                    },
                    onAboutClick = { }
                )
            }
        },
        containerColor = Color(0xFFF8F9FB)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // 1. APP LOGO
            EntranceAnimation(delay = 0, name = "Logo") {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(150.dp)
                        .shadow(16.dp, CircleShape, ambientColor = Color(0xFF1976D2))
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    // Replaced "ic_launcher" check with direct load
                    SafeImageView(
                        resId = R.mipmap.ic_launcher,
                        size = 100.dp,
                        description = "Logo"
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. TEXT
            EntranceAnimation(delay = 100, name = "Title") {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Coach 360", fontFamily = Poppins, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = Color.Black)

                    val version = remember { getAppVersionSafe(context) }
                    Surface(
                        color = Color(0xFFE3F2FD), shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text("v$version", modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), color = Color(0xFF1565C0), fontSize = 12.sp, fontFamily = Poppins)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. DEVELOPER
            EntranceAnimation(delay = 200, name = "DevInfo") {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Developed & Designed by", fontFamily = Poppins, color = Color.DarkGray, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Taha Swese", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.Black)
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // 4. DESCRIPTION
            EntranceAnimation(delay = 300, name = "Description") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Your Personal AI Coach", fontFamily = Poppins, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2), fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Coach 360 uses advanced AI to track your calories, recognize food from photos, and provide intelligent reports, and gives you a full body workouts.", fontFamily = Poppins, fontSize = 15.sp, color = Color(0xFF455A64), textAlign = TextAlign.Center)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 5. SOCIAL ICONS
            EntranceAnimation(delay = 400, name = "SocialIcons") {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Follow The Developer", fontFamily = Poppins, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Using Safe Buttons directly
                        SocialButtonSafe("Facebook", "https://www.facebook.com/taha.elswase", R.drawable.ic_facebook, Color(0xFF1877F2), false, context)
                        Spacer(modifier = Modifier.width(24.dp))
                        SocialButtonSafe("Instagram", "https://www.instagram.com/t_swase/", R.drawable.ic_instagram, Color.Transparent, true, context)
                        Spacer(modifier = Modifier.width(24.dp))
                        SocialButtonSafe("Telegram", "https://t.me/Taha1919", R.drawable.ic_telegram, Color(0xFF229ED9), false, context)
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}


// ------------------------------------
// COMPONENTS (Simpler Logic = Less Bugs)
// ------------------------------------

@Composable
fun SocialButtonSafe(
    platform: String,
    url: String,
    @DrawableRes iconRes: Int,
    color: Color,
    isGradient: Boolean,
    context: Context
) {
    val size = 56.dp
    val modifier = if (isGradient) {
        Modifier
            .size(size)
            .shadow(6.dp, CircleShape, ambientColor = Color(0xFFC13584))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF833AB4), Color(0xFFC13584), Color(0xFFE1306C), Color(0xFFFDA77F))
                ),
                shape = CircleShape
            )
    } else {
        Modifier
            .size(size)
            .shadow(6.dp, CircleShape, ambientColor = color)
            .background(color, CircleShape)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.clickable {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (e: Exception) {
                Log.e(TAG, "Link Error: ${e.message}")
            }
        }
    ) {
        SafeImageView(
            resId = iconRes,
            size = 28.dp,
            description = platform,
            isIcon = true
        )
    }
}

@Composable
fun SafeImageView(
    @DrawableRes resId: Int,
    size: Dp,
    description: String,
    isIcon: Boolean = false
) {
    // We removed the confusing LaunchedEffect check.
    // Android View will just do its best to load it.

    AndroidView(
        modifier = Modifier.size(size),
        factory = { ctx ->
            ImageView(ctx).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                if (isIcon) {
                    setColorFilter(android.graphics.Color.WHITE)
                }
            }
        },
        update = { view ->
            try {
                // IMPORTANT: Clear any old color filter that might be stuck
                if (isIcon) {
                    view.colorFilter = null // Clear any previous filters
                }
                view.setImageResource(resId)
                if (isIcon) {
                    view.setColorFilter(android.graphics.Color.WHITE)
                }

            } catch (e: Exception) {
                Log.e(TAG, "CRITICAL ERROR loading Image resource $resId for $description. Exception: ${e.message}")
                view.setImageDrawable(null) // Clear the ImageView
                if (isIcon) {
                    view.setColorFilter(android.graphics.Color.GRAY)
                }
            }
        }
    )
}

@Composable
fun EntranceAnimation(
    delay: Int,
    name: String,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(500, delayMillis = delay)) +
                slideInVertically(initialOffsetY = { 50 }, animationSpec = tween(500, delayMillis = delay))
    ) {
        content()
    }
}

fun getAppVersionSafe(context: Context): String {
    return try {
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        packageInfo.versionName ?: "1.0.0"
    } catch (e: Exception) {
        "1.0.0"
    }
}