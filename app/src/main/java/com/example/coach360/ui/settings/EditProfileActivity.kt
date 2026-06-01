@file:Suppress("DEPRECATION")
package com.example.coach360.ui.settings

import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import coil.compose.rememberAsyncImagePainter
import com.example.coach360.R
import com.example.coach360.ui.components.Poppins
import com.example.coach360.utils.app.UserData
import com.example.coach360.utils.app.UserStore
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
import com.example.coach360.base.BaseActivity
import com.example.coach360.ui.components.EditProfileTopBar
import com.example.coach360.ui.components.ModernInputField
import com.example.coach360.ui.components.ModernSelector
import com.example.coach360.ui.components.SectionHeader
import com.example.coach360.ui.components.SimpleSelectionDialog
import com.example.coach360.ui.components.StatInputCard
import com.example.coach360.utils.app.SuccessDialog
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class EditProfileActivity : BaseActivity() {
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
                                        val bitmap =
                                            android.graphics.BitmapFactory.decodeFile(file.absolutePath)
                                        val max = 400 // Slightly larger for crisp avatars
                                        val ratio =
                                            (max.toFloat() / bitmap.width).coerceAtMost(max.toFloat() / bitmap.height)
                                                .coerceAtMost(1f)
                                        val scaled = bitmap.scale(
                                            (ratio * bitmap.width).roundToInt(),
                                            (ratio * bitmap.height).roundToInt()
                                        )

                                        val tempFile = File.createTempFile(
                                            "compressed_upload",
                                            ".jpg",
                                            cacheDir
                                        )
                                        val os = FileOutputStream(tempFile)
                                        scaled.compress(
                                            android.graphics.Bitmap.CompressFormat.JPEG,
                                            80,
                                            os
                                        )
                                        os.close()

                                        // 2. UPLOAD TO CLOUDINARY
                                        val cloudUrl = uploadToCloudinary(
                                            tempFile.absolutePath,
                                            "coach360",
                                            "ProfilePictures"
                                        )

                                        if (cloudUrl != null) {
                                            finalImageUrl =
                                                cloudUrl // Success! We now have the secure URL
                                        }
                                        tempFile.delete() // Clean up local storage

                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                }
                            }
                            // 3. Save to Local Memory and Firestore
                            val finalUserData = updatedData.copy(profileImageUri = finalImageUrl)
                            userStore.updateUserData { finalUserData }

                            val uid =
                                com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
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
        val showGenderDialog = remember { mutableStateOf(false) }
        val showGoalDialog = remember { mutableStateOf(false) }
        val showActivityDialog = remember { mutableStateOf(false) }
        val showSuccessDialog = remember { mutableStateOf(false) }

        // THE NEW CIRCULAR CROPPER (Automatically handles rotation and permissions!)
        val cropImage = rememberLauncherForActivityResult(com.canhub.cropper.CropImageContract()) { result ->
            if (result.isSuccessful) {
                val filePath = result.getUriFilePath(context, true)
                if (filePath != null) {
                    profileImageUri = filePath
                }
            }
        }

        // Colors
        val primaryBlue = Color(0xFF1976D2)
        val bgGray = Color(0xFFF8F9FA)

        Scaffold(
            containerColor = bgGray,
            topBar = {
                EditProfileTopBar(onBack = onBack)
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
                    modifier = Modifier.clickable {
                        // Launch the cropper directly! It handles Camera vs Gallery for us!
                        val options = com.canhub.cropper.CropImageContractOptions(
                            uri = null,
                            cropImageOptions = com.canhub.cropper.CropImageOptions(
                                imageSourceIncludeGallery = true,
                                imageSourceIncludeCamera = true,
                                cropShape = com.canhub.cropper.CropImageView.CropShape.OVAL,
                                fixAspectRatio = true,
                                aspectRatioX = 1,
                                aspectRatioY = 1
                            )
                        )
                        cropImage.launch(options)
                    }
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
                        onClick = { showGenderDialog.value = true }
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
                        onClick = { showGoalDialog.value = true }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Activity
                    ModernSelector(
                        label = "Activity Level",
                        value = activityLevel,
                        icon = Icons.Default.SportsGymnastics,
                        onClick = { showActivityDialog.value = true }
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
                                showSuccessDialog.value = true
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

        // --- DIALOGS LOGIC ---
        if (showGenderDialog.value) {
            SimpleSelectionDialog(
                "Select Gender", listOf("Male", "Female"),
                { gender = it; showGenderDialog.value = false }, { showGenderDialog.value = false })
        }
        if (showGoalDialog.value) {
            SimpleSelectionDialog(
                "Select Goal",
                listOf("Lose Weight", "Bulk Up", "Maintain Weight"),
                { goal = it; showGoalDialog.value = false },
                { showGoalDialog.value = false })
        }
        if (showActivityDialog.value) {
            SimpleSelectionDialog(
                "Activity Level",
                listOf("Sedentary", "Light", "Moderate", "Very Active", "Extra Active"),
                { activityLevel = it; showActivityDialog.value = false },
                { showActivityDialog.value = false }
            )
        }
        if (showSuccessDialog.value) {
            SuccessDialog(message = "Profile Updated!", onDismiss = { showSuccessDialog.value = false })
        }
    }
}