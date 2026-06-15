package com.example.coach360.ui.components

import android.content.Context
import android.content.Context.CONNECTIVITY_SERVICE
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coach360.language.appstrings
import com.example.coach360.language.LanguageManager
import com.example.coach360.theme.ThemeColors
import com.example.coach360.theme.ThemeColors.SettingIcons
import com.example.coach360.theme.ThemeManager
import com.example.coach360.utils.app.FailDialog

// ==========================
// SECTION: Main Setting Screen
// ==========================
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onProfileClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onAboutClick: () -> Unit,
    onSignOutClick: (onFailure: () -> Unit) -> Unit // Update parameter to accept callback
) {
    val context = LocalContext.current
    val showSignOutDialog = remember { mutableStateOf(false) }
    val showNoInternetDialog = remember { mutableStateOf(false) }
    val showThemeDialog = remember { mutableStateOf(false) }
    val showAppLanguageDialog = remember { mutableStateOf(false) }
    var isSigningOut by remember { mutableStateOf(false) }
    val isDark = ThemeManager.isDarkMode
    val isArabic = LanguageManager.isArabic

    val languageSubtitle = when (LanguageManager.langMode) {
        "system" -> "${appstrings.systemDefault} (${if (isArabic) "العربية" else "English"})"
        "ar" -> "العربية"
        else -> "English"
    }

    val themeSubtitle = when (ThemeManager.themeMode) {
        "system" -> "${appstrings.systemDefault} (${if (isDark) appstrings.darkMode else appstrings.lightMode})"
        "dark" -> appstrings.darkMode
        else -> appstrings.lightMode
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = appstrings.settingsTitle,
                onBack = onBack,
            )
        },
        containerColor = V0Background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Text(appstrings.settingAccount,
                color = ThemeColors.TextPrimary,
                fontSize = 16.sp,
                fontFamily = AppFont,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp))

            SettingsItem(appstrings.yourProfile,
                appstrings.yourProfileSub,
                Icons.Default.Person,
                onProfileClick)
            Spacer(modifier = Modifier.height(16.dp))

            Text(appstrings.settingGeneral,
                color = ThemeColors.TextPrimary,
                fontSize = 16.sp,
                fontFamily = AppFont,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp))

            SettingsItem(appstrings.notification,
                appstrings.notificationSub,
                Icons.Default.Notifications,
                onNotificationClick)
            Spacer(modifier = Modifier.height(10.dp))

            SettingsItem(
                title = appstrings.languageTitle,
                subtitle = languageSubtitle,
                icon = Icons.Default.Translate,
                onClick = { showAppLanguageDialog.value = true })
            Spacer(modifier = Modifier.height(10.dp))

            SettingsItem(
                title = appstrings.themeTitle,
                subtitle = themeSubtitle,
                icon = if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                onClick = { showThemeDialog.value = true })
            Spacer(modifier = Modifier.height(10.dp))

            SettingsItem(appstrings.about,
                appstrings.aboutSub,
                Icons.Default.Info,
                onClick = onAboutClick)
            Spacer(modifier = Modifier.height(32.dp))

            // SIGN OUT BUTTON
            Button(
                onClick = { showSignOutDialog.value = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCC0202)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign Out", tint = Color.White)
                Spacer(modifier = Modifier.width(12.dp))
                Text(appstrings.signOut, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = AppFont)
            }
        }
    }

    // CONFIRMATION DIALOG WITH LOADING
    if (showSignOutDialog.value) {
        AlertDialog(
            onDismissRequest = { if (!isSigningOut) showSignOutDialog.value = false },
            title = { Text(appstrings.signOutTitle, fontFamily = AppFont, fontWeight = FontWeight.Bold, color = V0TextDark) },
            text = { Text(appstrings.signOutSub, fontFamily = AppFont, color = V0TextGray) },
            confirmButton = {
                Button(
                    onClick = {
                        if (!isInternetAvailable(context)) {
                            // 1. Hide the sign-out dialog
                            showSignOutDialog.value = false
                            // 2. Show the no internet dialog
                            showNoInternetDialog.value = true
                        } else {
                            isSigningOut = true
                            // We pass the callback to reset the UI if it fails!
                            onSignOutClick {
                                isSigningOut = false
                                showSignOutDialog.value = false
                            }
                        }
                    },
                    enabled = !isSigningOut,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    if (isSigningOut) {
                        CircularProgressIndicator(color = V0TextDark, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(appstrings.Yes, fontFamily = AppFont, color = V0TextDark)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog.value = false }, enabled = !isSigningOut) {
                    Text(appstrings.Cancel, fontFamily = AppFont, color = V0TextDark)
                }
            },
            containerColor = ThemeColors.Surface,
            shape = RoundedCornerShape(16.dp)
        )
    }
    // LANGUAGE SELECTION DIALOG
    if (showAppLanguageDialog.value) {
        AppLanguageSelectorDialog(
            currentLangMode = LanguageManager.langMode,
            onDismiss = { showAppLanguageDialog.value = false },
            onLanguageSelected = { selectedLangMode ->
                if (LanguageManager.langMode != selectedLangMode) {
                    LanguageManager.setLanguageMode(context, selectedLangMode)
                }
            }
        )
    }
    // THEME SELECTION DIALOG
    if (showThemeDialog.value) {
        ThemeSelectionDialog(
            currentThemeMode = ThemeManager.themeMode,
            onDismiss = { showThemeDialog.value = false },
            onThemeSelected = { selectedThemeMode ->
                if (ThemeManager.themeMode != selectedThemeMode) {
                    ThemeManager.setThemeMode(context, selectedThemeMode)
                }
            }
        )
    }
    // NO INTERNET DIALOG
    if (showNoInternetDialog.value) {
        FailDialog(
            message = appstrings.loginErrNetwork,
            onDismiss = { showNoInternetDialog.value = false }
        )
    }
}

