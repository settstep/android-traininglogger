package com.settekorn.traininglogger.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.settekorn.traininglogger.viewmodel.TrainingViewModel

@Composable
fun TrainingHistoryScreen(
    viewModel: TrainingViewModel,
    onTrainingClick: (Long) -> Unit
) {

    val trainings by viewModel.finishedTrainings.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Bisherige Trainings",
            style = MaterialTheme.typography.headlineMedium
        )

        if (trainings.isEmpty()) {

            Text("Noch keine Trainings vorhanden")

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {

                items(trainings) { training ->

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTrainingClick(training.session.id) }
                            .padding(vertical = 12.dp)
                    ) {

                        Text(
                            text = formatDateTime(training.session.startedAt),
                            style = MaterialTheme.typography.titleMedium
                        )

                        training.session.planName?.let { Text(it) }

                        Text(
                            training.setsByExercise()
                                .joinToString { it.last().exerciseName }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TrainingDetailScreen(
    viewModel: TrainingViewModel,
    sessionId: Long
) {

    val trainings by viewModel.finishedTrainings.collectAsState()

    // Kurzzeitig leer, bis die Trainings geladen sind
    val training = trainings.find { it.session.id == sessionId } ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Training",
            style = MaterialTheme.typography.headlineMedium
        )

        Column {
            training.session.planName?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Text("Gestartet: ${formatDateTime(training.session.startedAt)}")
            training.session.finishedAt?.let {
                Text("Beendet: ${formatDateTime(it)}")
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {

            items(training.setsByExercise()) { sets ->
                ExerciseSets(sets = sets)
            }
        }
    }
}
