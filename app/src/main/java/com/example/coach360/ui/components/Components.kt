package com.example.coach360.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Chat
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coach360.R
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.LayoutDirection
import com.example.coach360.data.body.Exercise
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.compose.material.icons.filled.PlayArrow
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.FrameLayout
import androidx.compose.ui.layout.ContentScale
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import coil.decode.VideoFrameDecoder
import coil.request.videoFrameMillis
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.annotation.OptIn
import androidx.core.net.toUri
import android.content.Context
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File
import java.io.FileOutputStream
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.rememberAsyncImagePainter


// ==========================
// SECTION 1: FONTS & COLORS & ENUM
// ==========================

val Poppins = FontFamily(Font(R.font.poppins_regular, FontWeight.Normal), Font(R.font.poppins_bold, FontWeight.Bold))
val Quicksand = FontFamily(Font(R.font.quicksand_bold, FontWeight.Bold), Font(R.font.quicksand_semibold, FontWeight.SemiBold))
val NotoSansArabic = FontFamily(Font(R.font.notosansarabic_regular, FontWeight.Normal), Font(R.font.notosansarabic_bold, FontWeight.Bold),
    Font(R.font.notosansarabic_semibold, FontWeight.SemiBold))
val BluePrimary = Color(0xFF1976D2)
val RedPrimary = Color(0xFFAD1457)
val LightGrayBg = Color(0xFFF2F6F7)
val TextDark = Color(0xFF040000)

enum class BottomNavScreen {
    HOME,
    REPORTS,
    CHEF,
    COACHES,
    ABOUT
}


// ==========================
// SECTION 2: BUTTONS
// ==========================

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = isEnabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = BluePrimary,
            contentColor = Color.White,
            disabledContainerColor = Color.Gray
        ),
        shape = RoundedCornerShape(12.dp), // Adjust rounding to match xml
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Text(
            text = text,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = TextDark
        ),
        border = BorderStroke(0.dp, Color.Transparent),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Text(
            text = text,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}


// ==========================
// SECTION 3: TEXT FIELDS
// ==========================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StandardTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = TextStyle(
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        ),
        placeholder = { Text(text = label, color = Color.Gray) },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = LightGrayBg,
            unfocusedContainerColor = LightGrayBg,
            disabledContainerColor = LightGrayBg,
            focusedIndicatorColor = BluePrimary,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )
}
@Composable
fun SelectorField(
    modifier: Modifier = Modifier,
    text: String,
    label: String = "Select...",
    onClick: () -> Unit,
    textAlign: TextAlign = TextAlign.Start
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(LightGrayBg)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = if (text.isEmpty() || text == label) label else text,
            style = TextStyle(
                fontFamily = Poppins,
                fontSize = 16.sp,
                color = if (text.isEmpty() || text == label) Color.Gray else TextDark,
                textAlign = textAlign,
                fontWeight = if (text.isEmpty() || text == label) FontWeight.Normal else FontWeight.Bold
            )
        )
    }
}


// ==========================
// SECTION 4: CARDS & (RADIOS) & SHAPES
// ==========================

