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
import com.example.coach360.ui.components.AppTopBar
import com.example.coach360.ui.components.NavigationCard
import com.example.coach360.ui.components.NavigationTopBar
import com.example.coach360.ui.components.Poppins

class NavigationActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this) {
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        setContent {
            MaterialTheme {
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
        containerColor = Color(0xFFF8F9FB),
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
                    tint          = Color.Gray
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text       = "Location is Disabled",
                    fontSize   = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = Poppins,
                    color      = Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text      = "We need your location to find the best places near you. Please turn on your GPS to continue.",
                    fontSize  = 14.sp,
                    fontFamily = Poppins,
                    color     = Color.Gray,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick  = { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) },
                    colors   = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                    shape    = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("Enable Location", fontSize = 16.sp, fontFamily = Poppins, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    "Explore Your Area",
                    fontFamily = Poppins,
                    fontSize   = 18.sp,
                    color      = Color.Black,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(16.dp))

                // First Row
                Row(modifier = Modifier.fillMaxWidth()) {
                    NavigationCard(
                        title      = "Gyms & Fitness",
                        subtitle   = "Workout centers & CrossFit",
                        iconRes    = R.drawable.ic_gym,
                        accentColor = Color(0xFFE57373),
                        modifier   = Modifier.weight(1f),
                        onClick    = { openPlacesList("Gyms & Fitness", R.drawable.ic_gym, Color(0xFFE57373)) }
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    NavigationCard(
                        title      = "Healthy Food",
                        subtitle   = "Healthy food restaurants",
                        iconRes    = R.drawable.ic_salad_nav,
                        accentColor = Color(0xFF81C784),
                        modifier   = Modifier.weight(1f),
                        onClick    = { openPlacesList("Healthy Food", R.drawable.ic_salad_nav, Color(0xFF81C784)) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Second Row
                Row(modifier = Modifier.fillMaxWidth()) {
                    NavigationCard(
                        title      = "Supplements",
                        subtitle   = "Protein & nutrition shops",
                        iconRes    = R.drawable.ic_supplements,
                        accentColor = Color(0xFFE6AF91),
                        modifier   = Modifier.weight(1f),
                        onClick    = { openPlacesList("Supplements", R.drawable.ic_supplements, Color(0xFFE6AF91)) }
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    NavigationCard(
                        title      = "Dietitians",
                        subtitle   = "Nutritionists & clinics",
                        iconRes    = R.drawable.ic_dietitians,
                        accentColor = Color(0xFFAAD3DF),
                        modifier   = Modifier.weight(1f),
                        onClick    = { openPlacesList("Dietitians", R.drawable.ic_dietitians, Color(0xFFAAD3DF)) }
                    )
                }
            }
        }
    }
}