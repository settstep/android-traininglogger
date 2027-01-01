package com.settekorn.traininglogger.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.settekorn.traininglogger.database.DatabaseProvider
import com.settekorn.traininglogger.data.ExerciseRepository
import com.settekorn.traininglogger.data.TrainingRepository
import com.settekorn.traininglogger.ui.screens.*
import com.settekorn.traininglogger.ui.screens.ExerciseScreen
import com.settekorn.traininglogger.viewmodel.ExerciseViewModel
import com.settekorn.traininglogger.viewmodel.ExerciseViewModelFactory
import com.settekorn.traininglogger.viewmodel.TrainingViewModel
import com.settekorn.traininglogger.viewmodel.TrainingViewModelFactory

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val database =
        DatabaseProvider.getDatabase(context)
    val repository =
        ExerciseRepository(
            database.exerciseDao()
        )
    val exerciseViewModel: ExerciseViewModel =
        viewModel(
            factory =
                ExerciseViewModelFactory(
                    repository
                )
        )
    val trainingViewModel: TrainingViewModel =
        viewModel(
            factory =
                TrainingViewModelFactory(
                    TrainingRepository(
                        database.trainingDao()
                    )
                )
        )

    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {

        composable("home") {

            val activeTraining by
                trainingViewModel.activeTraining.collectAsState()

            HomeScreen(
                trainingActive = activeTraining != null,
                onTrainingClick = {
                    trainingViewModel.startTraining()
                    navController.navigate("training")
                },
                onHistoryClick = {
                    navController.navigate("history")
                },
                onSettingsClick = {
                    navController.navigate("settings")
                }
            )
        }

        composable("training") {
            TrainingScreen(
                viewModel = trainingViewModel,
                exerciseViewModel = exerciseViewModel,
                onFinished = {
                    navController.navigate("history") {
                        popUpTo("home")
                    }
                },
                onDiscarded = {
                    navController.popBackStack("home", inclusive = false)
                }
            )
        }

        composable("history") {
            TrainingHistoryScreen(
                viewModel = trainingViewModel,
                onTrainingClick = { sessionId ->
                    navController.navigate("history/$sessionId")
                }
            )
        }

        composable("history/{sessionId}") { entry ->
            TrainingDetailScreen(
                viewModel = trainingViewModel,
                sessionId = entry.arguments
                    ?.getString("sessionId")
                    ?.toLongOrNull() ?: 0
            )
        }

        composable("settings") {
            SettingsScreen(
                onExercisesClick = {
                    navController.navigate("exercises")
                }
            )
        }

        composable("exercises") {
            ExerciseScreen(
                viewModel = exerciseViewModel
            )

        }
    }
}