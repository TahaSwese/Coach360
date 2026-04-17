package com.example.coach360.ui.intro

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.lifecycleScope
import com.airbnb.lottie.compose.*
import com.example.coach360.R
import com.example.coach360.ui.dashboard.MainActivity
import com.example.coach360.ui.welcome.WelcomeOne
import com.example.coach360.utils.UserStore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class Intro : ComponentActivity() {

    private lateinit var userStore: UserStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        userStore = UserStore(this)

        setContent {
            IntroScreen(onAnimationFinished = {
                lifecycleScope.launch {
                    val userData = userStore.userFlow.first()
                    val hasSeenWelcome = userStore.hasSeenWelcomeFlow.first()
                    val currentUser = FirebaseAuth.getInstance().currentUser

                    if (currentUser != null && userData.isSetupCompleted) {
                        startActivity(Intent(this@Intro, MainActivity::class.java))
                    } else if (hasSeenWelcome) {
                        // If they've seen the welcome screen but aren't logged in, go straight to Auth
                        startActivity(Intent(this@Intro, com.example.coach360.ui.auth.AuthActivity::class.java))
                    } else {
                        startActivity(Intent(this@Intro, WelcomeOne::class.java))
                    }
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    finish()
                }
            })
        }
    }
}

@Composable
fun IntroScreen(onAnimationFinished: () -> Unit) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.intro_animation))
    val progress by animateLottieCompositionAsState(
        composition,
        isPlaying = true,
        speed = 3.6f,
        iterations = 1
    )

    LaunchedEffect(progress) {
        if (progress >= 1f) {
            onAnimationFinished()
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}