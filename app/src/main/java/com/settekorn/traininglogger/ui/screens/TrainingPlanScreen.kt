package com.settekorn.traininglogger.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.settekorn.traininglogger.data.TrainingPlan
import com.settekorn.traininglogger.viewmodel.TrainingPlanViewModel

@Composable
fun TrainingPlanScreen(
    viewModel: TrainingPlanViewModel,
    onNewPlanClick: () -> Unit,
    onEditPlanClick: (TrainingPlan) -> Unit
) {

    val plans by viewModel.plans.collectAsState()
    val exercises by viewModel.exercises.collectAsState()

    var planToDelete by remember { mutableStateOf<TrainingPlan?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Trainingspläne",
            style = MaterialTheme.typography.headlineMedium
        )

        Button(
            onClick = onNewPlanClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Neuer Trainingsplan")
        }

        if (plans.isEmpty()) {

            Text("Noch keine Trainingspläne vorhanden")

        } else {

            val exerciseNames = exercises.associate { it.id to it.name }

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {

                items(plans, key = { it.plan.id }) { item ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = item.plan.name,
                                style = MaterialTheme.typography.titleMedium
                            )

                            if (item.entries.isEmpty()) {
                                Text("Keine Übungen")
                            } else {
                                item.sortedEntries
                                    .forEachIndexed { index, entry ->
                                        // Briefly empty until the exercises are loaded
                                        Text("${index + 1}. ${exerciseNames[entry.exerciseId].orEmpty()}")
                                        Text(
                                            text = formatPlanEntry(entry),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                            }
                        }

                        IconButton(
                            onClick = { onEditPlanClick(item.plan) }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Bearbeiten"
                            )
                        }

                        IconButton(
                            onClick = { planToDelete = item.plan }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Löschen"
                            )
                        }
                    }
                }
            }
        }
    }

    planToDelete?.let { plan ->
        AlertDialog(
            onDismissRequest = { planToDelete = null },
            title = { Text("Trainingsplan löschen") },
            text = {
                Text(
                    "Soll der Trainingsplan '${plan.name}' wirklich gelöscht werden? " +
                        "Die Übungen bleiben erhalten."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deletePlan(plan)
                        planToDelete = null
                    }
                ) {
                    Text("Löschen")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { planToDelete = null }
                ) {
                    Text("Abbrechen")
                }
            }
        )
    }
}
