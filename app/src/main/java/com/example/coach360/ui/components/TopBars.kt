package com.example.coach360.ui.components

import android.app.Activity
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import coil.compose.AsyncImage
import com.example.coach360.R
import java.io.File

// ==========================
// SECTION: TOP BARS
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
                        tint = Color(0xFF007BFF),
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