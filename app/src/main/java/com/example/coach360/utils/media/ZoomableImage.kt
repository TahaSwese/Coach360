package com.example.coach360.utils.media

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.coach360.theme.ThemeColors
import com.example.coach360.ui.components.AppFont
import com.example.coach360.ui.components.V0Surface
import kotlinx.coroutines.launch

@Composable
fun ZoomableImage(
    data: Any?, // Accepts URL, Local Path, Uri, or null
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    // Hoisted animation states so parent screens (like InBody) can add custom buttons
    scale: Animatable<Float, AnimationVector1D> = remember { Animatable(1f) },
    offsetX: Animatable<Float, AnimationVector1D> = remember { Animatable(0f) },
    offsetY: Animatable<Float, AnimationVector1D> = remember { Animatable(0f) }
) {
    // 1. GALLERY LOGIC: Handle nulls for empty comparison slots
    if (data == null) {
        Box(
            modifier = modifier.fillMaxSize().background(ThemeColors.TextDarkGray),
            contentAlignment = Alignment.Center
        ) {
            Text("Select", color = V0Surface, fontFamily = AppFont)
        }
        return
    }

    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .clipToBounds()
            .background(Color.Transparent)

            // 2. DOUBLE-TAP GESTURE (Smooth Animation)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        coroutineScope.launch {
                            if (scale.value > 1f) {
                                launch { scale.animateTo(1f, tween(300)) }
                                launch { offsetX.animateTo(0f, tween(300)) }
                                launch { offsetY.animateTo(0f, tween(300)) }
                            } else {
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

                        if (zoomChange != 1f || panChange != androidx.compose.ui.geometry.Offset.Zero) {
                            val targetScale = (scale.value * zoomChange).coerceIn(1f, 4f)
                            coroutineScope.launch { scale.snapTo(targetScale) }

                            if (targetScale > 1f) {
                                // INBODY LOGIC: Math boundaries to stop image flying off-screen
                                val maxX = (size.width * (targetScale - 1)) / 2f
                                val maxY = (size.height * (targetScale - 1)) / 2f

                                // panChange * targetScale keeps dragging natural when zoomed in deeply
                                val newX = (offsetX.value + panChange.x * targetScale).coerceIn(-maxX, maxX)
                                val newY = (offsetY.value + panChange.y * targetScale).coerceIn(-maxY, maxY)

                                coroutineScope.launch {
                                    offsetX.snapTo(newX)
                                    offsetY.snapTo(newY)
                                }

                                // CHAT LOGIC: Consume gesture ONLY when zoomed in to protect the Pager
                                event.changes.forEach { pointerInputChange ->
                                    if (pointerInputChange.positionChange() != androidx.compose.ui.geometry.Offset.Zero) {
                                        pointerInputChange.consume()
                                    }
                                }
                            } else {
                                // Reset perfectly to center when zoomed fully out
                                coroutineScope.launch {
                                    offsetX.snapTo(0f)
                                    offsetY.snapTo(0f)
                                }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
    ) {
        // Safely parse local file paths vs web URLs seamlessly
        val imageModel = if (data is String && !data.startsWith("http") && !data.startsWith("content://")) java.io.File(data) else data

        AsyncImage(
            model = imageModel,
            contentDescription = "Zoomed Media",
            contentScale = contentScale,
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