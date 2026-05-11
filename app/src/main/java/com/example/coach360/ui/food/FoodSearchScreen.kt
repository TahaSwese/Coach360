package com.example.coach360.ui.food

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.example.coach360.base.BaseActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.database.AppDatabase
import com.example.coach360.data.food.FoodEntity
import com.example.coach360.ui.components.Poppins
import com.example.coach360.utils.app.UserStore
import androidx.compose.ui.res.painterResource
import com.example.coach360.R
import kotlinx.coroutines.flow.first
import androidx.compose.material.icons.filled.Restore
import androidx.compose.ui.text.style.TextDecoration
import com.example.coach360.ui.components.Tajawal

class FoodSearchScreen : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this) {
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        val database = AppDatabase.getDatabase(this)
        val userStore = UserStore(this)
        val factory = FoodViewModelFactory(database.foodDao(), userStore)

        setContent {
            MaterialTheme {
            SessionExpiredHandler()

            val viewModel: FoodViewModel = viewModel(factory = factory)
            val searchResults by viewModel.searchResults.collectAsState()
            val isLoading by viewModel.isLoading.collectAsState()
            val context = LocalContext.current
            var showWelcomePopup by remember { mutableStateOf(false) }

            // LaunchedEffect to check the preference and show the popup once
            LaunchedEffect(Unit) {
                val hasShown = userStore.hasShownFoodWelcomePopup.first()
                if (!hasShown) {
                    showWelcomePopup = true
                    userStore.setHasShownFoodWelcomePopup(true)
                }
            }
            FoodSearchScreenLayout(
                screenTitle = "Add Food",
                foodList = searchResults,
                isLoading = isLoading,
                onSearchTriggered = { query -> viewModel.searchFoods(query) },
                onNavigateBack = { onBackPressedDispatcher.onBackPressed() },
                onFavoriteClick = { food -> viewModel.toggleFavorite(food) },
                onAddClick = { },
                onOpenFavorites = {
                    val intent = Intent(context, FavoriteFoodsActivity::class.java)
                    context.startActivity(intent)
                },
                onConfirmAdd = { food, amount, isUnit ->
                    viewModel.addFoodToLog(food, amount, isUnit)
                },
                onSaveFood = { food -> viewModel.saveOrUpdateFood(food) },
                onDeleteFood = { food -> viewModel.deleteFood(food) },
                onRestoreDefaults = { viewModel.restoreDefaultDatabase(context) }
            )

            // The one-time welcome popup
            if (showWelcomePopup) {
                AlertDialog(
                    onDismissRequest = {
                        showWelcomePopup = false
                    }, // Allows dismissing by clicking outside
                    title = { Text("قاعدة بيانات الطعام",fontFamily = Tajawal, fontWeight = FontWeight.Bold) },
                    text = {
                        Text(
                            "يمكنك الظعط على 🍗 لاضافة وجبتك الخاصة",
                            fontFamily = Tajawal,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { showWelcomePopup = false }) {
                            Text("موافق",fontFamily = Tajawal, fontWeight = FontWeight.Bold)
                        }
                    },
                    containerColor = Color.White,
                    shape = RoundedCornerShape(16.dp)
                    )
                }
            }
        }
    }
}



