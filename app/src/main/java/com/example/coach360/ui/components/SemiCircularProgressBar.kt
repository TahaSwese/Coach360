package com.example.coach360.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
    strokeWidth: Dp = 27.dp,
    animDuration: Int = 1000
) {
    val currentPercentage = remember { Animatable(0f) }

    LaunchedEffect(percentage) {
        currentPercentage.animateTo(
            targetValue = percentage,
            animationSpec = tween(durationMillis = animDuration)
        )
    }

    // Change 1: Add half of the strokeWidth to the height to prevent clipping.
    val canvasHeight = radius + (strokeWidth / 2)

    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = modifier
            .fillMaxWidth()
            .height(canvasHeight) // Use the new calculated height
    ) {
        Canvas(modifier = Modifier
            .fillMaxWidth()
            .height(canvasHeight)) { // Use the new calculated height
            val barWidth = strokeWidth.toPx()

            // Diameter calculation was slightly off, should be size.height * 2 for a semicircle
            val diameter = min(size.width, size.height * 2) - barWidth
            val arcSize = Size(diameter, diameter)

            // Change 2: Adjust topLeft calculation to correctly position the arc within the new canvas size.
            // The y-position now simply starts from the top edge of the arc.
            val topLeft = Offset(
                x = (size.width - diameter) / 2f,
                y = (size.height - (diameter / 2f))
            )

            // 1. Draw Background Arch
            drawArc(
                color = Color.LightGray.copy(alpha = 0.5f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                style = Stroke(width = barWidth, cap = StrokeCap.Round),
                size = arcSize,
                topLeft = topLeft
            )

            // 2. Draw Foreground Arch
            val sweepAngle = 180 * (currentPercentage.value / 100f)

            drawArc(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFFFA000), Color(0xFFFF2D00))
                ),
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
fun SemiCircularProgressBarPreview() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SemiCircularProgressBar(percentage = 40f)
    }
}
