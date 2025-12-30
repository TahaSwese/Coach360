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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.data.body.Exercise
import com.example.coach360.ui.components.ExerciseCard
import com.example.coach360.ui.components.Poppins

class FavoritesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FavoritesScreen(onBack = { finish() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(onBack: () -> Unit) {
    val viewModel: BodyViewModel = viewModel()
    val favoritesList by viewModel.allFavorites.collectAsState(initial = emptyList())

    // 1. STATE: Track which favorite is currently playing
    var currentlyPlayingExercise by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favorite Workouts", fontFamily = Poppins, fontWeight = FontWeight.Bold,) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF8F9FB)
    ) { padding ->
        if (favoritesList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No favorite workouts yet!", color = Color.Black, fontFamily = Poppins)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(padding)
            ) {
                items(favoritesList) { entity ->
                    // Convert Entity back to Exercise object
                    val exercise = Exercise(
                        name = entity.name,
                        description = entity.description,
                        imageRes = entity.imageRes
                    )

                    // 2. CHECK: Is this specific favorite playing?
                    val isPlaying = (currentlyPlayingExercise == exercise.name)

                    ExerciseCard(
                        exercise = exercise,
                        isFavorite = true, // It is always true in this list
                        isPlaying = isPlaying, // Pass the dynamic state
                        onToggleFavorite = {
                            viewModel.toggleFavorite(exercise, true)
                        },
                        onPlayToggle = {
                            // 3. LOGIC: Play this one, stop others
                            currentlyPlayingExercise = if (isPlaying) {
                                null
                            } else {
                                exercise.name
                            }
                        }
                    )
                }
            }
        }
    }
}