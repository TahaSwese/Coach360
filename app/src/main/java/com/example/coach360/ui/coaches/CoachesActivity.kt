package com.example.coach360.ui.coaches
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coach360.ui.dashboard.MainActivity
import com.example.coach360.ui.components.CoachBottomBar
import com.example.coach360.ui.components.BottomNavScreen
import com.example.coach360.ui.about.AboutActivity
import com.example.coach360.ui.reports.ReportsActivity
import com.example.coach360.R
import com.example.coach360.ui.ai.ChefActivity
import com.example.coach360.ui.components.*
import androidx.compose.material.icons.filled.PersonAdd

class CoachesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CoachesScreen(
                    onBackClick = {  val intent = Intent(this, MainActivity::class.java)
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
    onBackClick: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateReports: () -> Unit,
    onNavigateAbout: () -> Unit,
    onNavigateChef: () -> Unit
) {
    var selectedCoach by remember { mutableStateOf<Coach?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    val filteredCoaches = sampleCoaches.filter { it.name.contains(searchQuery, ignoreCase = true) }

    if (showAddDialog) {
        AddCoachDialog(
            onDismissRequest = { showAddDialog = false },
            onAddCoach = { showAddDialog = false } // Placeholder for actual add logic
        )
    }

    // Add this BackHandler here!
    BackHandler {
        if (selectedCoach != null) {
            selectedCoach = null
        } else {
            onBackClick()
        }
    }
    if (selectedCoach != null) {
        CoachChatScreen(
            coach = selectedCoach!!,
            onBackClick = { selectedCoach = null }
        )
    } else {
        Scaffold(
            containerColor = V0Background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = V0Surface),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.offset(x = (-4).dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(V0Emerald.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.People,
                                    contentDescription = "Coaches",
                                    tint = V0Emerald
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "My Coaches",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = V0TextDark
                                )
                                Spacer(modifier = Modifier.height(0.dp))
                                Text(
                                    "${sampleCoaches.size} private coaches",
                                    fontSize = 14.sp,
                                    color = V0TextGray
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = V0TextDark
                            )
                        }
                    }
                )
            },
            bottomBar = {
                CoachBottomBar(
                    currentScreen = BottomNavScreen.COACHES,
                    onHomeClick = onNavigateHome,
                    onReportsClick = onNavigateReports,
                    onChefClick = onNavigateChef,
                    onCoachesClick = {},
                    onAboutClick = onNavigateAbout
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Search and Add layout
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        placeholder = { Text("Search coaches...", color = V0TextGray, fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = V0TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = V0Surface,
                            unfocusedContainerColor = V0Surface,
                            focusedBorderColor = V0Emerald,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        )
                    )

                    Button(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = V0Emerald),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Add", tint = V0Surface)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Private Coach", color = V0Surface, fontWeight = FontWeight.SemiBold)
                    }
                }
                // Coaches List
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredCoaches) { coach ->
                        CoachCard(coach = coach, onClick = { selectedCoach = coach })
                    }
                }
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoachChatScreen(coach: Coach, onBackClick: () -> Unit) {
    var messageText by remember { mutableStateOf("") }
    var showProfile by remember { mutableStateOf(false) }
    if (showProfile) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showProfile = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .fillMaxHeight(0.9f),
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 8.dp
            ) {
                CoachProfileScreen(coach = coach, onCloseClick = { showProfile = false })
            }
        }
    }
    Scaffold(
        containerColor = V0Background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = V0Surface),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Avatar
                        Box {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE2E8F0)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(coach.name.first().toString(), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextGray)
                            }
                            if (coach.isOnline) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(V0Emerald)
                                        .border(1.5.dp, V0Surface, CircleShape)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(coach.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                            Text(if (coach.isOnline) "Online" else "Offline", fontSize = 12.sp, color = V0TextGray)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = V0TextDark)
                    }
                },
                actions = {
                    IconButton(onClick = { showProfile = true }) {
                        Icon(Icons.Default.Info, contentDescription = "Info", tint = V0TextDark)
                    }
                    IconButton(onClick = { /* More */ }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = V0TextDark)
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = V0Surface,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(25.dp),
                        placeholder = { Text("Type a message...", color = V0TextGray, fontSize = 14.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = V0Surface,
                            unfocusedContainerColor = V0Surface,
                            focusedBorderColor = V0Emerald,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(V0Emerald.copy(alpha = 0.8f))
                            .clickable { if (messageText.isNotBlank()) messageText = "" },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = V0Surface, modifier = Modifier.size(20.dp).padding(start = 2.dp, bottom = 2.dp))
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(sampleMessages) { msg ->
                val alignment = if (msg.isFromUser) Alignment.CenterEnd else Alignment.CenterStart
                val bubbleColor = if (msg.isFromUser) V0Emerald else Color(0xFFE2E8F0)
                val textColor = if (msg.isFromUser) V0Surface else V0TextDark

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = alignment
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(0.85f),
                        horizontalArrangement = if (msg.isFromUser) Arrangement.End else Arrangement.Start,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        if (!msg.isFromUser) {
                            // Avatar
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFCBD5E1)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(coach.name.first().toString(), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = V0Surface)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        Column(horizontalAlignment = if (msg.isFromUser) Alignment.End else Alignment.Start) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (msg.isFromUser) 16.dp else 4.dp,
                                    bottomEnd = if (msg.isFromUser) 4.dp else 16.dp
                                ),
                                color = bubbleColor
                            ) {
                                Text(
                                    text = msg.text,
                                    color = textColor,
                                    fontSize = 15.sp,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.time,
                                fontSize = 11.sp,
                                color = V0TextGray,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CoachesScreenPreview() {
    MaterialTheme {
        CoachesScreen(
            onBackClick = {},
            onNavigateHome = {},
            onNavigateReports = {},
            onNavigateAbout = {},
            onNavigateChef = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CoachCardPreview() {
    CoachCard(coach = sampleCoaches[0])
}
