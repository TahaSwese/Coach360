@file:Suppress("DEPRECATION")
package com.example.coach360.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.R
import com.example.coach360.ui.auth.AuthState
import com.example.coach360.ui.auth.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material3.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import androidx.core.content.edit
import com.example.coach360.theme.ThemeColors
import com.example.coach360.theme.ThemeColors.Border
import com.example.coach360.theme.ThemeColors.TextDarkGray
import com.example.coach360.language.appstrings
import com.example.coach360.utils.app.FailDialog

enum class AuthMode { LOGIN, SIGNUP, FORGOT_PASSWORD }

// ==========================
// SECTION: LOGIN ACTIVITES - AUTH SCREEN
// ==========================
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = isEnabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = BluePrimary,
            disabledContainerColor = Color(0x3FD1D1D1)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Text(
            text = text,
            fontFamily = AppFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = V0TextDark
        )
    }
}
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = ThemeColors.Surface,
            contentColor = V0TextDark
        ),
        border = BorderStroke(0.dp, Color.Transparent),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Text(
            text = text,
            fontFamily = AppFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}
@Composable
fun SelectorField(
    modifier: Modifier = Modifier,
    text: String,
    label: String = appstrings.loginSelectPlaceholder,
    onClick: () -> Unit,
    textAlign: TextAlign = TextAlign.Start
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(V0Surface)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = if (text.isEmpty() || text == label) label else text,
            style = TextStyle(
                fontFamily = AppFont,
                fontSize = 16.sp,
                color = if (text.isEmpty() || text == label) ThemeColors.TextSecondary else V0TextDark,
                textAlign = textAlign,
                fontWeight = if (text.isEmpty() || text == label) FontWeight.Normal else FontWeight.Bold
            )
        )
    }
}
@Composable
fun SelectionCard(
    title: String,
    icon: Painter,
    isSelected: Boolean,
    onSelect: () -> Unit,
    colorOverride: Color? = null // For specific text colors
) {
    val borderColor = if (isSelected) BluePrimary else Color.Transparent

    Surface(
        color = V0Surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onSelect() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(38.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = title,
                    fontFamily = AppFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = colorOverride ?: V0TextDark
                )
            }
            RadioButton(
                selected = isSelected,
                onClick = null, // Logic handled by parent card click
                colors = RadioButtonDefaults.colors(selectedColor = BluePrimary)
            )
        }
    }
}

