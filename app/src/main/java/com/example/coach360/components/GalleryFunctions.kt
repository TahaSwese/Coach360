package com.example.coach360.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.coach360.data.gallery.ProgressPhotoEntity
import com.example.coach360.theme.ThemeColors
import com.example.coach360.ui.gallery.GalleryViewModel
import com.example.coach360.utils.media.ZoomableImage
import com.example.coach360.language.appstrings
import com.example.coach360.language.LanguageManager
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ==========================
// SECTION: Gallery Screen
// ==========================

@Composable
fun GalleryScreen(onBack: () -> Unit) {
    val viewModel: GalleryViewModel = viewModel()
    val photos: List<ProgressPhotoEntity> by viewModel.photos.collectAsState(initial = emptyList())
    val selection by viewModel.selection.collectAsState()
    val context = LocalContext.current

    // State for UI Logic
    val showSourceDialog = remember { mutableStateOf(false) }
    val showFullScreenCompare = remember { mutableStateOf(false) }
    val showLimitDialog = remember { mutableStateOf(false) }

    // Camera Variables
    var tempFile by remember { mutableStateOf<File?>(null) }

    // --- 1. CAMERA LAUNCHER ---
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempFile != null) {
            viewModel.registerPhotoInDb(tempFile!!)
        }
    }

    // --- 2. GALLERY LAUNCHER ---
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            copyUriToInternalStorageWithDate(context, uri) { file, date ->
                // Custom insertion logic to handle extracted date
                viewModel.viewModelScopeLaunchCustom(file, date)
            }
        }
    }

    // --- HELPER WRAPPER ---
    fun launchCameraLogic() {
        val file = createImageFile(context)
        tempFile = file
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        cameraLauncher.launch(uri)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted -> if (isGranted) launchCameraLogic() }

    Scaffold(
        topBar = {
            AppTopBar(title = appstrings.galleryTitle, onBack = onBack)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (photos.size >= 4) {
                        showLimitDialog.value = true
                    } else {
                        showSourceDialog.value = true
                    }
                },
                containerColor = BluePrimary,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, "Add")
            }
        },
        containerColor = ThemeColors.Background
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {

            // --- COMPARISON AREA ---
            AnimatedVisibility(
                visible = selection.isNotEmpty(),
                enter = expandVertically() + fadeIn()
            ) {
                // Modified Comparison View with "Expand" button
                ComparisonView(
                    selection = selection,
                    onFullScreen = { showFullScreenCompare.value = true }
                )
            }

            // --- PHOTO GRID ---
            if (photos.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(appstrings.galleryNoPhotos, fontFamily = AppFont, color = ThemeColors.TextSecondary)
                }
            } else {
                Row(
                    modifier = Modifier.padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = 8.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        appstrings.galleryHistory,
                        fontFamily = AppFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = V0TextDark
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (selection.isEmpty()) appstrings.galleryCompareInstruction else appstrings.gallerySelectedCount(selection.size),
                        fontFamily = AppFont,
                        fontSize = 12.sp,
                        color = BluePrimary
                    )
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 140.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(photos) { photo ->
                        PhotoGridItem(
                            photo = photo,
                            isSelected = selection.contains(photo),
                            onSelect = { viewModel.toggleSelection(photo) },
                            onDelete = { viewModel.deletePhoto(photo) }
                        )
                    }
                }
            }
        }
    }

    // --- FULL SCREEN ZOOM DIALOG ---
    if (showFullScreenCompare.value) {
        val sorted = selection.sortedBy { it.timestamp }
        val before = sorted.firstOrNull()
        val after = sorted.lastOrNull().takeIf { selection.size > 1 }

        val beforeDateText = remember(before, LanguageManager.isArabic) {
            before?.let {
                val locale = if (LanguageManager.isArabic) Locale.forLanguageTag("ar") else Locale.US
                SimpleDateFormat("dd MMM yyyy", locale).format(Date(it.timestamp))
            } ?: ""
        }
        val afterDateText = remember(after, LanguageManager.isArabic) {
            after?.let {
                val locale = if (LanguageManager.isArabic) Locale.forLanguageTag("ar") else Locale.US
                SimpleDateFormat("dd MMM yyyy", locale).format(Date(it.timestamp))
            } ?: ""
        }

        Dialog(
            onDismissRequest = { showFullScreenCompare.value = false },
            properties = DialogProperties(usePlatformDefaultWidth = false) // Makes it truly full screen
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ThemeColors.TextPrimary)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Image (Zoomable)
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().padding(2.dp)) {
                        ZoomableImage(data = before?.filePath)
                        Text(
                            "${appstrings.galleryBefore}\n$beforeDateText",
                            color = V0Surface,
                            fontFamily = AppFont,
                            fontSize = 12.sp,
                            modifier = Modifier.align(Alignment.TopCenter).padding(10.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }

                    // Divider
                    Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(ThemeColors.TextDarkGray))

                    // Right Image (Zoomable)
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().padding(2.dp)) {
                        ZoomableImage(data = after?.filePath)
                        Text(
                            "${appstrings.galleryAfter}\n$afterDateText",
                            color = V0Surface,
                            fontFamily = AppFont,
                            fontSize = 12.sp,
                            modifier = Modifier.align(Alignment.TopCenter).padding(10.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                // Close Button
                IconButton(
                    onClick = { showFullScreenCompare.value = false },
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                        .background(ThemeColors.TextPrimary.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(Icons.Default.Close, "Close", tint = V0Surface)
                }
            }
        }
    }

    // --- SOURCE DIALOG ---
    if (showSourceDialog.value) {
        Dialog(onDismissRequest = { showSourceDialog.value = false }) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = V0Surface,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = appstrings.galleryAddPhoto,
                        fontFamily = AppFont,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = ThemeColors.TextPrimary
                    )
                    Spacer(Modifier.height(24.dp))

                    SourceOption(appstrings.galleryTakePic, Icons.Default.CameraAlt, BluePrimary) {
                        showSourceDialog.value = false
                        if (ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                        ) launchCameraLogic()
                        else permissionLauncher.launch(Manifest.permission.CAMERA)
                    }

                    Spacer(Modifier.height(12.dp))

                    SourceOption(appstrings.galleryFromGallery, Icons.Default.PhotoLibrary, Color(0xFFFB8C00)) {
                        showSourceDialog.value = false
                        galleryLauncher.launch("image/*")
                    }

                    Spacer(Modifier.height(24.dp))

                    TextButton(
                        onClick = { showSourceDialog.value = false },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(
                            appstrings.Cancel,
                            fontFamily = AppFont,
                            color = ThemeColors.TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }

    // --- LIMIT WARNING DIALOG ---
    if (showLimitDialog.value) {
        AlertDialog(
            onDismissRequest = { showLimitDialog.value = false },
            title = {
                Text(
                    text = appstrings.galleryTitle,
                    fontFamily = AppFont,
                    fontWeight = FontWeight.Bold,
                    color = V0TextDark
                )
            },
            text = {
                Text(
                    text = appstrings.galleryMaxLimitReached,
                    fontFamily = AppFont,
                    color = V0TextGray
                )
            },
            confirmButton = {
                Button(
                    onClick = { showLimitDialog.value = false },
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                ) {
                    Text(text = appstrings.chatOk, fontFamily = AppFont)
                }
            },
            containerColor = V0Surface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}


// --------------------------------------------------------
// UI COMPONENT: Comparison Card
// --------------------------------------------------------
@Composable
fun ComparisonView(selection: List<ProgressPhotoEntity>, onFullScreen: () -> Unit) {
    val sortedSelection = selection.sortedBy { it.timestamp }
    val beforePhoto = sortedSelection.firstOrNull()
    val afterPhoto = sortedSelection.lastOrNull().takeIf { selection.size > 1 }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        color = V0Surface,
        shadowElevation = 6.dp,
        shape = RoundedCornerShape(20.dp)
    ) {
        Box {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .height(300.dp)
            ) {
                ComparisonSlot(photo = beforePhoto, label = appstrings.galleryLabelBefore, modifier = Modifier.weight(1f))
                Column(
                    modifier = Modifier.width(16.dp).fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(Modifier.width(1.dp).fillMaxHeight(0.8f).background(Color.LightGray))
                }
                ComparisonSlot(photo = afterPhoto, label = appstrings.galleryLabelAfter, modifier = Modifier.weight(1f))
            }

            // "FULL SCREEN" Button Overlay
            if (beforePhoto != null && afterPhoto != null) {
                IconButton(
                    onClick = onFullScreen,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .background(BluePrimary, CircleShape)
                        .padding(4.dp)
                ) {
                    Icon(Icons.Default.Fullscreen, "Expand", tint = V0Surface)
                }
            }
        }
    }
}
// --------------------------------------------------------
// DATA LOGIC: Date Extraction from Exif
// --------------------------------------------------------

fun GalleryViewModel.viewModelScopeLaunchCustom(file: File, extractedDate: Long) {
    val dateString = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(extractedDate))
    this.registerPhotoWithDate(file, dateString, extractedDate)
}

