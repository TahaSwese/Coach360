package com.example.coach360.ui.chat

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.R
import com.example.coach360.data.models.UserModel
import com.example.coach360.ui.about.AboutActivity
import com.example.coach360.ui.ai.ChefActivity
import com.example.coach360.ui.components.*
import com.example.coach360.ui.components.Poppins
import com.example.coach360.ui.dashboard.MainActivity
import com.example.coach360.ui.reports.ReportsActivity
import com.example.coach360.utils.UserStore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.coach360.data.models.ChatMessage
import com.example.coach360.utils.copyUriToFile
import com.example.coach360.utils.isVideoUnder30Seconds

@Suppress("DEPRECATION")

class ChatScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val userStore = UserStore(this)

        setContent {
            MaterialTheme {
                var currentUserName by remember { mutableStateOf("User") }
                var isCoach by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    val data = userStore.userFlow.first()
                    currentUserName = data.username
                    isCoach = data.role == "coach"
                }

                CoachesScreen(
                    currentUserName = currentUserName,
                    isCoach = isCoach,
                    onBackClick = {
                        val intent = Intent(this, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        startActivity(intent)
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                        finish()
                    },
                    onNavigateHome = { nav(MainActivity::class.java) },
                    onNavigateReports = { nav(ReportsActivity::class.java) },
                    onNavigateAbout = { nav(AboutActivity::class.java) },
                    onNavigateChef = { nav(ChefActivity::class.java) }
                )
            }
        }
    }

    private fun <T> nav(clazz: Class<T>) {
        val intent = Intent(this, clazz)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }
}

