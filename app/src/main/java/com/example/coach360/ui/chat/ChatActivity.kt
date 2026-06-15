@file:Suppress("DEPRECATION")
package com.example.coach360.ui.chat

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.example.coach360.base.BaseActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.R
import com.example.coach360.data.models.UserModel
import com.example.coach360.ui.gyms.GymNfcService
import com.example.coach360.ui.chef.ChefActivity
import com.example.coach360.ui.components.*
import com.example.coach360.ui.dashboard.MainActivity
import com.example.coach360.ui.reports.ReportsActivity
import com.example.coach360.utils.app.UserStore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.coach360.data.models.ChatMessage
import com.example.coach360.utils.media.copyUriToFile
import com.example.coach360.utils.media.checkVideoDuration
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.coach360.language.AppTextLayout
import com.example.coach360.language.LanguageManager
import com.example.coach360.language.appstrings
import com.example.coach360.theme.ThemeColors
import com.example.coach360.theme.ThemeColors.Background
import com.example.coach360.utils.calls.CallManager
import java.time.Instant.ofEpochMilli
import java.time.ZoneId.systemDefault

class ChatScreen : BaseActivity() {
    companion object {
        var activeChatId: String? = null
    }

    private val otherUidState = mutableStateOf<String?>(null)
    private val otherUserNameState = mutableStateOf<String?>(null)
    private val otherUserImageState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        handleIntent(intent)
        val userStore = UserStore(this)

