package com.example.coach360.ui.components

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.decode.VideoFrameDecoder
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import com.example.coach360.data.body.Exercise
import com.example.coach360.language.appstrings
import com.example.coach360.data.body.WorkoutSession
import com.example.coach360.theme.ThemeColors
import com.example.coach360.ui.body.MuscleDetailActivity
import io.github.sceneview.math.Position
import io.github.sceneview.node.Node
import java.io.File
import kotlin.collections.forEach

// ==========================
// SECTION: BODY & AI WORKOUT
// ==========================
@Composable
fun ExerciseCard(
    exercise: Exercise,
    isFavorite: Boolean,
    isPlaying: Boolean,
    onToggleFavorite: () -> Unit,
    onPlayToggle: () -> Unit
) {
    val context = LocalContext.current
    // 1. Prepare ImageLoader
    val imageLoader = remember {
        coil.ImageLoader.Builder(context)
            .components {
                add(VideoFrameDecoder.Factory())
            }
            .build()
    }
    // 2. Prepare File from Raw
    var videoFile by remember { mutableStateOf<File?>(null) }

    if (exercise.imageRes != null) {
        LaunchedEffect(exercise.imageRes) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                // Ensure you have the 'getFileFromRaw' function defined in this file!
                videoFile = getFileFromRaw(context, exercise.imageRes)
            }
        }
    }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ThemeColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(20.dp), ambientColor = ThemeColors.TextPrimary.copy(alpha = 0.1f))
    ) {
        Column {
            // --- 1: MEDIA AREA ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(Color(0xFFE0E0E0))
            ) {
                // A. PLAYING STATE: Heavy Video Player
                if (isPlaying && exercise.imageRes != null) {
                    SilentVideoPlayer(
                        videoRes = exercise.imageRes,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                // B. PAUSED STATE: Lightweight Thumbnail (from File)
                else if (exercise.imageRes != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { onPlayToggle() },
                        contentAlignment = Alignment.Center
                    ) {
                        // Only show image if file extraction is done
                        if (videoFile != null) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(videoFile) // Uses Physical File (Fixes -22 Error)
                                    .videoFrameMillis(1)
                                    .crossfade(true)
                                    .decoderFactory(VideoFrameDecoder.Factory())
                                    .build(),
                                imageLoader = imageLoader,
                                contentDescription = "Thumbnail",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                onError = {
                                    println("Thumbnail Error: ${it.result.throwable.message}")
                                }
                            )
                        } else {
                            // Loading state while file copies (milliseconds)
                            Box(modifier = Modifier
                                .fillMaxSize()
                                .background(Color.LightGray))
                        }

                        // Overlay & Play Icon
                        Box(modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f)))
                        Surface(
                            shape = CircleShape,
                            color = ThemeColors.Surface.copy(alpha = 0.85f),
                            shadowElevation = 4.dp,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = Color(0xFF1976D2),
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxSize()
                            )
                        }
                    }
                }
                // C. FALLBACK: No Video
                else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(appstrings.bodyNoPreview, color = ThemeColors.TextSecondary, fontSize = 12.sp)
                    }
                }
                // D. FAVORITE BUTTON (Top Right)
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(ThemeColors.Surface.copy(alpha = 0.85f), CircleShape)
                        .size(40.dp)
                        .shadow(2.dp, CircleShape)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) Color.Red else ThemeColors.TextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            // --- 2: TEXT CONTENT ---
            Column(modifier = Modifier.padding(20.dp)) {
                // Title Row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = exercise.name.uppercase(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AppFont,
                        color = Color(0xFF2E8CCB),
                        letterSpacing = 1.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
                HorizontalDivider(modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(80.dp), thickness = 3.dp, color = Color(0xFFE0E0E0))

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = exercise.description,
                        fontSize = 14.sp,
                        color = V0TextDark,
                        fontFamily = Tajawal,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start,
                        lineHeight = 26.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
@Composable
fun PaginationBar(
    currentPage: Int,
    totalPages: Int,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    val progress by animateFloatAsState(
        targetValue = (currentPage + 1) / totalPages.toFloat(),
        label = "PageProgress"
    )
    Surface(
        color = ThemeColors.Surface,
        shadowElevation = 16.dp,
        tonalElevation = 4.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = Color(0xFF1976D2),
                trackColor = Color(0xFFE0E0E0),
                strokeCap = StrokeCap.Round
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (currentPage > 0) {
                    OutlinedButton(
                        onClick = onPrevious,
                        border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = ThemeColors.TextPrimary
                        ),
                        shape = CircleShape,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Prev",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(appstrings.bodyPrev, fontFamily = AppFont, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Spacer(modifier = Modifier.width(80.dp))
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(V0Surface)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${currentPage + 1}",
                            fontFamily = AppFont,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1976D2),
                            fontSize = 18.sp
                        )
                        Text(
                            text = " / $totalPages",
                            fontFamily = AppFont,
                            fontWeight = FontWeight.Medium,
                            color = ThemeColors.TextSecondary,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(bottom = 1.dp)
                        )
                    }
                }
                Button(
                    onClick = onNext,
                    enabled = currentPage < totalPages - 1,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1976D2),
                        disabledContainerColor = Color(0xFFE0E0E0)
                    ),
                    shape = CircleShape,
                    modifier = Modifier.height(48.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text(appstrings.bodyNext, fontFamily = AppFont, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
fun setNodeColor(node: Node, defaultColor: Boolean) {
    try {
        val rcm      = node.engine.renderableManager
        val instance = rcm.getInstance(node.entity)
        if (instance == 0) return

        val r: Float
        val g: Float
        val b: Float
        if (defaultColor) {
            // Your exact Blender material surface base color
            r = 0.906f
            g = 0.798f
            b = 0.645f
        } else {
            // Muscle highlight color
            r = 0.94f; g = 0.33f; b = 0.31f
        }

        val count = rcm.getPrimitiveCount(instance)
        for (i in 0 until count) {
            val mat = rcm.getMaterialInstanceAt(instance, i)
            mat.setParameter(
                "baseColorFactor",
                com.google.android.filament.Colors.RgbaType.SRGB,
                r, g, b, 1.0f
            )
        }
    } catch (e: Exception) {
        Log.e("Body3DDebug", "setNodeColor failed: ${e.message}")
    }
}
fun openMuscleDetails(context: Context, muscleId: String) {
    val intent = Intent(context, MuscleDetailActivity::class.java)
    intent.putExtra("MUSCLE_ID", muscleId)
    context.startActivity(intent)
}
fun getMuscleCenter(node: Node): Position {
    try {
        val rcm = node.engine.renderableManager
        val instance = rcm.getInstance(node.entity)
        if (instance != 0) {
            // Pass null as the out parameter to let Filament allocate the Box automatically
            val aabb = rcm.getAxisAlignedBoundingBox(instance, null)
            val center = aabb.center

            // Uses SceneView's native 'getWorldPosition' helper to transform the center
            return node.getWorldPosition(Position(center[0], center[1], center[2]))
        }
    } catch (e: Exception) {
        Log.e("Body3DDebug", "Failed to calculate bounding box center: ${e.message}")
    }
    return node.worldPosition
}
@Composable
fun WorkoutTableUi(
    workoutSessions: List<WorkoutSession>,
    graphicsLayer: GraphicsLayer,
    modifier: Modifier = Modifier
) {
    // 1. SMART TABLE COLORS
    val isDark = ThemeColors.isDark
    val borderColor = if (isDark) Color(0xFF334155) else Color(0xFFB4C6E7) // Darker grid lines in dark mode
    val headerBg = if (isDark) Color(0xFF1E40AF) else Color(0xFF5A9BD5)    // Deeper blue header in dark mode

    // Fixed widths for columns to prevent collapsing inside horizontal scroll
    val colWidth = 115.dp
    val daysWidth = 85.dp
    val targetWidth = 100.dp
    val spacing = 1.dp

    // Dynamically calculate the max exercises the AI actually generated (defaults to 6)
    val maxExercises = workoutSessions.maxOfOrNull { it.exercises.size }?.coerceAtLeast(1) ?: 6
    // Calculate total width of the "Exercises" merged header dynamically
    val exercisesHeaderWidth = (colWidth * maxExercises) + (spacing * (maxExercises - 1))

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .horizontalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .drawWithContent {
                        graphicsLayer.record { this@drawWithContent.drawContent() }
                        drawLayer(graphicsLayer)
                    }
                    .background(borderColor)
                    .border(1.dp, borderColor),
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                // ── HEADER ROW
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing)
                ) {
                    Box(
                        modifier = Modifier
                            .width(exercisesHeaderWidth)
                            .background(headerBg)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // FIX: Text inside the Blue header MUST always be White!
                        Text(appstrings.bodyTableExercises, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center)
                    }
                    Box(
                        modifier = Modifier
                            .width(daysWidth)
                            .background(headerBg)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // FIX: Text inside the Blue header MUST always be White!
                        Text(appstrings.bodyTableDays, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center)
                    }
                    Box(
                        modifier = Modifier
                            .width(targetWidth)
                            .background(headerBg)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // FIX: Text inside the Blue header MUST always be White!
                        Text(appstrings.bodyTableTarget, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center)
                    }
                }

                // ── EXERCISE SESSIONS ────────────────────────────────────────────────
                workoutSessions.forEach { session ->
                    SessionRowGroup(
                        session = session,
                        colWidth = colWidth,
                        daysWidth = daysWidth,
                        targetWidth = targetWidth,
                        spacing = spacing,
                        maxExercises = maxExercises
                    )
                }
            }
        }
    }
}

