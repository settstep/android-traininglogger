package com.settekorn.traininglogger.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.settekorn.traininglogger.data.Exercise
import com.settekorn.traininglogger.viewmodel.ExerciseViewModel

@Composable
fun ExerciseScreen(
    viewModel: ExerciseViewModel
) {

    var showDialog by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    var editingExercise by remember {
        mutableStateOf<Exercise?>(null)
    }

    val exercises by viewModel.exercises.collectAsState()
    var exerciseToDelete by remember { mutableStateOf<Exercise?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Übungen",
            style = MaterialTheme.typography.headlineMedium
        )

        Button(
            onClick = {
                editingExercise = null
                name = ""
                description = ""
                showDialog = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Neue Übung")
        }

        if (exercises.isEmpty()) {

            Text("Noch keine Übungen vorhanden")

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {

                itemsIndexed(
                    exercises.sortedBy { it.name.lowercase() }
                ) { _, exercise ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = exercise.name,
                                style = MaterialTheme.typography.titleMedium
                            )

                            if (exercise.description.isNotBlank()) {
                                Text(exercise.description)
                            }
                        }

                        IconButton(
                            onClick = {

                                editingExercise = exercise

                                name = exercise.name
                                description = exercise.description

                                showDialog = true
                            }
                        ) {

                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Bearbeiten"
                            )
                        }

                        IconButton(
                            onClick = {
                                exerciseToDelete = exercise
                            }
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

        AlertDialog(
            onDismissRequest = {
                showDialog = false
            },

            title = {
                Text("Neue Übung")
            },

            text = {

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") }
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Beschreibung") }
                    )
                }
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank()) {
                            if (editingExercise == null) {
                                viewModel.addExercise(
                                    name,
                                    description
                                )
                            } else {
                                viewModel.updateExercise(
                                    editingExercise!!,
                                    name,
                                    description
                                )
                            }
                            showDialog = false
                        }
                    }
                ) {
                    Text("Speichern")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showDialog = false
                    }
                ) {
                    Text("Abbrechen")
                }
            }
        )
    }

    if (exerciseToDelete != null) {
        AlertDialog(
            onDismissRequest = { exerciseToDelete = null },
            title = { Text("Übung löschen") },
            text = { Text("Soll die Übung '${exerciseToDelete!!.name}' wirklich gelöscht werden?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteExercise(exerciseToDelete!!)
                        exerciseToDelete = null
                    }
                ) {
                    Text("Löschen")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        exerciseToDelete = null
                    }
                ) {
                    Text("Abbrechen")
                }
            }
        )
    }
}