@Composable
fun SelectionCard(
    title: String,
    icon: Painter,
    isSelected: Boolean,
    onSelect: () -> Unit,
    colorOverride: Color? = null // For specific text colors
) {
    val borderColor = if (isSelected) BluePrimary else Color.Transparent

    Surface(
        color = LightGrayBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onSelect() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(38.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = title,
                    fontFamily = Quicksand,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = colorOverride ?: TextDark
                )
            }
            RadioButton(
                selected = isSelected,
                onClick = null, // Logic handled by parent card click
                colors = RadioButtonDefaults.colors(selectedColor = BluePrimary)
            )
        }
    }
}
@Composable
fun ActionCard(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    @DrawableRes backgroundRes: Int,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. BACKGROUND IMAGE
            Image(
                painter = painterResource(id = backgroundRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // 2. GRADIENT OVERLAY (Darker at bottom for text)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.1f),
                                Color.Black.copy(alpha = 0.6f),
                                Color.Black.copy(alpha = 0.9f)
                            ),
                            startY = 100f
                        )
                    )
            )

            // 3. ICON CONTAINER (Solid White to make the color pop)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.95f)), // <--- Almost solid white
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = iconColor, // <--- 4. Apply the vibrant color here
                    modifier = Modifier.size(28.dp) // Slightly bigger icon
                )
            }

            // 4. TEXT CONTENT
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
            ) {
                Text(
                    text = title.uppercase(),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
                Text(
                    text = subtitle,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun ActionTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp, modifier = modifier.height(80.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.1f))) {
                Icon(icon, null, tint = color)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, fontFamily = Poppins, fontWeight = FontWeight.SemiBold)
        }
    }
}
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
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(20.dp), ambientColor = Color.Black.copy(alpha = 0.1f))
    ) {
        Column {
            // --- SECTION 1: MEDIA AREA ---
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
                            color = Color.White.copy(alpha = 0.85f),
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
                        Text("No Preview", color = Color.Gray, fontSize = 12.sp)
                    }
                }
                // D. FAVORITE BUTTON (Top Right)
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(Color.White.copy(alpha = 0.85f), CircleShape)
                        .size(40.dp)
                        .shadow(2.dp, CircleShape)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) Color.Red else Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            // --- SECTION 2: TEXT CONTENT ---
            Column(modifier = Modifier.padding(20.dp)) {
                // Title Row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = exercise.name.uppercase(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = Poppins,
                        color = Color(0xFF1976D2),
                        letterSpacing = 1.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
                HorizontalDivider(modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(40.dp), thickness = 3.dp, color = Color(0xFFE0E0E0))

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = exercise.description,
                        fontSize = 14.sp,
                        color = Color(0xFF455A64),
                        fontFamily = NotoSansArabic,
                        fontWeight = FontWeight.SemiBold,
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
fun DashboardTopBar(
    username: String,
    profileImageUri: String?,
    @DrawableRes userIconRes: Int,
    onSettingsClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp),
        color = Color.White,
        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // --- Profile Image ---
            Box(
                modifier = Modifier
                    .size(55.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFF0F0F0), RoundedCornerShape(12.dp))
                    .background(Color(0xFFF8FAFC)),
                contentAlignment = Alignment.Center
            ) {
                if (!profileImageUri.isNullOrEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(File(profileImageUri)),
                        contentDescription = "Profile",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = userIconRes),
                        contentDescription = "Profile",
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(18.dp))

            // --- Username ---
            val isArabic = username.any { it in '\u0600'..'\u06FF' }
            Column(
                modifier = Modifier.weight(1f),
                // Force both texts to start at the top of the column
                verticalArrangement = Arrangement.Top
            ) {
                Text(
                    text = "Welcome",
                    fontSize = 12.sp,
                    fontFamily = Poppins,
                    color = Color.Black,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = username.ifEmpty { "User" },
                    fontFamily = if (isArabic) NotoSansArabic else Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp, // Slightly smaller text for better fit
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 20.sp,
                    modifier = Modifier
                        // 2. This is the magic fix:
                        // If it's Arabic, we pull the text UP by 4dp to close the gap.
                        .offset(y = if (isArabic) (-4).dp else 0.dp),
                    style = LocalTextStyle.current.copy(
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
                )
            }

            // --- Settings Icon ---
            Surface(
                onClick = onSettingsClick,
                shape = CircleShape,
                color = Color(0xFFF5F7FA), // Light background to make the button distinct
                modifier = Modifier.size(44.dp) // Matches the scale of the profile pic
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_settings),
                        contentDescription = "Settings",
                        modifier = Modifier.size(40.dp), // Industry standard icon size
                        alpha = 0.8f
                    )
                }
            }
        }
    }
}

@Composable
fun BottomNavIcon(
    @DrawableRes iconRes: Int,
    label: String,
    isSelected: Boolean
) {
    // 1. Colors
    val activeColor = Color(0xFFFF5722)
    val inactiveColor = Color.Gray

    val circleBackgroundColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isSelected) activeColor.copy(alpha = 0.15f) else Color.Transparent,
        label = "circleBg"
    )

    val contentColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isSelected) activeColor else inactiveColor,
        label = "contentColor"
    )
    
    val indicatorWidth by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (isSelected) 32.dp else 0.dp,
        label = "indicator"
    )

    Column(
        modifier = Modifier.wrapContentHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .width(indicatorWidth)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(activeColor)
        )

        Spacer(modifier = Modifier.height(6.dp))

        // 3. ICON
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .height(32.dp)
                .width(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(circleBackgroundColor)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontFamily = Poppins,
            fontSize = 11.sp,
            lineHeight = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            letterSpacing = 0.sp,
            textAlign = TextAlign.Center,
            style = LocalTextStyle.current.copy(
                platformStyle = PlatformTextStyle(
                    includeFontPadding = false
                )
            )
        )
    }
}

