package com.example.coach360.ui.food

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

// === 1. THE HOST ACTIVITY ===
class FoodSearchActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // MaterialTheme {} // Wrap in your app theme if you have one
            FoodSearchScreen(
                onNavigateBack = { finish() }, // Closes the activity
                onFoodAdded = { food, grams ->
                    // Logic to return result to Main Activity will go here later
                    println("Added ${food.name}")
                    finish()
                }
            )
        }
    }
}

// === 2. DATA MODELS ===
data class FoodUiModel(
    val id: Int,
    val name: String,
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fats: Double
)

// === 3. COMPOSE UI SCREENS ===
@Composable
fun FoodSearchScreen(
    onNavigateBack: () -> Unit,
    onFoodAdded: (FoodUiModel, Double) -> Unit
) {
    // States
    var searchQuery by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var selectedFood by remember { mutableStateOf<FoodUiModel?>(null) }

    // Fake Data
    val allFoods = remember {
        listOf(
            FoodUiModel(1, "Chicken Breast", 165.0, 31.0, 0.0, 3.6),
            FoodUiModel(2, "White Rice", 130.0, 2.7, 28.0, 0.3),
            FoodUiModel(3, "Banana", 89.0, 1.1, 23.0, 0.3),
            FoodUiModel(4, "Egg", 155.0, 13.0, 1.1, 11.0),
            FoodUiModel(5, "Oats", 389.0, 16.9, 66.0, 6.9)
        )
    }

    // Filter Logic
    val filteredList = if (searchQuery.isBlank()) allFoods else {
        allFoods.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    Scaffold(
        containerColor = Color(0xFFF5F5F5),
        topBar = {
            Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Food", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(horizontal = 16.dp)) {

            // Search Field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)),
                placeholder = { Text("Search Food...") },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF1976D2),
                    unfocusedBorderColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Food List
            if (filteredList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No food found...", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredList) { food ->
                        FoodItemRow(food) {
                            selectedFood = food
                            showDialog = true
                        }
                    }
                }
            }
        }
    }

    // Popup Dialog
    if (showDialog && selectedFood != null) {
        AddFoodDialog(selectedFood!!, { showDialog = false }, { grams ->
            onFoodAdded(selectedFood!!, grams)
            showDialog = false
        })
    }
}

@Composable
fun FoodItemRow(food: FoodUiModel, onAddClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(food.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                Text("${food.calories.toInt()} kcal / 100g", color = Color(0xFFFF9800), fontSize = 14.sp)
                Text("P: ${food.protein} C: ${food.carbs} F: ${food.fats}", color = Color.Gray, fontSize = 12.sp)
            }
            IconButton(onClick = onAddClick, modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF1976D2)).size(32.dp)) {
                Icon(Icons.Default.Add, null, tint = Color.White)
            }
        }
    }
}

@Composable
fun AddFoodDialog(food: FoodUiModel, onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var gramsText by remember { mutableStateOf("100") }
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(food.name, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.Black)
                Text("Enter Amount (grams)", color = Color.Gray, fontSize = 14.sp)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = gramsText, onValueChange = { if(it.length < 5 && it.all { c -> c.isDigit() }) gramsText = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, label = { Text("grams") }
                )
                Spacer(Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Button(onClick = { onConfirm(gramsText.toDoubleOrNull() ?: 0.0) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))) { Text("ADD") }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewFoodSearch() {
    FoodSearchScreen(onNavigateBack = {}, onFoodAdded = { _, _ -> })
}