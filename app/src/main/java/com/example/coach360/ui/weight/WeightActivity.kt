package com.example.coach360.ui.weight

import android.os.Bundle
import android.widget.Toast
import com.example.coach360.base.BaseActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.database.AppDatabase
import com.example.coach360.utils.app.DayCycleManager
import com.example.coach360.utils.app.UserStore
import kotlinx.coroutines.delay
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import java.util.concurrent.TimeUnit
import com.example.coach360.R
import com.example.coach360.language.AppTextLayout
import com.example.coach360.ui.components.WeightScreenContent

class WeightActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this) {
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        // 1. Dependencies
        val db = AppDatabase.getDatabase(this)
        val userStore = UserStore(this)
        val factory = WeightViewModelFactory(userStore, db.dailyLogDao())

        setContent {
            AppTextLayout {
                val viewModel: ViewModel = viewModel(factory = factory)
                val weightViewModel = viewModel as WeightViewModel

                val userState by weightViewModel.userState.collectAsState()
                val context = LocalContext.current

                // 2. Effects State
                var showCelebrationDialog by remember { mutableStateOf(false) }
                var confettiState by remember { mutableStateOf<List<Party>>(emptyList()) }

                // 3. Event Listener
                LaunchedEffect(true) {
                    weightViewModel.uiEvent.collect { event ->
                        when (event) {
                            is WeightUiEvent.ShowToast -> {
                                Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                            }

                            is WeightUiEvent.ShowCelebration -> {
                                showCelebrationDialog = true
                                confettiState = partyExplosion()
                            }
                        }
                    }
                }

                // 4. Auto-Clean Confetti
                LaunchedEffect(confettiState) {
                    if (confettiState.isNotEmpty()) {
                        delay(5000)
                        confettiState = emptyList()
                    }
                }
                WeightScreenContent(
                    userState = userState,
                    confettiParties = confettiState,
                    showDialog = showCelebrationDialog,
                    onDismissDialog = { showCelebrationDialog = false },
                    onBack = { onBackPressedDispatcher.onBackPressed() },
                    onSetGoal = { weightViewModel.setGoalWeight(it) },
                    onWeighIn = { weightViewModel.updateCurrentWeight(it) },
                    onEndDay = {
                        DayCycleManager.manualEndDay(
                            context,
                            userStore,
                            db.dailyLogDao()
                        )
                    }
                )
            }
        }
    }
}

fun partyExplosion() : List<Party> {
    return listOf(
        Party(
            speed = 10f,
            maxSpeed = 30f,
            damping = 0.9f,
            spread = 360,
            colors = listOf(0xfce18a, 0xff726d, 0xf4306d, 0xb48def),
            position = Position.Relative(0.5, 0.3),
            emitter = Emitter(duration = 100, TimeUnit.MILLISECONDS).max(100)
        )
    )
}