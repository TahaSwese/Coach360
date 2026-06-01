package com.example.coach360.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.decode.VideoFrameDecoder
import coil.request.ImageRequest
import com.example.coach360.data.models.ChatMessage
import com.example.coach360.data.models.ChatRoom
import com.example.coach360.data.models.UploadingMessage
import com.example.coach360.data.models.UserModel
import com.example.coach360.utils.media.ZoomableImage
import com.example.coach360.utils.media.downloadMediaToDevice
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import kotlin.text.ifEmpty

// ==========================
// SECTION: THE CHAT SCREEN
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
fun AttachmentOption(icon: ImageVector, label: String, color: Color, onClick: () -> Unit) {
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
                                data = url,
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
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    coach: UserModel,
    onCloseClick: () -> Unit,
    onMessageClick: () -> Unit
) {
    val currentUserUid = FirebaseAuth.getInstance().currentUser?.uid
    var myRating by remember { mutableIntStateOf(0) }
    val firestore = FirebaseFirestore.getInstance()

    // Fetch my past rating if any
    LaunchedEffect(coach.uid) {
        if (currentUserUid != null) {
            try {
                val doc = firestore.collection("Users").document(coach.uid)
                    .collection("Reviews").document(currentUserUid).get().await()
                if (doc.exists()) {
                    myRating = doc.getLong("rating")?.toInt() ?: 0
                }
            } catch (_: Exception) {
                // Ignore failure
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = V0Surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Coach Profile", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                IconButton(onClick = onCloseClick) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = V0TextDark)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            // Profile Info
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box {
                    Box(
                        modifier = Modifier.size(96.dp).clip(CircleShape).background(Color(0xFFE2E8F0)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (coach.profileImageUrl.isNotEmpty()) {
                            AsyncImage(
                                model = coach.profileImageUrl,
                                contentDescription = "Profile Picture",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        } else {
                            Text(
                                text = coach.name.firstOrNull()?.toString() ?: "?",
                                fontSize = 36.sp, fontWeight = FontWeight.Bold, color = V0TextGray
                            )
                        }
                    }
                    if (coach.isOnline) {
                        Box(
                            modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-4).dp, y = (-4).dp).size(20.dp).clip(CircleShape).background(V0Emerald).border(3.dp, V0Surface, CircleShape)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(coach.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                Spacer(modifier = Modifier.height(8.dp))

                Surface(shape = RoundedCornerShape(16.dp), color = V0Emerald.copy(alpha = 0.1f)) {
                    Text(
                        text = coach.specialty.ifEmpty { "Fitness Coach" },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 14.sp, color = V0Emerald, fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = "Rating", tint = Color(0xFFFACC15), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    val formatRating = if (coach.reviewCount > 0) String.format(Locale.US, "%.1f", coach.rating) else "0.0"
                    Text(formatRating, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                    Text(" (${coach.reviewCount} reviews)", fontSize = 14.sp, color = V0TextGray)
                    Spacer(modifier = Modifier.width(24.dp))
                    Icon(Icons.Default.Schedule, contentDescription = "Experience", tint = V0TextGray, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(coach.experience.ifEmpty { "Certified" }, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            Spacer(modifier = Modifier.height(24.dp))

            // RATING SECTION
            if (currentUserUid != null) {
                Text("Rate this Coach", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (i in 1..5) {
                        val tint = if (i <= myRating) Color(0xFFFACC15) else Color.LightGray
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Star $i",
                            tint = tint,
                            modifier = Modifier.size(36.dp).clickable {
                                myRating = i
                                // Save to Firestore and recalculate average
                                firestore.runTransaction { transaction ->
                                    val coachRef = firestore.collection("Users").document(coach.uid)
                                    val reviewRef = coachRef.collection("Reviews").document(currentUserUid)

                                    val coachSnapshot = transaction.get(coachRef)
                                    val reviewSnapshot = transaction.get(reviewRef)

                                    val oldMyRating = if (reviewSnapshot.exists()) reviewSnapshot.getLong("rating")?.toInt() ?: 0 else 0
                                    val currentTotalRating = coachSnapshot.getDouble("rating") ?: 0.0
                                    val currentReviewCount = coachSnapshot.getLong("reviewCount")?.toInt() ?: 0

                                    val newReviewCount = if (oldMyRating == 0) currentReviewCount + 1 else currentReviewCount

                                    val totalPoints = (currentTotalRating * currentReviewCount) - oldMyRating + i
                                    val newAverage = totalPoints / newReviewCount.toDouble()

                                    transaction.set(reviewRef, mapOf("rating" to i, "timestamp" to System.currentTimeMillis()))
                                    transaction.update(coachRef, "rating", newAverage, "reviewCount", newReviewCount)
                                    null
                                }
                            }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                Spacer(modifier = Modifier.height(24.dp))
            }

            // About Section
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Badge, contentDescription = "About", tint = V0Emerald, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("About", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = coach.bio.ifEmpty { "This coach hasn't added a bio yet." },
                fontSize = 14.sp, color = V0TextGray, lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            Spacer(modifier = Modifier.height(24.dp))

            // Contact Info
            Text("Contact Information", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
            Spacer(modifier = Modifier.height(16.dp))

            // Email Box
            Surface(shape = RoundedCornerShape(12.dp), color = V0Background, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(V0Emerald.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Email, contentDescription = "Email", tint = V0Emerald, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Email", fontSize = 12.sp, color = V0TextGray)
                        Text(coach.email.ifEmpty { "Hidden" }, fontSize = 15.sp, color = V0TextDark, fontWeight = FontWeight.Medium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Phone Box
            Surface(shape = RoundedCornerShape(12.dp), color = V0Background, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(V0Emerald.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Call, contentDescription = "Phone", tint = V0Emerald, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Phone", fontSize = 12.sp, color = V0TextGray)
                        Text(coach.phone.ifEmpty { "Hidden" }, fontSize = 15.sp, color = V0TextDark, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // MESSAGE BUTTON (Starts Chat!)
            Button(
                onClick = onMessageClick,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = V0Emerald),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.ChatBubble, contentDescription = "Message", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Message Coach", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(24.dp))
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