// Helper to actually get the date and copy file
fun copyUriToInternalStorageWithDate(
    context: Context,
    uri: Uri,
    onComplete: (File, Long) -> Unit
): File? {
    return try {
        val inputStream: InputStream = context.contentResolver.openInputStream(uri) ?: return null

        // FIX: Use precise Milliseconds instead of rounded Seconds
        val timeStampForName = System.currentTimeMillis().toString()
        val newFile = File(context.filesDir, "BODY_GAL_$timeStampForName.jpg")

        //Save File
        val outputStream = FileOutputStream(newFile)
        inputStream.copyTo(outputStream)
        inputStream.close()
        outputStream.close()

        val exif = ExifInterface(newFile.absolutePath)

        val dateTimeString = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
            ?: exif.getAttribute(ExifInterface.TAG_DATETIME)

        val finalDate: Long = if (dateTimeString != null) {
            try {
                val exifFormat = SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US)
                exifFormat.parse(dateTimeString)?.time ?: System.currentTimeMillis()
            } catch (_: Exception) {
                System.currentTimeMillis()
            }
        } else {
            System.currentTimeMillis()
        }

        onComplete(newFile, finalDate)
        newFile
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

// --------------------------------------------------------
// HELPER: Small Components & Standard Utils
// --------------------------------------------------------

@Composable
fun SourceOption(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = V0Background,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = color)
            Spacer(Modifier.width(17.dp))
            Text(title, fontFamily = AppFont, fontWeight = FontWeight.Bold, color = V0TextDark)
        }
    }
}

