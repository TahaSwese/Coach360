package com.example.coach360.utils.media

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@Composable
fun ZoomableImage(
    filePath: String,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()

    // 1. We use Animatable to get buttery smooth double-tap transitions
    val scale = remember { Animatable(1f) }
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }

    Box(
        modifier = modifier
            .clipToBounds()
            .background(Color.Black)

            // 2. DOUBLE-TAP GESTURE
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        coroutineScope.launch {
                            if (scale.value > 1f) {
                                // Zoom Out to normal
                                launch { scale.animateTo(1f, tween(300)) }
                                launch { offsetX.animateTo(0f, tween(300)) }
                                launch { offsetY.animateTo(0f, tween(300)) }
                            } else {
                                // Zoom In to 2.5x
                                launch { scale.animateTo(2.5f, tween(300)) }
                            }
                        }
                    }
                )
            }

            // 3. PINCH, PAN & PAGER CONFLICT RESOLUTION
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    do {
                        val event = awaitPointerEvent()
                        val zoomChange = event.calculateZoom()
                        val panChange = event.calculatePan()

                        if (zoomChange != 1f || panChange != Offset.Zero) {
                            // Calculate new scale and clamp it between 1x and 4x
                            val targetScale = (scale.value * zoomChange).coerceIn(1f, 4f)
                            coroutineScope.launch { scale.snapTo(targetScale) }

                            if (targetScale > 1f) {
                                // Calculate boundaries so the image doesn't fly off the screen
                                val maxX = (size.width * (targetScale - 1)) / 2f
                                val maxY = (size.height * (targetScale - 1)) / 2f

                                val newX = (offsetX.value + panChange.x).coerceIn(-maxX, maxX)
                                val newY = (offsetY.value + panChange.y).coerceIn(-maxY, maxY)

                                coroutineScope.launch {
                                    offsetX.snapTo(newX)
                                    offsetY.snapTo(newY)
                                }

                                // MAGIC FIX: Only consume the gesture IF we are zoomed in!
                                // This stops the HorizontalPager from swiping left/right.
                                event.changes.forEach { pointerInputChange ->
                                    if (pointerInputChange.positionChange() != Offset.Zero) {
                                        pointerInputChange.consume()
                                    }
                                }
                            } else {
                                // Reset offsets safely when back at 1x
                                coroutineScope.launch {
                                    offsetX.snapTo(0f)
                                    offsetY.snapTo(0f)
                                }
                                // DO NOT consume the event here!
                                // By letting it pass, the HorizontalPager will recognize the swipe and turn the page.
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
    ) {
        AsyncImage(
            model = filePath,
            contentDescription = "Zoomed Media",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    translationX = offsetX.value
                    translationY = offsetY.value
                }
        )
    }
}