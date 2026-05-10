package com.example.coach360.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun HorizontalProgressBar(
    label: String,
    labelColor: Color = Color.DarkGray,
    value: Int,
    max: Int,
    baseColor: Color,
    flowSpeedDuration: Int = 2200
) {
    // Logic: calculate intended percentage
    val targetPercentage = if (max > 0) {
        (value / max.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    // STATE: Delay animation trigger to prevent app launch lag
    var isVisible by remember { mutableStateOf(false) }

    // 1. Fill Animation (Growth)
    // Start at 0f, animate to targetPercentage only when isVisible is true
    val animatedFill by animateFloatAsState(
        targetValue = if (isVisible) targetPercentage else 0f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "FillAnimation"
    )

    // 2. Flow Animation (Infinite Shine)
    val infiniteTransition = rememberInfiniteTransition(label = "BarFlow")
    val flowOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(flowSpeedDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "FlowOffset"
    )

    LaunchedEffect(Unit) {
        delay(300)
        isVisible = true
    }

    // Gradient Setup
    val colorLight = baseColor.copy(alpha = 0.5f)
    val gradientColors = listOf(baseColor, colorLight, baseColor)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(85.dp)
    ) {
        Text(text = label, fontSize = 14.sp, color = labelColor, fontFamily = Poppins, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))

        // Background Track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFFE0E0E0)) // Softer Gray
        ) {
            // OPTIMIZATION: Removed BoxWithConstraints and nested Boxes.
            // Using a simple Spacer with drawBehind is heavily optimized for rendering.
            Spacer(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedFill) // This handles the width growth
                    .clip(RoundedCornerShape(4.dp))
                    .drawBehind {
                        // Logic moved to Canvas -> Zero Layout calculations per frame

                        // We need the gradient to be wider than the bar for the sliding effect
                        // Using 'size.width' ensures it scales with the animated growth
                        val widthPx = size.width * 3
                        // Avoid Division by Zero if width is 0 during startup
                        if (widthPx > 0) {
                            val xStart = -widthPx + (widthPx * 2 * flowOffset)
                            val xEnd = xStart + widthPx

                            val flowBrush = Brush.horizontalGradient(
                                colors = gradientColors,
                                startX = xStart,
                                endX = xEnd,
                                tileMode = TileMode.Mirror
                            )

                            drawRect(
                                brush = flowBrush,
                                topLeft = Offset.Zero,
                                size = size
                            )
                        }
                    }
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "$value / ${max}g", fontSize = 13.sp, fontFamily = Poppins, fontWeight = FontWeight.Bold, color = Color.Black)    }
}

@Preview(showBackground = true)
@Composable
fun ProgressBar() {
    HorizontalProgressBar("Carbs", Color.Black, 160, 280, Color(0xFF2ECC71))
}