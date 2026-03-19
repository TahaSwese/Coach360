package com.example.coach360.ui.coaches

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.R
import com.example.coach360.data.models.ChatRoom
import com.example.coach360.data.models.UserModel
import com.example.coach360.ui.about.AboutActivity
import com.example.coach360.ui.ai.ChefActivity
import com.example.coach360.ui.chat.ChatViewModel
import com.example.coach360.ui.components.BottomNavScreen
import com.example.coach360.ui.components.CoachBottomBar
import com.example.coach360.ui.components.*
import com.example.coach360.ui.dashboard.MainActivity
import com.example.coach360.ui.reports.ReportsActivity
import com.example.coach360.utils.UserStore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CoachesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val userStore = UserStore(this)

        setContent {
            MaterialTheme {
                // Fetch current user's name from local store so we can pass it to the chat
                var currentUserName by remember { mutableStateOf("User") }
                var isCoach by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    val data = userStore.userFlow.first()
                    currentUserName = data.username

                    // Check Firestore to see if logged-in user is a coach
                    val uid = FirebaseAuth.getInstance().currentUser?.uid
                    if (uid != null) {
                        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                            .collection("Users").document(uid).get()
                            .addOnSuccessListener { doc ->
                                isCoach = doc.getString("role") == "coach"
                            }
                    }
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
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    // UI States
    var showFindCoaches by remember { mutableStateOf(false) } // Toggle for Users
    var searchQuery by remember { mutableStateOf("") }

    // Navigation States
    var selectedCoachProfile by remember { mutableStateOf<UserModel?>(null) }

    // Active Chat State
    var activeChatRoomId by remember { mutableStateOf<String?>(null) }
    var activeChatOtherUserName by remember { mutableStateOf("") }
    var activeChatOtherUserUid by remember { mutableStateOf("") }

    // Fetch coaches immediately if it's a regular user
    LaunchedEffect(isCoach) {
        if (!isCoach) {
            chatViewModel.fetchAvailableCoaches()
        }
    }

    // --- HANDLE BACK PRESS ---
    BackHandler {
        if (activeChatRoomId != null) {
            activeChatRoomId = null // Close chat
        } else if (selectedCoachProfile != null) {
            selectedCoachProfile = null // Close profile
        } else {
            onBackClick() // Go to Dashboard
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
                                modifier = Modifier.size(50.dp).clip(CircleShape).background(V0Emerald.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = "Messages", tint = V0Emerald)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Messages", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                                Text(if (isCoach) "Coach Dashboard" else "Connect & Learn", fontSize = 14.sp, color = V0TextGray)
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = V0TextDark)
                        }
                    }
                )
            },
            bottomBar = {
                CoachBottomBar(BottomNavScreen.COACHES, onNavigateHome, onNavigateReports, onNavigateChef, {}, onNavigateAbout)
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {

                // --- TOGGLE TABS (ONLY FOR COMMUNITY USERS) ---
                if (!isCoach) {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(V0Surface).padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showFindCoaches = false },
                            colors = ButtonDefaults.buttonColors(containerColor = if (!showFindCoaches) V0Emerald else Color(0xFFE2E8F0)),
                            modifier = Modifier.weight(1f).height(45.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("My Chats", color = if (!showFindCoaches) V0Surface else V0TextDark) }

                        Button(
                            onClick = { showFindCoaches = true },
                            colors = ButtonDefaults.buttonColors(containerColor = if (showFindCoaches) V0Emerald else Color(0xFFE2E8F0)),
                            modifier = Modifier.weight(1f).height(45.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Find Coaches", color = if (showFindCoaches) V0Surface else V0TextDark) }
                    }
                }

                // --- SEARCH BAR ---
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).height(50.dp),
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
                        val filteredInbox = inbox.filter {
                            val otherName = it.participantNames.find { name -> name != currentUserName } ?: "Unknown"
                            otherName.contains(searchQuery, true)
                        }

                        if (filteredInbox.isEmpty()) {
                            item {
                                Text("No messages yet.", color = Color.Gray, modifier = Modifier.padding(16.dp))
                            }
                        } else {
                            items(filteredInbox) { room ->
                                InboxChatCard(
                                    room = room,
                                    currentUid = currentUid,
                                    currentUserName = currentUserName,
                                    onClick = { otherUid, otherName ->
                                        activeChatOtherUserUid = otherUid
                                        activeChatOtherUserName = otherName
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

    // --- PROFILE DIALOG OVERLAY ---
    if (selectedCoachProfile != null) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { selectedCoachProfile = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxWidth(0.92f).fillMaxHeight(0.9f), shape = RoundedCornerShape(16.dp)) {
                CoachProfileScreen(
                    coach = selectedCoachProfile!!,
                    onCloseClick = { selectedCoachProfile = null },
                    onMessageClick = {
                        // Generate the unique Chat ID and open the Chat Screen
                        val chatId = chatViewModel.generateChatId(selectedCoachProfile!!.uid)
                        activeChatOtherUserUid = selectedCoachProfile!!.uid
                        activeChatOtherUserName = selectedCoachProfile!!.name
                        activeChatRoomId = chatId

                        selectedCoachProfile = null // Close profile dialog
                    }
                )
            }
        }
    }
}

// ==============================================
// SUB-COMPONENTS FOR COACHES ACTIVITY
// ==============================================

@Composable
fun DirectoryCoachCard(coach: UserModel, onClick: () -> Unit) {
    Surface(color = V0Surface, shape = RoundedCornerShape(16.dp), shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(52.dp).clip(CircleShape).background(Color(0xFFE2E8F0)), contentAlignment = Alignment.Center) {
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
fun InboxChatCard(room: ChatRoom, currentUid: String, currentUserName: String, onClick: (String, String) -> Unit) {
    // Figure out the other person's name and UID
    val otherUid = room.participants.find { it != currentUid } ?: ""
    val otherName = room.participantNames.find { it != currentUserName } ?: "User"

    // Format Timestamp
    val timeString = if (room.lastMessageTime > 0) {
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(room.lastMessageTime))
    } else ""

    Surface(color = V0Surface, modifier = Modifier.fillMaxWidth().clickable { onClick(otherUid, otherName) }) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(52.dp).clip(CircleShape).background(Color(0xFFE2E8F0)), contentAlignment = Alignment.Center) {
                Text(otherName.firstOrNull()?.toString() ?: "?", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = V0TextGray)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(otherName, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = V0TextDark)
                    Text(timeString, fontSize = 12.sp, color = V0TextGray)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(room.lastMessage.ifEmpty { "Tap to chat" }, fontSize = 14.sp, color = V0TextGray, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

// ==============================================
// THE REAL-TIME CHAT SCREEN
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


    // Tell ViewModel to start listening to this specific room
    LaunchedEffect(chatId) {
        viewModel.listenToMessages(chatId)
        viewModel.listenToOtherUserOnlineStatus(otherUid)
    }

    Scaffold(
        containerColor = V0Background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = V0Surface),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFE2E8F0)), contentAlignment = Alignment.Center) {
                            Text(otherUserName.firstOrNull()?.toString() ?: "?", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextGray)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(otherUserName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)

                            // REAL TIME STATUS
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(8.dp).clip(CircleShape)
                                        .background(if (isOtherUserOnline) V0Emerald else Color.Gray)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isOtherUserOnline) "Online" else "Offline",
                                    fontSize = 12.sp, color = V0TextGray
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = V0TextDark) }
                }
            )
        },
        bottomBar = {
            Surface(color = V0Surface, shadowElevation = 8.dp) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(25.dp),
                        placeholder = { Text("Type a message...", color = V0TextGray, fontSize = 14.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = V0Surface, unfocusedContainerColor = V0Surface,
                            focusedBorderColor = V0Emerald, unfocusedBorderColor = Color(0xFFE2E8F0)
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier.size(46.dp).clip(CircleShape).background(V0Emerald.copy(alpha = 0.8f))
                            .clickable {
                                if (messageText.isNotBlank()) {
                                    viewModel.sendMessage(chatId, messageText.trim(), otherUid, otherUserName, myUserName)
                                    messageText = ""
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Send, "Send", tint = V0Surface, modifier = Modifier.size(20.dp).padding(start = 2.dp, bottom = 2.dp))
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            reverseLayout = false // You can change to true if you want bottom-to-top scrolling
        ) {
            items(messages) { msg ->
                val isMe = msg.senderId == currentUid
                val alignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
                val bubbleColor = if (isMe) V0Emerald else Color(0xFFE2E8F0)
                val textColor = if (isMe) V0Surface else V0TextDark

                val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(msg.timestamp))

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = alignment) {
                    Row(
                        modifier = Modifier.fillMaxWidth(0.85f),
                        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        if (!isMe) {
                            Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFCBD5E1)), contentAlignment = Alignment.Center) {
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
                            Text(timeStr, fontSize = 11.sp, color = V0TextGray, modifier = Modifier.padding(horizontal = 4.dp))
                        }
                    }
                }
            }
        }
    }
}