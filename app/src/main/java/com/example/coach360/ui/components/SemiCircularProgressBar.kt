package com.example.coach360.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import kotlin.math.min

@Composable
fun SemiCircularProgressBar(
    percentage: Float,
    modifier: Modifier = Modifier,
    radius: Dp = 140.dp,
    strokeWidth: Dp = 45.dp,
    flowSpeedDuration: Int = 1480 // Control the speed (Lower = Faster)
) {
    // 1. Percentage Animation (Growth of the bar length)
    val animatedPercentage = remember { Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(percentage) {
        animatedPercentage.animateTo(
            targetValue = percentage,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    // 2. The Flow Animation (Infinite "Water" Effect)
    val infiniteTransition = rememberInfiniteTransition(label = "waterFlow")

    // We animate a float from 0 to 1. We will multiply this by the width later.
    // Using LinearEasing is CRITICAL for the "Seamless" blending loop.
    val offsetProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = flowSpeedDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gradientOffset"
    )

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

            // B. Prepare the "Flowing" Gradient Brush
            // LOGIC: To make it seamless, the gradient list must wrap around (A -> B -> A).
            // This ensures that when the offset loops from 1.0 back to 0.0, the color is identical.
            val gradientColors = listOf(
                Color(0xFFFFA000), // Orange (Start)
                Color(0xFFFF2D00), // Red (Middle)
                Color(0xFFFFA000)  // Orange (End - Matches Start for loop)
            )

            // The width of one gradient cycle. We make it roughly the width of the arc.
            val gradientWidth = size.width

            // We shift the start/end X coordinates of the gradient based on the animation.
            val currentOffset = gradientWidth * offsetProgress

            val brush = Brush.linearGradient(
                colors = gradientColors,
                // By moving both start and end forward, we "slide" the gradient window.
                start = Offset(x = currentOffset, y = 0f),
                end = Offset(x = currentOffset + gradientWidth, y = 0f),
                // TileMode.Mirror ensures that if we go slightly out of bounds, it reflects cleanly
                tileMode = TileMode.Mirror
            )

            // C. Draw Foreground Arc with the animated brush
            val sweepAngle = 180 * (animatedPercentage.value / 100f)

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

@Preview(showBackground = true)
@Composable
fun PreviewSemiCircularProgressBar() {
    SemiCircularProgressBar(percentage = 75f)
}