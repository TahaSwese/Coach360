package com.example.coach360.ui.navigation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coach360.R
import com.example.coach360.ui.components.NavigationOptionCard // The component we made in Step 2
import com.example.coach360.ui.components.NotoSansArabic
import com.example.coach360.ui.components.Poppins
import com.example.coach360.ui.components.Quicksand
import com.example.coach360.utils.NavigationManager // The logic we made in Step 1

class NavigationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this) {
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        setContent {
            NavigationScreen(onBack = { onBackPressedDispatcher.onBackPressed() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    Scaffold(
        containerColor = Color(0xFFF8F9FB), // Matches your app theme
        topBar = {
            TopAppBar(
                title = { Text("Nearby Locations", fontFamily = Poppins, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Explore Your Area",
                fontFamily = Quicksand,
                fontSize = 16.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold,
            )

            // 1. GYM OPTION
            NavigationOptionCard(
                title = "Gyms & Fitness",
                subtitle = "Workout centers & CrossFit",
                iconRes = R.drawable.ic_gym,
                accentColor = Color(0xFFE57373),
                onClick = { NavigationManager.searchNearby(context, "gyms fitness center") }
            )

            // 2. HEALTHY FOOD OPTION
            NavigationOptionCard(
                title = "Healthy Food",
                subtitle = "Healthy food restaurants",
                iconRes = R.drawable.ic_salad_nav,
                accentColor = Color(0xFF81C784),
                onClick = { NavigationManager.searchNearby(context, "healthy food restaurant") }
            )

            // 3. SUPPLEMENTS OPTION
            NavigationOptionCard(
                title = "Supplements",
                subtitle = "Vitamins, protein, & nutrition shops",
                iconRes = R.drawable.ic_supplements,
                accentColor = Color(0xFFE6AF91),
                onClick = { NavigationManager.searchNearby(context, "vitamin and supplement store") }
            )

            // 4. DIETITIANS OPTION
            NavigationOptionCard(
                title = "Dietitians",
                subtitle = "Nutritionists & clinics",
                iconRes = R.drawable.ic_dietitians,
                accentColor = Color(0xFFAAD3DF),
                onClick = { NavigationManager.searchNearby(context, "nutritionist dietitian") }
            )
        }
    }
}