@Composable
private fun SessionRowGroup(
    session: WorkoutSession,
    colWidth: androidx.compose.ui.unit.Dp,
    daysWidth: androidx.compose.ui.unit.Dp,
    targetWidth: androidx.compose.ui.unit.Dp,
    spacing: androidx.compose.ui.unit.Dp,
    maxExercises: Int
) {
    // 2. SMART ROW COLORS
    val isDark = ThemeColors.isDark
    val row1Bg = if (isDark) Color(0xFF1E293B) else Color(0xFFE9EEF4) // Slate Blue in dark mode
    val rowWhite = ThemeColors.Surface // Dark Charcoal in dark mode, White in light mode

    // Dynamically handle padding up to whatever the user requested
    val safeExercises = session.exercises.take(maxExercises)
    val paddedExercises = List(maxExercises) { idx -> safeExercises.getOrNull(idx) }

    Row(
        modifier = Modifier.height(IntrinsicSize.Min), // Allows the Target box to stretch
        horizontalArrangement = Arrangement.spacedBy(spacing)
    ) {
        // ── LEFT SECTION (Exercises + Days) ──────────────────────────────────
        Column(
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            // TOP ROW: Exercise Names & Day Name
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                // Exercises (Dynamic down to 1)
                for (i in (maxExercises - 1) downTo 0) {
                    val exercise = paddedExercises[i]
                    Box(
                        modifier = Modifier
                            .width(colWidth)
                            .fillMaxHeight()
                            .background(row1Bg)
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Smart detection: If it's Arabic, put the number on the right side!
                        val displayText = if (exercise != null) {
                            val isArabic = exercise.name.any { it.code in 0x0600..0x06FF }
                            if (isArabic) "${exercise.name} .${i + 1}" else "${i + 1}. ${exercise.name}"
                        } else "-"

                        Text(
                            text = displayText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp,
                            color = ThemeColors.TextPrimary // Smart Black/White
                        )
                    }
                }
                // Day Label
                Box(
                    modifier = Modifier
                        .width(daysWidth)
                        .fillMaxHeight()
                        .background(row1Bg)
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = session.day.split(":", ",", "،", "-").let { parts ->
                            if (parts.size >= 2) "${parts.first().trim()}:\n${parts.last().trim()}"
                            else session.day.trim()
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = ThemeColors.TextPrimary // Smart Black/White
                    )
                }
            }

            // BOTTOM ROW: Sets & "Sets" Label
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                // Exercise Sets (Now perfectly dynamic!)
                for (i in (maxExercises - 1) downTo 0) {
                    val exercise = paddedExercises[i]
                    Box(
                        modifier = Modifier
                            .width(colWidth)
                            .fillMaxHeight()
                            .background(rowWhite)
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (exercise != null) "${exercise.sets}x${exercise.reps}" else "-",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = ThemeColors.TextPrimary // Smart Black/White
                        )
                    }
                }
                // "Sets" Label
                Box(
                    modifier = Modifier
                        .width(daysWidth)
                        .fillMaxHeight()
                        .background(rowWhite)
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = appstrings.bodyTableSets,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        textAlign = TextAlign.Center,
                        color = ThemeColors.TextPrimary // Smart Black/White
                    )
                }
            }
        }

        // ── RIGHT SECTION (Merged Target Cell) ──────────────────────────────
        Box(
            modifier = Modifier
                .width(targetWidth)
                .fillMaxHeight() // Stretches across both the Top & Bottom row heights!
                .background(row1Bg)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = session.muscleGroup.replace(", ", "\n").replace(",", "\n"),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = ThemeColors.TextPrimary // Smart Black/White
            )
        }
    }
}