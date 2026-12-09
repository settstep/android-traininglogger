package com.settekorn.traininglogger.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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

    var editIndex by remember {
        mutableStateOf<Int?>(null)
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
                editIndex = null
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

            LazyColumn {

                items(exercises.withIndex().toList()) { indexedExercise  ->

                    val index = indexedExercise.index
                    val exercise = indexedExercise.value

                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(exercise.description)

                    Button(
                        onClick = {

                            editIndex = index

                            name = exercise.name
                            description = exercise.description

                            showDialog = true
                        }
                    ) {
                        Text("Bearbeiten")
                    }

                    Button(
                        onClick = {
                            exercises.removeAt(index)
                        }
                    ) {
                        Text("Löschen")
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

                            if (editIndex == null) {
                                exercises.add(
                                    Exercise(
                                        name = name,
                                        description = description
                                    )
                                )
                            } else {
                                exercises[editIndex!!] =
                                    Exercise(
                                        name = name,
                                        description = description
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
}