        setContent {
            AppTextLayout {
                var currentUserName by remember { mutableStateOf("User") }
                var currentUserImage by remember { mutableStateOf("") }
                var isCoach by remember { mutableStateOf(false) }
                var isLoading by remember { mutableStateOf(true) }

                LaunchedEffect(Unit) {
                    val data = userStore.userFlow.first()
                    currentUserName = data.username
                    currentUserImage = data.profileImageUri
                    isCoach = data.role == "coach"
                    isLoading = false
                }

                // If loading, show a blank background to prevent flickering!
                if (isLoading) {
                    Box(modifier = Modifier.fillMaxSize().background(Background))
                } else {
                    val otherUid by otherUidState
                    val otherUserName by otherUserNameState
                    val otherUserImage by otherUserImageState

                    MainChatScreen(
                        currentUserName = currentUserName,
                        currentUserImage = currentUserImage,
                        isCoach = isCoach,
                        initialOtherUid = otherUid,
                        initialOtherUserName = otherUserName,
                        initialOtherUserImage = otherUserImage,
                        onResetInitialIntent = {
                            otherUidState.value = null
                            otherUserNameState.value = null
                            otherUserImageState.value = null
                        },
                        onBackClick = {
                            val intent = Intent(this@ChatScreen, MainActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            startActivity(intent)
                            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                            finish()
                        },
                        onNavigateHome = { nav(MainActivity::class.java) },
                        onNavigateReports = { nav(ReportsActivity::class.java) },
                        onNavigateAbout = { nav(GymNfcService::class.java) },
                        onNavigateChef = { nav(ChefActivity::class.java) }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent != null) {
            otherUidState.value = intent.getStringExtra("OTHER_USER_UID")
            otherUserNameState.value = intent.getStringExtra("OTHER_USER_NAME")
            otherUserImageState.value = intent.getStringExtra("OTHER_USER_IMAGE")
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
fun MainChatScreen(
    currentUserName: String,
    currentUserImage: String,
    isCoach: Boolean,
    initialOtherUid: String?,
    initialOtherUserName: String?,
    initialOtherUserImage: String?,
    onResetInitialIntent: () -> Unit,
    onBackClick: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateReports: () -> Unit,
    onNavigateAbout: () -> Unit,
    onNavigateChef: () -> Unit,
) {
    val chatViewModel: ChatViewModel = viewModel()
    val inbox by chatViewModel.inbox.collectAsState()
    val availableCoaches by chatViewModel.availableCoaches.collectAsState()
    val availableUsers by chatViewModel.availableUsers.collectAsState()
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    // UI States
    var showFindCoaches by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    // Grace Period to stop the empty text from flickering!
    var showEmptyGracePeriod by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(400)
        showEmptyGracePeriod = false
    }

    // Dialog & Profile States
    var selectedCoachProfile by remember { mutableStateOf<UserModel?>(null) }
    var showUserSearchDialog by remember { mutableStateOf(false) }
    var selectedUserProfile by remember { mutableStateOf<UserModel?>(null) }

    // My Profile States
    var showMyProfile by remember { mutableStateOf(false) }
    var myUserModel by remember { mutableStateOf<UserModel?>(null) }
    val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()

    // Active Chat State
    var activeChatRoomId by remember { mutableStateOf<String?>(null) }
    val activeChatOtherUserName = remember { mutableStateOf("") }
    val activeChatOtherUserUid = remember { mutableStateOf("") }
    val activeChatOtherUserImage = remember { mutableStateOf("") }

    // Check if we were deep-linked or routed directly to a specific user
    LaunchedEffect(initialOtherUid) {
        if (!initialOtherUid.isNullOrEmpty()) {
            activeChatOtherUserUid.value = initialOtherUid
            activeChatOtherUserName.value = initialOtherUserName ?: ""
            activeChatOtherUserImage.value = initialOtherUserImage ?: ""
            activeChatRoomId = chatViewModel.generateChatId(initialOtherUid)
            onResetInitialIntent()
        }
    }

    val context = LocalContext.current
    LaunchedEffect(activeChatOtherUserUid.value) {
        val otherUid = activeChatOtherUserUid.value
        if (otherUid.isNotEmpty()) {
            com.example.coach360.notifications.CallNotificationManager.clearChatHistory(context, otherUid)
        }
    }

    // Fetch data for EVERYONE
    LaunchedEffect(isCoach) {
        chatViewModel.fetchAvailableCoaches()
        chatViewModel.fetchAvailableUsers()
    }

    // --- HANDLE BACK PRESS ---
    BackHandler {
        if (activeChatRoomId != null) {
            chatViewModel.closeChat()
            activeChatRoomId = null
        } else if (showMyProfile) {
            showMyProfile = false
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
            otherUid = activeChatOtherUserUid.value,
            otherUserName = activeChatOtherUserName.value,
            otherUserImage = activeChatOtherUserImage.value,
            myUserName = currentUserName,
            myUserImage = currentUserImage,
            viewModel = chatViewModel,
            onBackClick = { activeChatRoomId = null }
        )
    } else {
        // SHOW MAIN INBOX / DIRECTORY
        Scaffold(
            containerColor = V0Background,
            topBar = {
                TopAppBar(
                    title = { Text(appstrings.chatMessagesTitle, fontFamily = AppFont, fontWeight = FontWeight.Bold, color = ThemeColors.TextPrimary) },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ThemeColors.TextPrimary)
                        }
                    },
                    actions = {
                        // The Blue Search Icon (Only for Users)
                        if (!isCoach) {
                            IconButton(onClick = { showUserSearchDialog = true }) {
                                Icon(Icons.Default.PersonSearch, contentDescription = "Search Users", tint = ThemeColors.TextPrimary)
                            }
                        }
                        // The Profile Icon (For Everyone!)
                        IconButton(onClick = {
                            // Automatically fetch my profile from Firebase and show it!
                            firestore.collection("Users").document(currentUid).get().addOnSuccessListener { doc ->
                                val me = doc.toObject(UserModel::class.java)
                                if (me != null) {
                                    myUserModel = me
                                    showMyProfile = true
                                }
                            }
                        }) {
                            Icon(Icons.Outlined.AccountCircle, contentDescription = "My Profile", tint = ThemeColors.TextPrimary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = V0Background)
                )
            },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                Box(modifier = Modifier.navigationBarsPadding()) {
                    MainBottomBar(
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

                // --- TOGGLE TABS (ONLY FOR USERS) ---
                if (!isCoach) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp) // Creates the perfect gap between buttons!
                    ) {
                        // My Chats Tab
                        Surface(
                            onClick = { showFindCoaches = false },
                            shape = RoundedCornerShape(12.dp),
                            // Highlighted = Blue, Unselected = Smart Surface (Light Gray / Dark Gray)
                            color = if (!showFindCoaches) Color(0xFF007BFF) else ThemeColors.Surface,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChatBubbleOutline,
                                    contentDescription = null,
                                    // Highlighted = ALWAYS White, Unselected = Smart Black/White
                                    tint = if (!showFindCoaches) Color.White else ThemeColors.TextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = appstrings.chatMyChats,
                                    fontFamily = AppFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    // Highlighted = ALWAYS White, Unselected = Smart Black/White
                                    color = if (!showFindCoaches) Color.White else ThemeColors.TextPrimary
                                )
                            }
                        }

                        // Find Coaches Tab
                        Surface(
                            onClick = { showFindCoaches = true },
                            shape = RoundedCornerShape(12.dp),
                            // Highlighted = Blue, Unselected = Smart Surface
                            color = if (showFindCoaches) Color(0xFF007BFF) else ThemeColors.Surface,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PeopleOutline,
                                    contentDescription = null,
                                    // Highlighted = ALWAYS White, Unselected = Smart Black/White
                                    tint = if (showFindCoaches) Color.White else ThemeColors.TextPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = appstrings.chatFindCoaches,
                                    fontFamily = AppFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    // Highlighted = ALWAYS White, Unselected = Smart Black/White
                                    color = if (showFindCoaches) Color.White else ThemeColors.TextPrimary
                                )
                            }
                        }
                    }
                }

                // --- SEARCH BAR ---
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    placeholder = { Text(if (showFindCoaches) appstrings.chatSearchCoaches else appstrings.chatSearchUsers, fontFamily = AppFont, color = ThemeColors.TextSecondary, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, "Search", tint = ThemeColors.TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ThemeColors.Surface, unfocusedContainerColor = ThemeColors.Surface,
                        focusedBorderColor = Color(0xFF007BFF), unfocusedBorderColor = ThemeColors.Border
                    ),
                    singleLine = true
                )

                // --- LISTS ---
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(0.5.dp)) {
                    if (showFindCoaches) {
                        // SHOW DIRECTORY (Find Coaches)
                        val filteredCoaches = availableCoaches.filter { it.name.contains(searchQuery, true) }

                        if (filteredCoaches.isEmpty() && !showEmptyGracePeriod) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                                    Text(appstrings.chatNoCoaches, color = ThemeColors.TextSecondary, fontSize = 15.sp, fontFamily = AppFont)
                                }
                            }
                        } else {
                            items(filteredCoaches) { coach ->
                                InboxCoachCard(coach = coach, onClick = {
                                    selectedCoachProfile = coach
                                    activeChatOtherUserImage.value = coach.profileImageUrl
                                })
                            }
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
                            // Only show "No messages" if the grace period is over!
                            if (!showEmptyGracePeriod) {
                                item {
                                    Box(modifier = Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                                        Text(appstrings.chatNoMessages, color = ThemeColors.TextSecondary, fontSize = 15.sp, fontFamily = AppFont)
                                    }
                                }
                            }
                        } else {
                            items(filteredInbox) { room ->
                                val otherUid = room.participants.find { it != currentUid } ?: ""
                                val isCoachContact = availableCoaches.any { it.uid == otherUid }

                                // 2. Grab the live updated name to pass into the card
                                val liveUser = allUsers.find { it.uid == otherUid }
                                val liveName = liveUser?.name ?: room.participantNames.find { it != currentUserName } ?: "User"
                                val liveImageUrl = liveUser?.profileImageUrl ?: ""


                                InboxChatCard(
                                    room = room,
                                    currentUid = currentUid,
                                    isCoachContact = isCoachContact,
                                    isCurrentUserCoach = isCoach,
                                    liveName = liveName,
                                    liveImageUrl = liveImageUrl,
                                    onClick = { clickedUid, clickedName ->
                                        activeChatOtherUserUid.value = clickedUid
                                        activeChatOtherUserName.value = clickedName
                                        activeChatOtherUserImage.value = liveImageUrl
                                        activeChatRoomId = room.chatId
                                    },
                                    onDeleteClick = {
                                        chatViewModel.deleteChatCompletely(room.chatId)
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
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.9f), shape = RoundedCornerShape(16.dp)) {
                CoachProfileScreen(
                    coach = selectedCoachProfile!!,
                    onCloseClick = { selectedCoachProfile = null },
                    onMessageClick = {
                        val chatId = chatViewModel.generateChatId(selectedCoachProfile!!.uid)
                        activeChatOtherUserUid.value = selectedCoachProfile!!.uid
                        activeChatOtherUserName.value = selectedCoachProfile!!.name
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
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(16.dp)
            ) {
                UserProfileScreen(
                    user = selectedUserProfile!!,
                    onCloseClick = { selectedUserProfile = null },
                    onMessageClick = {
                        val chatId = chatViewModel.generateChatId(selectedUserProfile!!.uid)
                        activeChatOtherUserUid.value = selectedUserProfile!!.uid
                        activeChatOtherUserName.value = selectedUserProfile!!.name
                        activeChatRoomId = chatId
                        selectedUserProfile = null
                    }
                )
            }
        }
    }
    if (showMyProfile && myUserModel != null) {
        Dialog(
            onDismissRequest = { showMyProfile = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(0.92f).wrapContentHeight(),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (isCoach) {
                    CoachProfileScreen(
                        coach = myUserModel!!,
                        onCloseClick = { showMyProfile = false },
                        onMessageClick = { /* Hidden automatically by UI */ }
                    )
                } else {
                    UserProfileScreen(
                        user = myUserModel!!,
                        onCloseClick = { showMyProfile = false },
                        onMessageClick = { /* Hidden automatically by UI */ }
                    )
                }
            }
        }
    }
}
fun launchCamera(
    context: Context,
    cameraLauncher: ActivityResultLauncher<Uri>,
    onFileCreated: (File) -> Unit
) {
    try {
        // 1. Create a temporary file to store the photo
        val file = File.createTempFile(
            "camera_${System.currentTimeMillis()}",
            ".jpg",
            context.externalCacheDir
        )
        onFileCreated(file)

        // 2. Get the Uri for the file using FileProvider
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )

        // 3. Launch the camera
        cameraLauncher.launch(uri)
    } catch (_: Exception) {
        Toast.makeText(context, "Could not create file for photo", Toast.LENGTH_SHORT).show()
    }
}


