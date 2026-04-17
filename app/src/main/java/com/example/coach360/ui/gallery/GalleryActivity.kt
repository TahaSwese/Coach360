package com.example.coach360.ui.gallery

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.exifinterface.media.ExifInterface
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.coach360.R
import com.example.coach360.data.gallery.ProgressPhotoEntity
import com.example.coach360.ui.components.BluePrimary
import com.example.coach360.ui.components.LightGrayBg
import com.example.coach360.ui.components.Poppins
import com.example.coach360.ui.components.TextDark
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GalleryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this) {
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        setContent {
            GalleryScreen(onBack = { onBackPressedDispatcher.onBackPressed() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(onBack: () -> Unit) {
    val viewModel: GalleryViewModel = viewModel()
    val photos: List<ProgressPhotoEntity> by viewModel.photos.collectAsState(initial = emptyList())
    val selection by viewModel.selection.collectAsState()
    val context = LocalContext.current

    // State for UI Logic
    var showSourceDialog by remember { mutableStateOf(false) }
    var showFullScreenCompare by remember { mutableStateOf(false) }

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
            val newFile = copyUriToInternalStorageWithDate(context, uri) { file, date ->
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
            TopAppBar(
                title = { Text("Body Progress", fontFamily = Poppins, fontWeight = FontWeight.Bold, color = TextDark) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = TextDark) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showSourceDialog = true },
                containerColor = BluePrimary,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, "Add")
            }
        },
        containerColor = Color(0xFFF8F9FB)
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
                    onFullScreen = { showFullScreenCompare = true }
                )
            }

            // --- PHOTO GRID ---
            if (photos.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No photos yet. Start tracking!", fontFamily = Poppins, color = Color.Gray)
                }
            } else {
                Row(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("History", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
                    Spacer(Modifier.weight(1f))
                    Text(if (selection.isEmpty()) "Select 2 to compare" else "${selection.size} selected", fontFamily = Poppins, fontSize = 12.sp, color = BluePrimary)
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
    if (showFullScreenCompare) {
        val sorted = selection.sortedBy { it.timestamp }
        val before = sorted.firstOrNull()
        val after = sorted.lastOrNull().takeIf { selection.size > 1 }

        Dialog(
            onDismissRequest = { showFullScreenCompare = false },
            properties = DialogProperties(usePlatformDefaultWidth = false) // Makes it truly full screen
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Image (Zoomable)
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().padding(2.dp)) {
                        ZoomableImage(filePath = before?.filePath)
                        Text("BEFORE\n${before?.dateAdded}", color = Color.White, fontFamily = Poppins, fontSize = 12.sp, modifier = Modifier.align(Alignment.TopCenter).padding(10.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }

                    // Divider
                    Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(Color.DarkGray))

                    // Right Image (Zoomable)
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().padding(2.dp)) {
                        ZoomableImage(filePath = after?.filePath)
                        Text("AFTER\n${after?.dateAdded}", color = Color.White, fontFamily = Poppins, fontSize = 12.sp, modifier = Modifier.align(Alignment.TopCenter).padding(10.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }

                // Close Button
                IconButton(
                    onClick = { showFullScreenCompare = false },
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(Icons.Default.Close, "Close", tint = Color.White)
                }
            }
        }
    }

    // --- SOURCE DIALOG ---
    if (showSourceDialog) {
        AlertDialog(
            onDismissRequest = { showSourceDialog = false },
            title = { Text("Add Photo", fontFamily = Poppins, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SourceOption("Take a picture", Icons.Default.CameraAlt, BluePrimary) {
                        showSourceDialog = false
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) launchCameraLogic()
                        else permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                    SourceOption("Select from Gallery", Icons.Default.PhotoLibrary, Color(0xFFFB8C00)) {
                        showSourceDialog = false
                        galleryLauncher.launch("image/*")
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showSourceDialog = false }) { Text("Cancel", color = Color.Gray) } }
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
        color = Color.White,
        shadowElevation = 6.dp,
        shape = RoundedCornerShape(20.dp)
    ) {
        Box {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .height(300.dp)
            ) {
                ComparisonSlot(photo = beforePhoto, label = "Before", modifier = Modifier.weight(1f))
                Column(
                    modifier = Modifier.width(16.dp).fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(Modifier.width(1.dp).fillMaxHeight(0.8f).background(Color.LightGray))
                }
                ComparisonSlot(photo = afterPhoto, label = "After", modifier = Modifier.weight(1f))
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
                    Icon(Icons.Default.Fullscreen, "Expand", tint = Color.White)
                }
            }
        }
    }
}

// --------------------------------------------------------
// UI COMPONENT: Zoomable Image Logic
// --------------------------------------------------------
@Composable
fun ZoomableImage(filePath: String?) {
    if (filePath == null) {
        Box(modifier = Modifier.fillMaxSize().background(Color.DarkGray), contentAlignment = Alignment.Center) {
            Text("Select", color = Color.White)
        }
        return
    }

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(androidx.compose.ui.graphics.RectangleShape) // Clip to bounds so zoom doesn't overlap
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(1f, 4f) // Max zoom 4x

                    // Allow panning only when zoomed in
                    if (scale > 1f) {
                        val newOffset = offset + pan
                        // Simple boundary check could go here, but allowing free pan is smoother for body comparisons
                        offset = newOffset
                    } else {
                        offset = Offset.Zero
                    }
                }
            }
    ) {
        val imageModel = if (filePath.startsWith("http")) filePath else File(filePath)
        Image(
            painter = rememberAsyncImagePainter(coil.request.ImageRequest.Builder(LocalContext.current)
                .data(imageModel)
                .crossfade(true)
                .build()),
            contentDescription = null,
            contentScale = ContentScale.Fit, // Fit ensures whole body is seen initially
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
        )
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
            } catch (e: Exception) {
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
        color = LightGrayBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = color)
            Spacer(Modifier.width(16.dp))
            Text(title, fontFamily = Poppins)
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
                .background(LightGrayBg),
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
                Text("Select...", color = Color.Gray, fontFamily = Poppins, fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, fontWeight = FontWeight.Bold, fontFamily = Poppins, fontSize = 14.sp, color = TextDark)
        Text(photo?.dateAdded ?: "--", color = Color.Gray, fontSize = 11.sp, fontFamily = Poppins)
    }
}

@Composable
fun PhotoGridItem(photo: ProgressPhotoEntity, isSelected: Boolean, onSelect: () -> Unit, onDelete: () -> Unit) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth().aspectRatio(0.8f).clickable { onSelect() }
            .border(width = if (isSelected) 3.dp else 0.dp, color = if (isSelected) BluePrimary else Color.Transparent, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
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
                    Text(photo.dateAdded, fontSize = 12.sp, fontFamily = Poppins, color = TextDark, fontWeight = FontWeight.Medium)
                    Icon(Icons.Default.Delete, "Delete", tint = Color.LightGray, modifier = Modifier.size(18.dp).clickable { showDeleteDialog = true })
                }
            }
            if(isSelected) Icon(Icons.Default.CheckCircle, "Selected", tint = BluePrimary, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).background(Color.White, CircleShape).border(1.dp, BluePrimary, CircleShape))
        }
    }
    if (showDeleteDialog) {
        AlertDialog(onDismissRequest = { showDeleteDialog = false }, title = { Text("Delete?", fontFamily = Poppins) }, confirmButton = { Button(onClick = { onDelete(); showDeleteDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) { Text("Delete", fontFamily = Poppins) } }, dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel", fontFamily = Poppins) } })
    }
}