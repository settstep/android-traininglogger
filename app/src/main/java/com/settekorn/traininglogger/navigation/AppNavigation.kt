package com.settekorn.traininglogger.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.settekorn.traininglogger.database.DatabaseProvider
import com.settekorn.traininglogger.data.ExerciseRepository
import com.settekorn.traininglogger.ui.screens.*
import com.settekorn.traininglogger.ui.screens.ExerciseScreen
import com.settekorn.traininglogger.viewmodel.ExerciseViewModel
import com.settekorn.traininglogger.viewmodel.ExerciseViewModelFactory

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

    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {

        composable("home") {

            HomeScreen(
                onTrainingClick = {
                },
                onSettingsClick = {
                    navController.navigate("settings")
                }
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