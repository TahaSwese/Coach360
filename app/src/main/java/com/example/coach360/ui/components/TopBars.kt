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
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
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
import com.example.coach360.language.AppTextLayout
import com.example.coach360.language.LanguageManager
import com.example.coach360.language.appstrings
import com.example.coach360.theme.ThemeColors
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
                fontFamily = AppFont,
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
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent // Stops it from glitching when you scroll!
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileTopBar(onBack: () -> Unit) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                appstrings.yourProfileSub,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = AppFont,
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
        title = appstrings.navNearbyLocations,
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
                    Dialog(onDismissRequest = { showDialog = false }) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth(0.95f)
                                    .wrapContentHeight(),
                                shape = RoundedCornerShape(20.dp),
                                color = ThemeColors.Surface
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
                                            appstrings.navInfoTitle,
                                            fontFamily = Tajawal,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 22.sp,
                                            color = Color(0xFF00897B)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = appstrings.navInfoMsg,
                                        fontSize = 15.sp,
                                        fontFamily = Tajawal,
                                        fontWeight = FontWeight.Bold,
                                        color = ThemeColors.TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    TextButton(
                                        onClick = { showDialog = false },
                                        modifier = Modifier.align(Alignment.Start)
                                    ) {
                                        Text(
                                            appstrings.chatOk,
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
                            .border(3.dp, ThemeColors.Surface.copy(alpha = 0.8f), CircleShape),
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
                        color = V0TextDark,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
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
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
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
                            text = appstrings.mainName,
                            fontSize = 15.sp,
                            fontFamily = AppFont,
                            color = V0TextDark,
                            fontWeight = FontWeight.Medium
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

                HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFC6C6C6))
            }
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
    onVideoCallClick: (Boolean) -> Unit,
    onClearChatClick: () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val showAvatarPreview = remember { mutableStateOf(false) }
        var showClearDialog by remember { mutableStateOf(false) }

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
                                .border(3.dp, ThemeColors.Surface.copy(alpha = 0.8f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (otherUserImage.isNotEmpty()) {
                                AsyncImage(
                                    model = otherUserImage,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                )
                            } else {
                                Icon(
                                    Icons.Default.Person,
                                    null,
                                    tint = Color(0xFFCBD5E1),
                                    modifier = Modifier.size(72.dp)
                                )
                            }
                        }
                        val isArabicText = isArabic(text = otherUserName)
                        Text(
                            text = otherUserName,
                            color = ThemeColors.TextPrimary,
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
                Column(
                    modifier = Modifier.padding(start = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = otherUserName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = V0TextDark,
                        fontFamily = AppFont,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 18.sp,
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
                                    text = appstrings.typing,
                                    fontSize = 12.sp,
                                    color = Color(0xFF1976D2),
                                    fontFamily = AppFont,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 12.sp,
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
                                    text = if (isOtherUserOnline) appstrings.online else appstrings.offline,
                                    fontSize = 12.sp,
                                    color = if (isOtherUserOnline) V0Emerald else Color.Red,
                                    fontFamily = if (LanguageManager.isArabic) Tajawal else Poppins,
                                    fontWeight = FontWeight.Normal,
                                    lineHeight = 12.sp,
                                    style = LocalTextStyle.current.copy(
                                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                                    )
                                )
                            }
                        }
                    }
                }
            },
            navigationIcon = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 4.dp)
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = V0TextDark)
                    }
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE2E8F0))
                            .clickable { showAvatarPreview.value = true },
                        contentAlignment = Alignment.Center
                    ) {
                        if (otherUserImage.isNotEmpty()) {
                            AsyncImage(
                                model = otherUserImage,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        } else {
                            Text(
                                otherUserName.firstOrNull()?.toString()?.uppercase() ?: "?",
                                fontSize = 17.sp,
                                fontFamily = AppFont,
                                fontWeight = FontWeight.Bold,
                                color = V0TextGray
                            )
                        }
                    }
                }
            },
            actions = {
                var showMenu by remember { mutableStateOf(false) }
                var showCallMenu by remember { mutableStateOf(false) }

                Box {
                    IconButton(onClick = { showCallMenu = true }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_phonecall),
                            contentDescription = "Call Options",
                            tint = V0TextDark,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = showCallMenu,
                        onDismissRequest = { showCallMenu = false },
                        modifier = Modifier.background(ThemeColors.Surface)
                    ) {
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_phonecall),
                                    contentDescription = null,
                                    tint = V0TextDark,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            text = {
                                Text(
                                    text = appstrings.chatVoiceCall,
                                    color = ThemeColors.TextPrimary,
                                    fontFamily = if (LanguageManager.isArabic) Tajawal else Poppins,
                                    fontSize = 14.sp
                                )
                            },
                            onClick = {
                                showCallMenu = false
                                onVideoCallClick(false)
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_videocall),
                                    contentDescription = null,
                                    tint = V0TextDark,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            text = {
                                Text(
                                    text = appstrings.chatVideoCall,
                                    color = ThemeColors.TextPrimary,
                                    fontFamily = if (LanguageManager.isArabic) Tajawal else Poppins,
                                    fontSize = 14.sp
                                )
                            },
                            onClick = {
                                showCallMenu = false
                                onVideoCallClick(true)
                            }
                        )
                    }
                }

                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu",
                            tint = V0TextDark
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier.background(ThemeColors.Surface)
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = appstrings.chatClearChat,
                                    color = ThemeColors.TextPrimary,
                                    fontFamily = if (LanguageManager.isArabic) Tajawal else Poppins,
                                    fontSize = 14.sp
                                )
                            },
                            onClick = {
                                showMenu = false
                                showClearDialog = true
                            }
                        )
                    }
                }
            }
        )
        if (showClearDialog) {
            AppTextLayout {
                Dialog(onDismissRequest = { showClearDialog = false }) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .wrapContentHeight(),
                        shape = RoundedCornerShape(20.dp),
                        color = ThemeColors.Surface
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = appstrings.chatClearChat,
                                fontFamily = if (LanguageManager.isArabic) Tajawal else Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = ThemeColors.TextPrimary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = appstrings.chatClearConfirmation,
                                fontFamily = if (LanguageManager.isArabic) Tajawal else Poppins,
                                fontSize = 15.sp,
                                color = ThemeColors.TextSecondary
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { showClearDialog = false }) {
                                    Text(
                                        text = appstrings.chatNoCancel,
                                        color = V0TextDark,
                                        fontFamily = if (LanguageManager.isArabic) Tajawal else Poppins,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                TextButton(
                                    onClick = {
                                        showClearDialog = false
                                        onClearChatClick()
                                    }
                                ) {
                                    Text(
                                        text = appstrings.chatYesDelete,
                                        color = Color.Red,
                                        fontFamily = if (LanguageManager.isArabic) Tajawal else Poppins,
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
}