@Composable
fun SettingsItem(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(16.dp), color = ThemeColors.Surface, shadowElevation = 2.dp, modifier = Modifier
        .fillMaxWidth()
        .height(80.dp)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE3F2FD))) {
                Icon(icon, contentDescription = null, tint = SettingIcons)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = AppFont, color = ThemeColors.TextPrimary)
                Text(subtitle, fontSize = 12.sp, color = ThemeColors.TextSecondary, fontFamily = AppFont, fontWeight = FontWeight.Medium)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = ThemeColors.TextPrimary)
        }
    }
}
fun isInternetAvailable(context: Context): Boolean {
    val connectivityManager = context.getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = connectivityManager.activeNetwork ?: return false
    val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false
    return when {
        activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
        activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
        activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
        else -> false
    }
}

// ==========================
// SECTION: Edit Profile Activity
// ==========================

@Composable
fun ProfileSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        color = V0TextGray,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = AppFont,
        modifier = Modifier.padding(bottom = 8.dp, start = 4.dp, top = 8.dp)
    )
}

@Composable
fun ProfileListItem(
    label: String,
    value: String,
    icon: ImageVector,
    iconColor: Color,
    iconBgColor: Color,
    isEditableText: Boolean = false,
    onValueChange: (String) -> Unit = {},
    onClick: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Colored Icon Box
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(iconBgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = iconColor, modifier = Modifier.size(22.dp))
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Text Content
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontSize = 12.sp, color = V0TextGray, fontFamily = AppFont)

            if (isEditableText) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = TextStyle(fontFamily = AppFont, fontSize = 15.sp, color = V0TextDark, fontWeight = FontWeight.SemiBold),
                    singleLine = true,
                    cursorBrush = SolidColor(Color(0xFF2563EB))
                )
            } else {
                Text(value.ifEmpty { "Select..." }, fontSize = 15.sp, fontFamily = AppFont, fontWeight = FontWeight.SemiBold, color = V0TextDark)
            }
        }

        if (onClick != null) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color(0xFFCBD5E1), modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun ProfileStatCard(
    label: String,
    value: String,
    unit: String,
    unitColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = ThemeColors.Surface,
        shadowElevation = 1.dp,
        modifier = Modifier.aspectRatio(0.9f) // Makes them perfectly squarish like the image
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(label, fontSize = 12.sp, color = V0TextGray, fontFamily = AppFont)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 24.sp, color = V0TextDark, fontWeight = FontWeight.ExtraBold, fontFamily = AppFont)
            Text(unit, fontSize = 12.sp, color = unitColor, fontWeight = FontWeight.Medium, fontFamily = AppFont)
        }
    }
}

// ==========================
// SECTION: Notification Activity
// ==========================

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
        color = ThemeColors.Surface,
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
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = AppFont, color = V0TextDark)
                Text(subtitle, fontSize = 12.sp, color = ThemeColors.TextSecondary, fontFamily = AppFont)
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