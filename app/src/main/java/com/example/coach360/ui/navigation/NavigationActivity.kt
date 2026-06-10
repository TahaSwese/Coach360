package com.example.coach360.ui.navigation

import android.content.Context
import android.content.Intent
import android.location.LocationManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.coach360.R
import com.example.coach360.base.BaseActivity
import com.example.coach360.language.AppTextLayout
import com.example.coach360.theme.ThemeColors
import com.example.coach360.ui.components.AppFont
import com.example.coach360.ui.components.NavigationCard
import com.example.coach360.ui.components.NavigationTopBar
import com.example.coach360.language.appstrings

class NavigationActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this) {
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        setContent {
            AppTextLayout {
                NavigationScreen(onBack = { onBackPressedDispatcher.onBackPressed() })
            }
        }
    }
}

fun isLocationEnabled(context: Context): Boolean {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
}

@Composable
fun NavigationScreen(onBack: () -> Unit) {
    val context       = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

    var isGpsEnabled by remember { mutableStateOf(isLocationEnabled(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isGpsEnabled = isLocationEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun openPlacesList(categoryName: String, iconRes: Int, color: Color) {
        val intent = Intent(context, PlacesListActivity::class.java).apply {
            putExtra("CATEGORY_NAME",  categoryName)
            putExtra("CATEGORY_ICON",  iconRes)
            putExtra("CATEGORY_COLOR", android.graphics.Color.argb(
                (color.alpha * 255).toInt(), (color.red   * 255).toInt(),
                (color.green * 255).toInt(), (color.blue  * 255).toInt()
            ))
        }
        context.startActivity(intent)
    }

    Scaffold(
        containerColor = ThemeColors.Background,
        topBar = { NavigationTopBar(onBack = onBack) }
    ) { padding ->
        if (!isGpsEnabled) {
            Column(
                modifier             = Modifier.padding(padding).fillMaxSize().padding(24.dp),
                horizontalAlignment  = Alignment.CenterHorizontally,
                verticalArrangement  = Arrangement.Center
            ) {
                Icon(
                    imageVector   = Icons.Default.LocationOff,
                    contentDescription = "Location Off",
                    modifier      = Modifier.size(80.dp),
                    tint          = ThemeColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text       = appstrings.navLocationDisabled,
                    fontSize   = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AppFont,
                    color      = ThemeColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text      = appstrings.navLocationDisabledDesc,
                    fontSize  = 14.sp,
                    fontFamily = AppFont,
                    color     = ThemeColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick  = { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) },
                    colors   = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                    shape    = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text(appstrings.navEnableLocation, fontSize = 16.sp, fontFamily = AppFont, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp) // Automatically adds space between stacked cards!
            ) {
                Text(
                    appstrings.navExploreArea,
                    fontFamily = AppFont,
                    fontSize   = 18.sp,
                    color      = ThemeColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // 1. SMART COLORS: Pastel in Light Mode, Vibrant/Glowing in Dark Mode!
                val isDark = ThemeColors.isDark
                val gymColor = if (isDark) Color(0xFF40C4FF) else Color(0xFFAAD3DF)
                val foodColor = if (isDark) Color(0xFF69F0AE) else Color(0xFF81C784)
                val suppsColor = if (isDark) Color(0xFFFFB74D) else Color(0xFFF19D76)
                val dietColor = if (isDark) Color(0xFFFF5252) else Color(0xFFE57373)

                // 2. THE CARDS
                NavigationCard(
                    title      = appstrings.navGymsTitle,
                    subtitle   = appstrings.navGymsSubtitle,
                    iconRes    = R.drawable.ic_gym,
                    accentColor = gymColor,
                    onClick    = { openPlacesList("Gyms & Fitness", R.drawable.ic_gym, gymColor) }
                )

                NavigationCard(
                    title      = appstrings.navFoodTitle,
                    subtitle   = appstrings.navFoodSubtitle,
                    iconRes    = R.drawable.ic_salad_nav,
                    accentColor = foodColor,
                    onClick    = { openPlacesList("Healthy Food", R.drawable.ic_salad_nav, foodColor) }
                )

                NavigationCard(
                    title      = appstrings.navSuppsTitle,
                    subtitle   = appstrings.navSuppsSubtitle,
                    iconRes    = R.drawable.ic_supplements,
                    accentColor = suppsColor,
                    onClick    = { openPlacesList("Supplements", R.drawable.ic_supplements, suppsColor) }
                )

                NavigationCard(
                    title      = appstrings.navDietitiansTitle,
                    subtitle   = appstrings.navDietitiansSubtitle,
                    iconRes    = R.drawable.ic_dietitians,
                    accentColor = dietColor,
                    onClick    = { openPlacesList("Dietitians", R.drawable.ic_dietitians, dietColor) }
                )
            }
        }
    }
}