fun createImageFile(context: Context): File {
    // FIX: Use precise Milliseconds instead of rounded Seconds
    val timeStamp = System.currentTimeMillis().toString()
    return File(context.filesDir, "BODY_$timeStamp.jpg")
}

@Composable
fun ComparisonSlot(photo: ProgressPhotoEntity?, label: String, modifier: Modifier) {
    Column(modifier = modifier.fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(V0Background),
            contentAlignment = Alignment.Center
        ) {
            if (photo != null) {
                val imageModel = if (photo.filePath.startsWith("http")) photo.filePath else File(photo.filePath)
                Image(
                    painter = rememberAsyncImagePainter(
                        coil.request.ImageRequest.Builder(LocalContext.current)
                            .data(imageModel)
                            .crossfade(true)
                            .build()),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(appstrings.gallerySelect, color = ThemeColors.TextSecondary, fontFamily = AppFont, fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, fontWeight = FontWeight.Bold, fontFamily = AppFont, fontSize = 14.sp, color = V0TextDark)
        val dateText = remember(photo, LanguageManager.isArabic) {
            photo?.let {
                val locale = if (LanguageManager.isArabic) Locale.forLanguageTag("ar") else Locale.US
                SimpleDateFormat("dd MMM yyyy", locale).format(Date(it.timestamp))
            } ?: "--"
        }
        Text(dateText, color = ThemeColors.TextSecondary, fontSize = 11.sp, fontFamily = AppFont)
    }
}

@Composable
fun PhotoGridItem(photo: ProgressPhotoEntity, isSelected: Boolean, onSelect: () -> Unit, onDelete: () -> Unit) {
    val showDeleteDialog = remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth().aspectRatio(0.8f).clickable { onSelect() }
            .border(width = if (isSelected) 3.dp else 0.dp, color = if (isSelected) BluePrimary else Color.Transparent, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = V0Surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    val imageModel = if (photo.filePath.startsWith("http")) photo.filePath else File(photo.filePath)
                    Image(
                        painter = rememberAsyncImagePainter(
                            coil.request.ImageRequest.Builder(LocalContext.current)
                                .data(imageModel)
                                .crossfade(true)
                                .build()),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize())
                }
                Row(modifier = Modifier.fillMaxWidth().padding(8.dp, 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    val dateText = remember(photo.timestamp, LanguageManager.isArabic) {
                        val locale = if (LanguageManager.isArabic) Locale.forLanguageTag("ar") else Locale.US
                        SimpleDateFormat("dd MMM yyyy", locale).format(Date(photo.timestamp))
                    }
                    Text(dateText, fontSize = 12.sp, fontFamily = AppFont, color = V0TextDark, fontWeight = FontWeight.Medium)
                    Icon(Icons.Default.Delete, "Delete", tint = Color.Red, modifier = Modifier.size(18.dp).clickable { showDeleteDialog.value = true })
                }
            }
            if(isSelected) Icon(Icons.Default.CheckCircle, "Selected", tint = BluePrimary, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).background(V0Surface, CircleShape).border(1.dp, BluePrimary, CircleShape))
        }
    }
    if (showDeleteDialog.value) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog.value = false },
            title = { Text(appstrings.galleryDeleteTitle, fontFamily = AppFont, fontWeight = FontWeight.Bold, color = V0TextDark) },
            text = { Text(appstrings.galleryDeleteMsg, fontFamily = AppFont, color = V0TextGray) },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete()
                        showDeleteDialog.value = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Text(appstrings.Delete, fontFamily = AppFont)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog.value = false }) {
                    Text(appstrings.Cancel, fontFamily = AppFont, color = V0TextDark)
                }
            },
            containerColor = V0Surface,
            shape = RoundedCornerShape(16.dp)
        )
    }

}