// ==============================================
// 1. MAIN SCREEN
// ==============================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoachesScreen(
    currentUserName: String,
    isCoach: Boolean,
    onBackClick: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateReports: () -> Unit,
    onNavigateAbout: () -> Unit,
    onNavigateChef: () -> Unit
) {
    val chatViewModel: ChatViewModel = viewModel()
    val inbox by chatViewModel.inbox.collectAsState()
    val availableCoaches by chatViewModel.availableCoaches.collectAsState()
    val availableUsers by chatViewModel.availableUsers.collectAsState()
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    // UI States
    var showFindCoaches by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    // Dialog & Profile States
    var selectedCoachProfile by remember { mutableStateOf<UserModel?>(null) }
    var showUserSearchDialog by remember { mutableStateOf(false) }
    var selectedUserProfile by remember { mutableStateOf<UserModel?>(null) }

    // Active Chat State
    var activeChatRoomId by remember { mutableStateOf<String?>(null) }
    var activeChatOtherUserName by remember { mutableStateOf("") }
    var activeChatOtherUserUid by remember { mutableStateOf("") }

    // Fetch data immediately if it's a regular user
    LaunchedEffect(isCoach) {
        if (!isCoach) {
            chatViewModel.fetchAvailableCoaches()
            chatViewModel.fetchAvailableUsers()
        }
    }

    // --- HANDLE BACK PRESS ---
    BackHandler {
        if (activeChatRoomId != null) {
            chatViewModel.closeChat()
            activeChatRoomId = null
        } else if (selectedCoachProfile != null) {
            selectedCoachProfile = null
        } else if (selectedUserProfile != null) {
            selectedUserProfile = null
        } else if (showUserSearchDialog) {
            showUserSearchDialog = false
        } else {
            onBackClick()
        }
    }

    // --- VIEW ROUTING ---
    if (activeChatRoomId != null) {
        // SHOW LIVE CHAT SCREEN
        LiveChatScreen(
            chatId = activeChatRoomId!!,
            otherUid = activeChatOtherUserUid,
            otherUserName = activeChatOtherUserName,
            myUserName = currentUserName,
            viewModel = chatViewModel,
            onBackClick = { activeChatRoomId = null }
        )
    } else {
        // SHOW MAIN INBOX / DIRECTORY
        Scaffold(
            containerColor = V0Background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = V0Surface),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.offset(x = (-4).dp)) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(V0Emerald.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Messages", tint = V0Emerald)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Messages",fontFamily = Poppins, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                                Text(if (isCoach) "Coach Dashboard" else "User Dashboard",fontFamily = Poppins, fontSize = 14.sp, color = V0TextGray)
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = V0TextDark)
                        }
                    },
                    actions = {
                        // User Search Icon (Only for regular users)
                        if (!isCoach) {
                            IconButton(onClick = { showUserSearchDialog = true }) {
                                Icon(Icons.Default.PersonSearch, contentDescription = "Find Users", tint = BluePrimary, modifier = Modifier.scale(1.5f))
                            }
                        }
                    }
                )
            },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                Box(modifier = Modifier.navigationBarsPadding()) {
                    CoachBottomBar(
                        BottomNavScreen.COACHES,
                        onNavigateHome,
                        onNavigateReports,
                        onNavigateChef,
                        {},
                        onNavigateAbout
                    )
                }
            }
        ) { paddingValues ->
            Column(modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)) {

                // --- TOGGLE TABS (ONLY FOR COMMUNITY USERS) ---
                if (!isCoach) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(V0Surface)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showFindCoaches = false },
                            colors = ButtonDefaults.buttonColors(containerColor = if (!showFindCoaches) V0Emerald else Color(0xFFE2E8F0)),
                            modifier = Modifier
                                .weight(1f)
                                .height(45.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("My Chats",fontFamily = Poppins, color = if (!showFindCoaches) V0Surface else V0TextDark) }

                        Button(
                            onClick = { showFindCoaches = true },
                            colors = ButtonDefaults.buttonColors(containerColor = if (showFindCoaches) V0Emerald else Color(0xFFE2E8F0)),
                            modifier = Modifier
                                .weight(1f)
                                .height(45.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Find Coaches",fontFamily = Poppins, color = if (showFindCoaches) V0Surface else V0TextDark) }
                    }
                }

                // --- SEARCH BAR ---
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    placeholder = { Text("Search...",fontFamily = Poppins, color = V0TextGray, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, "Search", tint = V0TextGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = V0Surface, unfocusedContainerColor = V0Surface,
                        focusedBorderColor = V0Emerald, unfocusedBorderColor = Color(0xFFE2E8F0)
                    )
                )

                // --- LISTS ---
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (showFindCoaches) {
                        // SHOW DIRECTORY (Find Coaches)
                        val filteredCoaches = availableCoaches.filter { it.name.contains(searchQuery, true) }
                        items(filteredCoaches) { coach ->
                            DirectoryCoachCard(coach = coach, onClick = { selectedCoachProfile = coach })
                        }
                    } else {
                        // SHOW INBOX (My Chats)

                        // 1. Combine all users to get their LIVE profile names
                        val allUsers = availableCoaches + availableUsers

                        val filteredInbox = inbox.filter { room ->
                            val otherUid = room.participants.find { it != currentUid } ?: ""
                            val liveUser = allUsers.find { it.uid == otherUid }
                            val otherName = liveUser?.name ?: room.participantNames.find { name -> name != currentUserName } ?: "Unknown"
                            otherName.contains(searchQuery, true)
                        }

                        if (filteredInbox.isEmpty()) {
                            item {
                                Text("No messages yet", color = Color.Gray, modifier = Modifier.padding(16.dp))
                            }
                        } else {
                            items(filteredInbox) { room ->
                                val otherUid = room.participants.find { it != currentUid } ?: ""
                                val isCoachContact = availableCoaches.any { it.uid == otherUid }

                                // 2. Grab the live updated name to pass into the card
                                val liveUser = allUsers.find { it.uid == otherUid }
                                val liveName = liveUser?.name ?: room.participantNames.find { it != currentUserName } ?: "User"

                                InboxChatCard(
                                    room = room,
                                    currentUid = currentUid,
                                    isCoachContact = isCoachContact,
                                    liveName = liveName, // 3. Passing the Live Name
                                    onClick = { clickedUid, clickedName ->
                                        activeChatOtherUserUid = clickedUid
                                        activeChatOtherUserName = clickedName
                                        activeChatRoomId = room.chatId
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ==============================================
    // 2. DIALOGS & OVERLAYS
    // ==============================================

    // Coach Profile Overlay
    if (selectedCoachProfile != null) {
        Dialog(
            onDismissRequest = { selectedCoachProfile = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.9f), shape = RoundedCornerShape(16.dp)) {
                CoachProfileScreen(
                    coach = selectedCoachProfile!!,
                    onCloseClick = { selectedCoachProfile = null },
                    onMessageClick = {
                        val chatId = chatViewModel.generateChatId(selectedCoachProfile!!.uid)
                        activeChatOtherUserUid = selectedCoachProfile!!.uid
                        activeChatOtherUserName = selectedCoachProfile!!.name
                        activeChatRoomId = chatId
                        selectedCoachProfile = null
                    }
                )
            }
        }
    }

    // User Search Dialog
    if (showUserSearchDialog) {
        UserSearchDialog(
            users = availableUsers,
            onDismiss = { showUserSearchDialog = false },
            onUserClick = { clickedUser ->
                selectedUserProfile = clickedUser
                showUserSearchDialog = false
            }
        )
    }

    // User Profile Overlay
    if (selectedUserProfile != null) {
        Dialog(
            onDismissRequest = { selectedUserProfile = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.6f), shape = RoundedCornerShape(16.dp)) {
                UserProfileScreen(
                    user = selectedUserProfile!!,
                    onCloseClick = { selectedUserProfile = null },
                    onMessageClick = {
                        val chatId = chatViewModel.generateChatId(selectedUserProfile!!.uid)
                        activeChatOtherUserUid = selectedUserProfile!!.uid
                        activeChatOtherUserName = selectedUserProfile!!.name
                        activeChatRoomId = chatId
                        selectedUserProfile = null
                    }
                )
            }
        }
    }
}


// ==============================================
// 3. THE REAL-TIME CHAT SCREEN
// ==============================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveChatScreen(
    chatId: String,
    otherUid: String,
    otherUserName: String,
    myUserName: String,
    viewModel: ChatViewModel,
    onBackClick: () -> Unit
) {
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
    val context = LocalContext.current

    // States
    var messageText by remember { mutableStateOf("") }
    var selectedMediaMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var selectedMediaIndex by remember { mutableIntStateOf(0) }
    var messageToEdit by remember { mutableStateOf<ChatMessage?>(null) }
    var editMessageText by remember { mutableStateOf("") }
    var tempCameraFile by remember { mutableStateOf<java.io.File?>(null) }

    // ViewModel States
    val messages by viewModel.messages.collectAsState()
    val isOtherUserOnline by viewModel.otherUserStatus.collectAsState()
    val isTyping by viewModel.isOtherUserTyping.collectAsState()
    val messageLimit by viewModel.currentMessageLimit.collectAsState()
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val uploadingMessages by viewModel.uploadingMessages.collectAsState()

    // Effects
    LaunchedEffect(chatId) {
        viewModel.listenToMessages(chatId)
        viewModel.listenToOtherUserOnlineStatus(otherUid)
        viewModel.listenToTypingStatus(chatId, otherUid)
        viewModel.markMessagesAsRead(chatId, otherUid)
    }

    LaunchedEffect(messages) {
        val hasUnread = messages.any { it.senderId == otherUid && it.status < 2 }
        if (hasUnread) {
            viewModel.markMessagesAsRead(chatId, otherUid)
        }
    }

    // Launchers
    val cameraLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempCameraFile != null) {
            viewModel.sendMediaMessages(chatId, listOf(tempCameraFile!!.absolutePath), "image", otherUid, otherUserName, myUserName)
        }
    }

    val galleryImageLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia(maxItems = 20)
    ) { uris ->
        if (uris.isNotEmpty()) {
            val paths = uris.mapNotNull { copyUriToFile(context, it, "chat_img_", ".jpg") }
            viewModel.sendMediaMessages(chatId, paths, "image", otherUid, otherUserName, myUserName)
        }
    }

    val galleryVideoLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            if (isVideoUnder30Seconds(context, uri)) {
                val path = copyUriToFile(context, uri, "chat_vid_", ".mp4")
                if (path != null) {
                    android.widget.Toast.makeText(context, "Uploading Video...", android.widget.Toast.LENGTH_SHORT).show()
                    viewModel.sendMediaMessages(chatId, listOf(path), "video", otherUid, otherUserName, myUserName)
                }
            } else {
                android.widget.Toast.makeText(context, "Video must be 30 seconds or less", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    val closeAndGoBack = {
        viewModel.closeChat()
        onBackClick()
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        containerColor = Color(0xFFF8FAFC),
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            LiveChatTopBar(
                otherUserName = otherUserName,
                isOtherUserOnline = isOtherUserOnline,
                isTyping = isTyping,
                onBackClick = closeAndGoBack
            )
        },
        bottomBar = {
            ChatInputBar(
                messageText = messageText,
                editMessageText = editMessageText,
                isEditing = messageToEdit != null,
                originalEditMessage = messageToEdit?.text,
                onMessageChange = {
                    messageText = it
                    viewModel.userIsTyping(chatId)
                },
                onEditMessageChange = {
                    editMessageText = it
                    viewModel.userIsTyping(chatId)
                },
                onCancelEdit = {
                    messageToEdit = null
                    editMessageText = ""
                },
                onSendClick = {
                    if (messageToEdit != null && editMessageText.isNotBlank()) {
                        viewModel.editMessage(chatId, messageToEdit!!.messageId, editMessageText)
                        messageToEdit = null
                        editMessageText = ""
                    } else if (messageText.isNotBlank()) {
                        viewModel.sendMessage(chatId, messageText, otherUid, otherUserName, myUserName)
                        messageText = ""
                    }
                },
                onCameraClick = {
                    val file = java.io.File.createTempFile("camera_", ".jpg", context.externalCacheDir)
                    tempCameraFile = file
                    val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                    cameraLauncher.launch(uri)
                },
                onImageGalleryClick = {
                    galleryImageLauncher.launch(androidx.activity.result.PickVisualMediaRequest(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onVideoGalleryClick = {
                    galleryVideoLauncher.launch(androidx.activity.result.PickVisualMediaRequest(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.VideoOnly))
                }
            )
        }
    ) { paddingValues ->
        val displayMessages = messages.reversed()

        LazyColumn(
            state = listState,
            reverseLayout = true,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(uploadingMessages) { upload ->
            MediaLoadingSpinner(upload)
        }
            if (isTyping) {
                item { TypingBubble(otherUserName = otherUserName) }
            }

            itemsIndexed(displayMessages) { index, msg ->
                val isMe = msg.senderId == currentUid
                val trueTime = msg.createdAt?.time ?: msg.timestamp
                val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(trueTime))
                val msgDate = java.time.Instant.ofEpochMilli(trueTime).atZone(java.time.ZoneId.systemDefault()).toLocalDate()

                val previousChronologicalMsg = if (index < displayMessages.size - 1) displayMessages[index + 1] else null
                val previousMsgDate = previousChronologicalMsg?.let {
                    val pTime = it.createdAt?.time ?: it.timestamp
                    java.time.Instant.ofEpochMilli(pTime).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                }
                val showDateHeader = previousChronologicalMsg == null || msgDate != previousMsgDate

                Column(modifier = Modifier.fillMaxWidth()) {
                    if (showDateHeader) {
                        MessageDateHeader(msgDate = msgDate)
                    }

                    ChatMessageItem(
                        msg = msg,
                        isMe = isMe,
                        otherUserName = otherUserName,
                        timeStr = timeStr,
                        onCopyClick = { textToCopy ->
                            clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(textToCopy))
                            android.widget.Toast.makeText(context, "Copied!", android.widget.Toast.LENGTH_SHORT).show()
                        },
                        onEditClick = { clickedMsg ->
                            messageToEdit = clickedMsg
                            editMessageText = clickedMsg.text
                        },
                        onDeleteClick = { messageId ->
                            viewModel.deleteMessageForEveryone(chatId, messageId)
                        },
                        onMediaClick = { clickedIndex, clickedMsg ->
                            selectedMediaIndex = clickedIndex
                            selectedMediaMessage = clickedMsg
                        }
                    )
                }
            }

            if (messages.size >= messageLimit) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(
                            onClick = { viewModel.loadMoreMessages() },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF10B981))
                        ) {
                            Text("Load Older Messages", fontWeight = FontWeight.Bold, fontFamily = Poppins)
                        }
                    }
                }
            }
        }

        if (selectedMediaMessage != null) {
            FullScreenMediaViewer(
                message = selectedMediaMessage!!,
                initialIndex = selectedMediaIndex,
                onDismiss = { selectedMediaMessage = null }
            )
        }
    }
}
// ==============================================
// 4. PREVIEWS
// ==============================================

/*@Preview(showBackground = true, name = "Inbox Item Preview")
@Composable
fun InboxChatCardPreview() {
    MaterialTheme {
        val mockRoom = ChatRoom(
            chatId = "123",
            participants = listOf("me", "other"),
            participantNames = listOf("John Doe", "Coach Fathi"),
            lastMessage = "Hello! Are we still training today?",
            lastMessageTime = System.currentTimeMillis(),
            lastMessageSenderId = "other",
            unreadCounts = mapOf("me" to 121)
        )

        InboxChatCard(
            room = mockRoom,
            currentUid = "me",
            isCoachContact = true,
            liveName = "Coach Fathi",
            onClick = { _, _ -> }
        )
    }
}*/