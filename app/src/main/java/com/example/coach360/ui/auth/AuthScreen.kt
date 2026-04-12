package com.example.coach360.ui.auth

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.R
import com.example.coach360.ui.components.Poppins
import com.example.coach360.ui.components.PrimaryButton
import com.example.coach360.ui.dashboard.MainActivity
@Suppress("DEPRECATION")

// ==========================================
// 1. THE ACTIVITY (Handles Android Lifecycle)
// ==========================================
class AuthActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //Catch the Kickout Intent and show Toast
        if (intent.getBooleanExtra("KICKED_OUT", false)) {
            Toast.makeText(this, "Another log in has been detected. You have been signed out.", Toast.LENGTH_LONG).show()
        }

        setContent {
            MaterialTheme {
                AuthScreen(
                    onNavigateToProfileSetup = {
                        // We will create RoleSetupActivity in the next step!
                        val intent = Intent(this, RoleSetupActivity::class.java)
                        startActivity(intent)
                        overridePendingTransition(R.anim.slide_in_top, R.anim.slide_out_bottom)
                        finish()
                    },
                    onNavigateToMain = {
                        val intent = Intent(this, MainActivity::class.java)
                        startActivity(intent)
                        overridePendingTransition(R.anim.slide_in_top, R.anim.slide_out_bottom)
                        finishAffinity() // Prevents the user from pressing 'Back' to return to Login
                    }
                )
            }
        }
    }
}

// ==========================================
// 2. THE UI COMPOSABLE (The Visuals & Logic)
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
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