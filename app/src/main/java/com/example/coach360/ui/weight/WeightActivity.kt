package com.example.coach360.ui.weight

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.data.food.FoodDatabase
import com.example.coach360.utils.UserData
import com.example.coach360.utils.UserStore
import kotlinx.coroutines.delay
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

class WeightActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = FoodDatabase.getDatabase(this)
        val userStore = UserStore(this)
        val factory = WeightViewModelFactory(userStore, db.dailyLogDao())

        setContent {
            val viewModel: ViewModel = viewModel(factory = factory)
            val weightViewModel = viewModel as WeightViewModel

            val userState by weightViewModel.userState.collectAsState()
            val context = LocalContext.current

            // 1. STATE FOR EFFECTS
            var showCelebrationDialog by remember { mutableStateOf(false) }
            var confettiState by remember { mutableStateOf<List<Party>>(emptyList()) }

            // 2. LISTEN FOR EVENTS (FIXED THE EXHAUSTIVE ERROR)
            LaunchedEffect(true) {
                weightViewModel.uiEvent.collect { event ->
                    when(event) {
                        is WeightUiEvent.ShowToast -> {
                            Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                        }
                        is WeightUiEvent.ShowCelebration -> {
                            // Trigger Effects
                            showCelebrationDialog = true
                            confettiState = partyExplosion()
                        }
                    }
                }
            }

            // 3. AUTO CLEAN CONFETTI
            // Konfetti needs to be reset to play again next time
            LaunchedEffect(confettiState) {
                if (confettiState.isNotEmpty()) {
                    delay(5000) // Wait 5 seconds
                    confettiState = emptyList()
                }
            }

            WeightScreenContent(
                userState = userState,
                confettiParties = confettiState,
                showDialog = showCelebrationDialog,
                onDismissDialog = { showCelebrationDialog = false },
                onBack = { finish() },
                onSetGoal = { weightViewModel.setGoalWeight(it) },
                onWeighIn = { weightViewModel.updateCurrentWeight(it) }
            )
        }
    }
}

