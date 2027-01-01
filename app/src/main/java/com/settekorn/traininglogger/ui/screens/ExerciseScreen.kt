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
    // Fehlermeldung bei ungültigen Übungsnamen
    var nameError by remember { mutableStateOf<String?>(null) }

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
                nameError = null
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
                                nameError = null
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
                Text(
                    if (editingExercise == null) "Neue Übung" else "Übung bearbeiten"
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
                        label = {
                            Text("Name")
                        },
                        isError = nameError != null,
                        supportingText = {
                            nameError?.let {
                                Text(it)
                            }
                        },
                        singleLine = true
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
                        // Führende und nachfolgende Leerzeichen entfernen
                        val trimmedName = name.trim()
                        // Prüfen, ob bereits eine andere Übung
                        // mit diesem Namen existiert
                        val duplicateExists = exercises.any { exercise ->
                            exercise.name.equals(
                                trimmedName,
                                ignoreCase = true
                            ) && exercise.id != editingExercise?.id
                        }
                        when {
                            // Leere Namen verhindern
                            trimmedName.isBlank() -> {
                                nameError = "Bitte einen Namen eingeben."
                            }
                            // Doppelte Namen verhindern
                            duplicateExists -> {
                                nameError =
                                    "Eine Übung mit diesem Namen existiert bereits."
                            }
                            // Name ist gültig
                            else -> {
                                if (editingExercise == null) {
                                    // Neue Übung anlegen
                                    viewModel.addExercise(
                                        trimmedName,
                                        description
                                    )
                                } else {
                                    // Vorhandene Übung aktualisieren
                                    viewModel.updateExercise(
                                        editingExercise!!,
                                        trimmedName,
                                        description
                                    )
                                }
                                showDialog = false
                                nameError = null
                            }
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