package com.example.coach360.ui.components

import android.annotation.SuppressLint
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coach360.theme.ThemeColors
import com.example.coach360.ui.navigation.PlaceItem
import com.google.openlocationcode.OpenLocationCode

// ==========================
// SECTION: NAVIGATION
// ==========================
@Composable
fun NavigationCard(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = ThemeColors.Surface,
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(accentColor)
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(35.dp)
                )
            }

            Spacer(modifier = Modifier.width(20.dp))

            // Text Column
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontFamily = AppFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = ThemeColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    fontFamily = AppFont,
                    fontSize = 12.sp,
                    color = ThemeColors.TextSecondary,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
@SuppressLint("DefaultLocale")
@Composable
fun PlaceItemCard(
    placeName: String,
    vicinity: String,
    distanceMeters: Float,
    onClick: () -> Unit
) {
    // Format the distance nicely
    val distanceText = if (distanceMeters < 1000) {
        "${distanceMeters.toInt()} m"
    } else {
        String.format("%.1f km", distanceMeters / 1000f)
    }

    // A thin, clean outlined box instead of a heavy shadow
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = ThemeColors.Surface,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)), // Thin elegant border
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = placeName,
                    fontFamily = AppFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = V0TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Sleek distance badge on the right
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = V0Emerald.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = distanceText,
                        fontFamily = AppFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = V0Emerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (vicinity.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = vicinity,
                    fontFamily = AppFont,
                    fontSize = 13.sp,
                    color = V0TextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
@Composable
fun CenteredMessage(
    message: String,
    buttonLabel: String?,
    buttonColor: Color = Color(0xFF1976D2),
    onRetry: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier            = Modifier.padding(32.dp)
    ) {
        Text(message, fontFamily = AppFont, fontSize = 14.sp, color = ThemeColors.TextSecondary, textAlign = TextAlign.Center)
        if (!buttonLabel.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onRetry,
                colors  = ButtonDefaults.buttonColors(containerColor = buttonColor),
                shape   = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(0.6f).height(48.dp)
            ) {
                Text(buttonLabel, fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}
fun plusCode(name: String, vicinity: String, fullPlusCode: String): PlaceItem? {
    if (fullPlusCode.isBlank()) return null // Safety check for empty codes!

    return try {
        // Automatically deletes invisible spaces and forces UPPERCASE
        val cleanCode = fullPlusCode.trim().uppercase()
        val code = OpenLocationCode(cleanCode)
        val decoded = code.decode()

        PlaceItem(
            name = name,
            vicinity = vicinity,
            lat = decoded.centerLatitude,
            lng = decoded.centerLongitude,
            distanceMeters = 0f,
            rating = 0.0
        )
    } catch (e: Exception) {
        Log.e("PLACES_DEBUG", "Invalid Plus Code: '$fullPlusCode' - Reason: ${e.message}")
        null
    }
}