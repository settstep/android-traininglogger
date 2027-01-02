package com.settekorn.traininglogger.navigation

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.settekorn.traininglogger.database.AppDatabase
import com.settekorn.traininglogger.database.DatabaseProvider
import com.settekorn.traininglogger.data.DataExporter
import com.settekorn.traininglogger.data.ExerciseRepository
import com.settekorn.traininglogger.data.TrainingRepository
import com.settekorn.traininglogger.data.TrainingPlanRepository
import com.settekorn.traininglogger.ui.screens.*
import com.settekorn.traininglogger.ui.screens.ExerciseScreen
import com.settekorn.traininglogger.viewmodel.ExerciseViewModel
import com.settekorn.traininglogger.viewmodel.ExerciseViewModelFactory
import com.settekorn.traininglogger.viewmodel.TrainingViewModel
import com.settekorn.traininglogger.viewmodel.TrainingViewModelFactory
import com.settekorn.traininglogger.viewmodel.ExportViewModel
import com.settekorn.traininglogger.viewmodel.ExportViewModelFactory
import com.settekorn.traininglogger.viewmodel.PlanEditorViewModel
import com.settekorn.traininglogger.viewmodel.PlanEditorViewModelFactory
import com.settekorn.traininglogger.viewmodel.TrainingPlanViewModel
import com.settekorn.traininglogger.viewmodel.TrainingPlanViewModelFactory
import java.time.LocalDate

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    // In Tests austauschbar
    database: AppDatabase =
        DatabaseProvider.getDatabase(LocalContext.current)
) {
    val navController = rememberNavController()
    val context = LocalContext.current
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
    val planViewModel: TrainingPlanViewModel =
        viewModel(
            factory =
                TrainingPlanViewModelFactory(
                    TrainingPlanRepository(
                        database.trainingPlanDao()
                    ),
                    repository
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
                    navController.navigate(
                        if (activeTraining != null) "training"
                        else "start-plan"
                    )
                },
                onHistoryClick = {
                    navController.navigate("history")
                },
                onSettingsClick = {
                    navController.navigate("settings")
                }
            )
        }

        composable("start-plan") {
            TrainingPlanPickerScreen(
                viewModel = planViewModel,
                onPlanClick = { plan ->
                    trainingViewModel.startTraining(plan)
                    // Zurück führt vom Training direkt zur Startseite
                    navController.navigate("training") {
                        popUpTo("home")
                    }
                },
                // Zurück führt wieder zur Auswahl, dann mit dem neuen Plan
                onManagePlansClick = {
                    navController.navigate("plans")
                }
            )
        }

        composable("training") {
            TrainingScreen(
                viewModel = trainingViewModel,
                exerciseViewModel = exerciseViewModel,
                planViewModel = planViewModel,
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
            val exportViewModel: ExportViewModel =
                viewModel(
                    factory =
                        ExportViewModelFactory(
                            DataExporter(database),
                            context.applicationContext.contentResolver
                        )
                )
            val exportMessage by exportViewModel.message.collectAsState()

            LaunchedEffect(exportMessage) {
                exportMessage?.let {
                    Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                    exportViewModel.messageShown()
                }
            }

            // Der Nutzer wählt Speicherort und Dateinamen selbst
            val exportLauncher =
                rememberLauncherForActivityResult(
                    ActivityResultContracts.CreateDocument("application/json")
                ) { uri ->
                    // null bedeutet: Auswahl abgebrochen
                    uri?.let { exportViewModel.export(it) }
                }

            SettingsScreen(
                onExercisesClick = {
                    navController.navigate("exercises")
                },
                onPlansClick = {
                    navController.navigate("plans")
                },
                onExportClick = {
                    try {
                        exportLauncher.launch(
                            "traininglogger-export-${LocalDate.now()}.json"
                        )
                    } catch (_: ActivityNotFoundException) {
                        exportViewModel.showNoFilePicker()
                    }
                }
            )
        }

        composable("exercises") {
            ExerciseScreen(
                viewModel = exerciseViewModel
            )

        }

        composable("plans") {
            TrainingPlanScreen(
                viewModel = planViewModel,
                // 0 means: new plan
                onNewPlanClick = {
                    navController.navigate("plans/0")
                },
                onEditPlanClick = { plan ->
                    navController.navigate("plans/${plan.id}")
                }
            )
        }

        composable("plans/{planId}") { entry ->
            // Belongs to this visit of the page and survives rotating the phone
            val editorViewModel: PlanEditorViewModel =
                viewModel(
                    factory =
                        PlanEditorViewModelFactory(
                            planId = entry.arguments
                                ?.getString("planId")
                                ?.toLongOrNull() ?: 0,
                            repository = TrainingPlanRepository(
                                database.trainingPlanDao()
                            ),
                            exerciseRepository = repository
                        )
                )

            PlanEditorScreen(
                viewModel = editorViewModel,
                onClose = {
                    navController.popBackStack("plans", inclusive = false)
                }
            )
        }
    }
}