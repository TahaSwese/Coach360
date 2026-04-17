package com.example.coach360.ui.ai

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.data.chef.ChefArchiveEntity
import com.example.coach360.database.AppDatabase
import com.example.coach360.ui.components.ActionTile
import com.example.coach360.ui.components.BottomNavScreen
import com.example.coach360.ui.components.CoachBottomBar
import com.example.coach360.ui.components.NotoSansArabic
import com.example.coach360.ui.components.Poppins
import com.example.coach360.ui.dashboard.MainActivity
import com.example.coach360.ui.reports.ReportsActivity
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.core.graphics.scale
import com.example.coach360.R
import com.example.coach360.ui.about.AboutActivity
import com.example.coach360.utils.UserStore
import kotlinx.coroutines.flow.first
import androidx.compose.material.icons.filled.Close
import kotlinx.coroutines.withContext

class ChefActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            ChefScreenContent(onBack = { val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                finish()
            })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChefScreenContent(onBack: () -> Unit) {
    BackHandler { onBack() }
    val viewModel: ChefAIViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Navigation State (False = Main Screen, True = Archive Screen)
    var showArchive by remember { mutableStateOf(false) }

    // --- NAVIGATION LOGIC ---
    fun navToHome() {
        val intent = Intent(context, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        context.startActivity(intent)
        (context as? ComponentActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }
    fun navToReports() {
        val intent = Intent(context, ReportsActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        context.startActivity(intent)
        (context as? ComponentActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)

    }
    fun navToChef() { /* Already Here */ }
    fun navToAbout() {
        val intent = Intent(context, AboutActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        context.startActivity(intent)
        (context as? ComponentActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }

    BackHandler {
        navToHome()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (showArchive) "Saved Recipes" else "Smart Chef AI",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { if (showArchive) showArchive = false else navToHome() },
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    // Button to toggle Archive Screen
                    if (!showArchive) {
                        IconButton(onClick = { showArchive = true }) {
                            Icon(
                                Icons.Default.Bookmarks,
                                contentDescription = "History",
                                tint = Color(0xFF1976D2),
                                modifier = Modifier
                                    .size(38.dp)
                                    .padding(end = 8.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF8F9FB))
            )
        },
        containerColor = Color(0xFFF8F9FB),
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Box(modifier = Modifier.navigationBarsPadding()) {
                CoachBottomBar(
                    currentScreen = BottomNavScreen.CHEF,
                    onHomeClick = { navToHome() },
                    onReportsClick = { navToReports() },
                    onChefClick = { navToChef() },
                    onCoachesClick = {
                        val intent =
                            Intent(context, com.example.coach360.ui.chat.ChatScreen::class.java)
                        intent.flags =
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        context.startActivity(intent)
                        (context as? android.app.Activity)?.overridePendingTransition(
                            R.anim.fade_in,
                            R.anim.fade_out
                        )
                    },
                    onAboutClick = { navToAbout() }
                )
            }
        }
    ) { paddingValues ->

        Box(modifier = Modifier.padding(paddingValues)) {
            if (showArchive) {
                // Show Archive Screen
                SavedRecipesScreen(viewModel)
            } else {
                // Show Main AI Screen
                MainChefScreen(viewModel, context, uiState)
            }
        }
    }
}

// ----------------------------------------------------
// SCREEN 1: THE MAIN AI CAMERA SCREEN
// ----------------------------------------------------
@Composable
fun MainChefScreen(
    viewModel: ChefAIViewModel,
    context: Context,
    uiState: ChefUiState
) {
    val scrollState = rememberScrollState()

    // State for Images
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var currentPhotoUri by remember { mutableStateOf<Uri?>(null) }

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
                withStyle(style = SpanStyle(color = Color.Black)) {
                    append("Take a picture of your ")
                }
                withStyle(style = SpanStyle(color = Color(0xFFFFA500))) {
                    append("FOOD\n")
                }
                withStyle(style = SpanStyle(color = Color.Black)) {
                    append(" And Get AI  ")
                }
                withStyle(style = SpanStyle(color = Color(0xFF00AA00))) {
                    append("RECIPES")
                }
                withStyle(style = SpanStyle(color = Color.Black)) {
                    append("!")
                }
            },
            fontFamily = Poppins,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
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
                .background(Color.White)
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
                    Text("No Image Selected", color = Color.Black, fontFamily = Poppins)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ACTION BUTTONS
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ActionTile(title = "Camera", icon = Icons.Default.CameraAlt, color = primaryBlue, onClick = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                    val photoFile = createCountImageFile(context)
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", photoFile)
                    currentPhotoUri = uri
                    cameraLauncher.launch(uri)
                } else {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }, modifier = Modifier.weight(1f))

            ActionTile(title = "Gallery", icon = Icons.Default.PhotoLibrary, color = Color(0xFFFB8C00), onClick = { galleryLauncher.launch("image/*") }, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ANALYZE BUTTON
        val isLoading = uiState is ChefUiState.Loading
        Button(
            onClick = { selectedBitmap?.let { viewModel.analyzeImage(it) } },
            enabled = selectedBitmap != null && !isLoading,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black, disabledContainerColor = Color.Gray),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Processing...", fontFamily = Poppins)
            } else {
                Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFFFFD700))
                Spacer(modifier = Modifier.width(10.dp))
                Text("Identify & Get Recipes", fontFamily = Poppins, fontWeight = FontWeight.Bold)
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
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            // Header with SAVE Button
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                                    .background(
                                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                                            colors = listOf(Color(0xFFFF9800), Color(0xFFFFC107))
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
                                    Text("Analysis & Recipes", fontFamily = Poppins, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Spacer(modifier = Modifier.weight(1f))

                                    // 1. SAVE BUTTON
                                    IconButton(
                                        onClick = {
                                            if (!isSaved) {
                                                viewModel.saveToArchive(resultText)
                                                Toast.makeText(context, "Recipe Saved!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Already Saved!", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if(isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                            contentDescription = "Save",
                                            tint = if(isSaved) Color.Green else Color.Blue.copy(alpha = 0.6f),
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(9.dp))

                                    // 2. DELETE (X) BUTTON
                                    IconButton(
                                        onClick = { viewModel.clearResponse() }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear",
                                            tint = Color.Red.copy(alpha = 0.8f),
                                            modifier = Modifier
                                                .size(74.dp)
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
                                    fontFamily = if (isArabic) NotoSansArabic else Poppins,
                                    fontWeight = if (isArabic) FontWeight.SemiBold else FontWeight.Normal,
                                    fontSize = 14.sp,
                                    color = Color(0xFF37474F),
                                    lineHeight = 26.sp,
                                    textAlign = if (isArabic) TextAlign.Right else TextAlign.Left,
                                    style = LocalTextStyle.current.copy(
                                        textDirection = if (isArabic) androidx.compose.ui.text.style.TextDirection.Rtl
                                        else androidx.compose.ui.text.style.TextDirection.Content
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
}

// ----------------------------------------------------
// SCREEN 2: THE ARCHIVE SCREEN (SAVED RECIPES)
// ----------------------------------------------------
@Composable
fun SavedRecipesScreen(viewModel: ChefAIViewModel) {
    val savedList by viewModel.archivedRecipes.collectAsState(initial = emptyList())

    if (savedList.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.BookmarkBorder, null, tint = Color.Gray, modifier = Modifier.size(60.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("No Saved Recipes", fontFamily = Poppins, color = Color.Gray)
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

    // --- ARABIC TITLE EXTRACTION ---
    val title = remember(item.content) {
        val raw = item.content.replace(Regex("[*#]"), "")
        val lines = raw.lines().map { it.trim() }.filter { it.isNotBlank() }
        val index = lines.indexOfFirst {
            it.startsWith("1") || it.startsWith("١") || it.contains("اسم")
        }.let { if (it == -1) 0 else it }

        val targetLine = lines.getOrElse(index) { "" }
        val extracted = if (targetLine.contains(":")) {
            val afterColon = targetLine.substringAfter(":").trim()
            afterColon.ifEmpty { lines.getOrElse(index + 1) { "" } }
        } else { targetLine }

        extracted
            .replace(Regex("^[0-9١-٩]+[.\\-\\)]"), "")
            .replace("اسم الطعام", "")
            .replace("الاسم", "")
            .replace("اسم الطبق", "")
            .replace(":", "")
            .trim()
            .ifBlank { "وجبة غير محددة" }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.clickable { isExpanded = !isExpanded }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // Force RTL for Arabic support
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Bold,
                            fontFamily = NotoSansArabic, // Enforced Arabic Font
                            fontSize = 17.sp,
                            lineHeight = 22.sp,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.dateSaved,
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontFamily = Poppins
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
                    androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl
                ) {
                    Text(
                        text = cleanText,
                        fontFamily = NotoSansArabic,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Text(
                    text = "انقر هنا لإظهار المزيد",
                    fontSize = 14.sp,
                    color = Color(0xFF1976D2),
                    fontFamily = NotoSansArabic,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp).fillMaxWidth()
                )
            }

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text(text = "حذف الوصفة", fontFamily = NotoSansArabic) },
                    text = { Text("هل أنت متأكد من حذف هذه الوصفة؟", fontFamily = NotoSansArabic) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                onDelete(item)
                                showDeleteDialog = false
                            }
                        ) {
                            Text("حذف", color = Color.Red, fontFamily = NotoSansArabic, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) {
                            Text("إلغاء", fontFamily = NotoSansArabic)
                        }
                    },
                    containerColor = Color.White,
                    shape = RoundedCornerShape(16.dp)
                )
            }
        }
    }
}
// ----------------------------------------------------
// VIEWMODEL
// ----------------------------------------------------
class ChefAIViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val dao = db.chefArchiveDao()
    private val userStore = UserStore(application)
    private val apiKey = "AIzaSyC1Fl8ki6-TdO9NhNREo5QZAZi4yWRJp98"

    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = apiKey
    )

    // State
    private val _uiState = MutableStateFlow<ChefUiState>(ChefUiState.Initial)
    val uiState = _uiState.asStateFlow()

    // Track saved status locally to prevent button flickering/resetting
    var isResponseSaved by mutableStateOf(false)
        private set

    // Archive Flow
    val archivedRecipes = dao.getAllArchives()

    init {
        // Load Draft on Startup
        viewModelScope.launch {
            val savedDraft = userStore.userFlow.first().chefDraft
            if (savedDraft.isNotEmpty()) {
                _uiState.value = ChefUiState.Success(savedDraft)
            }
        }
    }

    fun analyzeImage(originalBitmap: Bitmap) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = ChefUiState.Loading
            isResponseSaved = false

            try {
                val resizedBitmap = resizeBitmap(originalBitmap, 1024)
                val inputContent = content {
                    image(resizedBitmap)
                    text("You are an expert Fitness Chef, And an expert Nutritionist. "+
                            "Identify this food/ingredients. "+
                            "Try to respond quickly. "+
                            "answer in Arabic language, Use correct Arabic terminology, use spaces between each Recipe if possible."+
                            "Provide: 1. The Food Name. 2. Estimated Calories/Macros. 3. Four Healthy Recipe Ideas/Variations  4.Use emojis if possible not everytime.")
                }
                val response = generativeModel.generateContent(inputContent)

                response.text?.let { resultText ->
                    // 1. Update UI
                    _uiState.value = ChefUiState.Success(resultText)

                    // 2. Persist Draft Automatically
                    userStore.updateUserData { it.copy(chefDraft = resultText) }

                } ?: run {
                    _uiState.value = ChefUiState.Error("AI returned no text.")
                }
            } catch (e: Exception) {
                _uiState.value = ChefUiState.Error(e.localizedMessage ?: "Connection Error")
            }
        }
    }

    // --- ACTIONS ---

    fun saveToArchive(content: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val currentList = dao.getAllArchives().first()
            if (!currentList.any { it.content == content }) {
                val date = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date())
                dao.insert(ChefArchiveEntity(content = content, dateSaved = date))

                // NEW: Cloud Sync
                val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
                if (uid != null) {
                    val safeId = "archive_${System.currentTimeMillis()}"
                    com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("Users").document(uid).collection("ChefArchives").document(safeId)
                        .set(hashMapOf("content" to content, "dateSaved" to date), com.google.firebase.firestore.SetOptions.merge())
                }
                withContext(Dispatchers.Main) { isResponseSaved = true }
            }
        }
    }

    // NEW: Clear logic
    fun clearResponse() {
        viewModelScope.launch {
            // 1. Clear UI
            _uiState.value = ChefUiState.Initial
            isResponseSaved = false

            // 2. Clear Persistence
            userStore.updateUserData { it.copy(chefDraft = "") }
        }
    }

    fun deleteArchive(item: ChefArchiveEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            // 1. Delete from Local DB
            dao.delete(item)

            // --- 2. REAL-TIME CLOUD DELETION ---
            val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
            if (uid != null) {
                // Find the recipe in the cloud that matches this text and delete it
                com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    .collection("Users").document(uid)
                    .collection("ChefArchives")
                    .whereEqualTo("content", item.content)
                    .get()
                    .addOnSuccessListener { snapshot ->
                        for (doc in snapshot.documents) {
                            doc.reference.delete()
                        }
                    }
            }
        }
    }

    private fun resizeBitmap(source: Bitmap, maxLength: Int): Bitmap {
        try {
            if (source.height <= maxLength && source.width <= maxLength) return source
            val aspectRatio = source.width.toDouble() / source.height.toDouble()
            val targetWidth = if (source.width > source.height) maxLength else (maxLength * aspectRatio).toInt()
            val targetHeight = if (source.width > source.height) (maxLength / aspectRatio).toInt() else maxLength
            return source.scale(targetWidth, targetHeight)
        } catch (_: Exception) { return source }
    }
}

// Helper Objects
sealed class ChefUiState {
    object Initial : ChefUiState()
    object Loading : ChefUiState()
    data class Success(val recipeText: String) : ChefUiState()
    data class Error(val message: String) : ChefUiState()
}

fun getBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return try {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { d, _, _ -> d.isMutableRequired = true }
    } catch (_: Exception) { null }
}
fun createCountImageFile(context: Context): File {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    return File.createTempFile("JPEG_${timeStamp}_", ".jpg", context.externalCacheDir)
}
fun formatText(raw: String): String {
    return raw
        .replace("**", "")
        .replace("##", "")
        .replace("* ", "•")
        .trim()
}