package com.example.coach360.ui.welcome

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import com.example.coach360.base.BaseActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.coach360.R
import com.example.coach360.language.AppTextLayout
import com.example.coach360.language.appstrings
import com.example.coach360.language.LanguageManager
import com.example.coach360.theme.ThemeColors
import com.example.coach360.ui.auth.AuthActivity
import com.example.coach360.ui.components.*
import com.example.coach360.utils.app.UserStore
import kotlinx.coroutines.launch
import kotlin.jvm.java

class WelcomeOne : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTextLayout {
                WelcomeOneContent()
            }
        }

        onBackPressedDispatcher.addCallback(this) {
            showLeaveConfirmationDialog()
        }
    }

    @Composable
    fun WelcomeOneContent() {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(V0Background)
                .padding(top = 60.dp, bottom = 24.dp, start = 24.dp, end = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Logo Image
            Image(
                painter = painterResource(id = R.drawable.coach360),
                contentDescription = "Welcome Logo",
                modifier = Modifier
                    .size(250.dp)
                    .padding(bottom = 2.dp),
                contentScale = ContentScale.Fit
            )

            Text(
                text = appstrings.welcomeOneTitle,
                fontFamily = AppFont,
                fontWeight = FontWeight.Bold,
                fontSize = 35.sp,
                color = Color(0xFF0091EA),
                textAlign = TextAlign.Center,
                lineHeight = 45.sp,
                letterSpacing = 0.08.em,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = ThemeColors.TextPrimary)) {
                        append(appstrings.welcomeOneTrackYour)
                    }
                    withStyle(style = SpanStyle(color = Color(0xFFFFA500))) {
                        append(appstrings.welcomeOneNutrition)
                    }
                    withStyle(style = SpanStyle(color = ThemeColors.TextPrimary)) {
                        append(appstrings.welcomeOneTransformYour)
                    }
                    withStyle(style = SpanStyle(color = Color(0xFF00AA00))) {
                        append(appstrings.welcomeOneHealth)
                    }
                    withStyle(style = SpanStyle(color = ThemeColors.TextPrimary)) {
                        append(".")
                    }
                },

                fontFamily = AppFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
                letterSpacing = 0.14.em,
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = appstrings.welcomeOneStayHealthy,
                fontFamily = AppFont,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = V0TextGray,
                textAlign = TextAlign.Center,
                letterSpacing = 0.12.em,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.weight(1f))

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Proceed Button
            PrimaryButton(
                text = appstrings.welcomeOneGetStarted,
                onClick = {
                    lifecycleScope.launch { UserStore(this@WelcomeOne).setHasSeenWelcome(true) }
                    val intent = Intent(this@WelcomeOne, AuthActivity::class.java)
                    startActivity(intent)
                    @Suppress("DEPRECATION")
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    finish()
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 6. Leave Button
            SecondaryButton(
                text = appstrings.welcomeOneLeave,
                onClick = { showLeaveConfirmationDialog() }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    private fun showLeaveConfirmationDialog() {
        val isAr = LanguageManager.isArabic
        AlertDialog.Builder(this)
            .setMessage(if (isAr) "هل أنت متأكد أنك تريد المغادرة؟" else "Are you sure you want to leave?")
            .setPositiveButton(if (isAr) "نعم" else "Yes") { _, _ -> finishAffinity() }
            .setNegativeButton(if (isAr) "لا" else "No", null)
            .show()
    }
}
