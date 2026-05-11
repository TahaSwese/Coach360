package com.example.coach360.ui.intro

import android.content.Intent
import android.os.Bundle
import com.example.coach360.base.BaseActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.airbnb.lottie.compose.*
import com.example.coach360.R
import com.example.coach360.ui.dashboard.MainActivity
import com.example.coach360.ui.welcome.WelcomeOne
import com.example.coach360.utils.app.UserStore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first

class Intro : BaseActivity() {

    private lateinit var userStore: UserStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        userStore = UserStore(this)

        setContent {
            // State to hold our next destination once loaded
            var nextDestination by remember { mutableStateOf<Class<*>?>(null) }

            // OPTIMIZATION: Fetch data IMMEDIATELY in the background
            // We do NOT wait for the animation to finish to start this work.
            LaunchedEffect(Unit) {
                val userData = userStore.userFlow.first()
                val hasSeenWelcome = userStore.hasSeenWelcomeFlow.first()
                val currentUser = FirebaseAuth.getInstance().currentUser

                nextDestination = when {
                    currentUser != null && userData.isSetupCompleted -> MainActivity::class.java
                    hasSeenWelcome -> com.example.coach360.ui.auth.AuthActivity::class.java
                    else -> WelcomeOne::class.java
                }
            }

            IntroScreen(
                nextDestination = nextDestination,
                onNavigate = { destinationClass ->
                    startActivity(Intent(this@Intro, destinationClass))
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
                    finish()
                }
            )
        }
    }
}

@Composable
fun IntroScreen(nextDestination: Class<*>?, onNavigate: (Class<*>) -> Unit) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.intro_animation))

    // OPTIMIZATION: Reduced speed slightly. 3.6f is too heavy for cold starts.
    // 2.0f to 2.5f usually ensures buttery smooth 60fps on launch.
    val progress by animateLottieCompositionAsState(
        composition,
        isPlaying = true,
        speed = 2.5f,
        iterations = 1
    )

    // OPTIMIZATION: Only navigate when BOTH the animation is done AND data is ready
    LaunchedEffect(progress, nextDestination) {
        if (progress >= 1f && nextDestination != null) {
            onNavigate(nextDestination)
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