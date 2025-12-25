package com.example.coach360.ui.body

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.data.body.BodyRepository
import com.example.coach360.data.body.Exercise
import com.example.coach360.ui.components.ExerciseCard
import com.example.coach360.ui.components.Poppins

class MuscleDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Get data from Intent
        val muscleId = intent.getStringExtra("MUSCLE_ID") ?: ""
        val muscleData = BodyRepository.getMuscle(muscleId)

        setContent {
            // 2. Initialize ViewModel for Favorites
            val viewModel: BodyViewModel = viewModel()

            MuscleDetailScreen(
                muscleName = muscleData?.name ?: "Unknown Muscle",
                exercises = muscleData?.exercises ?: emptyList(),
                viewModel = viewModel,
                onBack = { finish() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuscleDetailScreen(
    muscleName: String,
    exercises: List<Exercise>,
    viewModel: BodyViewModel,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = muscleName,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF8F9FB) // Light gray background
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp), // Spacing between cards
            modifier = Modifier.padding(padding)
        ) {
            items(exercises) { exercise ->

                // 3. Observer: Check if THIS specific exercise is favorited
                // collectAsState ensures the heart updates instantly when toggled
                val isFavorite by viewModel.isExerciseFavorite(exercise.name).collectAsState(initial = false)

                ExerciseCard(
                    exercise = exercise,
                    isFavorite = isFavorite,
                    onToggleFavorite = {
                        viewModel.toggleFavorite(exercise, isFavorite)
                    }
                )
            }
        }
    }
}