package com.example.coach360.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HorizontalProgressBar(
    label: String,
    labelColor: Color = Color.DarkGray,
    value: Int,
    max: Int,
    baseColor: Color,
    flowSpeedDuration: Int = 2200
) {
    val percentage = (value / max.toFloat()).coerceIn(0f, 1f)

    // 1. Fill Animation (Growth)
    val animatedFill by animateFloatAsState(
        targetValue = percentage,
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

    // Create the flowing gradient dynamically based on the baseColor
    // We add a "White" tint to the middle color to make it look like light/water reflecting
    val colorLight = baseColor.copy(alpha = 0.5f) // The "Flow" color

    // Pattern: Base -> Lighter -> Base (Seamless Loop)
    val gradientColors = listOf(baseColor, colorLight, baseColor)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(85.dp)
    ) {
        Text(text = label, fontSize = 14.sp, color = labelColor, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(6.dp))

        // Background Track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFFE0E0E0)) // Softer Gray
        ) {
            // Calculated Width Box for Fill
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedFill)
                    .clip(RoundedCornerShape(4.dp))
            ) {
                // Calculation for the moving gradient
                // We make the gradient wider than the box so it slides through
                val widthPx = maxWidth.value * 3 // arbitrary scale for smooth gradient
                val xStart = -widthPx + (widthPx * 2 * flowOffset)
                val xEnd = xStart + widthPx

                val flowBrush = Brush.horizontalGradient(
                    colors = gradientColors,
                    startX = xStart,
                    endX = xEnd,
                    tileMode = TileMode.Mirror
                )

                // Actual Colored Bar
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(flowBrush)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "${value}g", fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}