@Composable
fun CoachBottomBar(
    currentScreen: BottomNavScreen,
    onHomeClick: () -> Unit,
    onReportsClick: () -> Unit,
    onChefClick: () -> Unit,
    onCoachesClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = Color.White,
        shadowElevation = 24.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // HOME
                Box(modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = onHomeClick
                    ), contentAlignment = Alignment.Center) {
                    BottomNavIcon(R.drawable.ic_home, "Home", currentScreen == BottomNavScreen.HOME)
                }

                // REPORTS
                Box(modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = onReportsClick
                    ), contentAlignment = Alignment.Center) {
                    BottomNavIcon(R.drawable.ic_reports, "Reports", currentScreen == BottomNavScreen.REPORTS)
                }

                // CHEF
                Box(modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = onChefClick
                    ), contentAlignment = Alignment.Center) {
                    BottomNavIcon(R.drawable.ic_chef, "AI Chef", currentScreen == BottomNavScreen.CHEF)
                }

                // COACHES
                Box(modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = onCoachesClick
                    ), contentAlignment = Alignment.Center) {
                    BottomNavIcon(R.drawable.ic_coaches, "Coaches", currentScreen == BottomNavScreen.COACHES) // Using home icon temporarily until we have a real icon
                }

                // ABOUT
                Box(modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = onAboutClick
                    ), contentAlignment = Alignment.Center) {
                    BottomNavIcon(R.drawable.ic_about, "About", currentScreen == BottomNavScreen.ABOUT)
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
        color = Color.White,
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
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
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
                            contentColor = Color.Black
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
                        Text("Prev", fontFamily = Poppins, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    Spacer(modifier = Modifier.width(80.dp))
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF5F7FA))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${currentPage + 1}",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1976D2),
                            fontSize = 16.sp
                        )
                        Text(
                            text = " / $totalPages",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray,
                            fontSize = 14.sp,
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
                    Text("Next", fontFamily = Poppins, fontWeight = FontWeight.SemiBold)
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
@Composable
fun NavigationOptionCard(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Colored Icon Box
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(accentColor.copy(alpha = 0.15f))
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.width(20.dp))

            // Text Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = Color.Black
                )
                Text(
                    text = subtitle,
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    lineHeight = 16.sp
                )
            }

            // Arrow Icon
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.Black
            )
        }
    }
}


// ==========================
// SECTION 5: Animation & Players
// ==========================

@Composable
fun StaggeredEnterAnimation(
    visible: Boolean,
    index: Int,
    content: @Composable () -> Unit
) {
    androidx.compose.animation.AnimatedVisibility(
        visible = visible,
        enter = androidx.compose.animation.fadeIn(
            animationSpec = androidx.compose.animation.core.tween(800, delayMillis = index * 100)
        ) + androidx.compose.animation.slideInVertically(
            initialOffsetY = { -100 },
            animationSpec = androidx.compose.animation.core.tween(800, delayMillis = index * 100)
        )
    ) {
        content()
    }
}

@OptIn(UnstableApi::class)
@Composable
fun SilentVideoPlayer(
    @RawRes videoRes: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            // 1. LIGHTWEIGHT SETTINGS:
            val uri = "android.resource://${context.packageName}/$videoRes".toUri()
            setMediaItem(MediaItem.fromUri(uri))

            // 2. VIDEO-ONLY OPTIMIZATION:
            // This tells the player: "Don't even try to load audio tracks."
            // This saves CPU power compared to just setting volume = 0.
            trackSelectionParameters = trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
                .build()

            // 3. Looping Logic
            repeatMode = Player.REPEAT_MODE_ONE
            playWhenReady = true
            prepare()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            // Using a raw AspectRatioFrameLayout is lighter than full PlayerView
            // if we don't need UI controls, but PlayerView is safer for layouts.
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = false // No buttons/UI logic

                // ZOOM to fill the box (Crop the edges if aspect ratio doesn't match)
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM

                // Optimization: SurfaceView is more battery efficient than TextureView
                layoutParams = FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT)
            }
        },
        modifier = modifier
    )
}

