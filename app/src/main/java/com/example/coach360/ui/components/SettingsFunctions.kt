package com.example.coach360.ui.components

import android.content.Context
import android.content.Context.CONNECTIVITY_SERVICE
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.coach360.utils.app.FailDialog

// ==========================
// SECTION: Main Setting Screen
// ==========================


@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onProfileClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onSignOutClick: (onFailure: () -> Unit) -> Unit // Update parameter to accept callback
) {
    val context = LocalContext.current
    val showSignOutDialog = remember { mutableStateOf(false) }
    val showNoInternetDialog = remember { mutableStateOf(false) }
    var isSigningOut by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(title = "Settings", onBack = onBack)
        },
        containerColor = Color(0xFFF8F9FA)
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Text("Account", color = Color.Black, fontSize = 16.sp, fontFamily = Poppins, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
            SettingsItem("Your Profile", "Edit Profile", Icons.Default.Person, onProfileClick)
            Spacer(modifier = Modifier.height(16.dp))

            Text("General", color = Color.Black, fontSize = 16.sp, fontFamily = Poppins, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
            SettingsItem("Notifications", "Reminders & Alerts", Icons.Default.Notifications, onNotificationClick)
            Spacer(modifier = Modifier.height(10.dp))
            SettingsItem("Languages", "Change App Display Language", Icons.Default.FormatColorText, onClick = { Toast.makeText(context, "Arabic coming soon!", Toast.LENGTH_SHORT).show() })

            Spacer(modifier = Modifier.height(32.dp))

            // SIGN OUT BUTTON
            Button(
                onClick = { showSignOutDialog.value = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEBEE)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign Out", tint = Color(0xFFD32F2F))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Sign Out", color = Color(0xFFD32F2F), fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = Poppins)
            }
        }
    }

    // CONFIRMATION DIALOG WITH LOADING
    if (showSignOutDialog.value) {
        AlertDialog(
            onDismissRequest = { if (!isSigningOut) showSignOutDialog.value = false },
            title = { Text("Sign Out", fontFamily = Poppins, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to sign out?", fontFamily = Poppins) },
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
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Yes", fontFamily = Poppins)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog.value = false }, enabled = !isSigningOut) {
                    Text("Cancel", fontFamily = Poppins)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }
    // NO INTERNET DIALOG
    if (showNoInternetDialog.value) {
        FailDialog(
            message = "Connect to the internet first",
            onDismiss = { showNoInternetDialog.value = false }
        )
    }
}

@Composable
fun SettingsItem(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp, modifier = Modifier
        .fillMaxWidth()
        .height(80.dp)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE3F2FD))) {
                Icon(icon, contentDescription = null, tint = Color(0xFF1976D2))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = Poppins)
                Text(subtitle, fontSize = 12.sp, color = Color.Gray, fontFamily = Poppins)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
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
fun SectionHeader(title: String) {
    Text(
        text = title,
        color = Color.Gray,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = Poppins,
        modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
    )
}
@Composable
fun ModernInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Icon(icon, null, tint = Color.LightGray, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(label, color = Color.LightGray, fontSize = 16.sp, fontFamily = Poppins)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = TextStyle(
                        fontFamily = Poppins,
                        fontSize = 16.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    cursorBrush = SolidColor(Color(0xFF1976D2)),
                    singleLine = true
                )
            }
        }
    }
}
@Composable
fun StatInputCard(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = modifier.height(100.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(8.dp)
        ) {
            Text(label, fontSize = 12.sp, color = Color.Gray, fontFamily = Poppins)

            BasicTextField(
                value = value,
                onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) onValueChange(it) },
                textStyle = TextStyle(
                    fontFamily = Poppins,
                    fontSize = 22.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.width(60.dp),
                cursorBrush = SolidColor(Color(0xFF1976D2))
            )
            Text(
                unit,
                fontSize = 12.sp,
                color = Color(0xFF1976D2),
                fontWeight = FontWeight.Bold,
                fontFamily = Poppins
            )
        }
    }
}
@Composable
fun ModernSelector(
    label: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    ModernSelectorLayout(label, value, onClick) {
        Icon(icon, null, tint = Color(0xFF1976D2), modifier = Modifier.size(20.dp))
    }
}
@Composable
private fun ModernSelectorLayout(
    label: String,
    value: String,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(65.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF0F4F8)),
                contentAlignment = Alignment.Center
            ) {
                iconContent()
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(label, fontSize = 12.sp, color = Color.Gray, fontFamily = Poppins)
                Text(
                    text = value.ifEmpty { "Select..." },
                    fontSize = 15.sp,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.LightGray)
        }
    }
}
@Composable
fun SimpleSelectionDialog(
    title: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = Poppins,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(option) }
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            option,
                            fontSize = 16.sp,
                            fontFamily = Poppins,
                            color = Color(0xFF333333)
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            null,
                            tint = Color.LightGray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    HorizontalDivider(color = Color(0xFFF0F0F0))
                }
            }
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