package com.example.coach360.ui.welcome

import android.content.Intent
import android.os.Bundle
import android.widget.NumberPicker
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.appcompat.app.AlertDialog
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Blue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.lifecycleScope
import com.example.coach360.R
import com.example.coach360.ui.components.*
import com.example.coach360.utils.UserStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class WelcomeTwo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                WelcomeTwoScreen(
                    onNext = { name, age, weight, height ->
                        saveAndContinue(name, age, weight, height)
                    },
                    onBack = {
                        val intent = Intent(this, WelcomeOne::class.java)
                        startActivity(intent)
                        overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_top)
                        finish()
                    }
                )
            }
        }

        onBackPressedDispatcher.addCallback(this) {
            showLeaveConfirmationDialog()
        }
    }

    private fun saveAndContinue(name: String, age: Int, weight: Double, height: Double) {
        val userStore = UserStore(this)
        lifecycleScope.launch {
            userStore.updateUserData { current ->
                current.copy(
                    username = name,
                    age = age,
                    weight = weight,
                    height = height
                )
            }
            val intent = Intent(this@WelcomeTwo, WelcomeThree::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_top, R.anim.slide_out_bottom)
        }
    }

    private fun showLeaveConfirmationDialog() {
        AlertDialog.Builder(this, R.style.AnimatedDialog)
            .setMessage("Are you sure you want to leave?")
            .setPositiveButton("Yes") { _, _ -> finishAffinity() }
            .setNegativeButton("No", null)
            .show()
    }
}