fun getFileFromRaw(context: Context, resId: Int): File {
    val file = File(context.cacheDir, "temp_video_$resId.mp4")

    // Only copy if it doesn't exist yet (Performance optimization)
    if (!file.exists()) {
        try {
            val inputStream = context.resources.openRawResource(resId)
            val outputStream = FileOutputStream(file)
            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    return file
}


// End of file

// --- COACH MODELS & DUMMY DATA ---
data class Coach(
    val id: String,
    val name: String,
    val specialty: String,
    val rating: Double,
    val lastMessage: String,
    val lastMessageTime: String,
    val unreadCount: Int,
    val isOnline: Boolean,
    val experience: String,
    val about: String,
    val email: String,
    val phone: String
)

data class ChatMessage(
    val id: String,
    val text: String,
    val time: String,
    val isFromUser: Boolean
)

val sampleCoaches = listOf(
    Coach("1", "Sarah Mitchell", "Strength & Conditioning", 4.9, "Great progress on your deadlift form!", "2 min ago", 2, true, "8 years", "Certified personal trainer specializing in strength training and muscle building. I help clients achieve their fitness goals through personalized workout plans.", "sarah.mitchell@fitcoach.com", "+1 (555) 123-4567"),
    Coach("2", "Mike Peters", "Nutritionist", 4.8, "I've updated your meal plan for next week.", "1h ago", 0, false, "5 years", "Expert in sports nutrition and dietary planning.", "mike.peters@fitcoach.com", "+1 (555) 987-6543"),
    Coach("3", "Emily Chen", "Yoga & Mobility", 5.0, "Are we still on for tomorrow at 8 AM?", "2h ago", 0, true, "10 years", "Dedicated to improving flexibility, mobility, and mindfulness.", "emily.chen@fitcoach.com", "+1 (555) 555-0199"),
    Coach("4", "David Wilson", "Marathon Prep", 4.7, "Your pace looked solid on that last run.", "Yesterday", 0, true, "12 years", "Former competitive runner helping athletes prepare for endurance events.", "david.wilson@fitcoach.com", "+1 (555) 321-7654")
)

val sampleMessages = listOf(
    ChatMessage("1", "Hi! How did your workout go yesterday?", "10:30 AM", false),
    ChatMessage("2", "It was tough but I managed to complete all sets!", "10:32 AM", true),
    ChatMessage("3", "That's fantastic! Your dedication is really paying off.", "10:35 AM", false),
    ChatMessage("4", "Great progress on your deadlift form!", "10:36 AM", false)
)

// --- COLORS FOR COACH SCREENS ---
val V0Emerald = Color(0xFF10B981)
val V0Surface = Color.White
val V0Background = Color(0xFFF8FAFC)
val V0TextDark = Color(0xFF0F172A)
val V0TextGray = Color(0xFF64748B)


// --- COACH CARD UI ---
@Composable
fun CoachCard(coach: Coach, onClick: () -> Unit = {}) {
    Surface(
        color = V0Surface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE2E8F0)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(coach.name.first().toString(), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = V0TextGray)
                }

                if (coach.isOnline) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(V0Emerald)
                            .border(2.dp, V0Surface, CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info Column
            Column(modifier = Modifier.weight(1f)) {
                // Name and Badge Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(coach.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = V0TextDark)
                    Text(coach.lastMessageTime, fontSize = 12.sp, color = V0TextGray)
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Last Message & Unread Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = coach.lastMessage,
                        fontSize = 14.sp,
                        color = V0TextGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (coach.unreadCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(V0Emerald),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(coach.unreadCount.toString(), color = V0Surface, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}


// --- ADD NEW PRIVATE COACH DIALOG ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCoachDialog(
    onDismissRequest: () -> Unit,
    onAddCoach: () -> Unit
) {
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismissRequest,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.9f),
            shape = RoundedCornerShape(16.dp),
            color = V0Background,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Map
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(24.dp)) // to help center
                    Text(
                        text = "Add New Private Coach",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = V0TextDark,
                        modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    IconButton(onClick = onDismissRequest) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = V0TextGray)
                    }
                }
                
                Text(
                    text = "Enter your coach's information to add them to your network.",
                    fontSize = 14.sp,
                    color = V0TextGray,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Full Name
                Text("Full Name", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = V0TextDark)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    placeholder = { Text("Enter coach's name", color = V0TextGray) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = V0Surface,
                        unfocusedContainerColor = V0Surface,
                        focusedBorderColor = V0Emerald,
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Email and Phone Row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Email", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = V0TextDark)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = "",
                            onValueChange = {},
                            placeholder = { Text("coach@email.com", color = V0TextGray) },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = V0Surface,
                                unfocusedContainerColor = V0Surface,
                                focusedBorderColor = V0Emerald,
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            )
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Phone", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = V0TextDark)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = "",
                            onValueChange = {},
                            placeholder = { Text("+1 (555) 000-0000", color = V0TextGray) },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = V0Surface,
                                unfocusedContainerColor = V0Surface,
                                focusedBorderColor = V0Emerald,
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Specialty and Experience Row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Specialty", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = V0TextDark)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = "",
                            onValueChange = {},
                            placeholder = { Text("Select specialty", color = V0TextGray) },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Dropdown", tint = V0TextGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = V0Surface,
                                unfocusedContainerColor = V0Surface,
                                focusedBorderColor = V0Emerald,
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            )
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Experience", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = V0TextDark)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = "",
                            onValueChange = {},
                            placeholder = { Text("Years", color = V0TextGray) },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Dropdown", tint = V0TextGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = V0Surface,
                                unfocusedContainerColor = V0Surface,
                                focusedBorderColor = V0Emerald,
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bio
                Text("Bio (Optional)", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = V0TextDark)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    placeholder = { Text("Brief description about the coach...", color = V0TextGray) },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = V0Surface,
                        unfocusedContainerColor = V0Surface,
                        focusedBorderColor = V0Emerald,
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    )
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Buttons
                Button(
                    onClick = onAddCoach,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = V0Emerald)
                ) {
                    Text("Add Coach", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0Surface)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onDismissRequest,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = V0Background),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Text("Cancel", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = V0TextDark)
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}