// ==============================================
// 3. THE REAL-TIME CHAT SCREEN
// ==============================================
@SuppressLint("FrequentlyChangingValue")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun LiveChatScreen(
    chatId: String,
    otherUid: String,
    otherUserName: String,
    otherUserImage: String,
    myUserName: String,
    myUserImage: String,
    viewModel: ChatViewModel,
    onBackClick: () -> Unit
) {
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val copiedStr = appstrings.chatCopied

    // ==========================================
    // 1. UI & SELECTION STATES
    // ==========================================

    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    val isSelectMode by remember { derivedStateOf { selectedIds.isNotEmpty() } }
    var showNoInternetDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showUserBusyDialog by remember { mutableStateOf(false) }
    var hasUnseenMessages by remember { mutableStateOf(false) }
    val wasAtBottomBeforeUpdate = remember { mutableStateOf(true) }
    var messageText by remember { mutableStateOf("") }
    var selectedMediaMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var selectedMediaIndex by remember { mutableIntStateOf(0) }
    var messageToEdit by remember { mutableStateOf<ChatMessage?>(null) }
    var editMessageText by remember { mutableStateOf("") }
    var tempCameraFile by remember { mutableStateOf<File?>(null) }
    val isUserInEditMode = remember(messageToEdit) { messageToEdit != null }
    val showScrollButton by remember(isUserInEditMode, listState.firstVisibleItemIndex) { derivedStateOf { !isUserInEditMode && listState.firstVisibleItemIndex > 1 } }
    // ==========================================
    // 2. VIEWMODEL STATES
    // ==========================================
    val messages by viewModel.messages.collectAsState()
    val isOtherUserOnline by viewModel.otherUserStatus.collectAsState()
    val isTyping by viewModel.isOtherUserTyping.collectAsState()
    val messageLimit by viewModel.currentMessageLimit.collectAsState()
    val uploadingMessages by viewModel.uploadingMessages.collectAsState()

    val areAllSelectedMine by remember(selectedIds, messages) {
        derivedStateOf {
            val selectedMsgs = messages.filter { it.messageId in selectedIds }
            selectedMsgs.isNotEmpty() && selectedMsgs.all { it.senderId == currentUid }
        }
    }

    // ==========================================
    // 3. EFFECTS & LISTENERS
    // ==========================================
    LaunchedEffect(chatId) {
        viewModel.listenToMessages(chatId)
        viewModel.listenToOtherUserOnlineStatus(otherUid)
        viewModel.listenToTypingStatus(chatId, otherUid)
        viewModel.markMessagesAsRead(chatId, otherUid)
    }

    DisposableEffect(chatId) {
        ChatScreen.activeChatId = chatId
        onDispose {
            ChatScreen.activeChatId = null
        }
    }

    LaunchedEffect(Unit) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .collect { index ->
                wasAtBottomBeforeUpdate.value = (index <= 1)
                if (index == 0) hasUnseenMessages = false
            }
    }

    val latestMessageId = messages.lastOrNull()?.messageId
    val uploadCount = uploadingMessages.size

    LaunchedEffect(latestMessageId, uploadCount) {
        if (messages.isEmpty() && uploadingMessages.isEmpty()) return@LaunchedEffect
        delay(100)

        val isMyNewMessage = messages.lastOrNull()?.senderId == currentUid || uploadingMessages.isNotEmpty()
        if (isMyNewMessage || wasAtBottomBeforeUpdate.value) {
            listState.animateScrollToItem(0)
            hasUnseenMessages = false
        } else {
            hasUnseenMessages = true
        }
    }

    BackHandler {
        if (isSelectMode) {
            selectedIds = emptySet()
        } else {
            viewModel.closeChat()
            onBackClick()
        }
    }

    // ==========================================
    // 4. ATTACHMENT LAUNCHERS
    // ==========================================
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && tempCameraFile != null) {
            viewModel.sendMediaMessages(chatId, listOf(tempCameraFile!!.absolutePath), "image", otherUid, otherUserName, myUserName, myUserImage)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            launchCamera(context, cameraLauncher) { file -> tempCameraFile = file }
        } else {
            Toast.makeText(context, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    val galleryImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)) { uris ->
        if (uris.isNotEmpty()) {
            val paths = uris.mapNotNull { copyUriToFile(context, it, "chat_img_", ".jpg") }
            viewModel.sendMediaMessages(chatId, paths, "image", otherUid, otherUserName, myUserName, myUserImage)
        }
    }

    val galleryVideoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)) { uris ->
        if (uris.isNotEmpty()) {
            val validPaths = mutableListOf<String>()
            var skippedCount = 0
            for (uri in uris) {
                if (checkVideoDuration(context, uri)) {
                    val path = copyUriToFile(context, uri, "chat_vid_${System.currentTimeMillis()}_", ".mp4")
                    if (path != null) validPaths.add(path)
                } else skippedCount++
            }
            if (skippedCount > 0) Toast.makeText(context, "$skippedCount video(s) skipped (must be 15s or less)", Toast.LENGTH_LONG).show()
            if (validPaths.isNotEmpty()) viewModel.sendMediaMessages(chatId, validPaths, "video", otherUid, otherUserName, myUserName, myUserImage)
        }
    }

    // ==========================================
    // 5. MAIN UI LAYOUT
    // ==========================================
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            Modifier.imePadding(),
            containerColor = V0Background,
            topBar = {
                if (isSelectMode) {
                    val selectedMessages = messages.filter { it.messageId in selectedIds }
                    val canEdit = selectedIds.size == 1 && selectedMessages.all { it.senderId == currentUid && it.mediaUrls.isEmpty() }
                    val canCopy = selectedMessages.any { it.text.isNotEmpty() }

                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = V0Background),
                        navigationIcon = {
                            IconButton(onClick = { selectedIds = emptySet() }) { Icon(Icons.Default.Close, "Cancel", tint = V0TextDark) }
                        },
                        title = { Text("${selectedIds.size}", fontWeight = FontWeight.Bold, fontFamily = Poppins, color = V0TextDark) },
                        actions = {
                            if (canCopy) {
                                IconButton(onClick = {
                                    val combinedText = selectedMessages.joinToString("\n") { it.text }
                                    clipboardManager.setText(AnnotatedString(combinedText))
                                    selectedIds = emptySet()
                                    Toast.makeText(context, copiedStr, Toast.LENGTH_SHORT).show()
                                }) { Icon(Icons.Default.ContentCopy, "Copy", tint = V0TextDark) }
                            }
                            if (canEdit) {
                                IconButton(onClick = {
                                    val msg = selectedMessages.first()
                                    messageToEdit = msg
                                    editMessageText = msg.text
                                    selectedIds = emptySet()
                                }) { Icon(Icons.Default.Edit, "Edit", tint =V0TextDark) }
                            }
                            if (areAllSelectedMine) {
                                IconButton(onClick = { showDeleteConfirm = true }) { Icon(Icons.Default.Delete, "Delete", tint = Color.Red) }
                            }
                        }
                    )
                } else {
                    LiveChatTopBar(
                        otherUserName = otherUserName,
                        otherUserImage = otherUserImage,
                        isOtherUserOnline = isOtherUserOnline,
                        isTyping = isTyping,
                        onBackClick = { viewModel.closeChat(); onBackClick() },
                        onVideoCallClick = { isVideoCall ->
                            if (!CallManager.isInternetAvailable(context)) {
                                showNoInternetDialog = true
                                return@LiveChatTopBar
                            }
                            val roomName = "room_${if (currentUid < otherUid) "${currentUid}_$otherUid" else "${otherUid}_$currentUid"}"
                            scope.launch {
                                // 1. Check if targeted user is busy or no
                                val isBusy = CallManager.isUserBusy(otherUid)
                                if (isBusy) {
                                    showUserBusyDialog = true
                                    return@launch // Stop the call from starting!
                                }
                                // 2. If they are free proceed to call
                                val token = CallManager.fetchLiveKitToken(roomName)
                                if (token != null) {
                                    CallManager.activeToken = token
                                    CallManager.startCall(otherUid, otherUserName, myUserName, myUserImage, isVideoCall) // Uses your image
                                    val intent = Intent(context, CallActivity::class.java).apply {
                                        putExtra("CALLER_NAME", otherUserName)
                                        putExtra("CALLER_IMAGE", otherUserImage)
                                        putExtra("ROOM_NAME", roomName)
                                        putExtra("CALLER_ID", otherUid)
                                        putExtra("ACTION", "OUTGOING")
                                        putExtra("IS_VIDEO_CALL", isVideoCall)
                                    }
                                    context.startActivity(intent)
                                } else {
                                    Toast.makeText(context, "Failed to start call", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onClearChatClick = {
                            viewModel.clearChat(chatId)
                        }
                    )
                }
            },
            bottomBar = {
                AnimatedVisibility(visible = !isSelectMode) {
                    Box(modifier = Modifier.navigationBarsPadding()) {
                        ChatInputBar(
                            messageText = messageText,
                            editMessageText = editMessageText,
                            isEditing = isUserInEditMode,
                            originalEditMessage = messageToEdit?.text,
                            onMessageChange = { messageText = it; viewModel.userIsTyping(chatId) },
                            onEditMessageChange = { editMessageText = it; viewModel.userIsTyping(chatId) },
                            onCancelEdit = { messageToEdit = null; editMessageText = "" },
                            onSendClick = {
                                if (messageToEdit != null && editMessageText.isNotBlank()) {
                                    viewModel.editMessage(chatId, messageToEdit!!.messageId, editMessageText)
                                    messageToEdit = null
                                    editMessageText = ""
                                } else if (messageText.isNotBlank()) {
                                    viewModel.sendMessage(chatId, messageText, otherUid, otherUserName, myUserName, myUserImage)
                                    messageText = ""
                                }
                            },
                            onCameraClick = {
                                val permission = Manifest.permission.CAMERA
                                if (androidx.core.content.ContextCompat.checkSelfPermission(context, permission) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                    launchCamera(context, cameraLauncher) { file -> tempCameraFile = file }
                                } else cameraPermissionLauncher.launch(permission)
                            },
                            onImageGalleryClick = { galleryImageLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            onVideoGalleryClick = { galleryVideoLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) }
                        )
                    }
                }
            }
        ) { paddingValues ->
            LazyColumn(
                state = listState,
                reverseLayout = true,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Uploading Spinners
                items(uploadingMessages, key = { it.id }) { upload -> MediaLoadingSpinner(upload) }
                // Actual Messages
                val displayMessages = messages.reversed()
                items(displayMessages, key = { it.messageId }) { msg ->
                    val isMe = msg.senderId == currentUid
                    val isSelected = selectedIds.contains(msg.messageId)
                    val trueTime = msg.createdAt?.time ?: msg.timestamp
                    val isAr = LanguageManager.isArabic
                    val locale = if (isAr) Locale("ar") else Locale.ENGLISH
                    val timeStr = SimpleDateFormat("hh:mm a", locale).format(Date(trueTime))
                    val msgDate = ofEpochMilli(trueTime).atZone(systemDefault()).toLocalDate()

                    val msgIndex = displayMessages.indexOf(msg)
                    val prevMsg = if (msgIndex < displayMessages.size - 1) displayMessages[msgIndex + 1] else null
                    val prevDate = prevMsg?.let { ofEpochMilli(it.createdAt?.time ?: it.timestamp).atZone(systemDefault()).toLocalDate() }
                    val showDateHeader = prevMsg == null || msgDate != prevDate

                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(placementSpec = tween(500))) {
                        if (showDateHeader) MessageDateHeader(msgDate)
                        Box(modifier = Modifier.animateItem(
                            fadeInSpec = tween(300),
                            placementSpec = spring(stiffness = Spring.StiffnessMediumLow, visibilityThreshold = IntOffset.VisibilityThreshold)
                        )) {
                            ChatMessageItem(
                                msg = msg,
                                isMe = isMe,
                                timeStr = timeStr,
                                isSelectMode = isSelectMode,
                                isSelected = isSelected,
                                onLongClick = {
                                    selectedIds = if (!isSelectMode) setOf(msg.messageId)
                                    else if (isSelected) selectedIds - msg.messageId
                                    else selectedIds + msg.messageId
                                },
                                onClick = {
                                    if (isSelectMode) selectedIds = if (isSelected) selectedIds - msg.messageId else selectedIds + msg.messageId
                                },
                                onMediaClick = { idx, m ->
                                    if (!isSelectMode) {
                                        selectedMediaIndex = idx; selectedMediaMessage = m
                                    } else {
                                        selectedIds = if (isSelected) selectedIds - m.messageId else selectedIds + m.messageId
                                    }
                                }
                            )
                        }
                    }
                }
                // Load More Button
                if (messages.size >= messageLimit) {
                    item {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            TextButton(onClick = { viewModel.loadMoreMessages() }) {
                                Text(appstrings.chatLoadOlder, fontWeight = FontWeight.Bold, color = V0Emerald)
                            }
                        }
                    }
                }
            }
        }

        // ==========================================
        // 6. OVERLAYS
        // ==========================================

        // Typing Bubble
        AnimatedVisibility(
            visible = isTyping,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .imePadding()
                .padding(start = 24.dp, bottom = 80.dp),
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it }
        ) {
            TypingBubble()
        }

        // Scroll to Bottom Button
        if (showScrollButton) {
            Box(modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 100.dp, end = 16.dp)) {
                FloatingActionButton(
                    onClick = {
                        scope.launch {
                            if (listState.firstVisibleItemIndex > 20) listState.scrollToItem(3)
                            listState.animateScrollToItem(0)
                            hasUnseenMessages = false
                        }
                    },
                    containerColor = ThemeColors.Surface,
                    contentColor = V0Emerald,
                    shape = CircleShape,
                    modifier = Modifier.size(42.dp)
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
                }
                if (hasUnseenMessages) {
                    Box(modifier = Modifier
                        .size(12.dp)
                        .background(Color.Red, CircleShape)
                        .align(Alignment.TopEnd))
                }
            }
        }

        // Media Viewer Dialog
        if (selectedMediaMessage != null) {
            FullScreenMediaViewer(
                message = selectedMediaMessage!!,
                initialIndex = selectedMediaIndex,
                onDismiss = { selectedMediaMessage = null }
            )
        }

        // Delete Confirmation Dialog
        if (showDeleteConfirm) {
            Dialog(onDismissRequest = { showDeleteConfirm = false }) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth(0.95f)
                            .wrapContentHeight(),
                        shape = RoundedCornerShape(20.dp),
                        color = ThemeColors.Surface
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            // Header
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = Color.Red,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = appstrings.chatDeleteMsgsTitle,
                                    fontFamily = Tajawal,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = ThemeColors.TextPrimary
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = appstrings.chatDeleteMsgsConfirm(selectedIds.size),
                                fontSize = 14.sp,
                                fontFamily = Tajawal,
                                fontWeight = FontWeight.Medium,
                                color = ThemeColors.TextPrimary
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Buttons Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                TextButton(onClick = { showDeleteConfirm = false }) {
                                    Text(appstrings.Cancel, color = ThemeColors.TextSecondary, fontFamily = Tajawal, fontWeight = FontWeight.Bold)
                                }
                                TextButton(
                                    onClick = {
                                        viewModel.deleteMessagesForEveryone(chatId, selectedIds.toList())
                                        selectedIds = emptySet()
                                        showDeleteConfirm = false
                                    }
                                ) {
                                    Text(appstrings.Delete, color = Color.Red, fontFamily = Tajawal, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // No Internet Dialog
        if (showNoInternetDialog) {
            AppTextLayout {
                Dialog(onDismissRequest = { showNoInternetDialog = false }) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth(0.95f)
                                .wrapContentHeight(),
                            shape = RoundedCornerShape(20.dp),
                            color = ThemeColors.Surface
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WifiOff,
                                        contentDescription = null,
                                        tint = Color.Red,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = appstrings.chatNoInternet,
                                        fontFamily = Tajawal,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp,
                                        color = V0TextDark
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = appstrings.chatNoInternetMsg,
                                    fontSize = 14.sp,
                                    fontFamily = Tajawal,
                                    fontWeight = FontWeight.Bold,
                                    color = V0TextGray
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                TextButton(
                                    onClick = { showNoInternetDialog = false },
                                    modifier = Modifier.align(Alignment.Start)
                                ) {
                                    Text(appstrings.chatOk, color = V0Emerald, fontFamily = Tajawal, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
        // User Busy Dialog
        if (showUserBusyDialog) {
            AppTextLayout {
                Dialog(onDismissRequest = { showUserBusyDialog = false }) {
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
                                    Icon(Icons.Default.Call, null, tint = Color.Red, modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(appstrings.chatUserBusy, fontFamily = Tajawal, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(appstrings.chatUserBusyMsg(otherUserName), fontSize = 14.sp, fontFamily = Tajawal, color = ThemeColors.TextPrimary)
                                Spacer(modifier = Modifier.height(8.dp))
                                TextButton(onClick = { showUserBusyDialog = false }, modifier = Modifier.align(Alignment.Start)) {
                                    Text(appstrings.chatOk, color = V0Emerald, fontFamily = Tajawal, fontWeight = FontWeight.Bold)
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
// 4. PREVIEWS
// ==============================================
