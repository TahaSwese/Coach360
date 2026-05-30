package com.example.coach360.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.core.net.toUri
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Paint
import android.os.Build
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import com.example.coach360.data.models.ChatMessage
import com.example.coach360.data.models.UserModel
import com.example.coach360.utils.media.downloadMediaToDevice
import kotlin.OptIn
import kotlin.text.ifEmpty
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.NoOpCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import com.example.coach360.data.models.ChatRoom
import com.example.coach360.data.models.UploadingMessage
import com.example.coach360.utils.media.ZoomableImage
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import android.graphics.RenderEffect
import android.graphics.Shader
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.coach360.data.chef.ChefArchiveEntity
import com.example.coach360.data.food.FoodLogEntry
import com.example.coach360.data.weightlog.DailyLogEntity
import com.example.coach360.ui.body.MuscleDetailActivity
import com.example.coach360.ui.chef.ChefAIViewModel
import com.example.coach360.ui.chef.ChefUiState
import com.example.coach360.ui.chef.createCountImageFile
import com.example.coach360.ui.chef.formatText
import com.example.coach360.ui.chef.getBitmapFromUri
import com.example.coach360.ui.navigation.PlaceItem
import com.example.coach360.ui.reports.DateRange
import com.example.coach360.ui.reports.ReportsUIState
import com.google.openlocationcode.OpenLocationCode
import io.github.sceneview.math.Position
import io.github.sceneview.node.Node
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.math.cos
import kotlin.math.sin

