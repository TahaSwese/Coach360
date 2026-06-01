package com.example.coach360.ui.components

import android.app.Activity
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
            contentColor = Color.White,
            disabledContainerColor = Color.Gray
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Text(
            text = text,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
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
            containerColor = Color.White,
            contentColor = TextDark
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
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}
@Composable
fun SelectorField(
    modifier: Modifier = Modifier,
    text: String,
    label: String = "Select...",
    onClick: () -> Unit,
    textAlign: TextAlign = TextAlign.Start
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(LightGrayBg)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = if (text.isEmpty() || text == label) label else text,
            style = TextStyle(
                fontFamily = Poppins,
                fontSize = 16.sp,
                color = if (text.isEmpty() || text == label) Color.Gray else TextDark,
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
        color = LightGrayBg,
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
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = colorOverride ?: TextDark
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
    var name by remember { mutableStateOf("") }

    // Coach specific states
    var specialty by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(currentUser?.email ?: "") }
    var phone by remember { mutableStateOf(currentUser?.phoneNumber ?: "") }
    var experience by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }

    // Validation
    val isUserValid = name.isNotBlank() && email.isNotBlank()
    val isCoachValid = name.isNotBlank() && email.isNotBlank() && specialty.isNotBlank() && phone.isNotBlank() && experience.isNotBlank()
    val isValid = if (role == "coach") isCoachValid else isUserValid

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text("Complete Your Profile", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color(0xFF1976D2))
        Spacer(modifier = Modifier.height(8.dp))
        Text("How will you be using Coach 360?", fontFamily = Poppins, color = Color.Black, fontSize = 14.sp)

        Spacer(modifier = Modifier.height(24.dp))

        // Role Selection
        SelectionCard(
            title = "User",
            icon = painterResource(id = R.drawable.user),
            isSelected = role == "user",
            onSelect = { role = "user" }
        )
        Spacer(modifier = Modifier.height(16.dp))
        SelectionCard(
            title = "Private Coach",
            icon = painterResource(id = R.drawable.coach),
            isSelected = role == "coach",
            onSelect = { role = "coach" }
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Common Field: Name
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name", fontFamily = Poppins) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Common Field: Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address", fontFamily = Poppins) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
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
                OutlinedTextField(value = specialty, onValueChange = { specialty = it }, label = { Text("Specialty (e.g. Nutritionist)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)

                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Public Phone Number") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)

                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = experience, onValueChange = { experience = it }, label = { Text("Years of Experience (e.g. 5 Years)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)

                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio / About you (Optional)") }, modifier = Modifier.fillMaxWidth().height(100.dp), shape = RoundedCornerShape(12.dp), maxLines = 4)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (authState is AuthState.Loading) {
            CircularProgressIndicator(color = Color(0xFF1976D2))
        } else {
            PrimaryButton(
                text = "Save & Continue",
                isEnabled = isValid,
                onClick = {
                    viewModel.saveUserProfile(
                        name = name.trim(),
                        role = role,
                        specialty = if (role == "coach") specialty.trim() else "",
                        email = email.trim(),
                        phone = if (role == "coach") phone.trim() else "",
                        experience = if (role == "coach") experience.trim() else "",
                        bio = if (role == "coach") bio.trim() else "",
                        onSuccess = { onSetupComplete(name.trim(), role) }
                    )
                }
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}


@Composable
fun AuthScreen(
    onNavigateToProfileSetup: () -> Unit,
    onNavigateToMain: () -> Unit
) {
    val viewModel: AuthViewModel = viewModel()
    val authState by viewModel.authState.collectAsState()
    val context = LocalContext.current
    val activity = context as Activity // Needed for Phone Auth

    // State Variables
    var isLoginMode by remember { mutableStateOf(true) }
    var usePhoneAuth by remember { mutableStateOf(false) } // Toggle Email vs Phone

    // Input States
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+218") } // Personalized for Libya!
    var otpCode by remember { mutableStateOf("") }

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Authenticated -> onNavigateToMain()
            is AuthState.NeedsProfileSetup -> onNavigateToProfileSetup()
            is AuthState.Error -> {
                Toast.makeText(context, (authState as AuthState.Error).message, Toast.LENGTH_LONG).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.coach360),
            contentDescription = "Logo",
            modifier = Modifier.size(130.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))

        // --- AUTH METHOD TOGGLE (Email vs Phone) ---
        if (authState != AuthState.OtpSent) { // Hide toggle if we are entering the code
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF0F4F8), RoundedCornerShape(12.dp))
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (!usePhoneAuth) Color.White else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { usePhoneAuth = false }
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) { Text("Email", fontWeight = if (!usePhoneAuth) FontWeight.Bold else FontWeight.Normal) }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (usePhoneAuth) Color.White else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { usePhoneAuth = true }
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) { Text("Phone", fontWeight = if (usePhoneAuth) FontWeight.Bold else FontWeight.Normal) }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // --- THE DYNAMIC FORM ---
        if (authState == AuthState.OtpSent) {
            // SHOW OTP INPUT
            Text("Enter Verification Code", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF1976D2))
            Spacer(modifier = Modifier.height(8.dp))
            Text("We sent an SMS to $phone", color = Color.Gray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = otpCode,
                onValueChange = { if (it.length <= 6 && it.all { char -> char.isDigit() }) otpCode = it },
                label = { Text("6-Digit Code") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
        } else if (usePhoneAuth) {
            // SHOW PHONE INPUT
            Text(if (isLoginMode) "Login with Phone" else "Sign up with Phone", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF1976D2))
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
        } else {
            // SHOW EMAIL INPUT
            Text(if (isLoginMode) "Welcome Back" else "Create Account", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF1976D2))
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // --- THE ACTION BUTTON ---
        if (authState is AuthState.Loading) {
            CircularProgressIndicator(color = Color(0xFF1976D2))
        } else {
            PrimaryButton(
                text = if (authState == AuthState.OtpSent) "Verify Code" else if (isLoginMode) "Login" else "Sign Up",
                onClick = {
                    if (authState == AuthState.OtpSent) {
                        if (otpCode.length == 6) viewModel.verifySmsCode(otpCode)
                        else Toast.makeText(context, "Enter 6-digit code", Toast.LENGTH_SHORT).show()
                    } else if (usePhoneAuth) {
                        if (phone.length > 5) viewModel.sendSmsCode(phone.trim(), activity)
                        else Toast.makeText(context, "Enter valid phone number", Toast.LENGTH_SHORT).show()
                    } else {
                        if (email.isNotEmpty() && password.isNotEmpty()) viewModel.signWithEmail(email.trim(), password.trim(), isLoginMode)
                        else Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- TOGGLE LOGIN/SIGNUP (Only hide if typing OTP) ---
        if (authState != AuthState.OtpSent && !usePhoneAuth) {
            Text(
                text = if (isLoginMode) "Don't have an account? Sign Up" else "Already have an account? Login",
                fontFamily = Poppins,
                color = Color.Gray,
                modifier = Modifier.clickable { isLoginMode = !isLoginMode }
            )
        }

        // If OTP is sent, allow them to go back to change the phone number
        if (authState == AuthState.OtpSent) {
            Text(
                text = "Change Phone Number",
                fontFamily = Poppins,
                color = Color.Gray,
                modifier = Modifier.clickable { viewModel.resetState() }
            )
        }
    }
}