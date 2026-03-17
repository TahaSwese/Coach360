package com.example.coach360.ui.coaches
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coach360.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoachProfileScreen(
    coach: Coach,
    onCloseClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = V0Surface // White background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Coach Profile",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = V0TextDark
                )
                IconButton(onClick = onCloseClick) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = V0TextDark)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            // Profile Info (Centered)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Large Avatar
                Box {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE2E8F0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = coach.name.first().toString(),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = V0TextGray
                        )
                    }
                    if (coach.isOnline) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = (-4).dp, y = (-4).dp)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(V0Emerald)
                                .border(3.dp, V0Surface, CircleShape)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = coach.name,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = V0TextDark
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = V0Emerald.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = coach.specialty,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 14.sp,
                        color = V0Emerald,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                // Stats Row
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Star, contentDescription = "Rating", tint = Color(0xFFFACC15), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${coach.rating}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                    Text(" rating", fontSize = 14.sp, color = V0TextGray)
                    Spacer(modifier = Modifier.width(24.dp))
                    Icon(Icons.Default.Schedule, contentDescription = "Experience", tint = V0TextGray, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(coach.experience, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            Spacer(modifier = Modifier.height(24.dp))
            // About Section
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Badge, contentDescription = "About", tint = V0Emerald, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("About", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = coach.about,
                fontSize = 14.sp,
                color = V0TextGray,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            Spacer(modifier = Modifier.height(24.dp))
            // Contact Info
            Text("Contact Information", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
            Spacer(modifier = Modifier.height(16.dp))
            // Email Box
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = V0Background, // slightly grayer than surface
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(V0Emerald.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Email, contentDescription = "Email", tint = V0Emerald, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Email", fontSize = 12.sp, color = V0TextGray)
                        Text(coach.email, fontSize = 15.sp, color = V0TextDark, fontWeight = FontWeight.Medium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            // Phone Box
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = V0Background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(V0Emerald.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Phone", tint = V0Emerald, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Phone", fontSize = 12.sp, color = V0TextGray)
                        Text(coach.phone, fontSize = 15.sp, color = V0TextDark, fontWeight = FontWeight.Medium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = { /* Email action */ },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = V0Surface,
                        contentColor = V0TextDark
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Icon(Icons.Default.Email, contentDescription = "Email", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Email", fontWeight = FontWeight.Medium)
                }
                Button(
                    onClick = { /* Call action */ },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = V0Surface,
                        contentColor = V0TextDark
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Icon(Icons.Default.Call, contentDescription = "Call", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Call", fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}