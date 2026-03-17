package com.example.coach360.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.R
import com.example.coach360.ui.components.Poppins
import com.example.coach360.ui.components.PrimaryButton
import com.example.coach360.ui.components.SelectionCard
import com.example.coach360.ui.welcome.WelcomeTwo
import com.example.coach360.utils.UserStore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class RoleSetupActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val userStore = UserStore(this)

        setContent {
            MaterialTheme {
                RoleSetupScreen(
                    onSetupComplete = { name ->
                        // Save the name locally so the Dashboard has it instantly
                        lifecycleScope.launch {
                            userStore.updateUserData { it.copy(username = name) }
                        }

                        // Move to the next step: Physical Stats!
                        val intent = Intent(this, WelcomeTwo::class.java)
                        startActivity(intent)
                        overridePendingTransition(R.anim.slide_in_top, R.anim.slide_out_bottom)
                        finish()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleSetupScreen(onSetupComplete: (String) -> Unit) {
    val viewModel: AuthViewModel = viewModel()
    val authState by viewModel.authState.collectAsState()
    val context = LocalContext.current
    val currentUser = FirebaseAuth.getInstance().currentUser

    // Form States
    var role by remember { mutableStateOf("user") } // "user" or "coach"
    var name by remember { mutableStateOf("") }

    // Coach specific states
    var specialty by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(currentUser?.email ?: "") }
    var phone by remember { mutableStateOf(currentUser?.phoneNumber ?: "") }
    var experience by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }

    // Validation
    val isUserValid = name.isNotBlank()
    val isCoachValid = name.isNotBlank() && specialty.isNotBlank() && email.isNotBlank() && phone.isNotBlank() && experience.isNotBlank()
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
        Text("How will you be using Coach 360?", fontFamily = Poppins, color = Color.Gray, fontSize = 14.sp)

        Spacer(modifier = Modifier.height(24.dp))

        // Role Selection
        SelectionCard(
            title = "Community User",
            icon = painterResource(id = R.drawable.ic_body), // Reuse an icon you have
            isSelected = role == "user",
            onSelect = { role = "user" }
        )
        Spacer(modifier = Modifier.height(16.dp))
        SelectionCard(
            title = "Private Coach",
            icon = painterResource(id = R.drawable.ic_coaches), // Reuse an icon you have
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
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Public Contact Email") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)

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
                        email = if (role == "coach") email.trim() else "",
                        phone = if (role == "coach") phone.trim() else "",
                        experience = if (role == "coach") experience.trim() else "",
                        bio = if (role == "coach") bio.trim() else "",
                        onSuccess = { onSetupComplete(name.trim()) }
                    )
                }
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}