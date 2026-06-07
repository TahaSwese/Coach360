package com.example.coach360.ui.components

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.ImageView
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import com.example.coach360.R
import com.example.coach360.base.BaseActivity
import com.example.coach360.theme.ThemeColors
import com.example.coach360.ui.chat.ChatScreen
import com.example.coach360.ui.chef.ChefActivity
import com.example.coach360.ui.dashboard.MainActivity
import com.example.coach360.ui.reports.ReportsActivity

// ==========================
// SECTION: About Screen
// ==========================

@Suppress("DEPRECATION")
@Composable
fun AboutScreenContent(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val aboutText = stringResource(id = R.string.aboutText)

    // Navigation Helper
    fun safeNav(action: () -> Unit) {
        try {
            action()
        } catch (_: Exception) {
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(title = "About", onBack = onBack)
        },
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Box(modifier = Modifier.navigationBarsPadding()) {
                MainBottomBar(
                    currentScreen = BottomNavScreen.ABOUT,
                    onHomeClick = {
                        safeNav {
                            val intent = Intent(context, MainActivity::class.java)
                            intent.flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            context.startActivity(intent)
                            (context as? BaseActivity)?.overridePendingTransition(
                                R.anim.fade_in,
                                R.anim.fade_out
                            )
                        }
                    },
                    onReportsClick = {
                        safeNav {
                            val intent = Intent(context, ReportsActivity::class.java)
                            intent.flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            context.startActivity(intent)
                            (context as? BaseActivity)?.overridePendingTransition(
                                R.anim.fade_in,
                                R.anim.fade_out
                            )
                        }
                    },
                    onChefClick = {
                        safeNav {
                            val intent = Intent(context, ChefActivity::class.java)
                            intent.flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            context.startActivity(intent)
                            (context as? BaseActivity)?.overridePendingTransition(
                                R.anim.fade_in,
                                R.anim.fade_out
                            )
                        }
                    },
                    onCoachesClick = {
                        safeNav {
                            val intent = Intent(context, ChatScreen::class.java)
                            intent.flags =
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            context.startActivity(intent)
                            (context as? BaseActivity)?.overridePendingTransition(
                                R.anim.fade_in,
                                R.anim.fade_out
                            )
                        }
                    },
                    onAboutClick = { }
                )
            }
        },
        containerColor = V0Background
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
            EntranceAnimation(delay = 0) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(150.dp)
                        .shadow(16.dp, CircleShape, ambientColor = Color(0xFF1976D2))
                        .clip(CircleShape)
                        .background(ThemeColors.Surface)
                ) {
                    SafeImageView(resId = R.mipmap.ic_launcher, size = 100.dp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2. TEXT
            EntranceAnimation(delay = 100) {
                val version = remember { getAppVersionSafe(context) }
                Surface(
                    color = Color(0xFFE3F2FD), shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("v$version", modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), color = Color(0xFF1565C0), fontSize = 14.sp, fontFamily = AppFont)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. DEVELOPER
            EntranceAnimation(delay = 200) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Developed & Designed by", fontFamily = AppFont, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2), fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Taha Swese", fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = ThemeColors.TextPrimary)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4. DESCRIPTION
            EntranceAnimation(delay = 300) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ThemeColors.Surface),
                    elevation = CardDefaults.cardElevation(2.dp),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(horizontal = 24.dp)
                ) {
                    Column(modifier = Modifier
                        .padding(24.dp)
                        .wrapContentHeight()
                        , horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("About The App", fontFamily = AppFont, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2), fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        val isArabicContent = isArabic(aboutText)
                        val isRtlContent = aboutText.isRtl()
                        Text(
                            text = aboutText,
                            fontSize = 14.sp,
                            color = ThemeColors.TextPrimary,
                            lineHeight = 24.sp,
                            fontFamily = if (isArabicContent) Tajawal else Poppins,
                            textAlign = TextAlign.Justify,
                            style = LocalTextStyle.current.applyAppStyle(isRtlContent),
                            modifier = Modifier.wrapContentHeight()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 5. SOCIAL ICONS
            EntranceAnimation(delay = 400) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Follow The Developer", fontFamily = AppFont, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ThemeColors.TextPrimary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SocialButtonSafe("https://www.facebook.com/taha.elswase", R.drawable.ic_facebook, Color(0xFF1877F2), false, context)
                        Spacer(modifier = Modifier.width(24.dp))
                        SocialButtonSafe("https://www.instagram.com/t_swase/", R.drawable.ic_instagram, Color.Transparent, true, context)
                        Spacer(modifier = Modifier.width(24.dp))
                        SocialButtonSafe("https://t.me/Taha1919", R.drawable.ic_telegram, Color(0xFF229ED9), false, context)
                        Spacer(modifier = Modifier.width(24.dp))
                        SocialButtonSafe("https://github.com/TahaSwese", R.drawable.ic_github, Color.Black, false, context)
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}


// ------------------------------------
// COMPONENTS
// ------------------------------------
@Composable
fun SocialButtonSafe(
    url: String,
    @DrawableRes iconRes: Int,
    color: Color,
    isGradient: Boolean,
    context: Context
) {
    val size = 56.dp
    // Keep your modifier logic exactly as is
    val modifier = if (isGradient) {
        Modifier
            .size(size)
            .shadow(6.dp, CircleShape, ambientColor = Color(0xFFC13584))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF833AB4),
                        Color(0xFFC13584),
                        Color(0xFFE1306C),
                        Color(0xFFFDA77F)
                    )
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
                context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
            } catch (_: Exception) {
            }
        }
    ) {
        androidx.compose.material3.Icon(
            painter = androidx.compose.ui.res.painterResource(id = iconRes),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
fun SafeImageView(
    @DrawableRes resId: Int,
    size: Dp,
    isIcon: Boolean = false
) {
    // 1. Read the smart colors OUTSIDE the AndroidView!
    val iconColor = ThemeColors.TextPrimary.toArgb()
    val fallbackColor = ThemeColors.TextSecondary.toArgb()

    AndroidView(
        modifier = Modifier.size(size),
        factory = { ctx ->
            ImageView(ctx).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                if (isIcon) {
                    setColorFilter(iconColor) // Pass the saved number safely
                }
            }
        },
        update = { view ->
            try {
                if (isIcon) {
                    view.colorFilter = null
                }
                view.setImageResource(resId)
                if (isIcon) {
                    view.setColorFilter(iconColor) // Pass the saved number safely
                }

            } catch (_: Exception) {
                view.setImageDrawable(null)
                if (isIcon) {
                    view.setColorFilter(fallbackColor)
                }
            }
        }
    )
}

@Composable
fun EntranceAnimation(
    delay: Int,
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
    } catch (_: Exception) {
        "1.0.0"
    }
}