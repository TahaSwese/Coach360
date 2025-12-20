package com.example.coach360.ui.settings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.lifecycleScope
import com.example.coach360.R
import com.example.coach360.ui.components.Poppins
import com.example.coach360.ui.components.Quicksand
import com.example.coach360.utils.UserData
import com.example.coach360.utils.UserStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class EditProfileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val userStore = UserStore(this)

        setContent {
            val userState = remember { mutableStateOf(UserData()) }

            LaunchedEffect(Unit) {
                userState.value = userStore.userFlow.first()
            }

            EditProfileScreen(
                userData = userState.value,
                onBack = {
                    finish()
                    overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_top)

                },
                onUpdate = { updatedData ->
                    lifecycleScope.launch {
                        userStore.updateUserData { updatedData }
                        userState.value = updatedData
                    }
                }
            )
        }
    }
}

@Composable
fun EditProfileScreen(
    userData: UserData,
    onBack: () -> Unit,
    onUpdate: (UserData) -> Unit
) {
    // State
    var username by remember(userData) { mutableStateOf(userData.username) }
    var age by remember(userData) { mutableStateOf(userData.age.toString()) }
    var weight by remember(userData) { mutableStateOf(userData.weight.toString()) }
    var height by remember(userData) { mutableStateOf(userData.height.toString()) }
    var gender by remember(userData) { mutableStateOf(userData.gender) }
    var goal by remember(userData) { mutableStateOf(userData.goal) }
    var activityLevel by remember(userData) { mutableStateOf(userData.activityLevel) }

    // Dialogs
    var showGenderDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showActivityDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    // Colors
    val primaryBlue = Color(0xFF1976D2)
    val bgGray = Color(0xFFF8F9FA)

    Scaffold(
        containerColor = bgGray,
        topBar = {
            // Custom Transparent Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White, CircleShape)
                        .shadow(2.dp, CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text("Edit Profile", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(40.dp)) // Balance the layout
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // 1. AVATAR SECTION
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                contentAlignment = Alignment.BottomEnd
            ) {
                // Profile Circle
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(Color(0xFFE3F2FD), Color(0xFFBBDEFB)))
                        )
                        .border(4.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    // Choose icon based on gender
                    val iconRes = if (gender == "Female") R.drawable.ic_female else R.drawable.ic_male
                    Image(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(60.dp)
                    )
                }
                // Edit Badge
                Box(
                    modifier = Modifier
                        .offset(x = 4.dp, y = 4.dp)
                        .size(32.dp)
                        .background(primaryBlue, CircleShape)
                        .border(2.dp, Color.White, CircleShape)
                        .clickable { showGenderDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Edit, null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // 2. FORM CONTENT
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                SectionHeader("Personal Details")

                // Name Input
                ModernInputField(
                    value = username,
                    onValueChange = { username = it },
                    label = "Username",
                    icon = Icons.Default.Person
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Stats Grid (Row of 3 Cards)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatInputCard(
                        value = age,
                        onValueChange = { if(it.length < 3) age = it },
                        label = "Age",
                        unit = "Years",
                        modifier = Modifier.weight(1f)
                    )
                    StatInputCard(
                        value = weight,
                        onValueChange = { weight = it },
                        label = "Weight",
                        unit = "kg",
                        modifier = Modifier.weight(1f)
                    )
                    StatInputCard(
                        value = height,
                        onValueChange = { height = it },
                        label = "Height",
                        unit = "cm",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                SectionHeader("Goals Edit")

                // Selectors
                ModernSelector(
                    label = "Current Goal",
                    value = goal,
                    icon = Icons.Default.Star,
                    onClick = { showGoalDialog = true }
                )

                Spacer(modifier = Modifier.height(12.dp))

                ModernSelector(
                    label = "Activity Level",
                    value = activityLevel,
                    icon = Icons.Default.ThumbUp, // Or any fitness icon
                    onClick = { showActivityDialog = true }
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Update Button
                Button(
                    onClick = {
                        val newUser = userData.copy(
                            username = username,
                            age = age.toIntOrNull() ?: userData.age,
                            weight = weight.toDoubleOrNull() ?: userData.weight,
                            height = height.toDoubleOrNull() ?: userData.height,
                            gender = gender,
                            goal = goal,
                            activityLevel = activityLevel
                        )
                        onUpdate(newUser)
                        showSuccessDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .shadow(8.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                ) {
                    Text(
                        text = "Save Changes",
                        fontSize = 18.sp,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }

    // --- POPUPS & DIALOGS ---

    if (showGenderDialog) {
        SimpleSelectionDialog("Select Gender", listOf("Male", "Female"),
            { gender = it; showGenderDialog = false }, { showGenderDialog = false })
    }
    if (showGoalDialog) {
        SimpleSelectionDialog("Select Goal", listOf("Lose Weight", "Bulk Up", "Maintain Weight"),
            { goal = it; showGoalDialog = false }, { showGoalDialog = false })
    }
    if (showActivityDialog) {
        SimpleSelectionDialog(
            "Activity Level",
            listOf("Sedentary", "Light", "Moderate", "Very Active", "Extra Active"),
            { activityLevel = it; showActivityDialog = false },
            { showActivityDialog = false }
        )
    }
    if (showSuccessDialog) {
        SuccessDialog(message = "Profile Updated!", onDismiss = { showSuccessDialog = false })
    }
}

// ==========================================
//          MODERN UI COMPONENTS
// ==========================================

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        color = Color.Gray,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = Poppins,
        modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
    )
}

@Composable
fun ModernInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth().height(60.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Icon(icon, null, tint = Color.LightGray, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(label, color = Color.LightGray, fontSize = 16.sp, fontFamily = Poppins)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = TextStyle(
                        fontFamily = Poppins,
                        fontSize = 16.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    cursorBrush = SolidColor(Color(0xFF1976D2)),
                    singleLine = true
                )
            }
        }
    }
}

@Composable
fun StatInputCard(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = modifier.height(100.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(8.dp)
        ) {
            Text(label, fontSize = 12.sp, color = Color.Gray, fontFamily = Poppins)

            BasicTextField(
                value = value,
                onValueChange = { if(it.all { c -> c.isDigit() || c == '.' }) onValueChange(it) },
                textStyle = TextStyle(
                    fontFamily = Quicksand,
                    fontSize = 22.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.width(60.dp),
                cursorBrush = SolidColor(Color(0xFF1976D2))
            )

            Text(unit, fontSize = 12.sp, color = Color(0xFF1976D2), fontWeight = FontWeight.Bold, fontFamily = Poppins)
        }
    }
}

@Composable
fun ModernSelector(
    label: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth().height(65.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF0F4F8)), // Very light gray/blue
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = Color(0xFF1976D2), modifier = Modifier.size(20.dp))
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(label, fontSize = 12.sp, color = Color.Gray, fontFamily = Poppins)
                Text(
                    text = value.ifEmpty { "Select..." },
                    fontSize = 15.sp,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.LightGray)
        }
    }
}

@Composable
fun SimpleSelectionDialog(title: String, options: List<String>, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = Poppins, modifier = Modifier.padding(bottom = 16.dp))
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(option) }
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(option, fontSize = 16.sp, fontFamily = Poppins, color = Color(0xFF333333))
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.LightGray, modifier = Modifier.size(18.dp))
                    }
                    HorizontalDivider(color = Color(0xFFF0F0F0))
                }
            }
        }
    }
}

// --- SUCCESS DIALOG (Kept exactly as requested) ---
@Composable
fun SuccessDialog(message: String, onDismiss: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onDismiss()
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                var visible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { visible = true }

                AnimatedVisibility(
                    visible = visible,
                    enter = scaleIn(tween(500)) + fadeIn(tween(500))
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4CAF50)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(50.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text("Success!", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black, fontFamily = Poppins)
                Spacer(modifier = Modifier.height(8.dp))
                Text(message, textAlign = TextAlign.Center, color = Color.Gray, fontSize = 16.sp, fontFamily = Poppins)
            }
        }
    }
}