@Composable
fun WelcomeTwoScreen(
    onNext: (String, Int, Double, Double) -> Unit,
    onBack: () -> Unit
) {
    // 1. UI State
    var username by remember { mutableStateOf("") }
    var showUsernameDialog by remember { mutableStateOf(false) }
    var age by remember { mutableStateOf<Int?>(null) }
    var showAgeDialog by remember { mutableStateOf(false) }
    var weight by remember { mutableStateOf<Int?>(null) }
    var weightUnit by remember { mutableStateOf("Kg") }
    var showWeightDialog by remember { mutableStateOf(false) }
    var showWeightUnitDialog by remember { mutableStateOf(false) }
    var heightVal by remember { mutableIntStateOf(0) } // For CM
    var heightFeet by remember { mutableIntStateOf(5) } // For FT
    var heightInches by remember { mutableIntStateOf(7) } // For IN
    var heightUnit by remember { mutableStateOf("Cm") }
    var showHeightDialog by remember { mutableStateOf(false) }
    var showHeightUnitDialog by remember { mutableStateOf(false) }
    // 2. Animation Trigger
    var startAnim by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(100) // Small buffer
        startAnim = true
    }
    // 3. Validation
    val isFormValid = username.isNotEmpty() && age != null && weight != null && (heightVal > 0 || (heightFeet > 0 && heightUnit == "Ft"))
    // 4. Main Layout
    Box(modifier = Modifier
        .fillMaxSize()
        .background(Color.White)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "Step 1 of 4",
                color = Color.Gray,
                fontSize = 12.sp,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold
            )

            // --- Animated Components ---

            StaggeredEnterAnimation(visible = startAnim, index = 0) {
                Image(
                    painter = painterResource(id = R.drawable.coach360),
                    contentDescription = null,
                    modifier = Modifier
                        .size(140.dp)
                        .padding(top = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            StaggeredEnterAnimation(visible = startAnim, index = 1) {
                Text(
                    text = "Welcome aboard!",
                    fontFamily = Quicksand,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = TextDark
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            StaggeredEnterAnimation(visible = startAnim, index = 2) {
                SelectorField(
                    // Show the username if it's not empty, otherwise show the placeholder
                    text = username.ifEmpty { "Enter your name" },
                    onClick = { showUsernameDialog = true }
                )
            }


            Spacer(modifier = Modifier.height(16.dp))

            StaggeredEnterAnimation(visible = startAnim, index = 3) {
                SelectorField(
                    text = age?.toString() ?: "Select Age",
                    onClick = { showAgeDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            StaggeredEnterAnimation(visible = startAnim, index = 4) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    SelectorField(
                        text = weight?.toString() ?: "Weight",
                        onClick = { showWeightDialog = true },
                        modifier = Modifier.weight(0.7f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    SelectorField(
                        text = weightUnit,
                        onClick = { showWeightUnitDialog = true },
                        modifier = Modifier.weight(0.3f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            StaggeredEnterAnimation(visible = startAnim, index = 5) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    val heightText = if (heightUnit == "Cm") {
                        if (heightVal > 0) "$heightVal" else "Height"
                    } else {
                        "$heightFeet' $heightInches\""
                    }

                    SelectorField(
                        text = heightText,
                        onClick = { showHeightDialog = true },
                        modifier = Modifier.weight(0.7f),
                        textAlign = TextAlign.Center // Add this line
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    SelectorField(
                        text = heightUnit,
                        onClick = { showHeightUnitDialog = true },
                        modifier = Modifier.weight(0.3f),
                        textAlign = TextAlign.Center // And add this line
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Navigation Buttons
            StaggeredEnterAnimation(visible = startAnim, index = 6) {
                Column {
                    PrimaryButton(
                        text = "Next",
                        isEnabled = isFormValid,
                        onClick = {
                            // Calculate logic before sending up
                            val finalWeight = if (weightUnit == "Lbs") (weight ?: 0) * 0.453592 else (weight ?: 0).toDouble()
                            val finalHeight = if (heightUnit == "Ft") ((heightFeet * 30.48) + (heightInches * 2.54)) else heightVal.toDouble()

                            onNext(username, age ?: 18, finalWeight, finalHeight)
                        }
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    SecondaryButton(text = "Back", onClick = onBack)
                }
            }
        }
    }

    // --- Dialogs ---
// --- Dialogs ---

// Add this new dialog
    if (showUsernameDialog) {
        var tempUsername by remember { mutableStateOf(username) }
        Dialog(onDismissRequest = { showUsernameDialog = false }) {
            Surface(shape = RoundedCornerShape(16.dp), color = Color.White) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Enter your username",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    StandardTextField(
                        value = tempUsername,
                        onValueChange = { tempUsername = it },
                        label = "Username"
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        SecondaryButton(
                            text = "Cancel",
                            onClick = { showUsernameDialog = false },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        PrimaryButton(
                            text = "Confirm",
                            onClick = {
                                username = tempUsername
                                showUsernameDialog = false
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (showAgeDialog) {
        SimpleNumberPickerDialog(
            title = "Select Age",
            range = 10..100,
            currentValue = age ?: 25,
            onDismiss = { showAgeDialog = false },
            onConfirm = {
                age = it
                showAgeDialog = false
            }
        )
    }

    if (showWeightDialog) {
        SimpleNumberPickerDialog(
            title = "Select Weight ($weightUnit)",
            range = 30..300,
            currentValue = weight ?: 70,
            onDismiss = { showWeightDialog = false },
            onConfirm = {
                weight = it
                showWeightDialog = false
            }
        )
    }

    // Height Picker logic (Switches between Single picker for CM and Dual for FT)
    if (showHeightDialog) {
        if (heightUnit == "Cm") { // <--- CORRECTED
            SimpleNumberPickerDialog(
                title = "Height (Cm)",
                range =100..250,
                currentValue = if (heightVal > 0) heightVal else 170,
                onDismiss = { showHeightDialog = false },
                onConfirm = {
                    heightVal = it
                    showHeightDialog = false
                }
            )
        } else {
            // Feet/Inch Dialog
            FeetInchesPickerDialog(
                feet = heightFeet,
                inches = heightInches,
                onDismiss = { showHeightDialog = false },
                onConfirm = { f, i ->
                    heightFeet = f
                    heightInches = i
                    showHeightDialog = false
                }
            )
        }
    }

    if (showWeightUnitDialog) {
        SelectionDialog(
            title = "Weight Unit",
            options = listOf("Kg", "Lbs"),
            onOptionSelected = { weightUnit = it; showWeightUnitDialog = false },
            onDismiss = { showWeightUnitDialog = false }
        )
    }

    if (showHeightUnitDialog) {
        SelectionDialog(
            title = "Height Unit",
            options = listOf("Cm", "Ft"),
            onOptionSelected = { heightUnit = it; showHeightUnitDialog = false },
            onDismiss = { showHeightUnitDialog = false }
        )
    }
}

@Composable
fun SimpleNumberPickerDialog(
    title: String,
    range: IntRange,
    currentValue: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var selectedValue by remember { mutableIntStateOf(currentValue) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(20.dp), color = Color.White) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextDark, fontFamily = Quicksand)
                Spacer(modifier = Modifier.height(24.dp))

                // Custom Compose Scrolling Picker
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val listState = rememberLazyListState(initialFirstVisibleItemIndex = maxOf(0, currentValue - range.first))
                    
                    LaunchedEffect(listState) {
                        snapshotFlow {
                            val layoutInfo = listState.layoutInfo
                            val center = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                            layoutInfo.visibleItemsInfo.minByOrNull {
                                kotlin.math.abs((it.offset + it.size / 2) - center)
                            }?.index
                        }.collect { index ->
                            if (index != null) {
                                val itemsList = (range.first..range.last).toList()
                                if (index in itemsList.indices) {
                                    selectedValue = itemsList[index]
                                }
                            }
                        }
                    }

                    // The items
                    LazyColumn(
                        state = listState,
                        flingBehavior = rememberSnapFlingBehavior(lazyListState = listState),
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        contentPadding = PaddingValues(vertical = 55.dp)
                    ) {
                        items((range.first..range.last).toList()) { item ->
                            val isSelected = item == selectedValue
                            
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .padding(vertical = 8.dp)
                                    .clickable { selectedValue = item }
                            ) {
                                if (isSelected) {
                                    Box(modifier = Modifier.width(30.dp).height(2.dp).background(BluePrimary, RoundedCornerShape(1.dp)))
                                } else {
                                    Box(modifier = Modifier.width(12.dp).height(2.dp).background(Color.Transparent))
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    text = item.toString(),
                                    fontSize = if (isSelected) 28.sp else 20.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) BluePrimary else Color.Gray,
                                    fontFamily = Poppins,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.widthIn(min = 50.dp)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                if (isSelected) {
                                    Box(modifier = Modifier.width(30.dp).height(2.dp).background(BluePrimary, RoundedCornerShape(1.dp)))
                                } else {
                                    Box(modifier = Modifier.width(12.dp).height(2.dp).background(Color.Transparent))
                                }
                            }
                        }
                    }
                    
                    // Highlight bar overlays
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color.LightGray).align(Alignment.TopCenter).offset(y = 50.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color.LightGray).align(Alignment.BottomCenter).offset(y = (-50).dp))
                }

                Spacer(modifier = Modifier.height(24.dp))
                PrimaryButton(text = "Confirm", onClick = { onConfirm(selectedValue) })
            }
        }
    }
}

@Composable
fun FeetInchesPickerDialog(
    feet: Int,
    inches: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    var selectedFeet by remember { mutableIntStateOf(feet) }
    var selectedInches by remember { mutableIntStateOf(inches) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(20.dp), color = Color.White) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Text(text = "Height (Imperial)", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextDark, fontFamily = Quicksand)
                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    
                    // --- Feet Picker ---
                    Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        val feetListState = rememberLazyListState(initialFirstVisibleItemIndex = maxOf(0, selectedFeet - 3))
                        
                        LaunchedEffect(feetListState) {
                            snapshotFlow {
                                val layoutInfo = feetListState.layoutInfo
                                val center = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                                layoutInfo.visibleItemsInfo.minByOrNull {
                                    kotlin.math.abs((it.offset + it.size / 2) - center)
                                }?.index
                            }.collect { index ->
                                if (index != null) {
                                    val itemsList = (3..8).toList()
                                    if (index in itemsList.indices) {
                                        selectedFeet = itemsList[index]
                                    }
                                }
                            }
                        }

                        LazyColumn(
                            state = feetListState, 
                            flingBehavior = rememberSnapFlingBehavior(lazyListState = feetListState),
                            horizontalAlignment = Alignment.CenterHorizontally, 
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 55.dp)
                        ) {
                            items((3..8).toList()) { f ->
                                val isSelected = f == selectedFeet
                                
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 8.dp).clickable { selectedFeet = f }
                                ) {
                                    if (isSelected) {
                                        Box(modifier = Modifier.width(20.dp).height(2.dp).background(BluePrimary, RoundedCornerShape(1.dp)))
                                    } else {
                                        Box(modifier = Modifier.width(8.dp).height(2.dp).background(Color.Transparent))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = f.toString(),
                                        fontSize = if (isSelected) 28.sp else 20.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) BluePrimary else Color.Gray,
                                        fontFamily = Poppins,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.widthIn(min = 34.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    if (isSelected) {
                                        Box(modifier = Modifier.width(20.dp).height(2.dp).background(BluePrimary, RoundedCornerShape(1.dp)))
                                    } else {
                                        Box(modifier = Modifier.width(8.dp).height(2.dp).background(Color.Transparent))
                                    }
                                }
                            }
                        }
                    }
                    Text("ft", fontWeight = FontWeight.Bold, color = TextDark, modifier = Modifier.padding(end = 16.dp))
                    
                    // --- Inches Picker ---
                    Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        val inchesListState = rememberLazyListState(initialFirstVisibleItemIndex = maxOf(0, selectedInches))
                        
                        LaunchedEffect(inchesListState) {
                            snapshotFlow {
                                val layoutInfo = inchesListState.layoutInfo
                                val center = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                                layoutInfo.visibleItemsInfo.minByOrNull {
                                    kotlin.math.abs((it.offset + it.size / 2) - center)
                                }?.index
                            }.collect { index ->
                                if (index != null) {
                                    val itemsList = (0..11).toList()
                                    if (index in itemsList.indices) {
                                        selectedInches = itemsList[index]
                                    }
                                }
                            }
                        }

                        LazyColumn(
                            state = inchesListState, 
                            flingBehavior = rememberSnapFlingBehavior(lazyListState = inchesListState),
                            horizontalAlignment = Alignment.CenterHorizontally, 
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 55.dp)
                        ) {
                            items((0..11).toList()) { i ->
                                val isSelected = i == selectedInches
                                
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 8.dp).clickable { selectedInches = i }
                                ) {
                                    if (isSelected) {
                                        Box(modifier = Modifier.width(20.dp).height(2.dp).background(BluePrimary, RoundedCornerShape(1.dp)))
                                    } else {
                                        Box(modifier = Modifier.width(8.dp).height(2.dp).background(Color.Transparent))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = i.toString(),
                                        fontSize = if (isSelected) 28.sp else 20.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) BluePrimary else Color.Gray,
                                        fontFamily = Poppins,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.widthIn(min = 34.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    if (isSelected) {
                                        Box(modifier = Modifier.width(20.dp).height(2.dp).background(BluePrimary, RoundedCornerShape(1.dp)))
                                    } else {
                                        Box(modifier = Modifier.width(8.dp).height(2.dp).background(Color.Transparent))
                                    }
                                }
                            }
                        }
                    }
                    Text("in", fontWeight = FontWeight.Bold, color = TextDark)
                }

                Spacer(modifier = Modifier.height(24.dp))
                PrimaryButton(text = "Confirm", onClick = { onConfirm(selectedFeet, selectedInches) })
            }
        }
    }
}

@Composable
fun SelectionDialog(
    title: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(16.dp), color = Color.White) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(8.dp))
                options.forEach { option ->
                    TextButton(onClick = { onOptionSelected(option) }) {
                        Text(text = option, fontSize = 18.sp, color = Blue, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}