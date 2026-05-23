package com.example.coach360.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coach360.data.models.UserModel
import com.example.coach360.ui.components.*
import androidx.compose.foundation.clickable
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.runtime.*
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    coach: UserModel,
    onCloseClick: () -> Unit,
    onMessageClick: () -> Unit
) {
    val currentUserUid = FirebaseAuth.getInstance().currentUser?.uid
    var myRating by remember { mutableIntStateOf(0) }
    val firestore = FirebaseFirestore.getInstance()

    // Fetch my past rating if any
    LaunchedEffect(coach.uid) {
        if (currentUserUid != null) {
            try {
                val doc = firestore.collection("Users").document(coach.uid)
                    .collection("Reviews").document(currentUserUid).get().await()
                if (doc.exists()) {
                    myRating = doc.getLong("rating")?.toInt() ?: 0
                }
            } catch (_: Exception) {
                // Ignore failure
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = V0Surface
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
                Text("Coach Profile", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                IconButton(onClick = onCloseClick) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = V0TextDark)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            // Profile Info
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box {
                    Box(
                        modifier = Modifier.size(96.dp).clip(CircleShape).background(Color(0xFFE2E8F0)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (coach.profileImageUrl.isNotEmpty()) {
                            AsyncImage(
                                model = coach.profileImageUrl,
                                contentDescription = "Profile Picture",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        } else {
                            Text(
                                text = coach.name.firstOrNull()?.toString() ?: "?",
                                fontSize = 36.sp, fontWeight = FontWeight.Bold, color = V0TextGray
                            )
                        }
                    }
                    if (coach.isOnline) {
                        Box(
                            modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-4).dp, y = (-4).dp).size(20.dp).clip(CircleShape).background(V0Emerald).border(3.dp, V0Surface, CircleShape)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(coach.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                Spacer(modifier = Modifier.height(8.dp))

                Surface(shape = RoundedCornerShape(16.dp), color = V0Emerald.copy(alpha = 0.1f)) {
                    Text(
                        text = coach.specialty.ifEmpty { "Fitness Coach" },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 14.sp, color = V0Emerald, fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = "Rating", tint = Color(0xFFFACC15), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    val formatRating = if (coach.reviewCount > 0) String.format(java.util.Locale.US, "%.1f", coach.rating) else "0.0"
                    Text(formatRating, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                    Text(" (${coach.reviewCount} reviews)", fontSize = 14.sp, color = V0TextGray)
                    Spacer(modifier = Modifier.width(24.dp))
                    Icon(Icons.Default.Schedule, contentDescription = "Experience", tint = V0TextGray, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(coach.experience.ifEmpty { "Certified" }, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            Spacer(modifier = Modifier.height(24.dp))
            
            // RATING SECTION
            if (currentUserUid != null) {
                Text("Rate this Coach", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (i in 1..5) {
                        val tint = if (i <= myRating) Color(0xFFFACC15) else Color.LightGray
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Star $i",
                            tint = tint,
                            modifier = Modifier.size(36.dp).clickable {
                                myRating = i
                                // Save to Firestore and recalculate average
                                firestore.runTransaction { transaction ->
                                    val coachRef = firestore.collection("Users").document(coach.uid)
                                    val reviewRef = coachRef.collection("Reviews").document(currentUserUid)
                                    
                                    val coachSnapshot = transaction.get(coachRef)
                                    val reviewSnapshot = transaction.get(reviewRef)
                                    
                                    val oldMyRating = if (reviewSnapshot.exists()) reviewSnapshot.getLong("rating")?.toInt() ?: 0 else 0
                                    val currentTotalRating = coachSnapshot.getDouble("rating") ?: 0.0
                                    val currentReviewCount = coachSnapshot.getLong("reviewCount")?.toInt() ?: 0
                                    
                                    val newReviewCount = if (oldMyRating == 0) currentReviewCount + 1 else currentReviewCount
                                    
                                    val totalPoints = (currentTotalRating * currentReviewCount) - oldMyRating + i
                                    val newAverage = totalPoints / newReviewCount.toDouble()
                                    
                                    transaction.set(reviewRef, mapOf("rating" to i, "timestamp" to System.currentTimeMillis()))
                                    transaction.update(coachRef, "rating", newAverage, "reviewCount", newReviewCount)
                                    null
                                }
                            }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                Spacer(modifier = Modifier.height(24.dp))
            }

            // About Section
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Badge, contentDescription = "About", tint = V0Emerald, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("About", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = coach.bio.ifEmpty { "This coach hasn't added a bio yet." },
                fontSize = 14.sp, color = V0TextGray, lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            Spacer(modifier = Modifier.height(24.dp))

            // Contact Info
            Text("Contact Information", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = V0TextDark)
            Spacer(modifier = Modifier.height(16.dp))

            // Email Box
            Surface(shape = RoundedCornerShape(12.dp), color = V0Background, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(V0Emerald.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Email, contentDescription = "Email", tint = V0Emerald, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Email", fontSize = 12.sp, color = V0TextGray)
                        Text(coach.email.ifEmpty { "Hidden" }, fontSize = 15.sp, color = V0TextDark, fontWeight = FontWeight.Medium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Phone Box
            Surface(shape = RoundedCornerShape(12.dp), color = V0Background, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(V0Emerald.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Call, contentDescription = "Phone", tint = V0Emerald, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Phone", fontSize = 12.sp, color = V0TextGray)
                        Text(coach.phone.ifEmpty { "Hidden" }, fontSize = 15.sp, color = V0TextDark, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // MESSAGE BUTTON (Starts Chat!)
            Button(
                onClick = onMessageClick,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = V0Emerald),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.ChatBubble, contentDescription = "Message", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Message Coach", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}