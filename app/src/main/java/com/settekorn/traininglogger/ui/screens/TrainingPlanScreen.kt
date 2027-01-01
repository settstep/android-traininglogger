package com.settekorn.traininglogger.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.settekorn.traininglogger.data.Exercise
import com.settekorn.traininglogger.data.TrainingPlan
import com.settekorn.traininglogger.data.TrainingPlanWithExercises
import com.settekorn.traininglogger.viewmodel.TrainingPlanViewModel

@Composable
fun TrainingPlanScreen(
    viewModel: TrainingPlanViewModel
) {

    val plans by viewModel.plans.collectAsState()
    val exercises by viewModel.exercises.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    // null bedeutet: neuer Plan
    var editingPlan by remember { mutableStateOf<TrainingPlanWithExercises?>(null) }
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
            onClick = {
                editingPlan = null
                showDialog = true
            },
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
                                item.exerciseIds
                                    .mapNotNull { exerciseNames[it] }
                                    .forEachIndexed { index, name ->
                                        Text("${index + 1}. $name")
                                    }
                            }
                        }

                        IconButton(
                            onClick = {
                                editingPlan = item
                                showDialog = true
                            }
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

    if (showDialog) {
        TrainingPlanDialog(
            editing = editingPlan,
            exercises = exercises,
            otherPlanNames = plans
                .filter { it.plan.id != editingPlan?.plan?.id }
                .map { it.plan.name },
            onSave = { plan, exerciseIds ->
                viewModel.savePlan(plan, exerciseIds)
                showDialog = false
            },
            onDismiss = { showDialog = false }
        )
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

@Composable
private fun TrainingPlanDialog(
    editing: TrainingPlanWithExercises?,
    exercises: List<Exercise>,
    otherPlanNames: List<String>,
    onSave: (TrainingPlan, List<Long>) -> Unit,
    onDismiss: () -> Unit
) {

    var name by remember { mutableStateOf(editing?.plan?.name ?: "") }
    var nameError by remember { mutableStateOf<String?>(null) }
    // Reihenfolge des Antippens = Reihenfolge im Plan
    var selectedIds by remember { mutableStateOf(editing?.exerciseIds ?: emptyList()) }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(
                if (editing == null) "Neuer Trainingsplan"
                else "Trainingsplan bearbeiten"
            )
        },

        text = {

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = null
                    },
                    label = { Text("Name") },
                    isError = nameError != null,
                    supportingText = {
                        nameError?.let { Text(it) }
                    },
                    singleLine = true
                )

                if (exercises.isEmpty()) {
                    Text("Lege zuerst Übungen an, um sie hier auszuwählen.")
                } else {
                    Text("Übungen in gewünschter Reihenfolge antippen:")

                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp)
                    ) {
                        items(
                            exercises.sortedBy { it.name.lowercase() },
                            key = { it.id }
                        ) { exercise ->

                            val position = selectedIds.indexOf(exercise.id)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .toggleable(
                                        value = position >= 0,
                                        role = Role.Checkbox,
                                        onValueChange = { checked ->
                                            selectedIds =
                                                if (checked) selectedIds + exercise.id
                                                else selectedIds - exercise.id
                                        }
                                    )
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = position >= 0,
                                    onCheckedChange = null
                                )
                                Text(
                                    if (position >= 0) "${position + 1}. ${exercise.name}"
                                    else exercise.name
                                )
                            }
                        }
                    }
                }
            }
        },

        confirmButton = {
            TextButton(
                onClick = {
                    val trimmedName = name.trim()
                    when {
                        trimmedName.isBlank() ->
                            nameError = "Bitte einen Namen eingeben."

                        otherPlanNames.any { it.equals(trimmedName, ignoreCase = true) } ->
                            nameError = "Ein Trainingsplan mit diesem Namen existiert bereits."

                        else -> {
                            // Inzwischen gelöschte Übungen nicht mitspeichern
                            val existingIds = exercises.map { it.id }.toSet()
                            onSave(
                                TrainingPlan(
                                    id = editing?.plan?.id ?: 0,
                                    name = trimmedName
                                ),
                                selectedIds.filter { it in existingIds }
                            )
                        }
                    }
                }
            ) {
                Text("Speichern")
            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Abbrechen")
            }
        }
    )
}