@Composable
fun FoodSearchScreenLayout(
    screenTitle: String,
    foodList: List<FoodEntity>,
    isLoading: Boolean,
    onSearchTriggered: (String) -> Unit,
    onNavigateBack: () -> Unit,
    onFavoriteClick: (FoodEntity) -> Unit,
    onAddClick: (FoodEntity) -> Unit,
    onOpenFavorites: () -> Unit,
    onConfirmAdd: (FoodEntity, Double, Boolean) -> Unit,
    onSaveFood: (FoodEntity) -> Unit = {},
    onDeleteFood: (FoodEntity) -> Unit = {},
    onRestoreDefaults: () -> Unit = {}
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFood by remember { mutableStateOf<FoodEntity?>(null) }
    var showSmartDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var foodToEdit by remember { mutableStateOf<FoodEntity?>(null) }
    var showRestoreConfirmDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color(0xFFF5F5F5),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = screenTitle,
                    fontSize = 20.sp,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.weight(1f)
                )

                if (screenTitle != "Favorites") {
                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(40.dp)
                            .border(width = 2.dp, color = Color.Black, shape = RoundedCornerShape(8.dp))
                            .background(Color(0xFFE3F2FD), shape = RoundedCornerShape(8.dp))
                            .clickable {
                                // Trigger Restore
                                showRestoreConfirmDialog = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Restore,
                            contentDescription = "Restore Default DB",
                            tint = Color(0xFF1976D2),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    // 1. Add Custom Food Icon
                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(40.dp)
                            .border(width = 2.dp, color = Color.Black, shape = RoundedCornerShape(8.dp))
                            .background(Color(0xFFFFECB3), shape = RoundedCornerShape(8.dp))
                            .clickable {
                                foodToEdit = null
                                showEditDialog = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_addfood),
                            contentDescription = "Add Custom Food",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    // 2. Favorites Icon
                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(40.dp)
                            .border(width = 2.dp, color = Color.Black, shape = RoundedCornerShape(8.dp))
                            .background(Color(0xFFFFCDD2), shape = RoundedCornerShape(8.dp))
                            .clickable { onOpenFavorites() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Favorites",
                            tint = Color.Red,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it; onSearchTriggered(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp)),
                placeholder = { Text("Search for food...", fontFamily = Poppins, color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Black) },
                trailingIcon = if(searchQuery.isNotEmpty()) {{
                    IconButton(onClick = { searchQuery = ""; onSearchTriggered("") }) { Icon(Icons.Default.Close, null, tint = Color.Gray) }
                }} else null,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF1976D2), unfocusedBorderColor = Color.Transparent, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Color(0xFF1976D2)) }
            } else if (foodList.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No foods found.", color = Color.Gray) }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items = foodList, key = { it.id }) { food ->
                        FoodRow(
                            food = food,
                            onItemClick = {
                                selectedFood = food
                                showSmartDialog = true
                                onAddClick(food)
                            },
                            onFavClick = { onFavoriteClick(food) },
                            showAction = screenTitle != "Favorites"
                        )
                    }
                }
            }
        }
    }

    // --- POPUP DIALOG ---
    if (showSmartDialog && selectedFood != null) {
        SmartFoodDialog(
            food = selectedFood!!,
            onDismiss = { showSmartDialog = false },
            onConfirm = { amount, isUnit ->

                onConfirmAdd(selectedFood!!, amount, isUnit)
                showSmartDialog = false

                val unitLabel = if (isUnit) (selectedFood?.unitType ?: "Piece") else "g"
                val toastMsg = "Consumed $amount $unitLabel of ${selectedFood?.name}"

                Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
            },
            onEditRequest = {
                foodToEdit = selectedFood
                showSmartDialog = false
                showEditDialog = true
            }
        )
    }

    if (showEditDialog) {
        UpsertFoodDialog(
            existingFood = foodToEdit, // if null -> Add Mode, if set -> Edit Mode
            onDismiss = { showEditDialog = false },
            onSave = { food ->
                onSaveFood(food)
                showEditDialog = false
            },
            onDelete = { food ->
                onDeleteFood(food)
                showEditDialog = false
            }
        )
    }

    if (showRestoreConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirmDialog = false },
            title = {
                Text(text = "Restore Database", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("Are you sure you want to restore to the default database? This will clean everything.", fontSize = 16.sp)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRestoreDefaults()
                        showRestoreConfirmDialog = false
                        Toast.makeText(context, "Database Restored", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Yes", color = Color(0xFFD32F2F))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreConfirmDialog = false }) {
                    Text("No", color = Color.Black)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

// === HELPER COMPONENTS ===

@Composable
fun FoodRow(
    food: FoodEntity,
    onItemClick: () -> Unit,
    onFavClick: () -> Unit,
    showAction: Boolean = true
) {
    Card(
        onClick = onItemClick,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = food.name, fontWeight = FontWeight.Bold, fontFamily = Poppins, color = Color.Black, fontSize = 18.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${food.calories.toInt()} kcal",
                        color = Color(0xFFE65100),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "per 100g",
                        color = Color.Gray,
                        fontFamily = Poppins,
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = "P:${food.protein.toInt()} C:${food.carbs.toInt()} F:${food.fat.toInt()}",
                    color = Color.DarkGray,
                    fontFamily = Poppins,
                    fontSize = 12.sp
                )
            }

            // --- ACTION ICONS ---

            // 1. Favorite Heart
            IconButton(onClick = onFavClick) {
                Icon(
                    imageVector = if (food.isFavorite) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Fav",
                    tint = if (food.isFavorite) Color.Red else Color.Gray,
                    modifier = Modifier.size(26.dp)
                )
            }
            if(showAction) {
                // 2. Add Button
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add",
                    modifier = Modifier.size(32.dp),
                    tint = Color(0xFF1976D2)
                )
            }
        }
    }
}

