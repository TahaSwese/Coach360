package com.example.coach360.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coach360.R
import com.example.coach360.language.appstrings
import com.example.coach360.theme.ThemeColors

// ==========================
// SECTION: MAIN DASHBOARD
// ==========================
@Composable
fun ActionCard(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    @DrawableRes backgroundRes: Int,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = ThemeColors.Surface)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. BACKGROUND IMAGE
            Image(
                painter = painterResource(id = backgroundRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // 2. GRADIENT OVERLAY (Darker at bottom for text)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.1f),
                                Color.Black.copy(alpha = 0.6f),
                                Color.Black.copy(alpha = 0.9f)
                            ),
                            startY = 100f
                        )
                    )
            )

            // 3. ICON CONTAINER (Solid White to make the color pop)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(ThemeColors.Surface.copy(alpha = 0.95f)), // <--- Almost solid white
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = iconColor, // <--- 4. Apply the vibrant color here
                    modifier = Modifier.size(28.dp) // Slightly bigger icon
                )
            }

            // 4. TEXT CONTENT
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
            ) {
                Text(text = title.uppercase(), fontFamily = AppFont, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp,  color = Color.White, letterSpacing = 1.sp)
                Text(text = subtitle, fontFamily = AppFont, fontWeight = FontWeight.Medium, fontSize = 13.sp,  color = Color.White.copy(alpha = 0.9f))
            }
        }
    }
}
@Composable
fun MainBottomBar(
    currentScreen: BottomNavScreen,
    onHomeClick: () -> Unit,
    onReportsClick: () -> Unit,
    onChefClick: () -> Unit,
    onCoachesClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = ThemeColors.Surface,
        shadowElevation = 24.dp
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // HOME
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onHomeClick
                        ), contentAlignment = Alignment.Center
                ) {
                    BottomNavIcon(R.drawable.ic_home, appstrings.navHome, currentScreen == BottomNavScreen.HOME)
                }

                // REPORTS
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onReportsClick
                        ), contentAlignment = Alignment.Center
                ) {
                    BottomNavIcon(
                        R.drawable.ic_reports,
                        appstrings.navReports,
                        currentScreen == BottomNavScreen.REPORTS
                    )
                }

                // CHEF
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onChefClick
                        ), contentAlignment = Alignment.Center
                ) {
                    BottomNavIcon(
                        R.drawable.ic_chef,
                        appstrings.navChef,
                        currentScreen == BottomNavScreen.CHEF
                    )
                }

                // COACHES
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onCoachesClick
                        ), contentAlignment = Alignment.Center
                ) {
                    BottomNavIcon(
                        R.drawable.ic_chat,
                        appstrings.navChat,
                        currentScreen == BottomNavScreen.COACHES
                    )
                }

                // GYMS (Formerly ABOUT)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onAboutClick
                        ), contentAlignment = Alignment.Center
                ) {
                    BottomNavIcon(
                        R.drawable.ic_reservation,
                        appstrings.navGyms,
                        currentScreen == BottomNavScreen.GYMS
                    )
                }
            }
        }
    }
}
@Composable
fun BottomNavIcon(
    @DrawableRes iconRes: Int,
    label: String,
    isSelected: Boolean
) {
    // 1. Colors
    val activeColor = Color(0xFFFF5722)
    val inactiveColor = ThemeColors.TextPrimary

    val circleBackgroundColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isSelected) activeColor.copy(alpha = 0.15f) else Color.Transparent,
        label = "circleBg"
    )

    val contentColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isSelected) activeColor else inactiveColor,
        label = "contentColor"
    )

    val indicatorWidth by animateDpAsState(
        targetValue = if (isSelected) 32.dp else 0.dp,
        label = "indicator"
    )

    Column(
        modifier = Modifier.wrapContentHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .width(indicatorWidth)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(activeColor)
        )

        Spacer(modifier = Modifier.height(3.dp))

        // 3. ICON
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .height(32.dp)
                .width(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(circleBackgroundColor)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontFamily = AppFont,
            fontSize = 11.sp,
            lineHeight = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            letterSpacing = 0.sp,
            textAlign = TextAlign.Center,
            style = LocalTextStyle.current.copy(
                platformStyle = PlatformTextStyle(
                    includeFontPadding = false
                )
            )
        )
    }
}