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
    // STATE: "isReady" acts as a gate.
    // We keep it false initially so the View renders simply (static gray arc).
    val isReady = remember { mutableStateOf(false) }

    // OPTIMIZATION 1: Animation Control
    // We only trigger the float animation logic once 'isReady' is true.
    // This stops the internal animators from stealing CPU cycles during the Activity Entry.
    val currentPercentage by animateFloatAsState(
        targetValue = if (isReady.value) percentage else 0f,
        animationSpec = tween(
            durationMillis = 1000,
            // We removed delayMillis here because we handle the master delay below
            easing = FastOutSlowInEasing
        ),
        label = "fillAnim"
    )

    // OPTIMIZATION 2: Lazy Infinite Transition
    // Infinite animations are heavy. We only start the engine when 'isReady' is true.
    val infiniteTransition = rememberInfiniteTransition(label = "waterFlow")

    val offsetProgress by if (isReady.value) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = flowSpeedDuration, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "gradientOffset"
        )
    } else {
        // Return a static 0f state while waiting, saving calculation power
        remember { mutableFloatStateOf(0f) }
    }

    // OPTIMIZATION 3: Startup Delay
    // We wait 350ms (typical Activity slide-in time is 300ms).
    // This ensures the screen transition finishes COMPLETELY before we start drawing heavy gradients.
    LaunchedEffect(Unit) {
        delay(300)
        isReady.value = true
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
            // This is cheap to draw, so we can do it immediately upon creation.
            drawArc(
                color = Color.LightGray.copy(alpha = 0.5f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                style = Stroke(width = barWidth, cap = StrokeCap.Round),
                size = arcSize,
                topLeft = topLeft
            )

            // OPTIMIZATION 4: Render Guard
            // Only creating the heavy Gradient Brush if we actually have visible progress (>0)
            if (currentPercentage > 0.01f) {

                // B. Prepare the "Flowing" Gradient Brush
                val gradientColors = listOf(
                    Color(0xFFFFA000), // Orange (Start)
                    Color(0xFFFF2D00), // Red (Middle)
                    Color(0xFFFFA000)  // Orange (End - Matches Start for loop)
                )

                val gradientWidth = size.width

                // Optimized math calculation
                val currentOffset = gradientWidth * offsetProgress

                // Creating a Brush is an expensive operation in Compose canvas.
                // We minimize it by strictly bounding when this block runs.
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