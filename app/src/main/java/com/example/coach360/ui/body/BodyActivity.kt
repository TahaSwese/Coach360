package com.example.coach360.ui.body

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.ui.BiasAlignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.coach360.R
import com.example.coach360.data.body.BodyViewType
import com.example.coach360.ui.components.NotoSansArabic
import com.example.coach360.ui.components.Poppins

class BodyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this) {
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
        setContent {
            BodyScreen(onBack = { onBackPressedDispatcher.onBackPressed() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BodyScreen(onBack: () -> Unit) {
    var viewType by remember { mutableStateOf(BodyViewType.FRONT) }
    val context = LocalContext.current

    val isDebug = true  //For map debugging

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Human Body", fontFamily = Poppins, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 18.dp)
                            .size(40.dp)
                            .border(width = 2.dp, color = Color.Black, shape = RoundedCornerShape(8.dp))
                            .background(Color(0xFFFFCDD2), shape = RoundedCornerShape(8.dp))
                            .clickable {
                                val intent = Intent(context, FavoritesActivity::class.java)
                                context.startActivity(intent)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "View Favorites",
                            tint = Color.Red,
                            modifier = Modifier.size(32.dp)
                        )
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
                .background(Color(0xFFF8F9FA)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // 1. Toggle Button
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFE0E0E0))
                    .padding(4.dp)
            ) {
                ViewToggleOption("Front", viewType == BodyViewType.FRONT) { viewType = BodyViewType.FRONT }
                ViewToggleOption("Back", viewType == BodyViewType.BACK) { viewType = BodyViewType.BACK }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. The Interactive Body Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp), contentAlignment = Alignment.Center
            ) {
                val imageRes = if (viewType == BodyViewType.FRONT) R.drawable.body_front else R.drawable.body_back

                Box(
                    modifier = Modifier.fillMaxSize()
                ) {

                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = "Body Map",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds
                    )

                    // FRONT AREA
                    if (viewType == BodyViewType.FRONT) {
                        MuscleTouchArea(
                            name = "Chest",
                            xAlign = 0.5f, yAlign = 0.28f, width = 125.dp, height = 60.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "chest") }
                        )
                        MuscleTouchArea(
                            name = "L-Shoulder",
                            xAlign = 0.15f, yAlign = 0.252f, width = 60.dp, height = 34.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "shoulders") }
                        )
                        MuscleTouchArea(
                            name = "R-Shoulder",
                            xAlign = 0.85f, yAlign = 0.252f, width = 60.dp, height = 34.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "shoulders") }
                        )
                        MuscleTouchArea(
                            name = "L-Bicep",
                            xAlign = 0.15f, yAlign = 0.36f, width = 50.dp, height = 55.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "biceps") }
                        )
                        MuscleTouchArea(
                            name = "L-Forearm",
                            xAlign = 0.07f, yAlign = 0.50f, width = 50.dp, height = 50.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "forearms") }
                        )
                        MuscleTouchArea(
                            name = "R-Bicep",
                            xAlign = 0.88f, yAlign = 0.36f, width = 50.dp, height = 55.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "biceps") }
                        )
                        MuscleTouchArea(
                            name = "R-Forearm",
                            xAlign = 0.95f, yAlign = 0.50f, width = 50.dp, height = 50.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "forearms") }
                        )
                        MuscleTouchArea(
                            name = "Traps",
                            xAlign = 0.51f, yAlign = 0.186f, width = 100.dp, height = 27.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "traps") }
                        )
                        MuscleTouchArea(
                            name = "Core",
                            xAlign = 0.51f, yAlign = 0.48f, width = 100.dp, height = 94.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "core") }
                        )
                        MuscleTouchArea(
                            name = "L-FrontLegs",
                            xAlign = 0.33f, yAlign = 0.80f, width = 78.dp, height = 92.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "frontlegs") }
                        )
                        MuscleTouchArea(
                            name = "R-FrontLegs",
                            xAlign = 0.69f, yAlign = 0.80f, width = 78.dp, height = 92.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "frontlegs") }
                        )
                    }
                    else {
                        // BACK AREA
                        MuscleTouchArea(
                            name = "Traps",
                            xAlign = 0.51f, yAlign = 0.186f, width = 110.dp, height = 32.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "traps") }
                        )
                        MuscleTouchArea(
                            name = "Upper Back",
                            xAlign = 0.5f, yAlign = 0.32f, width = 141.dp, height = 90.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "upperback") }
                        )
                        MuscleTouchArea(
                            name = "Lower Back",
                            xAlign = 0.5f, yAlign = 0.50f, width = 137.dp, height = 43.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "lowerback") }
                        )
                        MuscleTouchArea(
                            name = "Glutes",
                            xAlign = 0.5f, yAlign = 0.62f, width = 137.dp, height = 46.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "glutes") }
                        )
                        MuscleTouchArea(
                            name = "L-BackLegs",
                            xAlign = 0.342f, yAlign = 0.80f, width = 70.dp, height = 68.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "backlegs") }
                        )
                        MuscleTouchArea(
                            name = "R-BackLegs",
                            xAlign = 0.656f, yAlign = 0.80f, width = 70.dp, height = 68.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "backlegs") }
                        )
                        MuscleTouchArea(
                            name = "L-CalfMuscle",
                            xAlign = 0.33f, yAlign = 0.99f, width = 50.dp, height = 65.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "calves") }
                        )
                        MuscleTouchArea(
                            name = "R-CalfMuscle",
                            xAlign = 0.677f, yAlign = 0.99f, width = 50.dp, height = 65.dp,
                            //debugMode = isDebug,
                            onClick = { openMuscleDetails(context, "calves") }
                        )
                    }
                }
            }

            Text("انقر على عضلة لعرض التمارين", color = Color.Black, fontSize = 18.sp, fontFamily = NotoSansArabic, fontWeight = FontWeight.Bold, modifier = Modifier.padding(24.dp))
        }
    }
}

fun openMuscleDetails(context: android.content.Context, muscleId: String) {
    val intent = Intent(context, MuscleDetailActivity::class.java)
    intent.putExtra("MUSCLE_ID", muscleId)
    context.startActivity(intent)
}

@Composable
fun ViewToggleOption(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (isSelected) Color(0xFF1976D2) else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        Text(text, color = if (isSelected) Color.White else Color.Black, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun BoxScope.MuscleTouchArea(
    name: String,
    xAlign: Float,
    yAlign: Float,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    debugMode: Boolean = false,
    onClick: () -> Unit
) {
    // Convert 0..1 to -1..1 for BiasAlignment
    val alignX = (xAlign * 2) - 1
    val alignY = (yAlign * 2) - 1

    Box(
        modifier = Modifier
            .size(width, height)
            .align(BiasAlignment(alignX, alignY))
            // === DEBUGGING VISUALS ===
            .then(
                if (debugMode) {
                    Modifier
                        .border(1.dp, Color.Yellow) // Yellow outline to see edges
                        .background(Color.Red.copy(alpha = 0.5f)) // Red fill to see position
                } else {
                    Modifier
                }
            )
            // =========================
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClickLabel = name,
                onClick = onClick
            )
    )
}