// ==========================
// FONTS & COLORS & ENUMS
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
// SECTION 1: HELPERS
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
// SECTION 2: TOP BARS
// ==========================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = Poppins,
                color = V0TextDark
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = V0TextDark
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = V0Surface)
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListTopBar(
    isCoach: Boolean,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = V0Surface),
        title = {
            Text(
                "Messages",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = Poppins,
                color = V0TextDark
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = V0TextDark)
            }
        },
        actions = {
            if (!isCoach) {
                IconButton(onClick = onSearchClick) {
                    Icon(
                        Icons.Default.PersonSearch,
                        contentDescription = "Find Users",
                        tint = Color.Black,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileTopBar(onBack: () -> Unit) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                "Edit Profile",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = Poppins,
                color = V0TextDark
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = V0TextDark
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = V0Surface)
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationTopBar(onBack: () -> Unit) {
    var showDialog by remember { mutableStateOf(false) }

    AppTopBar(
        title = "Nearby Locations",
        onBack = onBack,
        actions = {
            IconButton(onClick = { showDialog = true }) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Info",
                    tint = V0TextDark
                )
            }
            if (showDialog) {
                MaterialTheme {
                    Dialog(onDismissRequest = { showDialog = false }) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth(0.95f)
                                    .wrapContentHeight(),
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Info,
                                            contentDescription = null,
                                            tint = Color(0xFF00897B),
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            "معلومة",
                                            fontFamily = Tajawal,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 22.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "تعمل خاصية الملاحة حاليًا في طرابلس فقط.",
                                        fontSize = 15.sp,
                                        fontFamily = Tajawal,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    TextButton(
                                        onClick = { showDialog = false },
                                        modifier = Modifier.align(Alignment.Start)
                                    ) {
                                        Text(
                                            "موافق",
                                            color = Color(0xFF00897B),
                                            fontFamily = Tajawal,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}
@Composable
fun MainDashboardTopBar(
    username: String,
    profileImageUri: String?,
    @DrawableRes userIconRes: Int,
    onSettingsClick: () -> Unit
) {
    val isArabicName = username.any { it in '\u0600'..'\u06FF' }
    val showAvatarPreview = remember { mutableStateOf(false) }
    val context = LocalContext.current

    // --- AVATAR PREVIEW WITH BLUR ---
    if (showAvatarPreview.value) {
        DisposableEffect(Unit) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context as? Activity)?.window?.decorView?.setRenderEffect(
                    RenderEffect.createBlurEffect(60f, 60f, Shader.TileMode.CLAMP)
                )
            }
            onDispose {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    (context as? Activity)?.window?.decorView?.setRenderEffect(null)
                }
            }
        }

        Dialog(
            onDismissRequest = { showAvatarPreview.value = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            val view = LocalView.current
            SideEffect {
                (view.parent as? DialogWindowProvider)?.window?.setDimAmount(0.1f)
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { showAvatarPreview.value = false },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(250.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE2E8F0))
                            .border(3.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        val hasValidImage = !profileImageUri.isNullOrEmpty() &&
                                (profileImageUri.startsWith("http") || File(profileImageUri).exists())

                        if (hasValidImage) {
                            val imageModel = if (profileImageUri.startsWith("http"))
                                profileImageUri else File(profileImageUri)
                            Image(
                                painter = coil.compose.rememberAsyncImagePainter(imageModel),
                                contentDescription = "Profile",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        } else {
                            Image(
                                painter = painterResource(id = userIconRes),
                                contentDescription = "Profile",
                                modifier = Modifier.size(90.dp)
                            )
                        }
                    }

                    Text(
                        text = username.ifEmpty { "User" },
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = if (isArabicName) Tajawal else Poppins
                    )
                }
            }
        }
    }
    // --- TOP BAR ---
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        color = V0Surface,
        shadowElevation = 0.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar — now clickable
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE2E8F0))
                        .clickable { showAvatarPreview.value = true }, // ← tap to preview
                    contentAlignment = Alignment.Center
                ) {
                    val hasValidImage = !profileImageUri.isNullOrEmpty() &&
                            (profileImageUri.startsWith("http") || File(profileImageUri).exists())

                    if (hasValidImage) {
                        val imageModel = if (profileImageUri.startsWith("http"))
                            profileImageUri else File(profileImageUri)
                        Image(
                            painter = coil.compose.rememberAsyncImagePainter(imageModel),
                            contentDescription = "Profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Image(
                            painter = painterResource(id = userIconRes),
                            contentDescription = "Profile",
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = "Welcome",
                        fontSize = 15.sp,
                        fontFamily = Poppins,
                        color = V0TextDark,
                        fontWeight = FontWeight.Normal
                    )
                    Text(
                        text = username.ifEmpty { "User" },
                        fontFamily = if (isArabicName) Tajawal else Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = V0TextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onSettingsClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_settings),
                        contentDescription = "Settings",
                        tint = V0TextDark,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFE2E8F0))
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveChatTopBar(
    otherUserName: String,
    otherUserImage: String,
    isOtherUserOnline: Boolean,
    isTyping: Boolean,
    onBackClick: () -> Unit,
    onVideoCallClick: (Boolean) -> Unit
) {
    val showAvatarPreview = remember { mutableStateOf(false) }

    if (showAvatarPreview.value) {
        val context = LocalContext.current

        DisposableEffect(Unit) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context as? Activity)?.window?.decorView?.setRenderEffect(
                    RenderEffect.createBlurEffect(60f, 60f, Shader.TileMode.CLAMP)
                )
            }
            onDispose {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    (context as? Activity)?.window?.decorView?.setRenderEffect(null)
                }
            }
        }

        Dialog(
            onDismissRequest = { showAvatarPreview.value = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            val view = LocalView.current
            SideEffect {
                (view.parent as? DialogWindowProvider)?.window?.setDimAmount(0.1f)
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { showAvatarPreview.value = false },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(250.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE2E8F0))
                            .border(3.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (otherUserImage.isNotEmpty()) {
                            AsyncImage(model = otherUserImage, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                        } else {
                            Icon(Icons.Default.Person, null, tint = Color(0xFFCBD5E1), modifier = Modifier.size(72.dp))
                        }
                    }
                    val isArabicText = isArabic(text = otherUserName)
                    Text(
                        text = otherUserName,
                        color = V0TextDark,
                        fontSize = 20.sp,
                        fontFamily = if (isArabicText) Tajawal else Poppins,
                        textAlign = if (isArabicText) TextAlign.End else TextAlign.Start,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = V0Surface),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE2E8F0))
                        .clickable { showAvatarPreview.value = true },
                    contentAlignment = Alignment.Center
                ) {
                    if (otherUserImage.isNotEmpty()) {
                        AsyncImage(model = otherUserImage, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                    } else {
                        Text(otherUserName.firstOrNull()?.toString()?.uppercase() ?: "?", fontSize = 17.sp, fontFamily = Poppins, fontWeight = FontWeight.Bold, color = V0TextGray)
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = otherUserName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = V0TextDark,
                        fontFamily = Poppins,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = LocalTextStyle.current.copy(
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        )
                    )

                    AnimatedContent(
                        targetState = isTyping,
                        transitionSpec = {
                            (fadeIn(tween(200)) + slideInVertically { it }) togetherWith
                                    (fadeOut(tween(200)) + slideOutVertically { -it })
                        },
                        label = "status_anim"
                    ) { typing ->
                        if (typing) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                val transition = rememberInfiniteTransition(label = "dots")
                                for (i in 0 until 3) {
                                    val alpha by transition.animateFloat(
                                        initialValue = 0.3f,
                                        targetValue = 1f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(500, delayMillis = i * 150),
                                            repeatMode = RepeatMode.Reverse
                                        ),
                                        label = "dot_alpha_$i"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF1976D2).copy(alpha = alpha))
                                    )
                                }
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "typing",
                                    fontSize = 12.sp,
                                    color = Color(0xFF1976D2),
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.SemiBold,
                                    style = LocalTextStyle.current.copy(
                                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                                    )
                                )
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isOtherUserOnline) V0Emerald else Color.Red
                                        )
                                )
                                Text(
                                    text = if (isOtherUserOnline) "Online" else "Offline",
                                    fontSize = 12.sp,
                                    color = if (isOtherUserOnline) V0Emerald else Color.Red,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Normal,
                                    style = LocalTextStyle.current.copy(
                                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = V0TextDark)
            }
        },
        actions = {
            IconButton(onClick = { onVideoCallClick(false) }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_phonecall),
                    contentDescription = "Voice Call",
                    tint = V0TextDark,
                    modifier = Modifier.size(22.dp)
                )
            }
            IconButton(onClick = { onVideoCallClick(true) }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_videocall),
                    contentDescription = "Video Call",
                    tint = V0TextDark,
                    modifier = Modifier.size(22.dp)
                )
            }
            IconButton(onClick = { }) {
                Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = V0TextDark)
            }
        }
    )
}
// ==========================
// SECTION 3: LOGIN ACTIVITES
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
                    fontFamily = Poppins,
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
// ==========================
// SECTION 4: MAIN DASHBOARD
// ==========================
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
fun MainBottomBar(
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
            .height(64.dp),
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
                    interactionSource = remember { MutableInteractionSource() },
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
                    interactionSource = remember { MutableInteractionSource() },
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
                    interactionSource = remember { MutableInteractionSource() },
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
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onCoachesClick
                ), contentAlignment = Alignment.Center) {
                BottomNavIcon(R.drawable.ic_chat, "Chat", currentScreen == BottomNavScreen.COACHES) // Using home icon temporarily until we have a real icon
            }

            // ABOUT
            Box(modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onAboutClick
                ), contentAlignment = Alignment.Center) {
                BottomNavIcon(R.drawable.ic_about, "About", currentScreen == BottomNavScreen.ABOUT)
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
    
    val indicatorWidth by animateDpAsState(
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

        Spacer(modifier = Modifier.height(3.dp))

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

        Spacer(modifier = Modifier.height(2.dp))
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
// ==========================
// SECTION 5: REPORTS
// ==========================
@Composable
fun ModernWeightLineChart(logs: List<DailyLogEntity>) {
    // 1. Filter invalid zero weights and sort by date
    val validLogs = remember(logs) { logs.filter { it.weight > 0.1 }.sortedBy { it.date } }

    if (validLogs.isEmpty()) {
        Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            Text("No Weight Logs Yet", color = Color.LightGray, fontFamily = Poppins)
        }
        return
    }
    // 2. Prepare Min/Max for Scaling
    val weights = validLogs.map { it.weight.toFloat() }
    val maxWeight = (weights.maxOrNull() ?: 100f) + 2f // Padding top
    val minWeight = (weights.minOrNull() ?: 0f) - 2f   // Padding bottom
    val weightRange = (maxWeight - minWeight).coerceAtLeast(1f) // Avoid divide by zero
    // 3. Animation State
    val progress = remember { Animatable(0f) }
    LaunchedEffect(validLogs) {
        progress.animateTo(1f, animationSpec = tween(1000))
    }
    val chartHeight = 220.dp
    val primaryColor = Color(0xFF1976D2)
    val gradientFill = Brush.verticalGradient(
        colors = listOf(primaryColor.copy(alpha = 0.3f), Color.Transparent)
    )
    Canvas(modifier = Modifier.fillMaxWidth().height(chartHeight)) {
        val width = size.width
        val height = size.height
        val paddingBottom = 40f // Space for Date Text
        val effectiveHeight = height - paddingBottom
        // Draw Background Grid Lines (3 lines)
        val gridSteps = 3
        Paint().apply {
            color = android.graphics.Color.LTGRAY
            strokeWidth = 2f
            isAntiAlias = true
        }
        val textPaint = Paint().apply {
            color = android.graphics.Color.GRAY
            textSize = 30f
            textAlign = Paint.Align.RIGHT
        }
        for (i in 0..gridSteps) {
            val ratio = i.toFloat() / gridSteps
            val y = effectiveHeight * ratio
            val wValue = maxWeight - (ratio * weightRange)
            // Grid Line
            drawLine(
                start = Offset(0f, y),
                end = Offset(width, y),
                color = Color.LightGray.copy(alpha = 0.5f),
                strokeWidth = 1.dp.toPx()
            )
            // Y-Axis Text
            drawContext.canvas.nativeCanvas.drawText(
                "${wValue.toInt()}", width - 10f, y - 5f, textPaint
            )
        }
        // --- THE GRAPH LOGIC ---
        if (validLogs.size == 1) {
            // Case A: Single Day Log (Draw a pulsed Point)
            val point = Offset(width / 2, effectiveHeight / 2)
            drawCircle(primaryColor, radius = 8.dp.toPx() * progress.value, center = point)
            drawCircle(Color.White, radius = 4.dp.toPx(), center = point)

            val textPaintCenter = Paint().apply {
                color = android.graphics.Color.DKGRAY
                textSize = 36f
                textAlign = Paint.Align.CENTER
            }
            drawContext.canvas.nativeCanvas.drawText(
                "${validLogs[0].weight} kg", point.x, point.y - 40f, textPaintCenter
            )
            // Date Label for Single point
            drawContext.canvas.nativeCanvas.drawText(
                formatDate(validLogs[0].date), point.x, height - 5f, textPaintCenter
            )

        } else {
            // Case B: Multiple Days (Draw Curved Line)

            // Calculate coordinates
            val points = validLogs.mapIndexed { index, log ->
                val x = (index.toFloat() / (validLogs.size - 1)) * width
                // Invert Y because canvas 0 is top
                val normalizedY = (log.weight.toFloat() - minWeight) / weightRange
                val y = effectiveHeight - (normalizedY * effectiveHeight)
                Offset(x, y)
            }
            val strokePath = Path().apply {
                moveTo(points.first().x, points.first().y)

                // Logic for Smooth Cubic Bézier curves
                for (i in 0 until points.size - 1) {
                    val p0 = points[i]
                    val p1 = points[i + 1]
                    // Control points calculation
                    val controlX1 = (p0.x + p1.x) / 2f
                    val controlX2 = (p0.x + p1.x) / 2f

                    cubicTo(controlX1, p0.y, controlX2, p1.y, p1.x, p1.y)
                }
            }
            // Create Fill Path (Close the loop at the bottom)
            val fillPath = Path().apply {
                addPath(strokePath)
                lineTo(points.last().x, effectiveHeight)
                lineTo(points.first().x, effectiveHeight)
                close()
            }
            // Draw Fill (With opacity animation)
            drawPath(
                path = fillPath,
                brush = gradientFill,
                alpha = progress.value
            )
            // Draw Line Stroke
            drawPath(
                path = strokePath,
                color = primaryColor,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                alpha = progress.value
            )
            // Draw Dots on points
            points.forEach { point ->
                drawCircle(Color.White, radius = 4.dp.toPx(), center = point)
                drawCircle(primaryColor, radius = 4.dp.toPx(), center = point, style = Stroke(2.dp.toPx()))
            }
            // Draw X-Axis Dates (Start and End)
            val textPaintDate = Paint().apply {
                color = android.graphics.Color.GRAY
                textSize = 30f
            }
            // First Date
            textPaintDate.textAlign = Paint.Align.LEFT
            drawContext.canvas.nativeCanvas.drawText(
                formatDate(validLogs.first().date), 10f, height - 5f, textPaintDate
            )
            // Last Date
            textPaintDate.textAlign = Paint.Align.RIGHT
            drawContext.canvas.nativeCanvas.drawText(
                formatDate(validLogs.last().date), width - 10f, height - 5f, textPaintDate
            )
        }
    }
}
@Composable
fun ModernCalorieBarChart(logs: List<DailyLogEntity>) {
    // 1. Prepare Data (Sorted by date)
    val validLogs = remember(logs) { logs.sortedBy { it.date } }

    if (validLogs.isEmpty()) {
        Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            Text("No Calorie Logs Yet", color = Color.LightGray, fontFamily = Poppins)
        }
        return
    }

    val maxCalories = (validLogs.maxOfOrNull { it.calories } ?: 2000).toFloat().coerceAtLeast(2000f)
    val progress = remember { Animatable(0f) }
    LaunchedEffect(validLogs) {
        progress.animateTo(1f, animationSpec = tween(1000))
    }

    val chartHeight = 220.dp
    val primaryColor = Color(0xFF1976D2)
    val barGradient = Brush.verticalGradient(
        colors = listOf(primaryColor, primaryColor.copy(alpha = 0.5f))
    )

    Canvas(modifier = Modifier.fillMaxWidth().height(chartHeight)) {
        val width = size.width
        val height = size.height
        val paddingBottom = 40f
        val effectiveHeight = height - paddingBottom

        // --- BACKGROUND GRID ---
        val gridSteps = 3
        val textPaintGrid = Paint().apply {
            color = android.graphics.Color.GRAY
            textSize = 30f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }

        for (i in 0..gridSteps) {
            val ratio = i.toFloat() / gridSteps
            val y = effectiveHeight * ratio
            val value = maxCalories - (ratio * maxCalories)
            drawLine(
                start = Offset(0f, y),
                end = Offset(width, y),
                color = Color.LightGray.copy(alpha = 0.5f),
                strokeWidth = 1.dp.toPx()
            )
            if (i < gridSteps) {
                drawContext.canvas.nativeCanvas.drawText(
                    "${value.toInt()}", width - 10f, y - 5f, textPaintGrid
                )
            }
        }

        // --- DRAW BARS ---
        val barCount = validLogs.size
        val spacing = 12.dp.toPx()
        val totalSpacing = (barCount - 1) * spacing
        val maxBarWidth = 40.dp.toPx()
        val computedBarWidth = ((width - totalSpacing) / barCount).coerceAtMost(maxBarWidth)

        val totalContentWidth = (computedBarWidth * barCount) + ((barCount - 1) * spacing).coerceAtLeast(0f)
        val startXOffset = (width - totalContentWidth) / 2f

        validLogs.forEachIndexed { index, log ->
            val barHeightRaw = (log.calories / maxCalories) * effectiveHeight
            val barHeight = barHeightRaw * progress.value // Animate height

            val x = startXOffset + index * (computedBarWidth + spacing)
            val y = effectiveHeight - barHeight

            drawRoundRect(
                brush = barGradient,
                topLeft = Offset(x, y),
                size = Size(computedBarWidth, barHeight),
                cornerRadius = CornerRadius(10f)
            )

            if (validLogs.size <= 7) {
                val textPaintVal = Paint().apply {
                    color = android.graphics.Color.DKGRAY
                    textSize = 28f
                    textAlign = Paint.Align.CENTER
                    isFakeBoldText = true
                }
                drawContext.canvas.nativeCanvas.drawText(
                    "${log.calories}", x + computedBarWidth / 2, y - 10f, textPaintVal
                )
            }
        }

        val textPaintDate = Paint().apply {
            color = android.graphics.Color.GRAY
            textSize = 30f
            isAntiAlias = true
        }
        textPaintDate.textAlign = Paint.Align.LEFT
        drawContext.canvas.nativeCanvas.drawText(
            formatDate(validLogs.first().date), 0f, height - 5f, textPaintDate
        )
        textPaintDate.textAlign = Paint.Align.RIGHT
        drawContext.canvas.nativeCanvas.drawText(
            formatDate(validLogs.last().date), width, height - 5f, textPaintDate
        )
        if (validLogs.size > 2) {
            textPaintDate.textAlign = Paint.Align.CENTER
            val midIndex = validLogs.size / 2
            drawContext.canvas.nativeCanvas.drawText(
                formatDate(validLogs[midIndex].date), width / 2, height - 5f, textPaintDate
            )
        }
    }
}
@SuppressLint("DefaultLocale")
@Composable
fun SummaryStatsCalories(logs: List<DailyLogEntity>) {
    val calorieLogs = logs.filter { it.calories > 0 }
    val totalCals = calorieLogs.sumOf { it.calories }
    val avgCals = if (calorieLogs.isNotEmpty()) totalCals / calorieLogs.size else 0

    Surface(shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp) {
        Row(modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Avg Daily Cals", fontSize = 12.sp, color = Color.Gray, fontFamily = Poppins)
                Text("$avgCals", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
            }
        }
    }
}
@SuppressLint("DefaultLocale")
@Composable
fun SummaryStatsWeight(logs: List<DailyLogEntity>) {
    val weightLogs = logs.filter { it.weight > 0.1 }.sortedBy { it.date }
    val startW = weightLogs.firstOrNull()?.weight ?: 0.0
    val endW = weightLogs.lastOrNull()?.weight ?: 0.0
    val diff = if (weightLogs.isNotEmpty()) endW - startW else 0.0

    val diffStr = if(diff > 0) "+${String.format("%.1f", diff)}" else String.format("%.1f", diff)
    val diffColor = if (diff <= 0) Color(0xFF4CAF50) else Color(0xFFE53935)

    Surface(shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp) {
        Row(modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Weight Change", fontSize = 12.sp, color = Color.Gray, fontFamily = Poppins)
                if (weightLogs.isEmpty()) {
                    Text("--", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                } else {
                    Text("$diffStr kg", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = diffColor)
                }
            }
        }
    }
}
@Composable
fun MacrosPieChartTab(log: DailyLogEntity) {
    val carbs = log.carbs
    val fat = log.fats
    val protein = log.protein
    val total = carbs + fat + protein

    // Safety check
    if (total <= 0) {
        EmptyState("Log meals to start calculating macros")
        return
    }

    val carbsPct = (carbs / total).toFloat() * 100f
    val fatPct = (fat / total).toFloat() * 100f
    val proteinPct = (protein / total).toFloat() * 100f

    val carbsColor = Color(0xFF4A7EAE) // Muted Blue from image
    val fatColor = Color(0xFFE55D52)    // Muted Red from image
    val proteinColor = Color(0xFFA1CA47) // Muted Green from image

    Column(
        modifier = Modifier.fillMaxWidth().background(Color.White).padding(vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Pie Chart
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val startAngle = -90f // Start from top
                var currentAngle = startAngle

                // Carbs arc
                val carbsSweep = (carbsPct / 100f) * 360f
                drawArc(color = carbsColor, startAngle = currentAngle, sweepAngle = carbsSweep, useCenter = true)
                currentAngle += carbsSweep

                // Protein arc (In the image, protein comes after carbs clockwise)
                val proteinSweep = (proteinPct / 100f) * 360f
                drawArc(color = proteinColor, startAngle = currentAngle, sweepAngle = proteinSweep, useCenter = true)
                currentAngle += proteinSweep

                // Fat arc
                val fatSweep = (fatPct / 100f) * 360f
                drawArc(color = fatColor, startAngle = currentAngle, sweepAngle = fatSweep, useCenter = true)

                // Draw text labels on the pie chart
                val radius = size.width / 4 // Middle of the arc

                fun drawTextLabel(percentage: Int, startAngle: Float, sweepAngle: Float) {
                    if (percentage < 3) return // Don't draw if too small
                    val angleInRadians = (startAngle + sweepAngle / 2) * (Math.PI / 180)
                    val x = center.x + radius * cos(angleInRadians).toFloat()
                    val y = center.y + radius * sin(angleInRadians).toFloat()

                    val textPaint = Paint().apply {
                        color = android.graphics.Color.WHITE
                        textSize = 36f
                        textAlign = Paint.Align.CENTER
                        isFakeBoldText = true
                    }
                    drawContext.canvas.nativeCanvas.drawText("${percentage}%", x, y + 10f, textPaint)
                }

                var labelAngle = startAngle
                drawTextLabel(carbsPct.toInt(), labelAngle, carbsSweep)
                labelAngle += carbsSweep
                drawTextLabel(proteinPct.toInt(), labelAngle, proteinSweep)
                labelAngle += proteinSweep
                drawTextLabel(fatPct.toInt(), labelAngle, fatSweep)
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Legend and List Rows
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {

            // Header Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Spacer(modifier = Modifier.weight(1f))
                Text("Total", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.weight(0.3f), textAlign = TextAlign.End)
                Text("Goal", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.weight(0.3f), textAlign = TextAlign.End)
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFFF1F5F9))

            // Carbs Row
            MacroListRow("Carbohydrates", carbs, carbsPct.toInt(), "45%", carbsColor)
            HorizontalDivider(color = Color(0xFFF1F5F9))

            // Fat Row
            MacroListRow("Fat", fat, fatPct.toInt(), "25%", fatColor)
            HorizontalDivider(color = Color(0xFFF1F5F9))

            // Protein Row
            MacroListRow("Protein", protein, proteinPct.toInt(), "30%", proteinColor)
            HorizontalDivider(color = Color(0xFFF1F5F9))
        }
    }
}
@Composable
fun MacroListRow(name: String, amount: Double, actualPct: Int, goalPct: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Color Square
        Box(modifier = Modifier.size(14.dp).background(color))
        Spacer(modifier = Modifier.width(12.dp))

        // Name & Grams
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text(name, fontSize = 14.sp, color = Color(0xFF333333))
            Spacer(modifier = Modifier.width(4.dp))
            Text("(${amount.toInt()}g)", fontSize = 12.sp, color = Color.Gray)
        }

        // Total %
        Text("$actualPct%", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.weight(0.3f).padding(top=2.dp), textAlign = TextAlign.End)

        // Goal %
        Text(goalPct, fontSize = 14.sp, color = Color(0xFF5CA3D3), modifier = Modifier.weight(0.3f).padding(top=2.dp), textAlign = TextAlign.End)
    }
}
@Composable
fun FoodHistoryList(foods: List<FoodLogEntry>) {
    val grouped = remember(foods) { foods.groupBy { it.date } }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        grouped.forEach { (date, items) ->
            // 1. STATE: Track if this specific date is expanded (defaults to true)
            var isExpanded by remember { mutableStateOf(!ReportsUIState.collapsedDates.contains(date)) }

            val dateLabel = try {
                when (val parsed = LocalDate.parse(date)) {
                    LocalDate.now() -> "Today"
                    LocalDate.now().minusDays(1) -> "Yesterday"
                    else -> parsed.format(DateTimeFormatter.ofPattern("EEE, MMM dd"))
                }
            } catch (_: Exception) { date }

            Surface(shape = RoundedCornerShape(12.dp), color = Color.White, shadowElevation = 1.dp) {
                Column(modifier = Modifier.padding(16.dp)) {

                    // 2. HEADER: Clickable row to toggle expansion
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                // Removes the gray ripple block so it feels cleaner
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { isExpanded = !isExpanded
                                    if (isExpanded) ReportsUIState.collapsedDates.remove(date)
                                    else ReportsUIState.collapsedDates.add(date)
                                }
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(dateLabel, color = Color(0xFF1976D2), fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        // Arrow Icon that changes based on state
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = Color(0xFF1976D2)
                        )
                    }

                    // 3. CONTENT: Animated Expand/Collapse
                    androidx.compose.animation.AnimatedVisibility(visible = isExpanded) {
                        Column {
                            HorizontalDivider(Modifier.padding(top = 12.dp, bottom = 8.dp), color = Color(0xFFF0F0F0))

                            items.forEachIndexed { _, item ->
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
                                    Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFE3F2FD)), contentAlignment = Alignment.Center) {
                                        val amountStr = if(item.amount % 1.0 == 0.0) item.amount.toInt().toString() else item.amount.toString()
                                        val unitLabel = if(item.unitType.length > 3) item.unitType.take(1).uppercase() else item.unitType
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(amountStr, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            Text(unitLabel, fontSize = 8.sp, color = Color.Gray)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.foodName, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                                        Text("P:${item.protein.toInt()} C:${item.carbs.toInt()} F:${item.fat.toInt()}", color = Color.Gray, fontSize = 11.sp)
                                    }
                                    Text("${item.calories} kcal", fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun ChartCard(title: String, subtitle: String, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.weight(1f))
                Text(subtitle, color = Color.Gray, fontSize = 12.sp, fontFamily = Poppins)
            }
            Spacer(modifier = Modifier.height(20.dp))
            content()
        }
    }
}
@Composable
fun TimeRangeSelector(selectedRange: DateRange, onRangeSelected: (DateRange) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 12.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Spacer(modifier = Modifier.width(8.dp))
        DateRange.entries.forEach { range ->
            val isSelected = range == selectedRange
            val bgColor = if (isSelected) Color(0xFF1976D2) else Color(0xFFF0F4F8)
            val txtColor = if (isSelected) Color.White else Color.Gray

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(bgColor)
                    .clickable { onRangeSelected(range) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = range.label,
                    color = txtColor,
                    fontSize = 13.sp,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
    }
}
fun formatDate(dateString: String): String {
    return try {
        val date = LocalDate.parse(dateString)
        date.format(DateTimeFormatter.ofPattern("MMM dd", Locale.getDefault()))
    } catch (_: Exception) {
        ""
    }
}
@Composable
fun EmptyState(message: String) {
    Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Warning, null, tint = Color.LightGray)
            Spacer(modifier = Modifier.height(8.dp))
            Text(message, color = Color.Gray, fontSize = 14.sp)
        }
    }
}
// ==========================
// SECTION 6: CHEF AI
// ==========================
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
            Text(title, fontFamily = Poppins, fontWeight = FontWeight.Bold)
        }
    }
}
@Composable
fun MainChefScreen(
    viewModel: ChefAIViewModel,
    context: Context,
    uiState: ChefUiState
) {
    val scrollState = rememberScrollState()

    // State for Images
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var currentPhotoUri by remember { mutableStateOf<Uri?>(null) }

    // --- LAUNCHERS ---
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentPhotoUri != null) {
            selectedBitmap = getBitmapFromUri(context, currentPhotoUri!!)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val photoFile = createCountImageFile(context)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", photoFile)
            currentPhotoUri = uri
            cameraLauncher.launch(uri)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedBitmap = getBitmapFromUri(context, it) }
    }

    val primaryBlue = Color(0xFF1976D2)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = buildAnnotatedString {
                withStyle(style = SpanStyle(color = Color.Black)) {
                    append("Take a picture of your ")
                }
                withStyle(style = SpanStyle(color = Color(0xFFFFA500))) {
                    append("FOOD\n")
                }
                withStyle(style = SpanStyle(color = Color.Black)) {
                    append(" And Get AI  ")
                }
                withStyle(style = SpanStyle(color = Color(0xFF00AA00))) {
                    append("RECIPES")
                }
                withStyle(style = SpanStyle(color = Color.Black)) {
                    append("!")
                }
            },
            fontFamily = Poppins,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Blue,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // PREVIEW BOX
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .animateContentSize()
        ) {
            if (selectedBitmap != null) {
                Image(
                    bitmap = selectedBitmap!!.asImageBitmap(),
                    contentDescription = "Food",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRoundRect(
                        color = Color.LightGray,
                        style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 20f), 0f)),
                        cornerRadius = CornerRadius(24.dp.toPx())
                    )
                }
                Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CameraAlt, null, tint = primaryBlue.copy(alpha = 0.8f), modifier = Modifier.size(48.dp))
                    Text("No Image Selected", color = Color.Black, fontFamily = Poppins)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ACTION BUTTONS
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ActionTile(title = "Camera", icon = Icons.Default.CameraAlt, color = primaryBlue, onClick = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                    val photoFile = createCountImageFile(context)
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", photoFile)
                    currentPhotoUri = uri
                    cameraLauncher.launch(uri)
                } else {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }, modifier = Modifier.weight(1f))

            ActionTile(title = "Gallery", icon = Icons.Default.PhotoLibrary, color = Color(0xFFFB8C00), onClick = { galleryLauncher.launch("image/*") }, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ANALYZE BUTTON
        val isLoading = uiState is ChefUiState.Loading
        Button(
            onClick = { selectedBitmap?.let { viewModel.analyzeImage(it) } },
            enabled = selectedBitmap != null && !isLoading,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black, disabledContainerColor = Color.Gray),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Processing...", fontFamily = Poppins)
            } else {
                Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFFFFD700))
                Spacer(modifier = Modifier.width(10.dp))
                Text("Identify & Get Recipes", fontFamily = Poppins, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // DISPLAY RESULTS
        AnimatedVisibility(
            visible = uiState is ChefUiState.Success,
            enter = fadeIn() + slideInVertically(initialOffsetY = { 100 })
        ) {
            if (uiState is ChefUiState.Success) {
                val resultText = uiState.recipeText

                val archivedList by viewModel.archivedRecipes.collectAsState(initial = emptyList())

                val isSaved = remember(resultText, archivedList) {
                    archivedList.any { it.content == resultText }
                }

                Column {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            // Header with SAVE Button
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(Color(0xFFFF9800), Color(0xFFFFC107))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Analysis & Recipes", fontFamily = Poppins, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Spacer(modifier = Modifier.weight(1f))

                                    // 1. SAVE BUTTON
                                    IconButton(
                                        onClick = {
                                            if (!isSaved) {
                                                viewModel.saveToArchive(resultText)
                                                Toast.makeText(context, "Recipe Saved!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Already Saved!", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if(isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                            contentDescription = "Save",
                                            tint = if(isSaved) Color.Green else Color.Blue.copy(alpha = 0.6f),
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(9.dp))

                                    // 2. DELETE (X) BUTTON
                                    IconButton(
                                        onClick = { viewModel.clearResponse() }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear",
                                            tint = Color.Red.copy(alpha = 0.8f),
                                            modifier = Modifier
                                                .size(74.dp)
                                        )
                                    }
                                }
                            }
                            SelectionContainer {
                                val cleanText = formatText(resultText)
                                val isArabic = cleanText.trim().firstOrNull()?.let { char ->
                                    val dir = Character.getDirectionality(char)
                                    dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT || dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC
                                } ?: false

                                Text(
                                    text = cleanText,
                                    fontFamily = if (isArabic) Tajawal else Poppins,
                                    fontWeight = if (isArabic) FontWeight.Medium else FontWeight.Normal,
                                    fontSize = 14.sp,
                                    color = Color(0xFF37474F),
                                    lineHeight = 26.sp,
                                    textAlign = if (isArabic) TextAlign.Right else TextAlign.Left,
                                    style = LocalTextStyle.current.copy(
                                        textDirection = if (isArabic) TextDirection.Rtl
                                        else TextDirection.Content
                                    ),
                                    modifier = Modifier
                                        .padding(20.dp)
                                        .fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState is ChefUiState.Error) {
            Text(uiState.message, color = Color.Red, modifier = Modifier.padding(16.dp))
        }

        Spacer(modifier = Modifier.height(60.dp))
    }
}
@Composable
fun SavedRecipesScreen(viewModel: ChefAIViewModel) {
    val savedList by viewModel.archivedRecipes.collectAsState(initial = emptyList())

    if (savedList.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.BookmarkBorder, null, tint = Color.Gray, modifier = Modifier.size(60.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("No Saved Recipes", fontFamily = Poppins, color = Color.Gray)
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(savedList) { item ->
                SavedRecipeCard(
                    item = item,
                    onDelete = { viewModel.deleteArchive(it) }
                )
            }
        }
    }
}
@Composable
fun SavedRecipeCard(item: ChefArchiveEntity, onDelete: (ChefArchiveEntity) -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // --- ARABIC TITLE EXTRACTION ---
    val title = remember(item.content) {
        val raw = item.content.replace(Regex("[*#]"), "")
        val lines = raw.lines().map { it.trim() }.filter { it.isNotBlank() }
        val index = lines.indexOfFirst {
            it.startsWith("1") || it.startsWith("١") || it.contains("اسم")
        }.let { if (it == -1) 0 else it }

        val targetLine = lines.getOrElse(index) { "" }
        val extracted = if (targetLine.contains(":")) {
            val afterColon = targetLine.substringAfter(":").trim()
            afterColon.ifEmpty { lines.getOrElse(index + 1) { "" } }
        } else { targetLine }

        extracted
            .replace(Regex("^[0-9١-٩]+[.\\-)]"), "")
            .replace("اسم الطعام", "")
            .replace("الاسم", "")
            .replace("اسم الطبق", "")
            .replace(":", "")
            .trim()
            .ifBlank { "وجبة غير محددة" }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.clickable { isExpanded = !isExpanded }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // Force RTL for Arabic support
            androidx.compose.runtime.CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Bold,
                            fontFamily = Tajawal, // Enforced Arabic Font
                            fontSize = 17.sp,
                            lineHeight = 22.sp,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.dateSaved,
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontFamily = Poppins
                        )
                    }

                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color.Red.copy(alpha = 0.7f),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            if (isExpanded) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                val cleanText = formatText(item.content)
                CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Rtl
                ) {
                    Text(
                        text = cleanText,
                        fontFamily = Tajawal,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Text(
                    text = "انقر هنا لإظهار المزيد",
                    fontSize = 14.sp,
                    color = Color(0xFF1976D2),
                    fontFamily = Tajawal,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                )
            }

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text(text = "حذف الوصفة", fontFamily = Tajawal) },
                    text = { Text("هل أنت متأكد من حذف هذه الوصفة؟", fontFamily = Tajawal) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                onDelete(item)
                                showDeleteDialog = false
                            }
                        ) {
                            Text("حذف", color = Color.Red, fontFamily = Tajawal, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) {
                            Text("إلغاء", fontFamily = Tajawal)
                        }
                    },
                    containerColor = Color.White,
                    shape = RoundedCornerShape(16.dp)
                )
            }
        }
    }
}
// ==========================
// SECTION 7: BODY ACTIVITY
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
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(20.dp), ambientColor = Color.Black.copy(alpha = 0.1f))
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
            // --- 2: TEXT CONTENT ---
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
                        Text("Prev", fontFamily = Poppins, fontWeight = FontWeight.Bold)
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
                    Text("Next", fontFamily = Poppins, fontWeight = FontWeight.Bold)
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
// ==========================
// SECTION 8: NAVIGATION
// ==========================
@Composable
fun NavigationCard(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        shadowElevation = 8.dp,
        modifier = modifier.aspectRatio(0.85f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accentColor.copy(alpha = 0.15f))
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Column {
                Text(
                    text = title,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    fontFamily = Poppins,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
@SuppressLint("DefaultLocale")
@Composable
fun PlaceItemCard(
    placeName: String,
    vicinity: String,
    distanceMeters: Float,
    onClick: () -> Unit
) {
    // Format the distance nicely
    val distanceText = if (distanceMeters < 1000) {
        "${distanceMeters.toInt()} m"
    } else {
        String.format("%.1f km", distanceMeters / 1000f)
    }

    // A thin, clean outlined box instead of a heavy shadow
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)), // Thin elegant border
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = placeName,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = V0TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Sleek distance badge on the right
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = V0Emerald.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = distanceText,
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = V0Emerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (vicinity.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = vicinity,
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    color = V0TextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
@Composable
 fun CenteredMessage(
    message: String,
    buttonLabel: String?,
    buttonColor: Color = Color(0xFF1976D2),
    onRetry: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier            = Modifier.padding(32.dp)
    ) {
        Text(message, fontFamily = Poppins, fontSize = 14.sp, color = Color.Gray, textAlign = TextAlign.Center)
        if (!buttonLabel.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onRetry,
                colors  = ButtonDefaults.buttonColors(containerColor = buttonColor),
                shape   = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(0.6f).height(48.dp)
            ) {
                Text(buttonLabel, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}
fun plusCode(name: String, vicinity: String, fullPlusCode: String): PlaceItem? {
        if (fullPlusCode.isBlank()) return null // Safety check for empty codes!

        return try {
            // Automatically deletes invisible spaces and forces UPPERCASE
            val cleanCode = fullPlusCode.trim().uppercase()
            val code = OpenLocationCode(cleanCode)
            val decoded = code.decode()

            PlaceItem(
                name = name,
                vicinity = vicinity,
                lat = decoded.centerLatitude,
                lng = decoded.centerLongitude,
                distanceMeters = 0f,
                rating = 0.0
            )
        } catch (e: Exception) {
            Log.e("PLACES_DEBUG", "Invalid Plus Code: '$fullPlusCode' - Reason: ${e.message}")
            null
        }
    }
// ==========================
// SECTION 9: THE CHAT SCREEN
// ==========================
@Composable
fun ChatInputBar(
    messageText: String,
    editMessageText: String,
    isEditing: Boolean,
    originalEditMessage: String?,
    onMessageChange: (String) -> Unit,
    onEditMessageChange: (String) -> Unit,
    onCancelEdit: () -> Unit,
    onSendClick: () -> Unit,
    onCameraClick: () -> Unit,
    onImageGalleryClick: () -> Unit,
    onVideoGalleryClick: () -> Unit
) {
    val currentText = if (isEditing) editMessageText else messageText
    val textLayoutDirection = if (currentText.isRtl()) LayoutDirection.Rtl else LayoutDirection.Ltr
    var showAttachmentMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
    ) {
        HorizontalDivider(
            thickness = 0.5.dp,
            color = Color(0xFFE2E8F0)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // --- ANIMATED ATTACHMENT MENU ---
            AnimatedVisibility(
                visible = showAttachmentMenu,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AttachmentOption(
                        icon = Icons.Default.PhotoLibrary,
                        label = "Images",
                        color = Color(0xFF3498DB),
                        onClick = { showAttachmentMenu = false; onImageGalleryClick() }
                    )
                    AttachmentOption(
                        icon = Icons.Default.Videocam,
                        label = "Video",
                        color = Color(0xFFE91E63),
                        onClick = { showAttachmentMenu = false; onVideoGalleryClick() }
                    )
                }
            }
            if (isEditing && originalEditMessage != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE3F2FD))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Editing Message", color = Color(0xFF1976D2), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(
                            text = originalEditMessage,
                            color = Color.Gray,
                            maxLines = 1,
                            fontSize = 12.sp,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onCancelEdit) {
                        Icon(Icons.Default.Close, "Cancel", tint = Color(0xFF1976D2))
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp, max = 120.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(
                            width = 1.dp,
                            color = Color(0xFFDDE3EA),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides textLayoutDirection) {
                        BasicTextField(
                            value = currentText,
                            onValueChange = { if (isEditing) onEditMessageChange(it) else onMessageChange(it) },
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 16.dp, top = 10.dp, bottom = 10.dp),
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                                textDirection = TextDirection.Content
                            ),
                            cursorBrush = SolidColor(V0Emerald),
                            decorationBox = { inner ->
                                if (currentText.isEmpty()) {
                                    Text(
                                        text = "Message",
                                        color = Color(0xFFADB5BD),
                                        fontFamily = Poppins,
                                        fontSize = 14.sp
                                    )
                                }
                                inner()
                            },
                            maxLines = 5
                        )
                    }

                    // Attach icon
                    IconButton(onClick = { showAttachmentMenu = !showAttachmentMenu }) {
                        Icon(Icons.Default.AttachFile, "Attach", tint = Color(0xFF94A3B8), modifier = Modifier.rotate(-45f))
                    }

                    // Camera icon
                    IconButton(onClick = { showAttachmentMenu = false; onCameraClick() }) {
                        Icon(Icons.Default.CameraAlt, "Camera", tint = Color(0xFF94A3B8))
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Send / Confirm button
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(V0Emerald)
                        .clickable { onSendClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isEditing) Icons.Default.Check else Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
@Composable
fun AttachmentOption(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Color.White)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 12.sp, color = V0TextGray, fontFamily = Poppins)
    }
}
@Composable
fun MessageDateHeader(msgDate: LocalDate) {
    val today = LocalDate.now()
    val dateLabel = when (msgDate) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> msgDate.format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.getDefault()))
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp, top = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(color = Color(0xFFE2E8F0).copy(alpha = 0.6f), shape = RoundedCornerShape(12.dp)) {
            Text(
                text = dateLabel,
                fontSize = 12.sp,
                color = V0TextGray,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}
@Composable
fun DirectoryCoachCard(coach: UserModel, onClick: () -> Unit) {
    Surface(color = V0Surface, shape = RoundedCornerShape(16.dp), shadowElevation = 2.dp, modifier = Modifier
        .fillMaxWidth()
        .clickable { onClick() }) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(52.dp).clip(CircleShape).background(Color(0xFFE2E8F0)), contentAlignment = Alignment.Center) {
                if (coach.profileImageUrl.isNotEmpty()) {
                    AsyncImage(model = coach.profileImageUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                } else {
                    Text(coach.name.firstOrNull()?.toString() ?: "?", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = V0TextGray)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(coach.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                Text(coach.specialty.ifEmpty { "Coach" }, fontSize = 14.sp, color = V0Emerald)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.LightGray)
        }
    }
}
@Composable
fun InboxChatCard(
    room: ChatRoom,
    currentUid: String,
    isCoachContact: Boolean,
    liveName: String,
    liveImageUrl: String,
    onClick: (String, String) -> Unit
) {
    val otherUid = room.participants.find { it != currentUid } ?: ""

    val timeString = if (room.lastMessageTime > 0) {
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(room.lastMessageTime))
    } else ""

    val myUnreadCount = room.unreadCounts[currentUid] ?: 0
    val displayUnreadCount = if (myUnreadCount > 99) "99+" else myUnreadCount.toString()

    val badgeColor = if (isCoachContact) V0Emerald else Color(0xFF3B82F6)
    val badgeText = if (isCoachContact) "Coach" else "User"

    val displayMessage = when {
        room.lastMessage.isEmpty() -> "Tap to chat"
        room.lastMessageSenderId == currentUid -> "You: ${room.lastMessage}"
        room.lastMessageSenderId.isNotEmpty() -> {
            // Use the liveName here!
            val firstName = liveName.split(" ").firstOrNull() ?: liveName
            "$firstName: ${room.lastMessage}"
        }
        else -> room.lastMessage
    }

    Surface(color = V0Surface, modifier = Modifier
        .fillMaxWidth()
        .clickable { onClick(otherUid, liveName) }) { // Pass liveName to the click handler
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(52.dp).clip(CircleShape).background(Color(0xFFE2E8F0)), contentAlignment = Alignment.Center) {
                if (liveImageUrl.isNotEmpty()) {
                    AsyncImage(model = liveImageUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                } else {
                    Text(liveName.firstOrNull()?.toString() ?: "?", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = V0TextGray)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Use liveName for the main text
                        Text(liveName, fontSize = 16.sp, fontWeight = if (myUnreadCount > 0) FontWeight.Bold else FontWeight.Bold, color = V0TextDark)
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(color = badgeColor.copy(alpha = 0.08f), shape = RoundedCornerShape(8.dp)) {
                            Text(badgeText, color = badgeColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }

                    Text(timeString, fontSize = 12.sp, color = if (myUnreadCount > 0) V0Emerald else V0TextGray, fontWeight = if (myUnreadCount > 0) FontWeight.Bold else FontWeight.Normal)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {

                    Text(
                        text = displayMessage,
                        fontSize = 14.sp,
                        color = if (myUnreadCount > 0) V0TextDark else V0TextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (myUnreadCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(V0Emerald),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = displayUnreadCount,
                                fontSize = if (myUnreadCount > 99) 11.sp else 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun LazyItemScope.ChatMessageItem(
    msg: ChatMessage,
    isMe: Boolean,
    timeStr: String,
    isSelectMode: Boolean,
    isSelected: Boolean,
    onLongClick: () -> Unit,
    onClick: () -> Unit,
    onMediaClick: (Int, ChatMessage) -> Unit
) {
    val alignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart

    val bubbleColor = if (isSelected) {
        Color(0xFFD1FAE5)
    } else {
        if (isMe) V0Emerald else Color(0xFFE2E8F0)
    }

    val textColor = if (isMe && !isSelected) Color.White else V0TextDark

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .animateItem(
                fadeInSpec = tween(500),
                fadeOutSpec = tween(500),
                placementSpec = spring(stiffness = Spring.StiffnessLow)
            )
            .background(if (isSelected) Color(0xFF10B981).copy(alpha = 0.05f) else Color.Transparent),
        contentAlignment = alignment
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(
                    start = if (isMe) 0.dp else 6.dp,
                    end = if (isMe) 12.dp else 0.dp,
                    top = 4.dp,
                    bottom = 4.dp
                ),
            horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Bottom
        ) {

            // --- MESSAGE CONTENT COLUMN ---
            Column(horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
                Surface(
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isMe) 16.dp else 4.dp,
                        bottomEnd = if (isMe) 4.dp else 16.dp
                    ),
                    color = bubbleColor,
                    shadowElevation = if (isSelected) 0.dp else 1.dp,
                    modifier = Modifier.pointerInput(isSelectMode, isSelected) {
                        detectTapGestures(
                            onLongPress = { onLongClick() },
                            onTap = { if (isSelectMode) onClick() }
                        )
                    }
                ) {
                    Column {
                        // ---> NEW: Call Log UI <---
                        if (msg.type == "call") {
                            val isMissed = !isMe && (msg.callStatus == "declined" || msg.callStatus == "no_response")
                            val isUnanswered = isMe && (msg.callStatus == "declined" || msg.callStatus == "no_response")

                            val title = if (isMissed) {
                                if (msg.isVideoCall) "Missed video call" else "Missed voice call"
                            } else {
                                if (msg.isVideoCall) "Video call" else "Voice call"
                            }

                            val subtitle = if (isMissed || isUnanswered) {
                                if (isMissed) "" else "No answer"
                            } else {
                                val mins = msg.callDuration / 60
                                val secs = msg.callDuration % 60
                                when {
                                    mins > 0 && secs > 0 -> "$mins mins $secs secs"
                                    mins > 0 -> "$mins mins"
                                    else -> "$secs secs"
                                }
                            }

                            val icon = if (msg.isVideoCall) Icons.Default.Videocam else Icons.Default.Call
                            val iconBgColor = if (isMissed) Color(0xFFE53935) else Color.White.copy(alpha = 0.15f)
                            val iconColor = if (isMissed) Color.White else textColor

                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(40.dp).clip(CircleShape).background(iconBgColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, null, tint = iconColor, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(title, color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = Poppins)
                                    if (subtitle.isNotEmpty()) {
                                        Text(subtitle, color = textColor.copy(alpha = 0.7f), fontSize = 14.sp, fontFamily = Poppins)
                                    }
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                            }
                        }
                        // ---> ORIGINAL: Media and Text UI <---
                        else {
                            if (msg.mediaUrls.isNotEmpty()) {
                                MediaGrid(
                                urls = msg.mediaUrls,
                                types = msg.mediaTypes,
                                onMediaClick = { clickedIndex ->
                                    if (isSelectMode) onClick() else onMediaClick(clickedIndex, msg)
                                },
                                onLongClick = { onLongClick() }
                            )
                        }

                            if (msg.text.isNotEmpty()) {
                                val isArabicText = isArabic(msg.text)
                                Text(
                                    text = msg.text,
                                    color = textColor,
                                    fontSize = 16.sp,
                                    fontFamily = if (isArabicText) Tajawal else Poppins,
                                    textAlign = if (isArabicText) TextAlign.End else TextAlign.Start,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // --- FOOTER ---
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (msg.isEdited) {
                        Text("Edited • ", fontSize = 10.sp, fontStyle = FontStyle.Italic, color = V0TextGray, fontFamily = Poppins)
                    }
                    Text(timeStr, fontSize = 10.sp, color = V0TextGray, fontFamily = Poppins)

                    if (isMe) {
                        Spacer(modifier = Modifier.width(4.dp))
                        when (msg.status) {
                            0 -> Icon(Icons.Default.Check, "Sent", modifier = Modifier.size(13.dp), tint = Color.Gray)
                            1 -> Icon(Icons.Default.DoneAll, "Delivered", modifier = Modifier.size(13.dp), tint = Color.Gray)
                            2 -> Icon(Icons.Default.DoneAll, "Read", modifier = Modifier.size(13.dp), tint = Color(0xFF00B8D4))
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun TypingBubble() {
    AnimatedVisibility(
        visible = true,
        enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
        exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 0.dp, bottom = 6.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = 4.dp,
                    bottomEnd = 16.dp
                ),
                color = Color(0xFFE2E8F0)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val transition = rememberInfiniteTransition(label = "typing_anim")
                    for (i in 0 until 3) {
                        val yOffset by transition.animateFloat(
                            initialValue = 0f,
                            targetValue = -5f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 300, delayMillis = i * 150, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "dot_bounce"
                        )
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .offset(y = yOffset.dp)
                                .clip(CircleShape)
                                .background(Color.Gray.copy(alpha = 0.7f))
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun MediaLoadingSpinner(upload: UploadingMessage) {
    LocalContext.current

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        Surface(
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 4.dp),
            color = Color(0xFFE2E8F0), // Background color while loading
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth(0.8f) // Same width as regular messages
        ) {
            Box(modifier = Modifier.height(240.dp)) {
                // 1. PREVIEW OF LOCAL MEDIA
                // We use the same MediaGrid logic but with the local file paths
                val placeholderTypes = List(upload.filePaths.size) { upload.mediaType }
                MediaGrid(
                    urls = upload.filePaths, // These are local absolute paths
                    types = placeholderTypes,
                    onMediaClick = {}, // Disabled while uploading
                    onLongClick = {}
                )

                // 2. SEMI-TRANSPARENT DARK OVERLAY
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                )

                // 3. CENTERED CIRCULAR PROGRESS
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .align(Alignment.Center),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { upload.progress },
                        modifier = Modifier.size(40.dp),
                        color = Color.White,
                        strokeWidth = 3.dp,
                        trackColor = Color.White.copy(alpha = 0.2f)
                    )

                    // Optional: Show a small "X" or icon in the middle?
                    // For now, let's keep it clean like Telegram.
                }

                // 4. UPLOAD STATS (Bottom Right)
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    val progressPercent = (upload.progress * 100).toInt()
                    Text(
                        text = "$progressPercent%",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun FullScreenMediaViewer(message: ChatMessage, initialIndex: Int, onDismiss: () -> Unit) {
    val context = LocalContext.current

    val pagerState = androidx.compose.foundation.pager.rememberPagerState(
        initialPage = initialIndex,
        pageCount = { message.mediaUrls.size }
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        var isVisible by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { isVisible = true }

        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn(tween(300)),
            exit = fadeOut(tween(200))
        ) {
            Box(modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)) {

                // 2. HorizontalPager for the classic left/right swipe gallery
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    beyondViewportPageCount = 1
                ) { page ->
                    val url = message.mediaUrls[page]
                    val isVideo = message.mediaTypes[page] == "video"
                    val isFocused = pagerState.currentPage == page

                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (isVideo) {
                            // 2. Pass the focus state to the player
                            ChatVideoPlayer(videoUrl = url, isFocused = isFocused, modifier = Modifier.fillMaxSize())
                        } else {
                            ZoomableImage(
                                filePath = url,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
                // 3. Header Overlay
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.background(Color.Black.copy(0.4f), CircleShape)
                    ) {
                        Icon(Icons.Default.Close, "Close", tint = Color.White)
                    }
                    // 4. Accurate numbering
                    Text(
                        text = "${pagerState.currentPage + 1} / ${message.mediaUrls.size}",
                        color = Color.White,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = {
                            downloadMediaToDevice(
                                context,
                                message.mediaUrls[pagerState.currentPage],
                                message.mediaTypes[pagerState.currentPage] == "video"
                            )
                        },
                        modifier = Modifier.background(Color.Black.copy(0.4f), CircleShape)
                    ) {
                        Icon(Icons.Default.Download, "Save", tint = Color.White)
                    }
                }
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserSearchDialog(
    users: List<UserModel>,
    onDismiss: () -> Unit,
    onUserClick: (UserModel) -> Unit
) {
    var query by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f),
            shape = RoundedCornerShape(16.dp),
            color = V0Surface
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Find Users", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, null) }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search by name", fontFamily = Poppins, color = Color.Gray)},
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val filtered = users.filter { it.name.contains(query, ignoreCase = true) }
                    items(filtered) { user ->
                        Surface(
                            color = V0Background,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUserClick(user) }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE2E8F0)), contentAlignment = Alignment.Center) {
                                    if (user.profileImageUrl.isNotEmpty()) {
                                        coil.compose.AsyncImage(
                                            model = user.profileImageUrl,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                                        )
                                    } else {
                                        Text(user.name.firstOrNull()?.toString()?.uppercase() ?: "?", fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(user.name, fontWeight = FontWeight.Bold, color = V0TextDark)
                                    Text("${if(user.age > 0) user.age else "--"} yrs • ${user.gender.ifEmpty { "Unspecified" }}", fontSize = 12.sp, color = V0TextDark)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun UserProfileScreen(
    user: UserModel,
    onCloseClick: () -> Unit,
    onMessageClick: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = V0Surface) {
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onCloseClick) { Icon(Icons.Default.Close, contentDescription = "Close") }
            }

            Box(modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(Color(0xFFE2E8F0)), contentAlignment = Alignment.Center) {

                if (user.profileImageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = user.profileImageUrl,
                        contentDescription = "Profile Picture",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                    )
                } else {
                    Text(text = user.name.firstOrNull()?.toString() ?: "?", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = V0TextGray)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(user.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
            Spacer(modifier = Modifier.height(8.dp))

            Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFF3B82F6).copy(alpha = 0.1f)) {
                Text(text = "Community User", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontSize = 14.sp, color = Color(0xFF3B82F6), fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Age", color = V0TextGray, fontSize = 20.sp)
                    Text("${if(user.age > 0) user.age else "--"}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Gender", color = V0TextGray, fontSize = 20.sp)
                    Text(user.gender.ifEmpty { "--" }, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Goal", color = V0TextGray, fontSize = 20.sp)
                    Text(user.goal.ifEmpty { "--" }, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = onMessageClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Message User", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
@Composable
fun MediaGrid(
    urls: List<String>,
    types: List<String>,
    onMediaClick: (Int) -> Unit,
    onLongClick: (Int) -> Unit
) {
    val count = urls.size
    val gridHeight = 260.dp // Slightly increased for better layout

    Column(modifier = Modifier
        .fillMaxWidth()
        .height(gridHeight)
        .clip(RoundedCornerShape(12.dp))) {
        when (count) {
            1 -> MediaGridItem(urls[0], types[0] == "video", Modifier.fillMaxSize(), { onMediaClick(0) }, { onLongClick(0) })
            2 -> {
                Row(modifier = Modifier.weight(1f)) {
                    MediaGridItem(urls[0], types[0] == "video", Modifier
                        .weight(1f)
                        .fillMaxHeight(), { onMediaClick(0) }, { onLongClick(0) })
                    Spacer(modifier = Modifier.width(2.dp))
                    MediaGridItem(urls[1], types[1] == "video", Modifier
                        .weight(1f)
                        .fillMaxHeight(), { onMediaClick(1) }, { onLongClick(1) })
                }
            }
            3 -> {
                MediaGridItem(urls[0], types[0] == "video", Modifier
                    .weight(0.6f)
                    .fillMaxWidth(), { onMediaClick(0) }, { onLongClick(0) })
                Spacer(modifier = Modifier.height(2.dp))
                Row(modifier = Modifier.weight(0.4f)) {
                    MediaGridItem(urls[1], types[1] == "video", Modifier
                        .weight(1f)
                        .fillMaxHeight(), { onMediaClick(1) }, { onLongClick(1) })
                    Spacer(modifier = Modifier.width(2.dp))
                    MediaGridItem(urls[2], types[2] == "video", Modifier
                        .weight(1f)
                        .fillMaxHeight(), { onMediaClick(2) }, { onLongClick(2) })
                }
            }
            else -> {
                Row(modifier = Modifier.weight(1f)) {
                    MediaGridItem(urls[0], types[0] == "video", Modifier
                        .weight(1f)
                        .fillMaxHeight(), { onMediaClick(0) }, { onLongClick(0) })
                    Spacer(modifier = Modifier.width(2.dp))
                    MediaGridItem(urls[1], types[1] == "video", Modifier
                        .weight(1f)
                        .fillMaxHeight(), { onMediaClick(1) }, { onLongClick(1) })
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(modifier = Modifier.weight(1f)) {
                    MediaGridItem(urls[2], types[2] == "video", Modifier
                        .weight(1f)
                        .fillMaxHeight(), { onMediaClick(2) }, { onLongClick(2) })
                    Spacer(modifier = Modifier.width(2.dp))

                    // Fixed "+X" Logic: The overlay is now part of the item click area
                    Box(modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()) {
                        MediaGridItem(urls[3], types[3] == "video", Modifier.fillMaxSize(), { onMediaClick(3) }, { onLongClick(3) })
                        if (count > 4) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.5f))
                                    .clickable { onMediaClick(3) }, // Ensure the text overlay triggers the click
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "+${count - 4}", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, fontFamily = Poppins)
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun MediaGridItem(
    url: String,
    isVideo: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val context = LocalContext.current
    val imageLoader = remember(context) {
        coil.ImageLoader.Builder(context)
            .components { add(VideoFrameDecoder.Factory()) }
            .build()
    }
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnLongClick by rememberUpdatedState(onLongClick)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { currentOnClick() },
                    onLongPress = { currentOnLongClick() }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        coil.compose.AsyncImage(
            model = ImageRequest.Builder(context)
                .data(if (isVideo && url.startsWith("http")) url.replace(".mp4", ".jpg") else url)
                .crossfade(true)
                .build(),
            imageLoader = imageLoader,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (isVideo) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(20.dp)) }
        }
    }
}
// ==========================
// SECTION 10: Animations & Video Players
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