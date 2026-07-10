package com.example.coach360.components

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.coach360.R
import com.example.coach360.data.food.FoodEntity
import com.example.coach360.theme.ThemeColors
import com.example.coach360.theme.ThemeColors.TextPrimary
import com.example.coach360.theme.ThemeColors.TextSecondary
import com.example.coach360.utils.app.SuccessDialog
import com.example.coach360.language.appstrings

// ==========================
// SECTION: Food Screen
// ==========================

@OptIn(ExperimentalMaterial3Api::class)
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
    onRestoreDefaults: () -> Unit = {},
    isFavorites: Boolean = false,
    currentLimit: Int = 50,
    onShowMoreClick: () -> Unit = {}
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFood by remember { mutableStateOf<FoodEntity?>(null) }
    val showSmartDialog = remember { mutableStateOf(false) }
    val showEditDialog = remember { mutableStateOf(false) }
    var foodToEdit by remember { mutableStateOf<FoodEntity?>(null) }
    val showRestoreConfirmDialog = remember { mutableStateOf(false) }
    val showRestoreSuccessDialog = remember { mutableStateOf(false) }

    Scaffold(
        containerColor = V0Background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = V0Background,
                    titleContentColor = TextPrimary,
                    navigationIconContentColor = V0TextDark
                ),
                title = {
                    Text(
                        text = screenTitle,
                        fontSize = 20.sp,
                        fontFamily = AppFont,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                },
                actions = {
                    if (!isFavorites) {
                        // 1. Restore Default DB Icon
                        Box(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(40.dp)
                                .border(width = 2.dp, color = TextPrimary, shape = RoundedCornerShape(8.dp))
                                .background(Color(0xFFE3F2FD), shape = RoundedCornerShape(8.dp))
                                .clickable {
                                    // Trigger Restore
                                    showRestoreConfirmDialog.value = true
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

                        // 2. Add Custom Food Icon
                        Box(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(40.dp)
                                .border(width = 2.dp, color = TextPrimary, shape = RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFECB3), shape = RoundedCornerShape(8.dp))
                                .clickable {
                                    foodToEdit = null
                                    showEditDialog.value = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_addfood),
                                contentDescription = "Add Custom Food",
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        // 3. Favorites Icon
                        Box(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(40.dp)
                                .border(width = 2.dp, color = TextPrimary, shape = RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFCDD2), shape = RoundedCornerShape(8.dp))
                                .clickable { onOpenFavorites() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "Favorites",
                                tint = Color.Red,
                                modifier = Modifier.size(32.dp) // Maintained your 32dp size!
                            )
                        }
                    }
                }
            )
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
                    .background(V0Surface, RoundedCornerShape(12.dp)),
                placeholder = { Text(appstrings.foodSearchPlaceholder, fontFamily = AppFont, color = TextSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = TextPrimary) },
                trailingIcon = if(searchQuery.isNotEmpty()) {{
                    IconButton(onClick = { searchQuery = ""; onSearchTriggered("") }) { Icon(Icons.Default.Close, null, tint = TextSecondary) }
                }} else null,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF1976D2), unfocusedBorderColor = Color.Transparent, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary
                ),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Color(0xFF1976D2)) }
            } else if (foodList.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(appstrings.foodNoFoodsFound, color = TextSecondary) }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items = foodList, key = { it.id }) { food ->
                        FoodRow(
                            food = food,
                            onItemClick = {
                                selectedFood = food
                                showSmartDialog.value = true
                                onAddClick(food)
                            },
                            onFavClick = { onFavoriteClick(food) },
                            showAction = !isFavorites
                        )
                    }
                    val showMoreButtonVisible = !isFavorites && searchQuery.isBlank() && foodList.size >= currentLimit && currentLimit < 400
                    if (showMoreButtonVisible) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = onShowMoreClick,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = appstrings.clickToShowMore,
                                    fontFamily = AppFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }

    // --- POPUP DIALOG ---
    if (showSmartDialog.value && selectedFood != null) {
        SmartFoodDialog(
            food = selectedFood!!,
            onDismiss = { showSmartDialog.value = false },
            onConfirm = { amount, isUnit ->

                onConfirmAdd(selectedFood!!, amount, isUnit)
                showSmartDialog.value = false

                val rawUnit = selectedFood?.unitType ?: "Piece"
                val unitLabel = if (isUnit) appstrings.foodUnitLabel(rawUnit) else "g"
                val toastMsg = appstrings.foodConsumedToast(amount.toString(), unitLabel, selectedFood?.name ?: "")

                Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
            },
            onEditRequest = {
                foodToEdit = selectedFood
                showSmartDialog.value = false
                showEditDialog.value = true
            }
        )
    }

    if (showEditDialog.value) {
        UpsertFoodDialog(
            existingFood = foodToEdit, // if null -> Add Mode, if set -> Edit Mode
            onDismiss = { showEditDialog.value = false },
            onSave = { food ->
                onSaveFood(food)
                showEditDialog.value = false
            },
            onDelete = { food ->
                onDeleteFood(food)
                showEditDialog.value = false
            }
        )
    }

    if (showRestoreConfirmDialog.value) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirmDialog.value = false },
            title = {
                Text(text = appstrings.foodRestoreDbTitle, fontWeight = FontWeight.Bold, color = TextPrimary)
            },
            text = {
                Text(appstrings.foodRestoreDbMsg, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRestoreDefaults()
                        showRestoreConfirmDialog.value = false
                        showRestoreSuccessDialog.value = true
                    }
                ) {
                    Text(appstrings.Yes, color = Color(0xFFD32F2F))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreConfirmDialog.value = false }) {
                    Text(appstrings.No, color = TextPrimary)
                }
            },
            containerColor = V0Surface,
            shape = RoundedCornerShape(16.dp)
        )
    }
    if (showRestoreSuccessDialog.value) {
        SuccessDialog(
            message = appstrings.foodDbRestoredMsg,
            onDismiss = { showRestoreSuccessDialog.value = false }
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
        colors = CardDefaults.cardColors(containerColor = V0Surface),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = food.name, fontWeight = FontWeight.Bold, fontFamily = AppFont, color = TextPrimary, fontSize = 18.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${food.calories.toInt()} ${appstrings.foodKcalUnit}",
                        color = Color(0xFFE65100),
                        fontFamily = AppFont,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = appstrings.foodPer100g,
                        color = TextSecondary,
                        fontFamily = AppFont,
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = appstrings.foodMacrosFormatter(food.protein.toInt(), food.carbs.toInt(), food.fat.toInt()),
                    color = ThemeColors.TextDarkGray,
                    fontFamily = AppFont,
                    fontSize = 12.sp
                )
            }

            // --- ACTION ICONS ---

            // 1. Favorite Heart
            IconButton(onClick = onFavClick) {
                Icon(
                    imageVector = if (food.isFavorite) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Fav",
                    tint = if (food.isFavorite) Color.Red else TextSecondary,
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
            colors = CardDefaults.cardColors(containerColor = V0Surface),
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
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // --- TOGGLE SWITCH (Only if unit weight exists) ---
                if (canMeasureByUnit) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp) // Fixed height for a sleek look
                            .clip(RoundedCornerShape(12.dp))
                            // Outer Box: Light gray in Light Mode, Pure Black in Dark Mode
                            .background(if (ThemeColors.isDark) Color(0xFF000000) else Color(0xFFF1F5F9))
                            .padding(4.dp)
                    ) {
                        TabItem(appstrings.foodGramsTab, !isUnitMode) { isUnitMode = false }
                        TabItem(appstrings.foodUnitLabel(unitLabel), isUnitMode) { isUnitMode = true }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // --- INPUT FIELD ---
                // Dynamic label: "How many pieces?" or "Weight (grams)"
                val textFieldLabel = if (isUnitMode) {
                    appstrings.foodHowManyPieces(unitLabel)
                } else {
                    appstrings.foodWeightGrams
                }

                OutlinedTextField(
                    value = inputAmount,
                    onValueChange = {
                        // Allow only numbers and one decimal point
                        if (it.all { c -> c.isDigit() || c == '.' } && it.count { c -> c == '.' } <= 1) {
                            inputAmount = it
                        }
                    },
                    label = { Text(textFieldLabel, color = TextSecondary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1976D2),
                        focusedLabelColor = Color(0xFF1976D2),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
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
                    text = appstrings.foodTotalKcal(calculatedKcal.toInt()),
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                // Hint: Show converted weight if using units (e.g., "(~100g)")
                if (isUnitMode && food.unitWeight != null) {
                    Text(
                        text = "(~${totalGramsToCheck.toInt()}g)",
                        color = TextSecondary,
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
                        Text(appstrings.Cancel, color = Color.Red)
                    }

                    Button(
                        onClick = { onConfirm(rawInput, isUnitMode) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
                    ) {
                        Text(appstrings.foodAddBtn)
                    }
                }

                // --- EDIT LINK ---
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = appstrings.foodEditDeleteLink,
                    color = TextSecondary,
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
            colors = CardDefaults.cardColors(containerColor = V0Surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isEditMode) appstrings.foodEditFoodTitle else appstrings.foodCreateFoodTitle,
                    fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextPrimary
                )
                Text(text = appstrings.foodValuesPer100g, color = TextSecondary, fontSize = 12.sp)

                Spacer(modifier = Modifier.height(16.dp))

                // Name Input
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text(appstrings.foodNameLabel, color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = Color(0xFF1976D2),
                        unfocusedBorderColor = Color.LightGray
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Stats Grid
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { if (it.all { c -> c.isDigit() }) calories = it },
                        label = { Text(appstrings.mainKcal, color = TextSecondary) },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = Color(0xFF1976D2),
                            unfocusedBorderColor = Color.LightGray
                        )
                    )
                    OutlinedTextField(
                        value = protein, onValueChange = { protein = it }, // allow dots
                        label = { Text(appstrings.foodProtG, color = TextSecondary) }, modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = Color(0xFF1976D2),
                            unfocusedBorderColor = Color.LightGray
                        )
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = carbs, onValueChange = { carbs = it },
                        label = { Text(appstrings.foodCarbG, color = TextSecondary) }, modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = Color(0xFF1976D2),
                            unfocusedBorderColor = Color.LightGray
                        )
                    )
                    OutlinedTextField(
                        value = fat, onValueChange = { fat = it },
                        label = { Text(appstrings.foodFatG, color = TextSecondary) }, modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = Color(0xFF1976D2),
                            unfocusedBorderColor = Color.LightGray
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Optional Unit Weight
                OutlinedTextField(
                    value = unitWeight, onValueChange = { unitWeight = it },
                    label = { Text(appstrings.foodUnitWeightLabel, color = TextSecondary) },
                    placeholder = { Text(appstrings.foodUnitWeightPlaceholder, color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = Color(0xFF1976D2),
                        unfocusedBorderColor = Color.LightGray
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Delete Button (Only in Edit Mode)
                    if (isEditMode) {
                        OutlinedButton(
                            onClick = { onDelete(existingFood) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                            modifier = Modifier.weight(1f)
                        ) { Text(appstrings.Delete) }
                    } else {
                        OutlinedButton(
                            onClick = onDismiss, modifier = Modifier.weight(1f)
                        ) { Text(appstrings.Cancel, color = Color.Red) }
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
                    ) { Text(if (isEditMode) appstrings.foodUpdateBtn else appstrings.foodCreateBtn) }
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
            .fillMaxHeight()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) V0Surface else Color.Transparent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) TextPrimary else TextSecondary,
            fontFamily = AppFont,
            fontSize = 14.sp
        )
    }
}