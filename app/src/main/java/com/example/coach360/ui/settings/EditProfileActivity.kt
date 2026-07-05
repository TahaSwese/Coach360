@file:Suppress("DEPRECATION")
package com.example.coach360.ui.settings

import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Male
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.scale
import androidx.lifecycle.lifecycleScope
import coil.compose.rememberAsyncImagePainter
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.coach360.R
import com.example.coach360.base.BaseActivity
import com.example.coach360.language.AppTextLayout
import com.example.coach360.language.appstrings
import com.example.coach360.ui.components.AppFont
import com.example.coach360.ui.components.EditProfileTopBar
import com.example.coach360.ui.components.NumberPickerDialog
import com.example.coach360.ui.components.ProfileListItem
import com.example.coach360.ui.components.ProfileSectionHeader
import com.example.coach360.ui.components.ProfileStatCard
import com.example.coach360.ui.components.SelectionDialog
import com.example.coach360.ui.components.V0Background
import com.example.coach360.ui.components.V0Surface
import com.example.coach360.ui.components.V0TextGray
import com.example.coach360.utils.app.SuccessDialog
import com.example.coach360.utils.app.UserData
import com.example.coach360.utils.app.UserStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume
import kotlin.math.roundToInt

class EditProfileActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val userStore = UserStore(this)

        setContent {
            AppTextLayout {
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

        // --- STATE VARIABLES (Age, Weight, Height are now Doubles for the Smart Dialog!) ---
        var isSaving by remember { mutableStateOf(false) }
        var username by remember(userData) { mutableStateOf(userData.username) }
        var age by remember(userData) { mutableDoubleStateOf(userData.age.toDouble()) }
        var weight by remember(userData) { mutableDoubleStateOf(userData.weight) }
        var height by remember(userData) { mutableDoubleStateOf(userData.height) }
        var gender by remember(userData) { mutableStateOf(userData.gender) }
        var goal by remember(userData) { mutableStateOf(userData.goal) }
        var activityLevel by remember(userData) { mutableStateOf(userData.activityLevel) }
        var profileImageUri by remember(userData) { mutableStateOf(userData.profileImageUri) }

        // --- DIALOGS ---
        val showGenderDialog = remember { mutableStateOf(false) }
        val showGoalDialog = remember { mutableStateOf(false) }
        val showActivityDialog = remember { mutableStateOf(false) }
        val showAgeDialog = remember { mutableStateOf(false) }
        val showWeightDialog = remember { mutableStateOf(false) }
        val showHeightDialog = remember { mutableStateOf(false) }
        val showSuccessDialog = remember { mutableStateOf(false) }

        // THE CIRCULAR CROPPER
        val cropImage = rememberLauncherForActivityResult(com.canhub.cropper.CropImageContract()) { result ->
            if (result.isSuccessful) {
                val filePath = result.getUriFilePath(context, true)
                if (filePath != null) {
                    profileImageUri = filePath
                }
            }
        }

        // Colors strictly matching Image.png
        val primaryBlue = Color(0xFF1D4ED8)
        val bgGray = Color(0xFFF8FAFC)

        Scaffold(
            containerColor = V0Background,
            topBar = { EditProfileTopBar(onBack = onBack) }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                // --- AVATAR SECTION ---
                Box(
                    contentAlignment = Alignment.BottomEnd,
                    modifier = Modifier.clickable {
                        val options = com.canhub.cropper.CropImageContractOptions(
                            uri = null,
                            cropImageOptions = com.canhub.cropper.CropImageOptions(
                                imageSourceIncludeGallery = true, imageSourceIncludeCamera = true,
                                cropShape = com.canhub.cropper.CropImageView.CropShape.OVAL,
                                fixAspectRatio = true, aspectRatioX = 1, aspectRatioY = 1
                            )
                        )
                        cropImage.launch(options)
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE0F2FE)), // Light cyan background
                        contentAlignment = Alignment.Center
                    ) {
                        val hasValidImage = profileImageUri.isNotEmpty() && File(profileImageUri).exists()
                        if (hasValidImage) {
                            Image(
                                painter = rememberAsyncImagePainter(File(profileImageUri)),
                                contentDescription = null, contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Outlined.PersonOutline, null, tint = Color(0xFF3B82F6), modifier = Modifier.size(54.dp))
                        }
                    }
                    Box(
                        modifier = Modifier
                            .offset(x = 0.dp, y = 4.dp)
                            .size(34.dp)
                            .background(primaryBlue, CircleShape)
                            .border(2.dp, bgGray, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.CameraAlt, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
                Text(appstrings.editProfileTapToChangePhoto, fontSize = 14.sp, color = V0TextGray, modifier = Modifier.padding(top = 12.dp), fontFamily = AppFont)

                Spacer(modifier = Modifier.height(32.dp))

                // --- FORM SECTION ---
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {

                    // CARD 1: PERSONAL DETAILS
                    ProfileSectionHeader(appstrings.editProfilePersonalDetails)
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = V0Surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column {
                            ProfileListItem(
                                label = appstrings.editProfileUsername, value = username,
                                icon = Icons.Outlined.PersonOutline, iconColor = Color(0xFF3B82F6), iconBgColor = Color(0xFFDBEAFE),
                                isEditableText = true, onValueChange = { username = it }
                            )
                            HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))
                            ProfileListItem(
                                label = appstrings.profileGender, value = appstrings.getGenderDisplayName(gender),
                                icon = Icons.Outlined.Male, iconColor = Color(0xFF3B82F6), iconBgColor = Color(0xFFDBEAFE),
                                onClick = { showGenderDialog.value = true }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // STATS ROW (3 CARDS)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            ProfileStatCard(
                                label = appstrings.profileAge, value = "${age.toInt()}", unit = appstrings.profileYears, unitColor = Color(0xFF3B82F6),
                                onClick = { showAgeDialog.value = true }
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            ProfileStatCard(
                                label = appstrings.welcomeWeight, value = String.format(java.util.Locale.US, "%.1f", weight), unit = appstrings.unitKg, unitColor = Color(0xFF10B981),
                                onClick = { showWeightDialog.value = true }
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            ProfileStatCard(
                                label = appstrings.welcomeHeight, value = String.format(java.util.Locale.US, "%.1f", height), unit = appstrings.unitCm, unitColor = Color(0xFFF59E0B),
                                onClick = { showHeightDialog.value = true }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // CARD 2: GOALS & LIFESTYLE
                    ProfileSectionHeader(appstrings.editProfileGoalsLifestyle)
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = V0Surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column {
                            ProfileListItem(
                                label = appstrings.editProfileCurrentGoal, value = appstrings.getGoalDisplayName(goal),
                                icon = Icons.Outlined.StarOutline, iconColor = Color(0xFFF59E0B), iconBgColor = Color(0xFFFEF3C7),
                                onClick = { showGoalDialog.value = true }
                            )
                            HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))
                            ProfileListItem(
                                label = appstrings.editProfileActivityLevel, value = appstrings.getActivityLevelDisplayName(activityLevel),
                                icon = Icons.Outlined.FitnessCenter, iconColor = Color(0xFF10B981), iconBgColor = Color(0xFFD1FAE5),
                                onClick = { showActivityDialog.value = true }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    // SAVE BUTTON
                    Button(
                        onClick = {
                            isSaving = true
                            val newUser = userData.copy(
                                username = username,
                                age = age.toInt(),
                                weight = weight,
                                height = height,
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
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryBlue, disabledContainerColor = primaryBlue.copy(alpha = 0.7f))
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(26.dp), color = Color.White, strokeWidth = 3.dp)
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(appstrings.editProfileSaveChanges, fontSize = 16.sp, fontFamily = AppFont, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }

        // --- DIALOGS LOGIC ---
        if (showAgeDialog.value) {
            NumberPickerDialog(
                title = appstrings.welcomeSelectAge, isDecimal = false, minValue = 10.0, maxValue = 100.0, currentValue = age, suffix = appstrings.welcomeYrs,
                onDismiss = { showAgeDialog.value = false }, onConfirm = { age = it; showAgeDialog.value = false }
            )
        }
        if (showWeightDialog.value) {
            NumberPickerDialog(
                title = appstrings.welcomeSelectWeight, isDecimal = true, minValue = 30.0, maxValue = 250.0, currentValue = weight, suffix = appstrings.unitKg,
                onDismiss = { showWeightDialog.value = false }, onConfirm = { weight = it; showWeightDialog.value = false }
            )
        }
        if (showHeightDialog.value) {
            NumberPickerDialog(
                title = appstrings.welcomeSelectHeight, isDecimal = true, minValue = 100.0, maxValue = 250.0, currentValue = height, suffix = appstrings.unitCm,
                onDismiss = { showHeightDialog.value = false }, onConfirm = { height = it; showHeightDialog.value = false }
            )
        }
        if (showGenderDialog.value) {
            SelectionDialog(
                title = appstrings.editProfileSelectGender,
                options = listOf("Male", "Female"),
                currentValue = gender,
                onDismiss = { showGenderDialog.value = false },
                onConfirm = { gender = it; showGenderDialog.value = false }
            )
        }
        if (showGoalDialog.value) {
            SelectionDialog(
                title = appstrings.editProfileSelectGoal,
                options = listOf("Lose Weight", "Bulk Up", "Maintain Weight"),
                currentValue = goal,
                onDismiss = { showGoalDialog.value = false },
                onConfirm = { goal = it; showGoalDialog.value = false }
            )
        }
        if (showActivityDialog.value) {
            SelectionDialog(
                title = appstrings.editProfileActivityLevel,
                options = listOf("Sedentary", "Light", "Moderate", "Very Active", "Extra Active"),
                currentValue = activityLevel,
                onDismiss = { showActivityDialog.value = false },
                onConfirm = { activityLevel = it; showActivityDialog.value = false }
            )
        }
        if (showSuccessDialog.value) {
            SuccessDialog(message = appstrings.editProfileUpdated, onDismiss = { showSuccessDialog.value = false })
        }
    }
}