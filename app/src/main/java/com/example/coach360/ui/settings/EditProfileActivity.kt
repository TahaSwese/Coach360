package com.example.coach360.ui.settings

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import coil.compose.rememberAsyncImagePainter
import com.example.coach360.R
import com.example.coach360.ui.components.Poppins
import com.example.coach360.ui.components.Quicksand
import com.example.coach360.utils.UserData
import com.example.coach360.utils.UserStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import androidx.core.graphics.scale
import kotlin.math.roundToInt
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.UploadCallback
import com.cloudinary.android.callback.ErrorInfo
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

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
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                },
                onUpdate = { updatedData ->
                    lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {

                        var finalImageUrl = updatedData.profileImageUri

                        // If the URI is a local file path (meaning they just took a new picture)
                        if (finalImageUrl.isNotEmpty() && !finalImageUrl.startsWith("http")) {
                            val file = File(finalImageUrl)
                            if (file.exists()) {
                                try {
                                    // 1. KEEP YOUR EXCELLENT LOCAL COMPRESSION
                                    val bitmap = android.graphics.BitmapFactory.decodeFile(file.absolutePath)
                                    val max = 400 // Slightly larger for crisp avatars
                                    val ratio = (max.toFloat() / bitmap.width).coerceAtMost(max.toFloat() / bitmap.height).coerceAtMost(1f)
                                    val scaled = bitmap.scale((ratio * bitmap.width).roundToInt(), (ratio * bitmap.height).roundToInt())

                                    val tempFile = File.createTempFile("compressed_upload", ".jpg", cacheDir)
                                    val os = FileOutputStream(tempFile)
                                    scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 80, os)
                                    os.close()

                                    // 2. UPLOAD TO CLOUDINARY
                                    val cloudUrl = uploadToCloudinary(tempFile.absolutePath, "coach360", "ProfilePictures")

                                    if (cloudUrl != null) {
                                        finalImageUrl = cloudUrl // Success! We now have the secure URL
                                    }
                                    tempFile.delete() // Clean up local storage

                                } catch (e: Exception) { e.printStackTrace() }
                            }
                        }
                        // 3. Save to Local Memory and Firestore
                        val finalUserData = updatedData.copy(profileImageUri = finalImageUrl)
                        userStore.updateUserData { finalUserData }

                        val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
                        if (uid != null) {
                            val updates = mapOf(
                                "name" to finalUserData.username,
                                "profileImageUrl" to finalImageUrl, // Saves the tiny URL instead of a giant Base64 string
                                "age" to finalUserData.age,
                                "weight" to finalUserData.weight,
                                "height" to finalUserData.height,
                                "gender" to finalUserData.gender,
                                "goal" to finalUserData.goal,
                                "activityLevel" to finalUserData.activityLevel
                            )
                            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                .collection("Users").document(uid).update(updates)
                        }
                    }
                }
            )
        }
    }
    suspend fun uploadToCloudinary(filePath: String, presetName: String, folderName: String): String? =
        suspendCancellableCoroutine { cont ->
            MediaManager.get().upload(filePath)
                .unsigned(presetName)
                .option("folder", folderName) // Keeps your dashboard organized
                .callback(object : UploadCallback {
                    override fun onStart(requestId: String?) {}
                    override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}
                    override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                        val url = resultData?.get("secure_url")?.toString()
                        cont.resume(url)
                    }
                    override fun onError(requestId: String?, error: ErrorInfo?) {
                        cont.resume(null)
                    }
                    override fun onReschedule(requestId: String?, error: ErrorInfo?) {}
                }).dispatch()
        }
    @Composable
    fun EditProfileScreen(
        userData: UserData,
        onBack: () -> Unit,
        onUpdate: (UserData) -> Unit
    ) {
        val context = LocalContext.current

        // --- STATE VARIABLES ---
        var isSaving by remember { mutableStateOf(false) }
        var username by remember(userData) { mutableStateOf(userData.username) }
        var age by remember(userData) { mutableStateOf(userData.age.toString()) }
        var weight by remember(userData) { mutableStateOf(userData.weight.toString()) }
        var height by remember(userData) { mutableStateOf(userData.height.toString()) }
        var gender by remember(userData) { mutableStateOf(userData.gender) }
        var goal by remember(userData) { mutableStateOf(userData.goal) }
        var activityLevel by remember(userData) { mutableStateOf(userData.activityLevel) }
        var profileImageUri by remember(userData) { mutableStateOf(userData.profileImageUri) }

        // --- DIALOGS ---
        var showGenderDialog by remember { mutableStateOf(false) }
        var showGoalDialog by remember { mutableStateOf(false) }
        var showActivityDialog by remember { mutableStateOf(false) }
        var showSourceDialog by remember { mutableStateOf(false) }
        var showSuccessDialog by remember { mutableStateOf(false) }

        // --- CAMERA / GALLERY LOGIC ---
        var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

        // 1. Gallery Launcher
        val galleryLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri ->
            uri?.let {
                val inputStream = context.contentResolver.openInputStream(it)
                context.filesDir.listFiles { _, name -> name.startsWith("profile_") }
                    ?.forEach { file ->
                        file.delete()
                    }
                val timestamp = System.currentTimeMillis()
                val file = File(context.filesDir, "profile_$timestamp.jpg")
                val outputStream = FileOutputStream(file)
                inputStream?.copyTo(outputStream)
                inputStream?.close()
                outputStream.close()

                profileImageUri = file.absolutePath
            }
        }

        // 2. Camera Launcher
        val cameraLauncher =
            rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
                if (success && tempCameraUri != null) {
                    val inputStream = context.contentResolver.openInputStream(tempCameraUri!!)
                    context.filesDir.listFiles { _, name -> name.startsWith("profile_") }
                        ?.forEach { file ->
                            file.delete()
                        }
                    val timestamp = System.currentTimeMillis()
                    val file = File(context.filesDir, "profile_$timestamp.jpg")
                    val outputStream = FileOutputStream(file)
                    inputStream?.copyTo(outputStream)
                    inputStream?.close()
                    outputStream.close()

                    profileImageUri = file.absolutePath
                }
            }

        // 3. Permission Launcher
        val permissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                val uri = createTempProfileUri(context)
                tempCameraUri = uri
                cameraLauncher.launch(uri)
            }
        }

        // Colors
        val primaryBlue = Color(0xFF1976D2)
        val bgGray = Color(0xFFF8F9FA)

        Scaffold(
            containerColor = bgGray,
            topBar = {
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
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        "Edit Profile",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(40.dp))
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

                // --- AVATAR SECTION ---
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    contentAlignment = Alignment.BottomEnd,
                    modifier = Modifier.clickable { showSourceDialog = true }
                ) {
                    // Main Circle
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
                        val hasValidImage = profileImageUri.isNotEmpty() && File(profileImageUri).exists()
                        if (hasValidImage) {
                            Image(
                                painter = rememberAsyncImagePainter(File(profileImageUri)),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            // Fallback to Gender Icon
                            val iconRes = if (gender.equals("Female", ignoreCase = true))
                                R.drawable.ic_female
                            else
                                R.drawable.ic_male

                            Image(
                                painter = painterResource(id = iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(60.dp)
                            )
                        }
                    }
                    // Edit Icon Badge
                    Box(
                        modifier = Modifier
                            .offset(x = 4.dp, y = 4.dp)
                            .size(32.dp)
                            .background(primaryBlue, CircleShape)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.CameraAlt,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    "Tap to change photo",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 8.dp),
                    fontFamily = Poppins
                )

                Spacer(modifier = Modifier.height(30.dp))

                // --- FORM SECTION ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) {
                    SectionHeader("Personal Details")

                    // Name
                    ModernInputField(
                        value = username,
                        onValueChange = { username = it },
                        label = "Username",
                        icon = Icons.Default.Person
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Gender (Selector for DRAWABLE)
                    ModernSelector(
                        label = "Gender",
                        value = gender,
                        icon = if (gender.equals(
                                "Female",
                                ignoreCase = true
                            )
                        ) Icons.Default.Female else Icons.Default.Male,
                        onClick = { showGenderDialog = true }
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // Stats
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatInputCard(
                            value = age,
                            onValueChange = { if (it.length < 3) age = it },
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
                    SectionHeader("Goals & Lifestyle")

                    // Goals
                    ModernSelector(
                        label = "Current Goal",
                        value = goal,
                        icon = Icons.Default.Star,
                        onClick = { showGoalDialog = true }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Activity
                    ModernSelector(
                        label = "Activity Level",
                        value = activityLevel,
                        icon = Icons.Default.SportsGymnastics,
                        onClick = { showActivityDialog = true }
                    )

                    Spacer(modifier = Modifier.height(40.dp))

                    // Save Button
                    Button(
                        onClick = {
                            isSaving = true
                            val newUser = userData.copy(
                                username = username,
                                age = age.toIntOrNull() ?: userData.age,
                                weight = weight.toDoubleOrNull() ?: userData.weight,
                                height = height.toDoubleOrNull() ?: userData.height,
                                gender = gender,
                                goal = goal,
                                activityLevel = activityLevel,
                                profileImageUri = profileImageUri
                            )
                            onUpdate(newUser)

                            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                                delay(1500)
                                isSaving = false
                                showSuccessDialog = true
                            }
                        },
                        enabled = !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .shadow(if (isSaving) 0.dp else 8.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryBlue,
                            disabledContainerColor = primaryBlue.copy(alpha = 0.7f) // Keep it blue but slightly faded
                        )
                    ) {
                        AnimatedContent(
                            targetState = isSaving,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(220, delayMillis = 90)) +
                                        scaleIn(initialScale = 0.92f, animationSpec = tween(220, delayMillis = 90)) togetherWith
                                        fadeOut(animationSpec = tween(90))
                            },
                            label = "SaveButtonTransition"
                        ) { targetIsSaving ->
                            if (targetIsSaving) {
                                // Modern, thinner loader with rounded ends
                                CircularProgressIndicator(
                                    modifier = Modifier.size(26.dp),
                                    color = Color.White,
                                    strokeWidth = 3.dp,
                                    strokeCap = StrokeCap.Round
                                )
                            } else {
                                Text(
                                    "Save Changes",
                                    fontSize = 18.sp,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }

        // --- POPUP: CAMERA VS GALLERY ---
        if (showSourceDialog) {
            AlertDialog(
                onDismissRequest = { showSourceDialog = false },
                title = {
                    Text(
                        "Change Photo",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column {
                        // Option 1: Camera
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showSourceDialog = false
                                    if (ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.CAMERA
                                        ) == PackageManager.PERMISSION_GRANTED
                                    ) {
                                        val uri = createTempProfileUri(context)
                                        tempCameraUri = uri
                                        cameraLauncher.launch(uri)
                                    } else {
                                        permissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CameraAlt, null, tint = primaryBlue)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text("Take a picture", fontFamily = Poppins)
                        }

                        // Option 2: Gallery
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showSourceDialog = false
                                    galleryLauncher.launch("image/*")
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PhotoLibrary, null, tint = Color(0xFFFB8C00))
                            Spacer(modifier = Modifier.width(16.dp))
                            Text("Choose from Gallery", fontFamily = Poppins)
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showSourceDialog = false }) {
                        Text(
                            "Cancel",
                            color = Color.Gray
                        )
                    }
                }
            )
        }

        // --- DIALOGS LOGIC ---
        if (showGenderDialog) {
            SimpleSelectionDialog(
                "Select Gender", listOf("Male", "Female"),
                { gender = it; showGenderDialog = false }, { showGenderDialog = false })
        }
        if (showGoalDialog) {
            SimpleSelectionDialog(
                "Select Goal",
                listOf("Lose Weight", "Bulk Up", "Maintain Weight"),
                { goal = it; showGoalDialog = false },
                { showGoalDialog = false })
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

// ----------------------------------------------------
// COMPONENTS (Local within file for EditProfile needs)
// ----------------------------------------------------

    fun createTempProfileUri(context: Context): Uri {
        val tempFile = File.createTempFile("temp_avatar_", ".jpg", context.cacheDir).apply {
            createNewFile()
            deleteOnExit()
        }
        return FileProvider.getUriForFile(context, "${context.packageName}.provider", tempFile)
    }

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
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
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
                    onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) onValueChange(it) },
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
                Text(
                    unit,
                    fontSize = 12.sp,
                    color = Color(0xFF1976D2),
                    fontWeight = FontWeight.Bold,
                    fontFamily = Poppins
                )
            }
        }
    }

    // 1. Selector for Vector Icons (Goal/Activity)
    @Composable
    fun ModernSelector(
        label: String,
        value: String,
        icon: ImageVector,
        onClick: () -> Unit
    ) {
        ModernSelectorLayout(label, value, onClick) {
            Icon(icon, null, tint = Color(0xFF1976D2), modifier = Modifier.size(20.dp))
        }
    }

    // 2. Selector for Drawable Res (Gender)
    @Composable
    fun ModernSelector(
        label: String,
        value: String,
        iconRes: Int,
        onClick: () -> Unit
    ) {
        ModernSelectorLayout(label, value, onClick) {
            Icon(
                painterResource(iconRes),
                null,
                tint = Color(0xFF1976D2),
                modifier = Modifier.size(20.dp)
            )
        }
    }

    // Shared Layout to avoid duplication
    @Composable
    private fun ModernSelectorLayout(
        label: String,
        value: String,
        onClick: () -> Unit,
        iconContent: @Composable () -> Unit
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(65.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF0F4F8)),
                    contentAlignment = Alignment.Center
                ) {
                    iconContent()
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
    fun SimpleSelectionDialog(
        title: String,
        options: List<String>,
        onSelect: (String) -> Unit,
        onDismiss: () -> Unit
    ) {
        Dialog(onDismissRequest = onDismiss) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = Poppins,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    options.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(option) }
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                option,
                                fontSize = 16.sp,
                                fontFamily = Poppins,
                                color = Color(0xFF333333)
                            )
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                null,
                                tint = Color.LightGray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        HorizontalDivider(color = Color(0xFFF0F0F0))
                    }
                }
            }
        }
    }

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
                    Text(
                        "Success!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        fontFamily = Poppins
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        message,
                        textAlign = TextAlign.Center,
                        color = Color.Gray,
                        fontSize = 16.sp,
                        fontFamily = Poppins
                    )
                }
            }
        }
    }
}