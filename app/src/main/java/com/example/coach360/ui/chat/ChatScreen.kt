package com.example.coach360.ui.chat

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.R
import com.example.coach360.data.models.ChatRoom
import com.example.coach360.data.models.UserModel
import com.example.coach360.ui.about.AboutActivity
import com.example.coach360.ui.ai.ChefActivity
import com.example.coach360.ui.components.*
import com.example.coach360.ui.dashboard.MainActivity
import com.example.coach360.ui.reports.ReportsActivity
import com.example.coach360.utils.UserStore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
// 2. MAIN SCREEN (INBOX & DIRECTORY)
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
                                Icon(Icons.Default.Chat, contentDescription = "Messages", tint = V0Emerald)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Messages", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                                Text(if (isCoach) "Coach Dashboard" else "User Dashboard", fontSize = 14.sp, color = V0TextGray)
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
                        ) { Text("My Chats", color = if (!showFindCoaches) V0Surface else V0TextDark) }

                        Button(
                            onClick = { showFindCoaches = true },
                            colors = ButtonDefaults.buttonColors(containerColor = if (showFindCoaches) V0Emerald else Color(0xFFE2E8F0)),
                            modifier = Modifier
                                .weight(1f)
                                .height(45.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Find Coaches", color = if (showFindCoaches) V0Surface else V0TextDark) }
                    }
                }

                // --- SEARCH BAR ---
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    placeholder = { Text("Search...", color = V0TextGray, fontSize = 14.sp) },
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
    // 3. DIALOGS & OVERLAYS
    // ==============================================

    // Coach Profile Overlay
    if (selectedCoachProfile != null) {
        androidx.compose.ui.window.Dialog(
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
        androidx.compose.ui.window.Dialog(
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
// 4. INBOX & DIRECTORY CARDS
// ==============================================

@Composable
fun DirectoryCoachCard(coach: UserModel, onClick: () -> Unit) {
    Surface(color = V0Surface, shape = RoundedCornerShape(16.dp), shadowElevation = 2.dp, modifier = Modifier
        .fillMaxWidth()
        .clickable { onClick() }) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Color(0xFFE2E8F0)), contentAlignment = Alignment.Center) {
                Text(coach.name.firstOrNull()?.toString() ?: "?", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = V0TextGray)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(coach.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = V0TextDark)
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
            Box(modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Color(0xFFE2E8F0)), contentAlignment = Alignment.Center) {
                // Use liveName for the avatar initial
                Text(liveName.firstOrNull()?.toString() ?: "?", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = V0TextGray)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Use liveName for the main text
                        Text(liveName, fontSize = 16.sp, fontWeight = if (myUnreadCount > 0) FontWeight.Bold else FontWeight.SemiBold, color = V0TextDark)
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

// ==============================================
// 5. THE REAL-TIME CHAT SCREEN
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
    var messageText by remember { mutableStateOf("") }
    val messages by viewModel.messages.collectAsState()
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val isOtherUserOnline by viewModel.otherUserStatus.collectAsState()
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    LaunchedEffect(chatId) {
        viewModel.listenToMessages(chatId)
        viewModel.listenToOtherUserOnlineStatus(otherUid)
        viewModel.markMessagesAsRead(chatId, otherUid)
    }

    LaunchedEffect(messages) {
        val hasUnread = messages.any { it.senderId == otherUid && it.status < 2 }
        if (hasUnread) {
            viewModel.markMessagesAsRead(chatId, otherUid)
        }
    }

    val closeAndGoBack = {
        viewModel.closeChat()
        onBackClick()
    }

    Scaffold(
        containerColor = V0Background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = V0Surface),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE2E8F0)), contentAlignment = Alignment.Center) {
                            Text(otherUserName.firstOrNull()?.toString() ?: "?", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextGray)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(otherUserName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isOtherUserOnline) V0Emerald else Color.Gray))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isOtherUserOnline) "Online" else "Offline", fontSize = 12.sp, color = V0TextGray)
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = closeAndGoBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = V0TextDark) }
                }
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Surface(color = V0Surface, shadowElevation = 8.dp) {
                Row(modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(25.dp),
                        placeholder = { Text("Message", color = V0TextGray, fontSize = 13.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = V0Surface, unfocusedContainerColor = V0Surface,
                            focusedBorderColor = V0Emerald, unfocusedBorderColor = Color(0xFFE2E8F0)
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(V0Emerald.copy(alpha = 0.8f))
                            .clickable {
                                if (messageText.isNotBlank()) {
                                    viewModel.sendMessage(
                                        chatId,
                                        messageText.trim(),
                                        otherUid,
                                        otherUserName,
                                        myUserName
                                    )
                                    messageText = ""
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = V0Surface, modifier = Modifier
                            .size(20.dp)
                            .padding(start = 2.dp, bottom = 2.dp))
                    }
                }
            }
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
            itemsIndexed(displayMessages) { index, msg ->
                val isMe = msg.senderId == currentUid
                val alignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
                val bubbleColor = if (isMe) V0Emerald else Color(0xFFE2E8F0)
                val textColor = if (isMe) V0Surface else V0TextDark
                val trueTime = msg.createdAt?.time ?: msg.timestamp
                val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(trueTime))

                // DATE HEADER LOGIC
                val msgDate = java.time.Instant.ofEpochMilli(trueTime).atZone(java.time.ZoneId.systemDefault()).toLocalDate()

                // Find the PREVIOUS chronological message (which is at index + 1 because displayMessages is reversed)
                val previousChronologicalMsg = if (index < displayMessages.size - 1) displayMessages[index + 1] else null
                val previousMsgDate = previousChronologicalMsg?.let {
                    val pTime = it.createdAt?.time ?: it.timestamp
                    java.time.Instant.ofEpochMilli(pTime).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                }

                val showDateHeader = previousChronologicalMsg == null || msgDate != previousMsgDate

                // WRAP BOTH IN A COLUMN (Fixes the reverse layout bug!)
                Column(modifier = Modifier.fillMaxWidth()) {

                    // 1. The Header
                    if (showDateHeader) {
                        val today = java.time.LocalDate.now()
                        val dateLabel = when (msgDate) {
                            today -> "Today"
                            today.minusDays(1) -> "Yesterday"
                            else -> msgDate.format(java.time.format.DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.getDefault()))
                        }
                        Box(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp, top = 8.dp), contentAlignment = Alignment.Center) {
                            Surface(color = Color(0xFFE2E8F0).copy(alpha = 0.6f), shape = RoundedCornerShape(12.dp)) {
                                Text(dateLabel, fontSize = 12.sp, color = V0TextGray, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                            }
                        }
                    }

                    // 2. The Message Bubble
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = alignment) {
                        Row(
                            modifier = Modifier.fillMaxWidth(0.85f),
                            horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            if (!isMe) {
                                Box(modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFCBD5E1)), contentAlignment = Alignment.Center) {
                                    Text(otherUserName.firstOrNull()?.toString() ?: "?", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = V0Surface)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Column(horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
                                Surface(
                                    shape = RoundedCornerShape(
                                        topStart = 16.dp, topEnd = 16.dp,
                                        bottomStart = if (isMe) 16.dp else 4.dp,
                                        bottomEnd = if (isMe) 4.dp else 16.dp
                                    ),
                                    color = bubbleColor
                                ) {
                                    Text(msg.text, color = textColor, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(timeStr, fontSize = 11.sp, color = V0TextGray, modifier = Modifier.padding(horizontal = 4.dp))
                                    if (isMe) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        when (msg.status) {
                                            0 -> Icon(Icons.Default.Check, "Sent", modifier = Modifier.size(16.dp), tint = Color.Gray)
                                            1 -> Icon(Icons.Default.DoneAll, "Delivered", modifier = Modifier.size(16.dp), tint = Color.Gray)
                                            2 -> Icon(Icons.Default.DoneAll, "Read", modifier = Modifier.size(16.dp), tint = Color(0xFF00B8D4))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }
}

// ==============================================
// 6. DIALOGS (User Search & Profiles)
// ==============================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserSearchDialog(
    users: List<UserModel>,
    onDismiss: () -> Unit,
    onUserClick: (UserModel) -> Unit
) {
    var query by remember { mutableStateOf("") }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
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
                    placeholder = { Text("Search by name...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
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
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE2E8F0)), contentAlignment = Alignment.Center) {
                                    Text(user.name.firstOrNull()?.toString() ?: "?", fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(user.name, fontWeight = FontWeight.Bold, color = V0TextDark)
                                    Text("${if(user.age > 0) user.age else "--"} yrs • ${user.gender.ifEmpty { "Unspecified" }}", fontSize = 12.sp, color = V0TextGray)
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
                Text(text = user.name.firstOrNull()?.toString() ?: "?", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = V0TextGray)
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

// ==============================================
// 7. PREVIEWS
// ==============================================
@Preview(showBackground = true, name = "Inbox Item Preview")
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
}