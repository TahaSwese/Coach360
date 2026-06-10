package com.example.coach360.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.coach360.language.LanguageManager.isArabic
import com.example.coach360.language.appstrings
import com.example.coach360.theme.ThemeColors
import com.example.coach360.theme.ThemeColors.TextPrimary
import com.example.coach360.theme.ThemeColors.TextSecondary
import com.example.coach360.ui.weight.InBodyViewModel
import com.example.coach360.utils.app.FailDialog
import com.example.coach360.utils.app.SuccessDialog
import com.example.coach360.utils.media.WorkoutExporter
import com.example.coach360.utils.media.ZoomableImage
import kotlinx.coroutines.launch
import java.io.File


@Composable
fun InBodyScreenContent(onBack: () -> Unit) {
    val context = LocalContext.current
    val viewModel: InBodyViewModel = viewModel()
    val records by viewModel.records.collectAsState()

    // States
    val showAiDialog = remember { mutableStateOf(false) }
    val selectedZoomImage = remember { mutableStateOf<String?>(null) }
    val reportText = remember { mutableStateOf<String?>(null) }
    var isAnalyzing by remember { mutableStateOf(false) }
    val showSuccess = remember { mutableStateOf(false) }
    val failMessage = remember { mutableStateOf<String?>(null) }
    val showLangDialog = remember { mutableStateOf(false) }
    val pendingInBodyPath = remember { mutableStateOf<String?>(null) }

    // Camera/Gallery Launchers
    var tempFile by remember { mutableStateOf<File?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && tempFile != null) viewModel.addRecord(context, Uri.fromFile(tempFile))
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) viewModel.addRecord(context, uri)
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            val file = File.createTempFile("INBODY_", ".jpg", context.cacheDir)
            tempFile = file
            cameraLauncher.launch(FileProvider.getUriForFile(context, "${context.packageName}.provider", file))
        }
    }

    fun launchCamera() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            val file = File.createTempFile("INBODY_", ".jpg", context.cacheDir)
            tempFile = file
            cameraLauncher.launch(FileProvider.getUriForFile(context, "${context.packageName}.provider", file))
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // --- MAIN SCREEN ---
    if (reportText.value == null) {
        Scaffold(
            topBar = { AppTopBar(title = appstrings.inbodyTitle, onBack = onBack) },
            containerColor = V0Surface,
            bottomBar = {
                Box(modifier = Modifier.padding(16.dp).navigationBarsPadding()) {
                    Button(
                        onClick = { showAiDialog.value = true },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F91E6)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isAnalyzing) {
                            CircularProgressIndicator(color = V0TextDark, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(appstrings.Processing, fontFamily = AppFont, color = V0TextDark)
                        } else {
                            Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFFFFD700))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(appstrings.chefAnalyzeText, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
                        }
                    }
                }
            }
        ) { padding ->
            Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
                // Top Action Buttons
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.weight(1f).height(80.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ThemeColors.Border)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.Upload, null, tint = TextPrimary)
                            Spacer(Modifier.height(8.dp))
                            Text(appstrings.inbodyUploadPhoto, color = TextPrimary, fontFamily = AppFont, fontSize = 13.sp)
                        }
                    }
                    OutlinedButton(
                        onClick = { launchCamera() },
                        modifier = Modifier.weight(1f).height(80.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ThemeColors.Border)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.CameraAlt, null, tint = TextPrimary)
                            Spacer(Modifier.height(8.dp))
                            Text(appstrings.inbodyScanPaper, color = TextPrimary, fontFamily = AppFont, fontSize = 13.sp)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Grid View
                if (records.isEmpty()) {
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier.size(80.dp).background(Color(0xFFF3F4F6), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.CameraAlt, null, tint = Color(0xFF2196F3), modifier = Modifier.size(40.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(appstrings.inbodyPutPaper, fontWeight = FontWeight.Bold, fontSize = 18.sp,color = TextPrimary)
                        Spacer(Modifier.height(8.dp))
                        Text(appstrings.inbodyDescription, color = TextSecondary, fontSize = 14.sp, textAlign = TextAlign.Center)
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(records) { record ->
                            Box(
                                modifier = Modifier
                                    .aspectRatio(0.7f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, ThemeColors.Border, RoundedCornerShape(12.dp))
                            ) {
                                AsyncImage(
                                    model = record.filePath,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                // Gradient Overlay at bottom
                                Box(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(40.dp).background(
                                    V0Surface.copy(alpha = 0.5f)))
                                Text(record.dateAdded, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.BottomStart).padding(8.dp))

                                // Zoom Icon
                                IconButton(onClick = { selectedZoomImage.value = record.filePath }, modifier = Modifier.align(Alignment.TopStart).padding(4.dp).size(32.dp).background(Color.DarkGray.copy(alpha=0.8f), RoundedCornerShape(8.dp))) {
                                    Icon(Icons.Default.ZoomIn, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                                // Delete Icon
                                IconButton(onClick = { viewModel.deleteRecord(record) }, modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(32.dp).background(Color.Red, RoundedCornerShape(8.dp))) {
                                    Icon(Icons.Default.Delete, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        // --- REPORT VIEW ---
        val graphicsLayer = rememberGraphicsLayer()
        val scope = rememberCoroutineScope()

        Scaffold(
            topBar = { AppTopBar(title = appstrings.inbodyAiReportTitle, onBack = { reportText.value = null }) },
            containerColor = V0Background,
            bottomBar = {
                Box(modifier = Modifier.padding(16.dp).navigationBarsPadding()) {
                    Button(
                        onClick = {
                            scope.launch {
                                if (WorkoutExporter.saveTableToStorage(context, graphicsLayer)) showSuccess.value = true
                                else {
                                    val msg = if (isArabic) "فشل الحفظ" else "Failed to save"
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(appstrings.inbodySaveReport, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = V0TextDark)
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // The Exportable Canvas
                Card(
                    modifier = Modifier.fillMaxWidth().drawWithContent {
                        graphicsLayer.record { this@drawWithContent.drawContent() }
                        drawLayer(graphicsLayer)
                    },
                    colors = CardDefaults.cardColors(containerColor = V0Surface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        val rawText = reportText.value ?: ""

                        // SMART DETECTOR: Only consider it Arabic if there are more than 10 Arabic characters.
                        // This prevents a single stray Arabic word from ruining an English layout!
                        val arabicCharCount = rawText.count { it.code in 0x0600..0x06FF }
                        val isArabic = arabicCharCount > 10

                        // MAGIC FIX: Insert an invisible Right-To-Left Mark (\u200F) after colons
                        val processedText = if (isArabic) {
                            rawText.replace(":", ":\u200F ")
                        } else {
                            rawText
                        }

                        // Automatically finds **text** and makes it a Large, Bold, Blue Header!
                        val styledText = buildAnnotatedString {
                            val parts = processedText.split("**")
                            parts.forEachIndexed { index, part ->
                                    if (index % 2 == 0) {
                                        append(part) // Normal Text
                                    } else {
                                        // Header Text!
                                        withStyle(
                                            style = SpanStyle(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp,
                                                color = Color(0xFF1976D2)
                                            )
                                        ) {
                                            append(part)
                                        }
                                    }
                                }
                            }
                        Text(
                            text = styledText,
                            fontSize = 16.sp,
                            color = TextPrimary,
                            lineHeight = 26.sp,
                            fontFamily = if (isArabic) Tajawal else Poppins,
                            textAlign = if (isArabic) TextAlign.Right else TextAlign.Left,
                            style = androidx.compose.material3.LocalTextStyle.current.copy(
                                textDirection = if (isArabic) TextDirection.Rtl
                                else TextDirection.Ltr
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    // --- DIALOGS & OVERLAYS ---

    if (showAiDialog.value) {
        Dialog(onDismissRequest = { showAiDialog.value = false }) {
            Surface(shape = RoundedCornerShape(16.dp), color = ThemeColors.Surface) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.width(24.dp))
                        Text(appstrings.inbodyChoosePaper, fontWeight = FontWeight.Bold, fontSize = 18.sp, fontFamily = AppFont, color = V0TextDark)
                        IconButton(onClick = { showAiDialog.value = false }, modifier = Modifier.size(48.dp)) { Icon(Icons.Default.Close, null, tint = V0TextDark) }
                    }
                    Spacer(Modifier.height(8.dp))

                    Text(appstrings.inbodySelectImageDesc, color = TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = { showAiDialog.value = false; galleryLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Outlined.Upload, null, tint = TextPrimary); Spacer(Modifier.width(8.dp))
                        Text(appstrings.inbodyUploadNewImage, color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(16.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = ThemeColors.Border)
                        Text(appstrings.inbodyOrSelectImage, color = TextPrimary, fontSize = 12.sp)
                        HorizontalDivider(modifier = Modifier.weight(1f), color = ThemeColors.Border)
                    }
                    Spacer(Modifier.height(16.dp))
                    LazyVerticalGrid(columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.heightIn(max = 200.dp)) {
                        items(records) { record ->
                            AsyncImage(
                                model = record.filePath, contentDescription = null, contentScale = ContentScale.Crop,
                                modifier = Modifier.aspectRatio(0.7f).clip(RoundedCornerShape(8.dp)).clickable {
                                    if (!isOnline(context)) {
                                        failMessage.value = "CHEF_NO_INTERNET"
                                        return@clickable
                                    }
                                    // Save the path and open the language selector!
                                    pendingInBodyPath.value = record.filePath
                                    showAiDialog.value = false
                                    showLangDialog.value = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (selectedZoomImage.value != null) {
        Dialog(onDismissRequest = { selectedZoomImage.value = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xFF111827))) {

                // 1. Hoist the animatable states
                val scale = remember { Animatable(1f) }
                val offsetX = remember { Animatable(0f) }
                val offsetY = remember { Animatable(0f) }
                val coroutineScope = rememberCoroutineScope()

                // 2. Call ZoomableImage
                ZoomableImage(
                    data = selectedZoomImage.value,
                    scale = scale,
                    offsetX = offsetX,
                    offsetY = offsetY,
                    modifier = Modifier.fillMaxSize()
                )

                IconButton(onClick = { selectedZoomImage.value = null }, modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)) { Icon(Icons.Default.Close, null, tint = ThemeColors.Surface) }

                // 3. Smooth Animating Bottom Controls
                Row(modifier = Modifier.align(Alignment.BottomCenter).padding(24.dp).background(
                    TextPrimary.copy(alpha=0.7f), RoundedCornerShape(12.dp)), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        coroutineScope.launch {
                            val newScale = (scale.value - 0.5f).coerceAtLeast(1f)
                            launch { scale.animateTo(newScale, tween(200)) }
                            if (newScale == 1f) {
                                launch { offsetX.animateTo(0f, tween(200)) }
                                launch { offsetY.animateTo(0f, tween(200)) }
                            }
                        }
                    }) { Icon(Icons.Default.Remove, null, tint = ThemeColors.Surface) }

                    Text("${(scale.value * 100).toInt()}%", color = ThemeColors.Surface, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))

                    IconButton(onClick = {
                        coroutineScope.launch {
                            scale.animateTo((scale.value + 0.5f).coerceAtMost(4f), tween(200))
                        }
                    }) { Icon(Icons.Default.Add, null, tint = ThemeColors.Surface) }
                }
            }
        }
    }

    if (showSuccess.value) SuccessDialog(message = appstrings.inbodyReportSaved) { showSuccess.value = false }
    if (failMessage.value != null) {
        val displayMsg = when (failMessage.value) {
            "CHEF_NO_INTERNET" -> appstrings.chefNoInternet
            "NOT_INBODY" -> appstrings.inbodyNotValidPaper
            "ANALYSIS_FAILED" -> appstrings.inbodyAnalysisFailed
            else -> failMessage.value!!
        }
        FailDialog(message = displayMsg) { failMessage.value = null }
    }
    if (showLangDialog.value) {
        AiLanguageSelectionDialog(
            onDismiss = {
                showLangDialog.value = false
                pendingInBodyPath.value = null
            },
            onLanguageSelected = { lang ->
                showLangDialog.value = false
                val path = pendingInBodyPath.value ?: return@AiLanguageSelectionDialog

                isAnalyzing = true
                viewModel.analyzeExisting(context, path, lang) { result ->
                    isAnalyzing = false
                    if (result == "NOT_INBODY") {
                        failMessage.value = "NOT_INBODY"
                    } else if (result != null) {
                        reportText.value = result
                    } else {
                        failMessage.value = "ANALYSIS_FAILED"
                    }
                }
                pendingInBodyPath.value = null
            }
        )
    }
}