package com.settekorn.traininglogger.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.settekorn.traininglogger.data.Exercise

@Composable
fun ExerciseScreen() {

    var showDialog by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val exercises = remember {
        mutableStateListOf<Exercise>()
    }

    var editingExercise by remember {
        mutableStateOf<Exercise?>(null)
    }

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

                                exercises.remove(exercise)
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
                                exercises.add(
                                    Exercise(
                                        name = name,
                                        description = description
                                    )
                                )
                            } else {
                                val position =
                                    exercises.indexOf(editingExercise)
                                if (position >= 0) {
                                    exercises[position] =
                                        Exercise(
                                            name = name,
                                            description = description
                                        )
                                }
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
}