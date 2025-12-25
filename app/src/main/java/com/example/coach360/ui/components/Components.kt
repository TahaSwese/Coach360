package com.example.coach360.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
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
import coil.compose.AsyncImage
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import com.example.coach360.data.body.Exercise
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import coil.decode.GifDecoder
import coil.ImageLoader
import android.os.Build
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder


// ==========================
// SECTION 1: FONTS & COLORS
// ==========================

val Poppins = FontFamily(Font(R.font.poppins_regular, FontWeight.Normal), Font(R.font.poppins_bold, FontWeight.Bold))
val Quicksand = FontFamily(Font(R.font.quicksand_bold, FontWeight.Bold), Font(R.font.quicksand_semibold, FontWeight.SemiBold))
val NotoSansArabic = FontFamily(Font(R.font.notosansarabic_regular, FontWeight.Normal), Font(R.font.notosansarabic_bold, FontWeight.Bold),
    Font(R.font.notosansarabic_semibold, FontWeight.SemiBold))
val BluePrimary = Color(0xFF1976D2)
val RedPrimary = Color(0xFFAD1457)
val LightGrayBg = Color(0xFFF2F6F7) // Approximating modern_gray_background
val TextDark = Color(0xFF040000)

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
// SECTION 4: CARDS & (RADIOS)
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
    @DrawableRes iconRes: Int,
    color: Color, // This is for the icon's colored circle
    backgroundColor: Color, // This is for the card's background
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(85.dp), // Set a fixed height for consistency
        shape = RoundedCornerShape(30.dp),
        color = backgroundColor, // Use the new soft background color
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Text on the left
            Text(
                text = title,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.5.sp,
                fontSize = 21.sp,
                color = Color.Black.copy(alpha = 0.8f)
            )

            // Icon in a circle on the right
            Box(
                modifier = Modifier
                    .size(56.dp) //  size for the circle
                    .background(color, CircleShape), // Use the strong color here
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = title,
                    modifier = Modifier.size(32.dp) // icon size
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
    onToggleFavorite: () -> Unit
) {
    val context = LocalContext.current

    // Remember ImageLoader to avoid lag when scrolling GIFs
    val imageLoader = remember {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color.Black.copy(alpha = 0.1f),
                spotColor = Color.Black.copy(alpha = 0.1f)
            )
    ) {
        Column {
            // --- SECTION 1: MEDIA (GIF/IMAGE) ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(Color(0xFFF3F4F6)) // Placeholder grey
            ) {
                if (exercise.imageRes != null) {

                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(exercise.imageRes)
                            .crossfade(false)
                            .listener(
                                onError = { _, result ->
                                    // Check your Logcat for the tag "COIL_ERROR"
                                    android.util.Log.e("COIL_ERROR", "Failed to load: ${result.throwable.message}")
                                    result.throwable.printStackTrace()
                                },
                                onSuccess = { _, _ ->
                                    android.util.Log.d("COIL_SUCCESS", "GIF loaded successfully")
                                }
                            )
                            .build(),
                        imageLoader = imageLoader,
                        contentDescription = exercise.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Fallback Placeholder if no image provided
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            shadowElevation = 2.dp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Icon(
                                Icons.Default.Movie,
                                contentDescription = null,
                                tint = Color(0xFF1976D2),
                                modifier = Modifier.padding(12.dp).size(24.dp)
                            )
                        }
                        Text(
                            "No Animation Preview",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontFamily = Poppins
                        )
                    }
                }

                // --- HEART FAVORITE BUTTON ---
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(Color.White.copy(alpha = 0.85f), CircleShape)
                        .size(40.dp) // Generous touch target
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                // Title (English - Left Aligned)
                Text(
                    text = exercise.name.uppercase(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = Poppins,
                    color = Color(0xFF1976D2), // Brand Blue
                    letterSpacing = 1.sp
                )

                HorizontalDivider(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .width(40.dp),
                    thickness = 3.dp,
                    color = Color(0xFFE0E0E0)
                )

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = exercise.description,
                        fontSize = 15.sp,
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
fun BottomNavIcon(iconRes: Int, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(38.dp),
        )
    }
}

// ==========================
// SECTION 5: Animation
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