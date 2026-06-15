package com.example.coach360.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.coach360.data.chef.ChefArchiveEntity
import com.example.coach360.language.appstrings
import com.example.coach360.theme.ThemeColors
import com.example.coach360.theme.ThemeColors.TextPrimary
import com.example.coach360.theme.ThemeColors.TextSecondary
import com.example.coach360.ui.chef.ChefAIViewModel
import com.example.coach360.ui.chef.ChefUiState
import com.example.coach360.ui.chef.createCountImageFile
import com.example.coach360.ui.chef.formatText
import com.example.coach360.ui.chef.getBitmapFromUri
import com.example.coach360.utils.app.FailDialog
import com.example.coach360.utils.app.SuccessDialog

// ==========================
// SECTION: CHEF AI
// ==========================
@Composable
fun ActionTile(title: String, icon: ImageVector, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, shape = RoundedCornerShape(16.dp), color = ThemeColors.Surface, shadowElevation = 2.dp, modifier = modifier.height(80.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.1f))) {
                Icon(icon, null, tint = color)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, fontFamily = AppFont, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}
@Composable
fun MainChefScreen(
    viewModel: ChefAIViewModel,
    context: Context,
    uiState: ChefUiState
) {
    val scrollState = rememberScrollState()

    // States
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var currentPhotoUri by remember { mutableStateOf<Uri?>(null) }
    val showSuccessDialog = remember { mutableStateOf(false) }
    val failMessage = remember { mutableStateOf<String?>(null) }
    val showLangDialog = remember { mutableStateOf(false) }
    val alreadySavedMessage = appstrings.chefAlreadySaved
    val failMessageText = appstrings.chefNoInternet

    // --- LAUNCHERS ---
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentPhotoUri != null) {
            selectedBitmap = getBitmapFromUri(context, currentPhotoUri!!)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val photoFile = createCountImageFile(context)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", photoFile)
            currentPhotoUri = uri
            cameraLauncher.launch(uri)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedBitmap = getBitmapFromUri(context, it) }
    }

    val primaryBlue = Color(0xFF1976D2)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = buildAnnotatedString {
                withStyle(style = SpanStyle(color = TextPrimary)) {
                    append(appstrings.chefTitlePart1)
                }
                withStyle(style = SpanStyle(color = Color(0xFFFFA500))) {
                    append(appstrings.chefTitlePart2)
                }
                withStyle(style = SpanStyle(color = TextPrimary)) {
                    append(appstrings.chefTitlePart3)
                }
                withStyle(style = SpanStyle(color = Color(0xFF00AA00))) {
                    append(appstrings.chefTitlePart4)
                }
                withStyle(style = SpanStyle(color = TextPrimary)) {
                    append(appstrings.chefTitlePart5)
                }
            },
            fontFamily = AppFont,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Blue,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // PREVIEW BOX
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(ThemeColors.Surface)
                .animateContentSize()
        ) {
            if (selectedBitmap != null) {
                Image(
                    bitmap = selectedBitmap!!.asImageBitmap(),
                    contentDescription = "Food",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRoundRect(
                        color = Color.LightGray,
                        style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 20f), 0f)),
                        cornerRadius = CornerRadius(24.dp.toPx())
                    )
                }
                Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CameraAlt, null, tint = primaryBlue.copy(alpha = 0.8f), modifier = Modifier.size(48.dp))
                    Text(appstrings.chefNoImage, color = TextPrimary, fontFamily = AppFont)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ACTION BUTTONS
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ActionTile(title = appstrings.chefCamera, icon = Icons.Default.CameraAlt, color = primaryBlue, onClick = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                    val photoFile = createCountImageFile(context)
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", photoFile)
                    currentPhotoUri = uri
                    cameraLauncher.launch(uri)
                } else {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }, modifier = Modifier.weight(1f))

            ActionTile(title = appstrings.chefGallery, icon = Icons.Default.PhotoLibrary, color = Color(0xFFFB8C00), onClick = { galleryLauncher.launch("image/*") }, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ANALYZE BUTTON
        val isLoading = uiState is ChefUiState.Loading
        Button(
            onClick = {
                if (!isOnline(context)) {
                    failMessage.value = failMessageText
                    return@Button
                }
                showLangDialog.value = true
            },
            enabled = selectedBitmap != null && !isLoading,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F91E6), disabledContainerColor = Color(0xFF969696)),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = V0TextDark, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(appstrings.Processing, fontFamily = AppFont, color = V0TextDark)
            } else {
                Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFFFFD700))
                Spacer(modifier = Modifier.width(10.dp))
                Text(appstrings.chefAnalyze, fontFamily = AppFont, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // DISPLAY RESULTS
        AnimatedVisibility(
            visible = uiState is ChefUiState.Success,
            enter = fadeIn() + slideInVertically(initialOffsetY = { 100 })
        ) {
            if (uiState is ChefUiState.Success) {
                val resultText = uiState.recipeText

                val archivedList by viewModel.archivedRecipes.collectAsState(initial = emptyList())

                val isSaved = remember(resultText, archivedList) {
                    archivedList.any { it.content == resultText }
                }
                    Column {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            elevation = CardDefaults.cardElevation(8.dp),
                            colors = CardDefaults.cardColors(containerColor = ThemeColors.Surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                // Header with SAVE Button
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(74.dp)
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    Color(
                                                        0xFFFF9800
                                                    ), Color(0xFFFFC107)
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // 1. TEXT (Using weight(1f) stops it from crushing the buttons!)
                                        Text(
                                            text = appstrings.chefAnalyzeText,
                                            fontFamily = AppFont,
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ThemeColors.Surface,
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )

                                        Spacer(modifier = Modifier.width(8.dp))

                                        // 2. SAVE BUTTON
                                        IconButton(
                                            onClick = {
                                                if (!isSaved) {
                                                    viewModel.saveToArchive(resultText)
                                                    showSuccessDialog.value = true
                                                } else {
                                                    Toast.makeText(
                                                        context,
                                                        alreadySavedMessage,
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            },
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                contentDescription = "Save",
                                                tint = if (isSaved) Color.Green else Color.Blue.copy(
                                                    alpha = 0.6f
                                                ),
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        // 3. DELETE (X) BUTTON
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFE53935))
                                                .clickable { viewModel.clearResponse() },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Clear",
                                                tint = ThemeColors.Surface,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                SelectionContainer {
                                    val cleanText = formatText(resultText)
                                    val isArabic = cleanText.trim().firstOrNull()?.let { char ->
                                        val dir = Character.getDirectionality(char)
                                        dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT || dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC
                                    } ?: false

                                    Text(
                                        text = cleanText,
                                        fontFamily = if (isArabic) Tajawal else Poppins,
                                        fontWeight = if (isArabic) FontWeight.Bold else FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = TextPrimary,
                                        lineHeight = 26.sp,
                                        textAlign = if (isArabic) TextAlign.Right else TextAlign.Left,
                                        style = LocalTextStyle.current.copy(
                                            textDirection = if (isArabic) TextDirection.Rtl
                                            else TextDirection.Content
                                        ),
                                        modifier = Modifier
                                            .padding(20.dp)
                                            .fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

        if (uiState is ChefUiState.Error) {
            Text(uiState.message, color = Color.Red, modifier = Modifier.padding(16.dp))
        }

        Spacer(modifier = Modifier.height(60.dp))
    }
    if (showSuccessDialog.value) {
        SuccessDialog(
            message = appstrings.chefIsSaved,
            onDismiss = { showSuccessDialog.value = false }
        )
    }
    if (failMessage.value != null) {
        FailDialog(message = failMessage.value!!) { failMessage.value = null }
    }
    if (showLangDialog.value) {
        AiLanguageSelectionDialog(
            onDismiss = { showLangDialog.value = false },
            onLanguageSelected = { lang ->
                showLangDialog.value = false
                selectedBitmap?.let { viewModel.analyzeImage(it, lang) }
            }
        )
    }
}
@Composable
fun SavedRecipesScreen(viewModel: ChefAIViewModel) {
    val savedList by viewModel.archivedRecipes.collectAsState(initial = emptyList())

    if (savedList.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.BookmarkBorder, null, tint = TextSecondary, modifier = Modifier.size(60.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text(appstrings.chefNoSavedRecipe, fontFamily = AppFont, color = V0TextDark)
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(savedList) { item ->
                SavedRecipeCard(
                    item = item,
                    onDelete = { viewModel.deleteArchive(it) }
                )
            }
        }
    }
}

@Composable
fun SavedRecipeCard(item: ChefArchiveEntity, onDelete: (ChefArchiveEntity) -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // --- SMART TITLE EXTRACTION ---
    val title = remember(item.content) {
        // 1. Remove Markdown bold/header tags
        val raw = item.content.replace(Regex("[*#]"), "")
        val lines = raw.lines().map { it.trim() }.filter { it.isNotBlank() }

        // 2. Grab the very first line (since we forced the AI to put the name there)
        val firstLine = lines.firstOrNull() ?: ""

        // 3. Extract whatever comes AFTER the colon
        var extracted = if (firstLine.contains(":")) {
            firstLine.substringAfter(":").trim()
        } else if (firstLine.contains("：")) { // Handles Asian/Arabic wide colons just in case
            firstLine.substringAfter("：").trim()
        } else {
            firstLine // Fallback to the whole line if AI forgot the colon
        }

        // 4. Clean up any leftover numbering, generic words, or brackets
        extracted = extracted
            .replace(Regex("[\\[\\](){}]"), "")
            .replace(Regex("^[0-9١-٩]+[.\\-)]\\s*"), "")
            .replace("Food Name", "", ignoreCase = true)
            .replace("Name", "", ignoreCase = true)
            .replace("اسم الطعام", "")
            .replace("اسم الوجبة", "")
            .replace("اسم الطبق", "")
            .replace("الاسم", "")
            .trim()

        // 5. Final fallback
        extracted.ifBlank { "وجبة غير محددة" }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = ThemeColors.Surface),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.clickable { isExpanded = !isExpanded }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // Force RTL for Arabic support
            androidx.compose.runtime.CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Bold,
                            fontFamily = Tajawal, // Enforced Arabic Font
                            fontSize = 17.sp,
                            lineHeight = 22.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.dateSaved,
                            fontSize = 12.sp,
                            color = TextSecondary,
                            fontFamily = AppFont
                        )
                    }

                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color.Red.copy(alpha = 0.7f),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            if (isExpanded) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                val cleanText = formatText(item.content)
                CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Rtl
                ) {
                    Text(
                        text = cleanText,
                        fontFamily = Tajawal,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Text(
                    text = appstrings.clickToShowMore,
                    fontSize = 14.sp,
                    color = Color(0xFF1976D2),
                    fontFamily = AppFont,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                )
            }

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text(text = appstrings.deleteRecipeTitle, fontFamily = AppFont, fontWeight = FontWeight.Bold, color = TextPrimary) },
                    text = { Text(text = appstrings.deleteRecipeMsg, fontFamily = AppFont, fontWeight = FontWeight.Bold, color = TextSecondary) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                onDelete(item)
                                showDeleteDialog = false
                            }
                        ) {
                            Text(text = appstrings.Delete, color = Color.Red, fontFamily = AppFont, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) {
                            Text(text = appstrings.Cancel, fontFamily = AppFont, color = TextSecondary)
                        }
                    },
                    containerColor = ThemeColors.Surface,
                    shape = RoundedCornerShape(16.dp)
                )
            }
        }
    }
}