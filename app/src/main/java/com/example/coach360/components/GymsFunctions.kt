@file:Suppress("DEPRECATION")

package com.example.coach360.components

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import com.example.coach360.R
import com.example.coach360.base.BaseActivity
import com.example.coach360.language.LanguageManager
import com.example.coach360.language.appstrings
import com.example.coach360.theme.ThemeColors
import com.example.coach360.ui.chat.ChatScreen
import com.example.coach360.ui.chef.ChefActivity
import com.example.coach360.ui.reports.ReportsActivity
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Surface
import androidx.compose.ui.window.Dialog
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutQuad
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.LinearEasing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.collectAsState
import com.example.coach360.utils.app.UserStore
import com.example.coach360.utils.app.UserData
import com.example.coach360.utils.app.SuccessDialog

// Data Classes for our Prototype Menus
data class SubOption(val name: String, val price: String, val durationDays: Int)
data class PaymentMethod(val name: String, @androidx.annotation.DrawableRes val iconRes: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GymsScreenContent(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("GymPrefs", Context.MODE_PRIVATE)
    
    // Get the current user's UID to isolate their memory!
    val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val userStore = remember { UserStore(context) }
    val userState by userStore.userFlow.collectAsState(initial = UserData())
    val userName = userState.username.ifEmpty { "User" }

    // Navigation Helpers
    fun safeNav(action: () -> Unit) { try { action() } catch (_: Exception) { } }
    fun navToHome() { safeNav { (context as? android.app.Activity)?.finish(); (context as? android.app.Activity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out) } }
    fun navToReports() { safeNav { val intent = Intent(context, ReportsActivity::class.java); intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP; context.startActivity(intent); (context as? BaseActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out) } }
    fun navToChef() { safeNav { val intent = Intent(context, ChefActivity::class.java); intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP; context.startActivity(intent); (context as? BaseActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out) } }
    fun navToCoaches() { safeNav { val intent = Intent(context, ChatScreen::class.java); intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP; context.startActivity(intent); (context as? BaseActivity)?.overridePendingTransition(R.anim.fade_in, R.anim.fade_out) } }

    // State Variables (Now safely bound to the specific UID)
    var hasMembership by remember { mutableStateOf(prefs.getString("NFC_TOKEN_$myUid", "")?.isNotEmpty() == true) }
    var subType by remember { mutableStateOf(prefs.getString("SUB_TYPE_$myUid", "") ?: "") }
    var subExpiration by remember { mutableLongStateOf(prefs.getLong("SUB_EXPIRATION_$myUid", 0L)) }
    
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(hasMembership) {
        if (hasMembership) {
            while (true) {
                delay(1000L)
                currentTime = System.currentTimeMillis()
            }
        }
    }

    // Dialog States
    val showPaymentDialog = remember { mutableStateOf(false) }
    var selectedSub by remember { mutableStateOf<SubOption?>(null) }
    var isPurchasing by remember { mutableStateOf(false) }
    var purchasingMethodName by remember { mutableStateOf<String?>(null) }
    val showCancelConfirmDialog = remember { mutableStateOf(false) }
    val showSuccessDialog = remember { mutableStateOf(false) }

    // --- FIREBASE SYNC ON LOAD ---
    LaunchedEffect(myUid) {
        if (myUid.isEmpty()) return@LaunchedEffect
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
            .collection("Users").document(myUid).collection("Subscription").document("current")
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val fToken = doc.getString("token") ?: ""
                    val fType = doc.getString("type") ?: ""
                    val fExp = doc.getLong("expiration") ?: 0L
                    
                    // Save Firebase data to local NFC memory specifically for this UID
                    prefs.edit {
                        putString("NFC_TOKEN_$myUid", fToken)
                        putString("SUB_TYPE_$myUid", fType)
                        putLong("SUB_EXPIRATION_$myUid", fExp)
                    }
                    
                    hasMembership = fToken.isNotEmpty()
                    subType = fType
                    subExpiration = fExp
                } else {
                    // THE FIX: If Firebase says they have no subscription, wipe the local memory for this UID!
                    prefs.edit {
                        remove("NFC_TOKEN_$myUid")
                        remove("SUB_TYPE_$myUid")
                        remove("SUB_EXPIRATION_$myUid")
                    }
                    hasMembership = false
                    subType = ""
                    subExpiration = 0L
                }
            }
    }

    // Subscriptions List
    val subscriptions = listOf(
        SubOption("10 Seconds Test", "1 LYD", 0),
        SubOption("1 Day Pass", "10 LYD", 1),
        SubOption("1 Month Pass", "120 LYD", 30),
        SubOption("3 Months Pass", "320 LYD", 90)
    )

    // Payment Methods
    val paymentMethods = listOf(
        PaymentMethod("Pay with Libyan", R.drawable.ic_libyana),
        PaymentMethod("Pay with Almadar", R.drawable.ic_almadar),
        PaymentMethod("Pay with Card", R.drawable.ic_creditcard),
        PaymentMethod("Pay with Cash", R.drawable.ic_cash)
    )

    Scaffold(
        topBar = { AppTopBar(title = appstrings.navGyms, onBack = { navToHome() }) },
        containerColor = V0Background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Box(modifier = Modifier.navigationBarsPadding()) {
                MainBottomBar(BottomNavScreen.GYMS, { navToHome() }, { navToReports() }, { navToChef() }, { navToCoaches() }, { /* Already here */ })
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            if (hasMembership) {
                // ==========================================
                // ACTIVE MEMBERSHIP UI
                // ==========================================
                val remainingMillis = subExpiration - currentTime
                val isExpired = remainingMillis <= 0

                val daysRemaining = (remainingMillis / (1000 * 60 * 60 * 24)).coerceAtLeast(0)
                val hoursRemaining = (remainingMillis / (1000 * 60 * 60)).coerceAtLeast(0)
                val minutesRemaining = (remainingMillis / (1000 * 60)).coerceAtLeast(0)
                val secondsRemaining = (remainingMillis / 1000).coerceAtLeast(0)


                val planLengthDays = when (subType) {
                    "10 Seconds Test" -> 1
                    "1 Day Pass" -> 1
                    "1 Month Pass" -> 30
                    "3 Months Pass" -> 90
                    else -> 90
                }

                val progressAnim = remember { Animatable(0f) }
                LaunchedEffect(remainingMillis, planLengthDays) {
                    val planLengthMillis = planLengthDays * 24L * 60L * 60L * 1000L
                    val targetFraction =
                        (remainingMillis.toFloat() / planLengthMillis.toFloat()).coerceIn(0f, 1f)
                    progressAnim.animateTo(
                        targetValue = targetFraction,
                        animationSpec = tween(durationMillis = 1000, easing = EaseOutQuad)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        modifier = Modifier
                            .widthIn(max = 400.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, ThemeColors.Border),
                        colors = CardDefaults.cardColors(containerColor = ThemeColors.Surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // 1. Top accent bar color changes to red if expired!
                            val accentBarColor = if (isExpired) Color(0xFFE53935) else Color(0xFF10B981)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .background(accentBarColor)
                            )
                            
                            // Content
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                // 2. NFC logo with pulsing animation (turns red if expired!)
                                val nfcColor = if (isExpired) Color(0xFFE53935) else Color(0xFF10B981)

                                val transition = rememberInfiniteTransition(label = "nfc_ping")
                                val scale by transition.animateFloat(
                                    initialValue = 1.0f,
                                    targetValue = 1.6f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(1500, easing = LinearEasing),
                                        repeatMode = RepeatMode.Restart
                                    ),
                                    label = "scale"
                                )
                                val alpha by transition.animateFloat(
                                    initialValue = 0.4f,
                                    targetValue = 0.0f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(1500, easing = LinearEasing),
                                        repeatMode = RepeatMode.Restart
                                    ),
                                    label = "alpha"
                                )

                                Box(contentAlignment = Alignment.Center) {
                                    Box(
                                        modifier = Modifier
                                            .size(70.dp)
                                            .graphicsLayer(
                                                scaleX = scale,
                                                scaleY = scale,
                                                alpha = alpha
                                            )
                                            .background(nfcColor.copy(alpha = 0.4f), CircleShape)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(70.dp)
                                            .background(nfcColor.copy(alpha = 0.1f), CircleShape)
                                            .border(BorderStroke(1.dp, nfcColor.copy(alpha = 0.3f)), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_nfc),
                                            contentDescription = null,
                                            tint = nfcColor,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }

                                // 4. Circular Progress Ring
                                val progressRingColor = if (isExpired) Color.Red else Color(0xFF10B981)
                                val trackColor = ThemeColors.Border

                                val bigText: String
                                val labelText: String
                                if (daysRemaining > 0) {
                                    bigText = "$daysRemaining"
                                    labelText = appstrings.gymsDaysLeft
                                } else if (hoursRemaining > 0) {
                                    bigText = "$hoursRemaining"
                                    labelText = if (LanguageManager.isArabic) "ساعة متبقية" else "Hours left"
                                } else if (minutesRemaining > 0) {
                                    bigText = "$minutesRemaining"
                                    labelText = if (LanguageManager.isArabic) "دقيقة متبقية" else "Minutes left"
                                } else {
                                    bigText = "$secondsRemaining"
                                    labelText = if (LanguageManager.isArabic) "ثانية متبقية" else "Seconds left"
                                }

                                Box(
                                    modifier = Modifier.size(140.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.size(140.dp)) {
                                        val strokeWidthPx = 10.dp.toPx()
                                        val sizePx = size.minDimension
                                        val radiusPx = (sizePx - strokeWidthPx) / 2f
                                        val centerOffset = Offset(size.width / 2f, size.height / 2f)

                                        drawCircle(
                                            color = trackColor,
                                            radius = radiusPx,
                                            center = centerOffset,
                                            style = Stroke(width = strokeWidthPx)
                                        )

                                        drawArc(
                                            color = progressRingColor,
                                            startAngle = -90f,
                                            sweepAngle = 360f * progressAnim.value,
                                            useCenter = false,
                                            topLeft = Offset((size.width - sizePx) / 2f + strokeWidthPx / 2f, (size.height - sizePx) / 2f + strokeWidthPx / 2f),
                                            size = Size(sizePx - strokeWidthPx, sizePx - strokeWidthPx),
                                            style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = bigText,
                                            fontSize = 34.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = AppFont,
                                            color = ThemeColors.TextPrimary
                                        )
                                        Text(
                                            text = labelText,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            fontFamily = AppFont,
                                            color = ThemeColors.TextSecondary
                                        )
                                    }
                                }

                                // 5. Details List
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ThemeColors.Background.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                        .border(BorderStroke(1.dp, ThemeColors.Border), RoundedCornerShape(16.dp))
                                ) {
                                    DetailRow(
                                        labelIcon = Icons.Default.FitnessCenter,
                                        labelText = appstrings.gymsPlanLabel,
                                        valueText = appstrings.getSubTypeName(subType)
                                    )
                                    androidx.compose.material3.HorizontalDivider(thickness = 1.dp, color = ThemeColors.Border)

                                    val statusValueText = if (isExpired) appstrings.gymsExpired else (if (LanguageManager.isArabic) "نشط" else "Active")
                                    val statusDotColor = if (isExpired) Color(0xFFE53935) else Color(0xFF10B981)

                                    DetailRow(
                                        labelIcon = Icons.Default.CheckCircle,
                                        labelText = appstrings.gymsStatusLabel,
                                        valueText = statusValueText,
                                        valueColor = statusDotColor,
                                        showGreenDot = true,
                                        dotColor = statusDotColor
                                    )
                                    androidx.compose.material3.HorizontalDivider(thickness = 1.dp, color = ThemeColors.Border)

                                    DetailRow(
                                        labelIcon = Icons.Default.Person,
                                        labelText = appstrings.gymsMemberLabel,
                                        valueText = userName
                                    )
                                }

                                // 6. Cancel Button
                                OutlinedButton(
                                    onClick = { showCancelConfirmDialog.value = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp),
                                    border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.4f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = appstrings.gymsCancelSub,
                                        fontFamily = AppFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color.Red
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            } else {
                // ==========================================
                // PURCHASE MEMBERSHIP UI
                // ==========================================
                Text(appstrings.gymsChoosePlan, fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = ThemeColors.TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Text(appstrings.gymsSelectSubDesc, fontFamily = AppFont, fontSize = 14.sp, color = ThemeColors.TextSecondary, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(24.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(subscriptions) { sub ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedSub = sub
                                    showPaymentDialog.value = true
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ThemeColors.Surface),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(appstrings.getSubTypeName(sub.name), fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ThemeColors.TextPrimary)
                                    Text(
                                        if (sub.name == "10 Seconds Test") {
                                            if (LanguageManager.isArabic) "دخول لمدة 10 ثوانٍ" else "Access for 10 Seconds"
                                        } else if (sub.durationDays == 1) {
                                            appstrings.gymsAccess24h
                                        } else {
                                            appstrings.gymsAccessDays(sub.durationDays)
                                        },
                                        fontFamily = AppFont,
                                        fontSize = 13.sp,
                                        color = ThemeColors.TextSecondary
                                    )
                                }
                                Text(appstrings.getSubPrice(sub.price), fontFamily = AppFont, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFF4CAF50))
                            }
                        }
                    }
                }
            }
        }
    }

    // ==========================================
    // PAYMENT DIALOG
    // ==========================================
    if (showPaymentDialog.value && selectedSub != null) {
        AlertDialog(
            onDismissRequest = { if (!isPurchasing) showPaymentDialog.value = false },
            containerColor = ThemeColors.Surface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = appstrings.gymsSelectPaymentMethod,
                    fontFamily = AppFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = ThemeColors.TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    paymentMethods.forEach { method ->
                        Button(
                            onClick = {
                                if (isPurchasing) return@Button
                                isPurchasing = true
                                purchasingMethodName = method.name
                                
                                val duration = selectedSub!!.durationDays

                                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                                    try {
                                        val url = java.net.URL("https://coach360-livekit-api.vercel.app/api/nfc")
                                        val connection = url.openConnection() as java.net.HttpURLConnection
                                        connection.requestMethod = "POST"
                                        connection.setRequestProperty("Content-Type", "application/json")
                                        connection.doOutput = true

                                        val jsonPayload = org.json.JSONObject().apply {
                                            put("uid", myUid)
                                            put("durationDays", if (selectedSub!!.name == "10 Seconds Test") 10.0 / 86400.0 else duration.toDouble())
                                        }
                                        connection.outputStream.write(jsonPayload.toString().toByteArray())

                                        if (connection.responseCode == 200) {
                                            val response = connection.inputStream.bufferedReader().use { it.readText() }
                                            val jsonResponse = org.json.JSONObject(response)
                                            
                                            val realToken = jsonResponse.getString("token")
                                            val expiration = if (selectedSub!!.name == "10 Seconds Test") {
                                                System.currentTimeMillis() + 10000L
                                            } else {
                                                System.currentTimeMillis() + (duration * 24L * 60L * 60L * 1000L)
                                            }

                                            // Save to Firebase
                                            val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                            val subData = hashMapOf(
                                                "token" to realToken,
                                                "type" to selectedSub!!.name,
                                                "expiration" to expiration
                                            )
                                            db.collection("Users").document(myUid).collection("Subscription").document("current").set(subData)

                                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                prefs.edit {
                                                    putString("NFC_TOKEN_$myUid", realToken)
                                                    putString("SUB_TYPE_$myUid", selectedSub!!.name)
                                                    putLong("SUB_EXPIRATION_$myUid", expiration)
                                                }
                                                
                                                subType = selectedSub!!.name
                                                subExpiration = expiration
                                                hasMembership = true
                                                showPaymentDialog.value = false
                                                isPurchasing = false
                                                purchasingMethodName = null
                                                
                                                android.widget.Toast.makeText(context, appstrings.getGymsPurchaseSuccess(LanguageManager.isArabic), android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        } else {
                                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                                isPurchasing = false
                                                purchasingMethodName = null
                                                android.widget.Toast.makeText(context, appstrings.getGymsServerError(connection.responseCode, LanguageManager.isArabic), android.widget.Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    } catch (_: Exception) {
                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                            isPurchasing = false
                                            purchasingMethodName = null
                                            android.widget.Toast.makeText(context, appstrings.getGymsNetworkError(LanguageManager.isArabic), android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = V0Background)
                        ) {
                            if (purchasingMethodName == method.name) {
                                CircularProgressIndicator(color = Color(0xFF1976D2), modifier = Modifier.size(24.dp))
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(id = method.iconRes),
                                        contentDescription = null,
                                        tint = Color.Unspecified,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(appstrings.getPaymentMethodName(method.name), fontFamily = AppFont, fontWeight = FontWeight.Bold, color = ThemeColors.TextPrimary, fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { if (!isPurchasing) showPaymentDialog.value = false }) {
                    Text(appstrings.Cancel, fontFamily = AppFont, color = Color.Red, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showCancelConfirmDialog.value) {
        Dialog(onDismissRequest = { showCancelConfirmDialog.value = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(20.dp),
                color = ThemeColors.Surface,
                border = BorderStroke(1.dp, Color(0xFF27272A))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color.Red.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color.Red,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = appstrings.gymsCancelModalTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AppFont,
                        color = ThemeColors.TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = appstrings.gymsCancelModalBody,
                        fontSize = 14.sp,
                        fontFamily = AppFont,
                        color = ThemeColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showCancelConfirmDialog.value = false },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, Color(0xFF27272A)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = appstrings.gymsKeepPlan,
                                fontFamily = AppFont,
                                fontWeight = FontWeight.Bold,
                                color = ThemeColors.TextPrimary
                            )
                        }
                        Button(
                            onClick = {
                                showCancelConfirmDialog.value = false
                                prefs.edit {
                                    remove("NFC_TOKEN_$myUid")
                                    remove("SUB_TYPE_$myUid")
                                    remove("SUB_EXPIRATION_$myUid")
                                }
                                hasMembership = false
                                if (myUid.isNotEmpty()) {
                                    com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                        .collection("Users").document(myUid).collection("Subscription").document("current").delete()
                                }
                                showSuccessDialog.value = true
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = appstrings.gymsYesCancel,
                                fontFamily = AppFont,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSuccessDialog.value) {
        SuccessDialog(
            message = appstrings.gymsCancelSuccess,
            onDismiss = { showSuccessDialog.value = false }
        )
    }
}

@Composable
fun DetailRow(
    labelIcon: androidx.compose.ui.graphics.vector.ImageVector,
    labelText: String,
    valueText: String,
    valueColor: Color = ThemeColors.TextPrimary,
    showGreenDot: Boolean = false,
    dotColor: Color = Color(0xFF10B981)
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = labelIcon,
                contentDescription = null,
                tint = ThemeColors.TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = labelText,
                fontSize = 14.sp,
                fontFamily = AppFont,
                color = ThemeColors.TextSecondary
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showGreenDot) {
                Box(
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .size(8.dp)
                        .background(dotColor, CircleShape)
                )
            }
            Text(
                text = valueText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = AppFont,
                color = valueColor
            )
        }
    }
}