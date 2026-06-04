package com.example.coach360.ui.components

import androidx.annotation.RawRes
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.coach360.R
import androidx.compose.runtime.remember
import androidx.compose.animation.slideInVertically
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.FrameLayout
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.core.net.toUri
import android.content.Context
import androidx.compose.runtime.LaunchedEffect
import java.io.File
import java.io.FileOutputStream
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.layout.ContentScale
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.NoOpCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

// ==========================
// FONTS & COLORS & BOTTOM SCREEN ENUM
// ==========================

val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_bold, FontWeight.Bold))
val Tajawal = FontFamily(
    Font(R.font.tajawal_regular, FontWeight.Normal),
    Font(R.font.tajawal_medium, FontWeight.Medium),
    Font(R.font.tajawal_bold, FontWeight.Bold),
    Font(R.font.tajawal_light, FontWeight.Light))
val V0Emerald = Color(0xFF10B981)
val V0Surface = Color.White
val V0Background = Color(0xFFF8FAFC)
val V0TextDark = Color(0xFF0F172A)
val V0TextGray = Color(0xFF64748B)
val BluePrimary = Color(0xFF1976D2)
val RedPrimary = Color(0xFFAD1457)
val LightGrayBg = Color(0xFFF2F6F7)
val TextDark = Color(0xFF040000)
enum class BottomNavScreen { HOME, REPORTS, CHEF, COACHES, ABOUT }

// ==========================
//         HELPERS
// ==========================

fun isArabic(text: String): Boolean {
    return text.any { it in '\u0600'..'\u06FF' }
}
fun String.isRtl(): Boolean {
    for (char in this) {
        val direction = Character.getDirectionality(char)
        if (direction == Character.DIRECTIONALITY_RIGHT_TO_LEFT ||
            direction == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC
        ) return true
        if (direction == Character.DIRECTIONALITY_LEFT_TO_RIGHT) return false
    }
    return false
}