// --- KONFETTI PRESET ---
fun partyExplosion() : List<Party> {
    return listOf(
        Party(
            speed = 10f,
            maxSpeed = 30f,
            damping = 0.9f,
            spread = 360,
            colors = listOf(0xfce18a, 0xff726d, 0xf4306d, 0xb48def),
            position = Position.Relative(0.5, 0.3),
            emitter = Emitter(duration = 100, TimeUnit.MILLISECONDS).max(100)
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeightScreenContent(
    userState: UserData,
    confettiParties: List<Party>,
    showDialog: Boolean,
    onDismissDialog: () -> Unit,
    onBack: () -> Unit,
    onSetGoal: (Double) -> Unit,
    onWeighIn: (Double) -> Unit
) {
    var showGoalInput by remember { mutableStateOf(false) }
    var showWeighInput by remember { mutableStateOf(false) }
    val todayStr = remember { LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM d")) }

    // Box to layer Konfetti on TOP of everything
    Box(modifier = Modifier.fillMaxSize()) {

        Scaffold(
            containerColor = Color(0xFFF4F6F9),
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Weight Journey", fontWeight = FontWeight.SemiBold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFFF4F6F9)
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // DATE
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.DateRange, null, tint = Color(0xFF1976D2), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = todayStr, color = Color.Gray, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // STATS CARDS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    WeightStatCard(
                        title = "Current",
                        value = userState.weight.toFloat(),
                        subText = "kg",
                        modifier = Modifier.weight(1.3f).height(150.dp),
                        isAnimated = true,
                        accentColor = Color(0xFF1976D2)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    WeightStatCard(
                        title = "Goal",
                        value = userState.goalWeight.toFloat(),
                        subText = "Target",
                        modifier = Modifier.weight(1f).height(150.dp),
                        isAnimated = false,
                        accentColor = Color(0xFF00BFA5)
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))

                // ACTIONS
                Text("Update Log", fontSize = 16.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.Start))
                Spacer(modifier = Modifier.height(16.dp))

                ModernActionButton(
                    text = "Weigh In",
                    subtext = "Update today's record",
                    icon = Icons.Default.Edit,
                    color = Color(0xFF1976D2),
                    onClick = { showWeighInput = true }
                )

                Spacer(modifier = Modifier.height(16.dp))

                ModernActionButton(
                    text = "Set Goal",
                    subtext = "Adjust your target",
                    icon = Icons.Default.Star,
                    color = Color(0xFFFFA000),
                    onClick = { showGoalInput = true }
                )
            }
        }

        if (confettiParties.isNotEmpty()) {
            KonfettiView(
                parties = confettiParties,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (showDialog) {
            CelebrationDialog(onDismiss = onDismissDialog)
        }
    }

    // INPUT DIALOGS
    if (showWeighInput) {
        InputFloatDialog(
            title = "Current Weight",
            suffix = "kg",
            initialValue = if(userState.weight > 0) userState.weight.toString() else "",
            onDismiss = { showWeighInput = false },
            onConfirm = {
                onWeighIn(it)
                showWeighInput = false
            }
        )
    }

    if (showGoalInput) {
        InputFloatDialog(
            title = "Set Target",
            suffix = "kg",
            initialValue = if(userState.goalWeight > 0) userState.goalWeight.toString() else "",
            onDismiss = { showGoalInput = false },
            onConfirm = {
                onSetGoal(it)
                showGoalInput = false
            }
        )
    }
}

// ======================= COMPONENTS =======================

@Composable
fun WeightStatCard(
    title: String,
    value: Float,
    subText: String,
    modifier: Modifier = Modifier,
    isAnimated: Boolean,
    accentColor: Color
) {
    Card(
        modifier = modifier.shadow(8.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Deco Bubble
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 10.dp, y = (-10).dp)
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.1f))
            )
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(title, color = Color.Gray, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Column {
                    if (isAnimated) AnimatedWeightCounter(value)
                    else Text(
                        text = if (value > 0) value.toString() else "--",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Blue
                    )
                    Text(subText, color = accentColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun ModernActionButton(
    text: String,
    subtext: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().height(80.dp).shadow(4.dp, RoundedCornerShape(20.dp))
    ) {
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(color.copy(alpha = 0.15f))
            ) {
                Icon(icon, null, tint = color)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text, color = Color.Black, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(subtext, color = Color.Gray, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.LightGray, modifier = Modifier.rotate(180f))
        }
    }
}

@Composable
fun CelebrationDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🎉", fontSize = 60.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Goal Reached!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Spacer(modifier = Modifier.height(8.dp))
                Text("You hit your target weight. Do a new Target!", textAlign = TextAlign.Center, color = Color.Gray)
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)), shape = RoundedCornerShape(12.dp)) {
                    Text("Awesome!")
                }
            }
        }
    }
}

@Composable
fun InputFloatDialog(
    title: String,
    suffix: String,
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var text by remember { mutableStateOf(initialValue) }
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { if(it.all { c -> c.isDigit() || c == '.'}) text = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    label = { Text(suffix) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1976D2),
                        focusedTextColor = Color.Black
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("Cancel") }
                    Button(
                        onClick = { val num = text.toDoubleOrNull(); if (num != null) onConfirm(num) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Save") }
                }
            }
        }
    }
}
@SuppressLint("DefaultLocale")
@Composable
fun AnimatedWeightCounter(targetValue: Float) {
    val valueToAnimate = if (targetValue <= 0f) 0f else targetValue
    val animatedValue by animateFloatAsState(
        targetValue = valueToAnimate,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "WeightAnim"
    )
    Text(
        text = String.format("%.1f", animatedValue),
        fontSize = 36.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color.Black
    )
}