@Composable
fun RoleSetupScreen(onSetupComplete: (String, String) -> Unit) {
    val viewModel: AuthViewModel = viewModel()
    val authState by viewModel.authState.collectAsState()
    val currentUser = FirebaseAuth.getInstance().currentUser

    // Form States
    var role by remember { mutableStateOf("user") }

    // We pre-fill it with their Google name if it exists, but they MUST confirm or type a new one!
    var name by remember { mutableStateOf(currentUser?.displayName ?: "") }

    // Email stays hidden/automatic because Firebase handles it securely
    val email = currentUser?.email ?: ""

    // Coach specific states
    var specialty by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf(currentUser?.phoneNumber ?: "") }
    var experience by remember { mutableStateOf("") }
    val showExperienceDialog = remember { mutableStateOf(false) }
    var bio by remember { mutableStateOf("") }

    // Validation (Now Name is strictly required for EVERYONE!)
    val isUserValid = name.isNotBlank()
    val isCoachValid = name.isNotBlank() && specialty.isNotBlank() && phone.isNotBlank() && experience.isNotBlank()
    val isValid = if (role == "coach") isCoachValid else isUserValid

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(V0Background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Text(appstrings.roleSetupTitle, fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color(0xFF00BFA5))
        Spacer(modifier = Modifier.height(8.dp))
        Text(appstrings.roleSetupSubtitle, fontFamily = AppFont, color = ThemeColors.TextSecondary, fontSize = 14.sp)

        Spacer(modifier = Modifier.height(32.dp))

        // Role Selection
        SelectionCard(
            title = appstrings.roleSetupStandardUser,
            icon = painterResource(id = R.drawable.ic_user),
            isSelected = role == "user",
            onSelect = { role = "user" }
        )
        Spacer(modifier = Modifier.height(16.dp))
        SelectionCard(
            title = appstrings.roleSetupPrivateCoach,
            icon = painterResource(id = R.drawable.ic_coach),
            isSelected = role == "coach",
            onSelect = { role = "coach" }
        )

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(color = TextDarkGray)
        Spacer(modifier = Modifier.height(24.dp))

        // Username Field (Required for everyone!)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(appstrings.roleSetupChooseUsername, fontFamily = AppFont) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF00BFA5),
                focusedLabelColor = Color(0xFF00BFA5),
                focusedContainerColor = V0Surface,
                focusedTextColor = V0TextDark,
                unfocusedBorderColor = V0TextDark,
                unfocusedLabelColor = V0TextDark,
                unfocusedContainerColor = V0Surface,
                unfocusedTextColor = V0TextDark
            ),
            singleLine = true
        )

        // Dynamic Coach Fields
        AnimatedVisibility(
            visible = role == "coach",
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = specialty
                    , onValueChange = { specialty = it },
                    label = { Text(appstrings.roleSetupSpecialty, fontFamily = AppFont) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00BFA5),
                        focusedLabelColor = Color(0xFF00BFA5),
                        focusedContainerColor = V0Surface,
                        focusedTextColor = V0TextDark,
                        unfocusedBorderColor = V0TextDark,
                        unfocusedLabelColor = V0TextDark,
                        unfocusedContainerColor = V0Surface,
                        unfocusedTextColor = V0TextDark
                    ),
                    singleLine = true)

                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = phone,
                    onValueChange = { phone = it },
                    label = { Text(appstrings.roleSetupPhone, fontFamily = AppFont) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00BFA5),
                        focusedLabelColor = Color(0xFF00BFA5),
                        focusedContainerColor = V0Surface,
                        focusedTextColor = V0TextDark,
                        unfocusedBorderColor = V0TextDark,
                        unfocusedLabelColor = V0TextDark,
                        unfocusedContainerColor = V0Surface,
                        unfocusedTextColor = V0TextDark
                    ),
                    singleLine = true)

                Spacer(modifier = Modifier.height(16.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = if (experience.isNotEmpty()) appstrings.roleSetupYears(experience) else "",
                        onValueChange = { },
                        label = { Text(appstrings.roleSetupExperience, fontFamily = AppFont) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        readOnly = true, // Stops the keyboard from opening
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00BFA5),
                            focusedLabelColor = Color(0xFF00BFA5),
                            focusedContainerColor = V0Surface,
                            unfocusedBorderColor = V0TextDark,
                            unfocusedLabelColor = V0TextDark,
                            unfocusedContainerColor = V0Surface,
                            unfocusedTextColor = V0TextDark
                        ),
                        singleLine = true
                    )
                    // Invisible overlay to catch the click
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Transparent)
                            .clickable { showExperienceDialog.value = true }
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text(appstrings.roleSetupBio,
                        fontFamily = AppFont) },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    shape = RoundedCornerShape(12.dp), maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00BFA5),
                        focusedLabelColor = Color(0xFF00BFA5),
                        focusedContainerColor = V0Surface,
                        focusedTextColor = V0TextDark,
                        unfocusedBorderColor = V0TextDark,
                        unfocusedLabelColor = V0TextDark,
                        unfocusedContainerColor = V0Surface,
                        unfocusedTextColor = V0TextDark
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(32.dp))

        if (authState is AuthState.Loading) {
            CircularProgressIndicator(color = Color(0xFF00BFA5))
        } else {
            // Save Button
            Button(
                onClick = {
                    viewModel.saveUserProfile(
                        name = name.trim(),
                        role = role,
                        specialty = if (role == "coach") specialty.trim() else "",
                        email = email,
                        phone = if (role == "coach") phone.trim() else "",
                        experience = if (role == "coach") experience.trim() else "",
                        bio = if (role == "coach") bio.trim() else "",
                        onSuccess = { onSetupComplete(name.trim(), role) }
                    )
                },
                enabled = isValid,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BluePrimary,
                    disabledContainerColor = Color(0x3FD1D1D1)
                )
            ) {
                Text(
                    if (role == "user") appstrings.roleSetupContinue else appstrings.roleSetupSaveContinue,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AppFont,
                    color = V0TextDark
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
    if (showExperienceDialog.value) {
        NumberPickerDialog(
            title = appstrings.roleSetupExperiencePickerTitle,
            isDecimal = false,
            minValue = 1.0,
            maxValue = 50.0,
            currentValue = experience.toDoubleOrNull() ?: 5.0,
            suffix = appstrings.roleSetupYrsSuffix,
            onDismiss = { showExperienceDialog.value = false },
            onConfirm = {
                experience = it.toInt().toString()
                showExperienceDialog.value = false
            }
        )
    }
}

@Composable
fun AuthScreen(
    onNavigateToProfileSetup: () -> Unit,
    onNavigateToMain: () -> Unit
) {
    val googleCancelledVal = appstrings.loginGoogleCancelled
    val resetSentVal = appstrings.loginResetSent
    val errAlreadyExistsVal = appstrings.loginErrAlreadyExists
    val errWeakPasswordVal = appstrings.loginErrWeakPassword
    val errInvalidEmailVal = appstrings.loginErrInvalidEmail
    val errUserNotFoundVal = appstrings.loginErrUserNotFound
    val errNetworkVal = appstrings.loginErrNetwork
    val errIncorrectCredentialsVal = appstrings.loginErrIncorrectCredentials
    val errGenericVal = appstrings.loginErrGeneric

    val viewModel: AuthViewModel = viewModel()
    val authState by viewModel.authState.collectAsState()
    val context = LocalContext.current

    // Preferences for "Remember Me"
    val prefs = context.getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)

    // States (Removed 'name' since it's handled in RoleSetup!)
    var mode by remember { mutableStateOf(AuthMode.LOGIN) }
    var email by remember { mutableStateOf(prefs.getString("savedEmail", "") ?: "") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(prefs.getBoolean("rememberMe", false)) }

    // --- ERROR STATES ---
    var emailError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    val failMessage = remember { mutableStateOf<String?>(null) }

    // Theme Colors (Matching the Image)
    val primaryGreen = Color(0xFF0091EA)
    val darkGreen = Color(0xFF00B8D4)
    Color(0xFFF4F4F5)

    // --- GOOGLE SIGN IN LAUNCHER ---
    val googleSignInLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            account?.idToken?.let { viewModel.signWithGoogle(it) }
        } catch (_: Exception) {
            Toast.makeText(context, googleCancelledVal, Toast.LENGTH_SHORT).show()
        }
    }

    fun launchGoogleSignIn() {
        // REPLACE WITH YOUR WEB CLIENT ID FROM FIREBASE CONSOLE!
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("422101836227-seh69je38i3hcv86hh9dbei29tnmu2ht.apps.googleusercontent.com")
            .requestEmail()
            .build()
        val googleSignInClient = GoogleSignIn.getClient(context, gso)
        // Sign out first to clear cached accounts and force showing the chooser dialog
        googleSignInClient.signOut().addOnCompleteListener {
            googleSignInLauncher.launch(googleSignInClient.signInIntent)
        }
    }

    // --- AUTH STATE LISTENER ---
    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Authenticated -> onNavigateToMain()
            is AuthState.NeedsProfileSetup -> onNavigateToProfileSetup()
            is AuthState.PasswordResetSent -> {
                Toast.makeText(context, resetSentVal, Toast.LENGTH_LONG).show()
                mode = AuthMode.LOGIN
                viewModel.resetState()
            }
            is AuthState.Error -> {
                // Translate Firebase errors into messages
                val rawError = (authState as AuthState.Error).message.lowercase()
                failMessage.value = when {
                    // 1. Most specific errors
                    rawError.contains("already in use") || rawError.contains("collision") -> errAlreadyExistsVal
                    rawError.contains("weak") || rawError.contains("6 characters") -> errWeakPasswordVal
                    rawError.contains("format") || rawError.contains("badly") -> errInvalidEmailVal
                    rawError.contains("user not found") || rawError.contains("no user") -> errUserNotFoundVal
                    rawError.contains("network") || rawError.contains("connection") -> errNetworkVal
                    // 2. Generic login failures
                    rawError.contains("password") || rawError.contains("credential") || rawError.contains("invalid") -> errIncorrectCredentialsVal
                    else -> errGenericVal
                }
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(V0Background)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- 1. WAVY HEADER ---
        Box(modifier = Modifier.fillMaxWidth().height(210.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height * 0.75f)
                    quadraticTo(size.width * 0.75f, size.height * 1.05f, size.width * 0.5f, size.height * 0.85f)
                    quadraticTo(size.width * 0.25f, size.height * 0.65f, 0f, size.height * 0.9f)
                    close()
                }
                drawPath(path = path, brush = Brush.verticalGradient(listOf(darkGreen, primaryGreen)))
            }

            Column(
                // Use a standard positive padding or 0.dp to stabilize the layout
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.loginlogo),
                    contentDescription = "Logo",
                    modifier = Modifier
                        .size(250.dp)
                        // Use offset to move it up without affecting the layout boundaries
                        .offset(y = (-20).dp),
                    contentScale = ContentScale.Fit
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- 2. TITLES ---
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {

            if (mode == AuthMode.FORGOT_PASSWORD) {
                Row(modifier = Modifier.fillMaxWidth().clickable { mode = AuthMode.LOGIN }.padding(bottom = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = ThemeColors.TextSecondary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(appstrings.loginBackToSignIn, color = ThemeColors.TextPrimary, fontSize = 14.sp, fontFamily = AppFont)
                }
                Icon(Icons.Outlined.LockReset, null, tint = primaryGreen, modifier = Modifier.size(64.dp).background(primaryGreen.copy(alpha = 0.1f), CircleShape).padding(16.dp))
                Spacer(Modifier.height(16.dp))
            }

            Text(
                text = when (mode) {
                    AuthMode.LOGIN -> appstrings.loginWelcomeTitle
                    AuthMode.SIGNUP -> appstrings.loginCreateAccountTitle
                    AuthMode.FORGOT_PASSWORD -> appstrings.loginForgotPasswordTitle
                },
                fontSize = 24.sp, fontWeight = FontWeight.Bold, color = ThemeColors.TextPrimary, fontFamily = AppFont
            )

            // Only show the subtitle and its spacing if NOT in Login mode
            if (mode != AuthMode.LOGIN) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = when (mode) {
                        AuthMode.SIGNUP -> appstrings.loginSignupSubtitle
                        AuthMode.FORGOT_PASSWORD -> appstrings.loginForgotSubtitle
                        else -> ""
                    },
                    fontSize = 14.sp, color = ThemeColors.TextSecondary, textAlign = TextAlign.Center, fontFamily = AppFont
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- 3. GOOGLE BUTTON (Only for Login/Signup) ---
            if (mode != AuthMode.FORGOT_PASSWORD) {
                OutlinedButton(
                    onClick = { launchGoogleSignIn() },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Border)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_googlelogo),
                            contentDescription = "Google Logo",
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(appstrings.loginContinueGoogle, color = ThemeColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = AppFont)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = TextDarkGray)
                    Text(appstrings.loginOrDivider, color = ThemeColors.TextSecondary, modifier = Modifier.padding(horizontal = 16.dp), fontSize = 14.sp)
                    HorizontalDivider(modifier = Modifier.weight(1f), color = TextDarkGray)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // --- 4. INPUT FIELDS ---
            ModernAuthField(
                label = appstrings.loginEmailLabel,
                value = email,
                onValueChange = { email = it; emailError = false },
                icon = Icons.Outlined.Email,
                bgColor = V0Surface,
                keyboardType = KeyboardType.Email,
                isError = emailError,
                forceLtr = true
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (mode != AuthMode.FORGOT_PASSWORD) {
                ModernAuthField(
                    label = appstrings.loginPasswordLabel,
                    value = password,
                    onValueChange = { password = it; passwordError = false },
                    icon = Icons.Outlined.Lock,
                    bgColor = V0Surface,
                    keyboardType = KeyboardType.Password,
                    isPassword = true,
                    passwordVisible = passwordVisible,
                    onVisibilityToggle = { passwordVisible = !passwordVisible },
                    isError = passwordError,
                    forceLtr = true
                )
                Spacer(modifier = Modifier.height(16.dp))
            }


            // --- 5. REMEMBER ME & FORGOT PASSWORD ---
            if (mode == AuthMode.LOGIN) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { rememberMe = !rememberMe }) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = { rememberMe = it },
                            colors = CheckboxDefaults.colors(checkedColor = primaryGreen)
                        )
                        Text(appstrings.loginRememberMe, color = ThemeColors.TextSecondary, fontSize = 13.sp, fontFamily = AppFont)
                    }
                    Text(appstrings.loginForgotPasswordLink, color = primaryGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = AppFont, modifier = Modifier.clickable { mode = AuthMode.FORGOT_PASSWORD; emailError = false; passwordError = false })
                }
                Spacer(modifier = Modifier.height(16.dp))
            }


            // --- 6. MAIN ACTION BUTTON ---
            if (authState is AuthState.Loading) {
                CircularProgressIndicator(color = primaryGreen)
            } else {
                Button(
                    onClick = {
                        // Validate Fields and trigger red glowing boxes if empty
                        emailError = email.isBlank()
                        if (mode != AuthMode.FORGOT_PASSWORD) passwordError = password.isBlank()

                        if (mode == AuthMode.FORGOT_PASSWORD) {
                            if (!emailError) viewModel.sendPasswordReset(email.trim())
                        } else {
                            if (!emailError && !passwordError) {
                                // Handle Remember Me Prefs
                                if (rememberMe) prefs.edit {
                                    putString(
                                        "savedEmail",
                                        email
                                    ).putBoolean("rememberMe", true)
                                }
                                else prefs.edit { clear() }

                                viewModel.signWithEmail("", email.trim(), password.trim(), mode == AuthMode.LOGIN)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryGreen)
                ) {
                    Text(
                        text = when (mode) {
                            AuthMode.LOGIN -> appstrings.loginSignInBtn
                            AuthMode.SIGNUP -> appstrings.loginCreateAccountBtn
                            AuthMode.FORGOT_PASSWORD -> appstrings.loginSendResetBtn
                        },
                        fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = AppFont, color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- 7. BOTTOM TOGGLE ---
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp), horizontalArrangement = Arrangement.Center) {
                Text(
                    text = if (mode == AuthMode.SIGNUP) appstrings.loginAlreadyHaveAccount else if (mode == AuthMode.LOGIN) appstrings.loginDontHaveAccount else appstrings.loginRememberPassword,
                    color = ThemeColors.TextSecondary, fontSize = 14.sp, fontFamily = AppFont
                )
                Text(
                    text = if (mode == AuthMode.SIGNUP || mode == AuthMode.FORGOT_PASSWORD) appstrings.loginSignInToggle else appstrings.loginSignUpToggle,
                    color = primaryGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = AppFont,
                    modifier = Modifier.clickable {
                        mode = if (mode == AuthMode.SIGNUP || mode == AuthMode.FORGOT_PASSWORD) AuthMode.LOGIN else AuthMode.SIGNUP
                        emailError = false
                        passwordError = false
                    }
                )
            }
        }
    }

    // --- SHOW THE CUSTOM FAIL DIALOG ---
    if (failMessage.value != null) {
        FailDialog(message = failMessage.value!!) { failMessage.value = null }
    }
}
@Composable
fun ModernAuthField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    icon: ImageVector,
    bgColor: Color,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onVisibilityToggle: () -> Unit = {},
    isError: Boolean = false,
    forceLtr: Boolean = false
) {
    val layoutDirection = if (forceLtr) LayoutDirection.Ltr else LocalLayoutDirection.current
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isError) Color(0xFFFFF0F0) else bgColor) // Turns light red on error
                .border(
                    width = if (isError) 1.5.dp else 0.dp,
                    color = if (isError) Color(0xFFEF5350) else Color.Transparent, // Red border glow
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = if (isError) Color(0xFFEF5350) else ThemeColors.TextSecondary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))

                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(label, color = if (isError) Color(0xFFEF5350).copy(alpha = 0.7f) else ThemeColors.TextSecondary, fontSize = 15.sp, fontFamily = AppFont)
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        textStyle = TextStyle(color = ThemeColors.TextPrimary, fontSize = 15.sp, fontFamily = AppFont),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (isPassword) {
                    IconButton(onClick = onVisibilityToggle, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = appstrings.loginTogglePasswordDesc,
                            tint = if (isError) Color(0xFFEF5350) else ThemeColors.TextSecondary
                        )
                    }
                }
            }
        }
    }
}