// Checks if the device has an active internet connection - هاذي درتها للذكاء اصطناعي
fun isOnline(context: Context): Boolean {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
}
@androidx.annotation.OptIn(UnstableApi::class)
object VideoCache {
    private var instance: SimpleCache? = null
    fun getInstance(context: Context): SimpleCache {
        if (instance == null) {
            val databaseProvider = StandaloneDatabaseProvider(context)
            instance = SimpleCache(File(context.cacheDir, "video_cache"),
                NoOpCacheEvictor(), databaseProvider)
        }
        return instance!!
    }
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

// ==========================
//  Universal Dialogs For The App
// ==========================

@Composable
fun LanguageSelectionDialog(
    onDismiss: () -> Unit,
    onLanguageSelected: (String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Select Language",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = Poppins,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "اختر لغة التقرير",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = Tajawal,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(24.dp))

                // English Card
                Surface(
                    onClick = { onLanguageSelected("English") },
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFF8F9FA),
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    modifier = Modifier.fillMaxWidth().height(64.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Centered Text
                        Text(
                            text = "English",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            fontFamily = Poppins,
                            modifier = Modifier.align(Alignment.Center)
                        )
                        // Right-Aligned Flag (Uncropped)
                        Image(
                            painter = painterResource(id = R.drawable.ic_uk),
                            contentDescription = "English",
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 16.dp)
                                .size(32.dp)
                                .clip(RoundedCornerShape(4.dp)), // Soft corners, but not a circle
                            contentScale = ContentScale.Fit // Ensures the whole flag fits without being cut
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Arabic Card
                Surface(
                    onClick = { onLanguageSelected("Arabic") },
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFF8F9FA),
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    modifier = Modifier.fillMaxWidth().height(64.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Centered Text
                        Text(
                            text = "العربية",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            fontFamily = Tajawal,
                            modifier = Modifier.align(Alignment.Center)
                        )
                        // Right-Aligned Flag (Uncropped)
                        Image(
                            painter = painterResource(id = R.drawable.ic_ly),
                            contentDescription = "Arabic",
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 16.dp)
                                .size(32.dp)
                                .clip(RoundedCornerShape(4.dp)), // Soft corners, but not a circle
                            contentScale = ContentScale.Fit // Ensures the whole flag fits without being cut
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun SelectionDialog(
    title: String,
    options: List<String>,
    currentValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    // Find initial index so the wheel starts on the user's current choice
    val initialIndex = options.indexOf(currentValue).coerceAtLeast(0)

    var selectedValue by remember { mutableStateOf(options[initialIndex]) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)

    // Automatically snap to the nearest item when scrolling stops
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .collect { (index, offset) ->
                val itemSize = 60
                val centerIndex = index + if (offset > itemSize / 2) 1 else 0
                if (centerIndex in options.indices) {
                    selectedValue = options[centerIndex]
                }
            }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(28.dp), color = Color.White, tonalElevation = 8.dp) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.Black, fontFamily = Poppins)
                Spacer(modifier = Modifier.height(24.dp))

                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    // 1. Central Selector Highlight with Arrows
                    Row(
                        modifier = Modifier.fillMaxWidth().height(50.dp).background(Color(0xFFF0F4FF), RoundedCornerShape(12.dp)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(Icons.Default.ChevronRight, null, tint = BluePrimary, modifier = Modifier.size(32.dp))
                        Icon(Icons.Default.ChevronLeft, null, tint = BluePrimary, modifier = Modifier.size(32.dp))
                    }

                    // 2. The Scrolling List
                    LazyColumn(
                        state = listState,
                        flingBehavior = rememberSnapFlingBehavior(lazyListState = listState),
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        contentPadding = PaddingValues(vertical = 75.dp)
                    ) {
                        items(options) { item ->
                            val isSelected = item == selectedValue
                            Box(modifier = Modifier.height(50.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = item,
                                    // Font size is slightly smaller than numbers so long text fits perfectly!
                                    fontSize = if (isSelected) 22.sp else 16.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal,
                                    color = if (isSelected) BluePrimary else Color.Gray,
                                    fontFamily = Poppins
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { onConfirm(selectedValue) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                ) {
                    Text("Confirm", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
@Composable
fun NumberPickerDialog(
    title: String,
    isDecimal: Boolean = false,
    minValue: Double,
    maxValue: Double,
    currentValue: Double,
    suffix: String = "",
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    // Smart Math: If decimal, multiply by 10 to create 0.1 steps. If integer, step by 1.
    val multiplier = if (isDecimal) 10.0 else 1.0
    val start = (minValue * multiplier).toInt()
    val end = (maxValue * multiplier).toInt()
    val items = (start..end).map { it.toDouble() / multiplier }

    // Find the closest initial index
    val initialIndex = items.indexOfFirst { kotlin.math.abs(it - currentValue) < (if(isDecimal) 0.05 else 0.5) }.coerceAtLeast(0)

    var selectedValue by remember { mutableDoubleStateOf(items[initialIndex]) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)

    // Snap behavior
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .collect { (index, offset) ->
                val itemSize = 60
                val centerIndex = index + if (offset > itemSize / 2) 1 else 0
                if (centerIndex in items.indices) {
                    selectedValue = items[centerIndex]
                }
            }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(28.dp), color = Color.White, tonalElevation = 8.dp) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.Black, fontFamily = Poppins)
                Spacer(modifier = Modifier.height(24.dp))

                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    // Highlight Selector Row
                    Row(
                        modifier = Modifier.fillMaxWidth().height(50.dp).background(Color(0xFFF0F4FF), RoundedCornerShape(12.dp)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(Icons.Default.ChevronRight, null, tint = BluePrimary, modifier = Modifier.size(32.dp))
                        Icon(Icons.Default.ChevronLeft, null, tint = BluePrimary, modifier = Modifier.size(32.dp))
                    }

                    // The Scrolling List
                    LazyColumn(
                        state = listState,
                        flingBehavior = rememberSnapFlingBehavior(lazyListState = listState),
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        contentPadding = PaddingValues(vertical = 75.dp)
                    ) {
                        items(items) { item ->
                            val isSelected = kotlin.math.abs(item - selectedValue) < 0.05
                            val displayTxt = if (isDecimal) String.format(java.util.Locale.US, "%.1f", item) else "${item.toInt()}"

                            Box(modifier = Modifier.height(50.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$displayTxt $suffix".trim(),
                                    fontSize = if (isSelected) 30.sp else 20.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal,
                                    color = if (isSelected) BluePrimary else Color.Gray,
                                    fontFamily = Poppins
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { onConfirm(selectedValue) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                ) {
                    Text("Confirm", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun FeetInchesPickerDialog(
    feet: Int,
    inches: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    var selectedFeet by remember { mutableIntStateOf(feet) }
    var selectedInches by remember { mutableIntStateOf(inches) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(20.dp), color = Color.White) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Text(text = "Height (Imperial)", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextDark, fontFamily = Poppins)
                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // --- Feet Picker ---
                    Box(modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(), contentAlignment = Alignment.Center) {
                        val feetListState = rememberLazyListState(initialFirstVisibleItemIndex = maxOf(0, selectedFeet - 3))

                        LaunchedEffect(feetListState) {
                            snapshotFlow {
                                val layoutInfo = feetListState.layoutInfo
                                val center = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                                layoutInfo.visibleItemsInfo.minByOrNull {
                                    kotlin.math.abs((it.offset + it.size / 2) - center)
                                }?.index
                            }.collect { index ->
                                if (index != null) {
                                    val itemsList = (3..8).toList()
                                    if (index in itemsList.indices) {
                                        selectedFeet = itemsList[index]
                                    }
                                }
                            }
                        }

                        LazyColumn(
                            state = feetListState,
                            flingBehavior = rememberSnapFlingBehavior(lazyListState = feetListState),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 55.dp)
                        ) {
                            items((3..8).toList()) { f ->
                                val isSelected = f == selectedFeet

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .padding(vertical = 8.dp)
                                        .clickable { selectedFeet = f }
                                ) {
                                    if (isSelected) {
                                        Box(modifier = Modifier
                                            .width(20.dp)
                                            .height(2.dp)
                                            .background(BluePrimary, RoundedCornerShape(1.dp)))
                                    } else {
                                        Box(modifier = Modifier
                                            .width(8.dp)
                                            .height(2.dp)
                                            .background(Color.Transparent))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = f.toString(),
                                        fontSize = if (isSelected) 28.sp else 20.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) BluePrimary else Color.Gray,
                                        fontFamily = Poppins,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.widthIn(min = 34.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    if (isSelected) {
                                        Box(modifier = Modifier
                                            .width(20.dp)
                                            .height(2.dp)
                                            .background(BluePrimary, RoundedCornerShape(1.dp)))
                                    } else {
                                        Box(modifier = Modifier
                                            .width(8.dp)
                                            .height(2.dp)
                                            .background(Color.Transparent))
                                    }
                                }
                            }
                        }
                    }
                    Text("ft", fontWeight = FontWeight.Bold, color = TextDark, modifier = Modifier.padding(end = 16.dp))

                    // --- Inches Picker ---
                    Box(modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(), contentAlignment = Alignment.Center) {
                        val inchesListState = rememberLazyListState(initialFirstVisibleItemIndex = maxOf(0, selectedInches))

                        LaunchedEffect(inchesListState) {
                            snapshotFlow {
                                val layoutInfo = inchesListState.layoutInfo
                                val center = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                                layoutInfo.visibleItemsInfo.minByOrNull {
                                    kotlin.math.abs((it.offset + it.size / 2) - center)
                                }?.index
                            }.collect { index ->
                                if (index != null) {
                                    val itemsList = (0..11).toList()
                                    if (index in itemsList.indices) {
                                        selectedInches = itemsList[index]
                                    }
                                }
                            }
                        }

                        LazyColumn(
                            state = inchesListState,
                            flingBehavior = rememberSnapFlingBehavior(lazyListState = inchesListState),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 55.dp)
                        ) {
                            items((0..11).toList()) { i ->
                                val isSelected = i == selectedInches

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .padding(vertical = 8.dp)
                                        .clickable { selectedInches = i }
                                ) {
                                    if (isSelected) {
                                        Box(modifier = Modifier
                                            .width(20.dp)
                                            .height(2.dp)
                                            .background(BluePrimary, RoundedCornerShape(1.dp)))
                                    } else {
                                        Box(modifier = Modifier
                                            .width(8.dp)
                                            .height(2.dp)
                                            .background(Color.Transparent))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = i.toString(),
                                        fontSize = if (isSelected) 28.sp else 20.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) BluePrimary else Color.Gray,
                                        fontFamily = Poppins,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.widthIn(min = 34.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    if (isSelected) {
                                        Box(modifier = Modifier
                                            .width(20.dp)
                                            .height(2.dp)
                                            .background(BluePrimary, RoundedCornerShape(1.dp)))
                                    } else {
                                        Box(modifier = Modifier
                                            .width(8.dp)
                                            .height(2.dp)
                                            .background(Color.Transparent))
                                    }
                                }
                            }
                        }
                    }
                    Text("in", fontWeight = FontWeight.Bold, color = TextDark)
                }

                Spacer(modifier = Modifier.height(24.dp))
                PrimaryButton(text = "Confirm", onClick = { onConfirm(selectedFeet, selectedInches) })
            }
        }
    }
}

@Composable
fun UnitSystemSelectionDialog(
    title: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),   // matches NumberPickerDialog
            color = Color.White,
            tonalElevation = 8.dp
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                // ── Title ── same style as NumberPickerDialog
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = Color.Black,
                    fontFamily = Poppins
                )

                Spacer(modifier = Modifier.height(24.dp))

                // ── Options ── styled like the highlight-selector row
                options.forEachIndexed { index, option ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF0F4FF))
                            .clickable { onOptionSelected(option) }, // logic unchanged
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BluePrimary,
                            fontFamily = Poppins
                        )
                    }

                    // gap between options, but not after the last one
                    if (index < options.lastIndex) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

// ==========================
// Animations & Video Players
// ==========================

@Composable
fun StaggeredEnterAnimation(
    visible: Boolean,
    index: Int,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(
            animationSpec = tween(800, delayMillis = index * 100)
        ) + slideInVertically(
            initialOffsetY = { -100 },
            animationSpec = tween(800, delayMillis = index * 100)
        )
    ) {
        content()
    }
}
@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun ChatVideoPlayer(videoUrl: String, isFocused: Boolean, modifier: Modifier) {
    val context = LocalContext.current
    val exoPlayer = remember {
        val cache = VideoCache.getInstance(context)
        val cacheDataSourceFactory = CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(DefaultHttpDataSource.Factory())
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

        ExoPlayer.Builder(context)
            .setSeekBackIncrementMs(5000)    // 5-second rewind
            .setSeekForwardIncrementMs(5000) // 5-second fast-forward
            .build().apply {
            val mediaItem = MediaItem.fromUri(videoUrl)
            setMediaSource(ProgressiveMediaSource.Factory(cacheDataSourceFactory).createMediaSource(mediaItem))
            prepare()
        }
    }
    // 2. Automatically Play/Pause when swiping
    LaunchedEffect(isFocused) {
        if (isFocused) {
            exoPlayer.play()
        } else {
            exoPlayer.pause()
        }
    }
    // 3. Prevent memory leaks and background audio when the user closes the viewer
    DisposableEffect(Unit) {
        onDispose {
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                exoPlayer.release()
            }
        }
    }
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = true
                setShowNextButton(false)
                setShowPreviousButton(false)
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                layoutParams = FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT)
            }
        },
        modifier = modifier.background(Color.Black)
    )
}
@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun SilentVideoPlayer(  //For The Exercise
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