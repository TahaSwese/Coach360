package com.example.coach360.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.min

@Composable
fun SemiCircularProgressBar(
    percentage: Float,
    modifier: Modifier = Modifier,
    radius: Dp = 140.dp,
    strokeWidth: Dp = 45.dp,
    flowSpeedDuration: Int = 1500
) {
    // STATE: Control when animations actually start
    var animationPlayed by remember { mutableStateOf(false) }

    // 1. Percentage Animation (Growth)
    // We only animate to 'percentage' if animationPlayed is true, otherwise 0f
    val currentPercentage by animateFloatAsState(
        targetValue = if (animationPlayed) percentage else 0f,
        animationSpec = tween(
            durationMillis = 1000,
            delayMillis = 0, // No extra delay here, the LaunchEffect handles it
            easing = FastOutSlowInEasing
        ),
        label = "fillAnim"
    )

    // 2. The Flow Animation (Infinite "Water" Effect)
    val infiniteTransition = rememberInfiniteTransition(label = "waterFlow")
    val offsetProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = flowSpeedDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gradientOffset"
    )

    // STARTUP DELAY: This fixes the lag.
    // We wait 300ms (screen entry time) before triggering any heavy graphics.
    LaunchedEffect(Unit) {
        delay(100)
        animationPlayed = true
    }

    // Calculate dynamic canvas height to prevent clipping
    val canvasHeight = radius + (strokeWidth / 2)

    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = modifier
            .fillMaxWidth()
            .height(canvasHeight)
    ) {
        Canvas(modifier = Modifier
            .fillMaxWidth()
            .height(canvasHeight)
        ) {
            val barWidth = strokeWidth.toPx()

            // Standard diameter calculation
            val diameter = min(size.width, size.height * 2) - barWidth
            val arcSize = Size(diameter, diameter)

            // Center positioning logic
            val topLeft = Offset(
                x = (size.width - diameter) / 2f,
                y = (size.height - (diameter / 2f))
            )

            // A. Draw the Static Background (Light Gray Track)
            drawArc(
                color = Color.LightGray.copy(alpha = 0.5f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                style = Stroke(width = barWidth, cap = StrokeCap.Round),
                size = arcSize,
                topLeft = topLeft
            )

            // Only draw the expensive gradient if we have progress to show
            if (currentPercentage > 0f) {
                // B. Prepare the "Flowing" Gradient Brush
                val gradientColors = listOf(
                    Color(0xFFFFA000), // Orange (Start)
                    Color(0xFFFF2D00), // Red (Middle)
                    Color(0xFFFFA000)  // Orange (End - Matches Start for loop)
                )

                val gradientWidth = size.width
                val currentOffset = gradientWidth * offsetProgress

                val brush = Brush.linearGradient(
                    colors = gradientColors,
                    start = Offset(x = currentOffset, y = 0f),
                    end = Offset(x = currentOffset + gradientWidth, y = 0f),
                    tileMode = TileMode.Mirror
                )

                // C. Draw Foreground Arc with the animated brush
                val sweepAngle = 180 * (currentPercentage / 100f)

                drawArc(
                    brush = brush,
                    startAngle = 180f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = barWidth, cap = StrokeCap.Round),
                    size = arcSize,
                    topLeft = topLeft
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewSemiCircularProgressBar() {
    SemiCircularProgressBar(percentage = 75f)
}