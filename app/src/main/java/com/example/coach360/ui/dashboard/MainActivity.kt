package com.example.coach360.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.coach360.R
import com.example.coach360.ui.components.*
import com.example.coach360.ui.food.FoodSearchActivity // Import the new Activity
import com.example.coach360.utils.UserData
import com.example.coach360.utils.UserStore

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Edge-to-edge layout
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val userStore = UserStore(this)

        setContent {
            MaterialTheme {
                // Collect User Data
                val userState by userStore.userFlow.collectAsState(initial = UserData())

                // Navigate Handler
                val context = LocalContext.current

                MainDashboardScreen(
                    username = userState.username,
                    gender = userState.gender,
                    currentCalories = 1250,
                    protein = 75,
                    carbs = 150,
                    fats = 40,
                    onFoodClick = {
                        // THIS LAUNCHES YOUR SEARCH ACTIVITY
                        val intent = Intent(context, FoodSearchActivity::class.java)
                        context.startActivity(intent)
                    },
                    onOtherClick = {
                        Toast.makeText(context, "Clicked!", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}

@Composable
fun MainDashboardScreen(
    username: String,
    gender: String,
    currentCalories: Int,
    protein: Int,
    carbs: Int,
    fats: Int,
    onFoodClick: () -> Unit,
    onOtherClick: () -> Unit
) {
    // 1. Painters Loaded Outside to prevent lag
    val bgPainter = painterResource(id = R.drawable.background2)
    val userIconRes = if (gender.trim().equals("Female", ignoreCase = true))
        R.drawable.ic_female else R.drawable.ic_male

    // Root Container
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = bgPainter,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Scrollable Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp) // Leave space for floating bottom bar
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // --- A. Status Bar ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = userIconRes),
                    contentDescription = "User",
                    modifier = Modifier.size(50.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Welcome\n${username.ifEmpty { "User" }}",
                    fontFamily = Poppins,
                    fontSize = 18.sp,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.weight(1f))

                Image(
                    painter = painterResource(id = R.drawable.ic_bell),
                    contentDescription = "Notify",
                    modifier = Modifier.size(38.dp)
                )
            }

            // --- B. Circular Gauge ---
            Spacer(modifier = Modifier.height(40.dp))

            Box(contentAlignment = Alignment.BottomCenter, modifier = Modifier.size(250.dp, 160.dp)) {
                SemiCircularProgressBar(
                    percentage = 60f,
                    radius = 120.dp,
                    strokeWidth = 24.dp
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 2.dp)
                ) {
                    Text("Calories", fontFamily = Quicksand, fontSize = 14.sp, color = Color.Black)
                    Text("$currentCalories", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = Color.Black)
                    Text("Kcal", fontFamily = Quicksand, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.Black)
                }
            }

            Spacer(modifier = Modifier.height(60.dp))

            // --- C. Macros Section ---
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                HorizontalProgressBar("Protein", Color.Unspecified, protein, 150, Color(0xFF3498DB))
                HorizontalProgressBar("Carbs", Color.Unspecified, carbs, 300, Color(0xFF2ECC71))
                HorizontalProgressBar("Fats", Color.Unspecified, fats, 70, Color(0xFFFFD600))
            }

            Spacer(modifier = Modifier.height(30.dp))

            // --- D. Action Grid ---
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActionCard(
                        title = "Food",
                        iconRes = R.drawable.ic_food,
                        color = Color(0xFF64DD17),
                        onClick = onFoodClick, // Connects to Activity Intent
                        modifier = Modifier.weight(1f)
                    )

                    ActionCard(
                        title = "Weight",
                        iconRes = R.drawable.ic_scale,
                        color = Color(0xFFD50000),
                        onClick = onOtherClick,
                        modifier = Modifier.weight(1f)
                    )

                    ActionCard(
                        title = "Body",
                        iconRes = R.drawable.ic_body,
                        color = Color(0xFF0091EA),
                        onClick = onOtherClick,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                ActionCard(
                    title = "Navigation",
                    iconRes = R.drawable.ic_map,
                    color = Color(0xFFFF6D00),
                    onClick = onOtherClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 3. Floating Bottom Bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
                .height(60.dp),
            shadowElevation = 8.dp,
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavIcon(R.drawable.ic_reports, {})
                BottomNavIcon(R.drawable.ic_chef, {})
                BottomNavIcon(R.drawable.ic_about, {})
                BottomNavIcon(R.drawable.ic_settings, {})
            }
        }
    }
}
