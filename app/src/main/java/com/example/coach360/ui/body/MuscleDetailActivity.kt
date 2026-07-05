package com.example.coach360.ui.body

import android.os.Bundle
import com.example.coach360.base.BaseActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coach360.data.body.BodyRepository
import com.example.coach360.data.body.Exercise
import com.example.coach360.theme.ThemeColors
import com.example.coach360.language.appstrings
import com.example.coach360.ui.components.AppFont
import com.example.coach360.ui.components.ExerciseCard
import com.example.coach360.ui.components.PaginationBar
import com.example.coach360.ui.components.V0Surface
import com.example.coach360.ui.components.V0TextDark


class MuscleDetailActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val muscleId = intent.getStringExtra("MUSCLE_ID") ?: ""
        val muscleData = BodyRepository.getMuscle(muscleId)

        setContent {
                val viewModel: BodyViewModel = viewModel()
                MuscleDetailScreen(
                    muscleName = if (muscleId.isNotEmpty()) appstrings.getMuscleDisplayName(muscleId) else appstrings.bodyUnknownMuscle,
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
    //CONSTANT
    val pagesize = 5

    var currentPage by remember { mutableIntStateOf(0) }

    //LOGIC: Split the exercises into chunks of 5
    val exerciseChunks = remember(exercises) {
        if (exercises.isEmpty()) emptyList() else exercises.chunked(pagesize)
    }
    val currentExercises = if (exerciseChunks.isNotEmpty()) {
        exerciseChunks.getOrElse(currentPage) { emptyList() }
    } else {
        emptyList()
    }
    var currentlyPlayingExercise by remember { mutableStateOf<String?>(null) }

    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    // Effect: When page changes, scroll back to top
    LaunchedEffect(currentPage) {
        listState.scrollToItem(0)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(muscleName, fontFamily = AppFont, fontWeight = FontWeight.Bold, color = V0TextDark)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = V0TextDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = V0Surface)
            )
        },
        containerColor = ThemeColors.Background
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {

            // THE LIST OF EXERCISES
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.weight(1f) // Takes up all available space
            ) {
                items(currentExercises) { exercise ->
                    val isFavorite by viewModel.isExerciseFavorite(exercise.name).collectAsState(initial = false)
                    val isPlaying = (currentlyPlayingExercise == exercise.name)

                    ExerciseCard(
                        exercise = exercise,
                        isFavorite = isFavorite,
                        isPlaying = isPlaying,
                        onToggleFavorite = { viewModel.toggleFavorite(exercise, isFavorite) },
                        onPlayToggle = {
                            currentlyPlayingExercise = if (isPlaying) null else exercise.name
                        }
                    )
                }
            }

            // 4. PAGINATION CONTROLS (Only show if we have more than 1 page)
            if (exerciseChunks.size > 1) {
                PaginationBar(
                    currentPage = currentPage,
                    totalPages = exerciseChunks.size,
                    onNext = {
                        if (currentPage < exerciseChunks.size - 1) currentPage++
                    },
                    onPrevious = {
                        if (currentPage > 0) currentPage--
                    }
                )
            }
        }
    }
}