@Composable
fun SmartFoodDialog(
    food: FoodEntity,
    onDismiss: () -> Unit,
    onConfirm: (Double, Boolean) -> Unit,
    onEditRequest: () -> Unit // The new callback for the Edit screen
) {
    // 1. Determine capabilities
    val canMeasureByUnit = food.unitWeight != null

    // 2. Safe Name Logic: Defaults to "Piece" if unitType is missing/null to avoid crash
    val unitLabel = (food.unitType ?: "piece").replaceFirstChar { it.uppercase() }

    // 3. UI State
    var isUnitMode by remember { mutableStateOf(canMeasureByUnit) }
    var inputAmount by remember { mutableStateOf(if (isUnitMode) "1" else "100") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp) // Safety padding from screen edges
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(), // Ensure column takes full width of card
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // --- TITLE ---
                Text(
                    text = food.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(16.dp))

                // --- TOGGLE SWITCH (Only if unit weight exists) ---
                if (canMeasureByUnit) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFEEEEEE))
                            .padding(4.dp)
                    ) {
                        TabItem("Grams", !isUnitMode) { isUnitMode = false }
                        TabItem(unitLabel, isUnitMode) { isUnitMode = true }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // --- INPUT FIELD ---
                // Dynamic label: "How many pieces?" or "Weight (grams)"
                val textFieldLabel = if (isUnitMode) {
                    "How many ${unitLabel.lowercase()}s?"
                } else {
                    "Weight (grams)"
                }

                OutlinedTextField(
                    value = inputAmount,
                    onValueChange = {
                        // Allow only numbers and one decimal point
                        if (it.all { c -> c.isDigit() || c == '.' } && it.count { c -> c == '.' } <= 1) {
                            inputAmount = it
                        }
                    },
                    label = { Text(textFieldLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1976D2),
                        focusedLabelColor = Color(0xFF1976D2),
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )

                // --- REAL-TIME CALCULATION ---
                val rawInput = inputAmount.toDoubleOrNull() ?: 0.0

                // Logic:
                // If Unit Mode: Total Grams = Input * Weight of 1 unit
                // If Grams Mode: Total Grams = Input
                val totalGramsToCheck = if (isUnitMode && food.unitWeight != null) {
                    rawInput * food.unitWeight
                } else {
                    rawInput
                }

                // Database calories are always per 100g
                val calculatedKcal = (food.calories / 100.0) * totalGramsToCheck

                // --- RESULT TEXT ---
                Text(
                    text = "Total: ${calculatedKcal.toInt()} kcal",
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                // Hint: Show converted weight if using units (e.g., "(~100g)")
                if (isUnitMode && food.unitWeight != null) {
                    Text(
                        text = "(~${totalGramsToCheck.toInt()}g)",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                // --- ACTION BUTTONS ---
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = { onConfirm(rawInput, isUnitMode) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
                    ) {
                        Text("ADD")
                    }
                }

                // --- EDIT LINK ---
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Edit or Delete this item",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier
                        .clickable { onEditRequest() }
                        .padding(4.dp)
                )
            }
        }
    }
}

    @Composable
    fun UpsertFoodDialog(
        existingFood: FoodEntity?, // Null = Adding, Not Null = Editing
        onDismiss: () -> Unit,
        onSave: (FoodEntity) -> Unit,
        onDelete: (FoodEntity) -> Unit
    ) {
        val isEditMode = existingFood != null

        // States
        var name by remember { mutableStateOf(existingFood?.name ?: "") }
        var calories by remember { mutableStateOf(existingFood?.calories?.toString() ?: "") }
        var protein by remember { mutableStateOf(existingFood?.protein?.toString() ?: "") }
        var carbs by remember { mutableStateOf(existingFood?.carbs?.toString() ?: "") }
        var fat by remember { mutableStateOf(existingFood?.fat?.toString() ?: "") }

        // Optional Unit Weight
        var unitWeight by remember { mutableStateOf(existingFood?.unitWeight?.toString() ?: "") }

        Dialog(onDismissRequest = onDismiss) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isEditMode) "Edit Food" else "Create New Food",
                        fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.Black
                    )
                    Text(text = "Values per 100g", color = Color.Gray, fontSize = 12.sp)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Name Input
                    OutlinedTextField(
                        value = name, onValueChange = { name = it },
                        label = { Text("Food Name") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Stats Grid
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = calories,
                            onValueChange = { if (it.all { c -> c.isDigit() }) calories = it },
                            label = { Text("Kcal") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        OutlinedTextField(
                            value = protein, onValueChange = { protein = it }, // allow dots
                            label = { Text("Prot(g)") }, modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = carbs, onValueChange = { carbs = it },
                            label = { Text("Carb(g)") }, modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        OutlinedTextField(
                            value = fat, onValueChange = { fat = it },
                            label = { Text("Fat(g)") }, modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Optional Unit Weight
                    OutlinedTextField(
                        value = unitWeight, onValueChange = { unitWeight = it },
                        label = { Text("Weight of 1 Piece (Optional)") },
                        placeholder = { Text("e.g. 200 for Chicken Breast") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Delete Button (Only in Edit Mode)
                        if (isEditMode) {
                            OutlinedButton(
                                onClick = { onDelete(existingFood) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                                modifier = Modifier.weight(1f)
                            ) { Text("Delete") }
                        } else {
                            OutlinedButton(
                                onClick = onDismiss, modifier = Modifier.weight(1f)
                            ) { Text("Cancel") }
                        }

                        // Save Button
                        Button(
                            onClick = {
                                if (name.isNotEmpty() && calories.isNotEmpty()) {
                                    val newFood = FoodEntity(
                                        // Use existing ID to update, or 0 to insert new
                                        id = existingFood?.id ?: 0,
                                        name = name,
                                        calories = calories.toDoubleOrNull() ?: 0.0,
                                        protein = protein.toDoubleOrNull() ?: 0.0,
                                        carbs = carbs.toDoubleOrNull() ?: 0.0,
                                        fat = fat.toDoubleOrNull() ?: 0.0,
                                        unitWeight = unitWeight.toDoubleOrNull(),
                                        unitType = if (unitWeight.isNotEmpty()) "piece" else null,
                                        isFavorite = existingFood?.isFavorite ?: false
                                    )
                                    onSave(newFood)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
                        ) { Text(if (isEditMode) "Update" else "Create") }
                    }
                }
            }
        }
    }

    @Composable
    fun RowScope.TabItem(text: String, isSelected: Boolean, onClick: () -> Unit) {
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(6.dp))
                .background(if (isSelected) Color.White else Color.Transparent)
                .clickable { onClick() }
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) Color.Black else Color.Gray
            )
        }
    }


// =============================
// ===       PREVIEW         ===
// =============================

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun FoodSearchScreenPreview() {
    // Create dummy data for the preview
    val sampleFoods = listOf(
        FoodEntity(
            id = 1,
            name = "Chicken Breast",
            calories = 165.0,
            protein = 31.0,
            carbs = 0.0,
            fat = 3.6,
            isFavorite = true
        ),
        FoodEntity(
            id = 2,
            name = "Greek Yogurt",
            calories = 59.0,
            protein = 10.0,
            carbs = 3.6,
            fat = 0.4,
            unitWeight = 170.0,
            unitType = "container"
        ),
        FoodEntity(
            id = 3,
            name = "Almonds",
            calories = 579.0,
            protein = 21.0,
            carbs = 22.0,
            fat = 49.0
        )
    )

    // Call the layout with empty lambdas for callbacks
    FoodSearchScreenLayout(
        screenTitle = "Add Food",
        foodList = sampleFoods,
        isLoading = false,
        onSearchTriggered = {},
        onNavigateBack = {},
        onFavoriteClick = {},
        onAddClick = {},
        onOpenFavorites = {},
        onRestoreDefaults = {},
        onConfirmAdd = { _, _, _ -> },
        onSaveFood = {},
        onDeleteFood = {}
    )
}