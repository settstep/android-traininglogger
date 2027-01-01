package com.settekorn.traininglogger.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.settekorn.traininglogger.data.Exercise
import com.settekorn.traininglogger.data.TrainingSet
import com.settekorn.traininglogger.viewmodel.ExerciseViewModel
import com.settekorn.traininglogger.viewmodel.TrainingPlanViewModel
import com.settekorn.traininglogger.viewmodel.TrainingViewModel

@Composable
fun TrainingScreen(
    viewModel: TrainingViewModel,
    exerciseViewModel: ExerciseViewModel,
    planViewModel: TrainingPlanViewModel,
    onFinished: () -> Unit,
    onDiscarded: () -> Unit
) {

    val activeTraining by viewModel.activeTraining.collectAsState()
    val exercises by exerciseViewModel.exercises.collectAsState()

    val plans by planViewModel.plans.collectAsState()

    var showExercisePicker by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    // Übung, für die gerade ein Satz eingegeben wird
    var exerciseForSet by remember { mutableStateOf<Exercise?>(null) }

    // Kurzzeitig leer, bis das Training aus der Datenbank geladen ist
    val training = activeTraining ?: return

    // Übungen des Plans in ihrer Reihenfolge, auch ohne Sätze
    val plannedExercises = plans
        .find { it.plan.id == training.session.planId }
        ?.exerciseIds.orEmpty()
        .mapNotNull { id -> exercises.find { it.id == id } }
    val plannedIds = plannedExercises.map { it.id }

    // Zusätzlich gewählte Übungen stehen hinter denen des Plans
    val otherSets = training.setsByExercise()
        .filter { it.last().exerciseId !in plannedIds }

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

        training.session.planName?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.titleLarge
            )
        }

        Text("Gestartet: ${formatDateTime(training.session.startedAt)}")

        Button(
            onClick = { showExercisePicker = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Übung auswählen")
        }

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {

            items(plannedExercises) { exercise ->

                val sets = training.sets
                    .filter { it.exerciseId == exercise.id }
                    .sortedBy { it.id }

                if (sets.isEmpty()) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                } else {
                    ExerciseSets(
                        sets = sets,
                        onDeleteSet = viewModel::deleteSet
                    )
                }

                TextButton(
                    onClick = { exerciseForSet = exercise }
                ) {
                    Text("+ Satz")
                }
            }

            if (plannedExercises.isEmpty() && otherSets.isEmpty()) {
                item {
                    Text("Noch keine Sätze eingetragen")
                }
            }

            items(otherSets) { sets ->

                val exercise = exercises.find {
                    it.id == sets.last().exerciseId
                }

                ExerciseSets(
                    sets = sets,
                    onDeleteSet = viewModel::deleteSet
                )

                // Gelöschte Übungen können nicht fortgesetzt werden
                if (exercise != null) {
                    TextButton(
                        onClick = { exerciseForSet = exercise }
                    ) {
                        Text("+ Satz")
                    }
                }
            }
        }

        Button(
            onClick = {
                viewModel.finishTraining(training.session)
                onFinished()
            },
            enabled = training.sets.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Training speichern")
        }

        TextButton(
            onClick = { showDiscardDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Training verwerfen")
        }
    }

    if (showExercisePicker) {
        ExercisePickerDialog(
            exercises = exercises,
            onSelect = {
                showExercisePicker = false
                exerciseForSet = it
            },
            onDismiss = { showExercisePicker = false }
        )
    }

    exerciseForSet?.let { exercise ->
        SetDialog(
            sessionId = training.session.id,
            exercise = exercise,
            previousSet = training.sets
                .filter { it.exerciseId == exercise.id }
                .maxByOrNull { it.id },
            onSave = { set ->
                viewModel.addSet(set)
                exerciseForSet = null
            },
            onDismiss = { exerciseForSet = null }
        )
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Training verwerfen") },
            text = { Text("Soll das Training mit allen Sätzen wirklich verworfen werden?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        viewModel.discardTraining(training.session)
                        onDiscarded()
                    }
                ) {
                    Text("Verwerfen")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDiscardDialog = false }
                ) {
                    Text("Abbrechen")
                }
            }
        )
    }
}

// Übungsname mit nummerierten Sätzen, ohne onDeleteSet nur zur Ansicht
@Composable
fun ExerciseSets(
    sets: List<TrainingSet>,
    onDeleteSet: ((TrainingSet) -> Unit)? = null
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {

        Text(
            text = sets.last().exerciseName,
            style = MaterialTheme.typography.titleMedium
        )

        sets.forEachIndexed { index, set ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text("Satz ${index + 1}: ${formatSet(set)}")

                    set.notes?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                if (onDeleteSet != null) {
                    IconButton(
                        onClick = { onDeleteSet(set) }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Satz löschen"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExercisePickerDialog(
    exercises: List<Exercise>,
    onSelect: (Exercise) -> Unit,
    onDismiss: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Übung auswählen") },
        text = {

            if (exercises.isEmpty()) {

                Text(
                    "Noch keine Übungen vorhanden. " +
                        "Übungen können in den Einstellungen angelegt werden."
                )

            } else {

                LazyColumn {

                    items(
                        exercises.sortedBy { it.name.lowercase() }
                    ) { exercise ->

                        Text(
                            text = exercise.name,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(exercise) }
                                .padding(vertical = 12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Abbrechen")
            }
        }
    )
}

@Composable
private fun SetDialog(
    sessionId: Long,
    exercise: Exercise,
    previousSet: TrainingSet?,
    onSave: (TrainingSet) -> Unit,
    onDismiss: () -> Unit
) {

    // Werte des letzten Satzes als Vorschlag übernehmen, Notizen nicht
    var repetitions by remember {
        mutableStateOf(previousSet?.repetitions?.toString() ?: "")
    }
    var weight by remember {
        mutableStateOf(previousSet?.weight?.let { formatWeight(it) } ?: "")
    }
    var minutes by remember {
        mutableStateOf(
            previousSet?.durationSeconds
                ?.let { it / 60 }
                ?.takeIf { it > 0 }
                ?.toString() ?: ""
        )
    }
    var seconds by remember {
        mutableStateOf(
            previousSet?.durationSeconds
                ?.let { it % 60 }
                ?.takeIf { it > 0 }
                ?.toString() ?: ""
        )
    }
    var distance by remember {
        mutableStateOf(previousSet?.distanceMeters?.toString() ?: "")
    }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(exercise.name) },
        text = {

            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                // Oben, damit die Meldung auch bei offener Tastatur sichtbar ist
                error?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                NumberField(
                    label = "Wiederholungen",
                    value = repetitions,
                    onValueChange = {
                        repetitions = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                NumberField(
                    label = "Gewicht in kg",
                    value = weight,
                    onValueChange = {
                        weight = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardType = KeyboardType.Decimal
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    NumberField(
                        label = "Minuten",
                        value = minutes,
                        onValueChange = {
                            minutes = it
                            error = null
                        },
                        modifier = Modifier.weight(1f)
                    )

                    NumberField(
                        label = "Sekunden",
                        value = seconds,
                        onValueChange = {
                            seconds = it
                            error = null
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                NumberField(
                    label = "Distanz in m",
                    value = distance,
                    onValueChange = {
                        distance = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notizen") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsedRepetitions = parseNumber(repetitions, 1..999)
                    val parsedWeight = parseWeight(weight)
                    val parsedMinutes = parseNumber(minutes, 0..999)
                    val parsedSeconds = parseNumber(seconds, 0..999)
                    val parsedDistance = parseNumber(distance, 1..999_999)
                    val duration = (parsedMinutes ?: 0) * 60 + (parsedSeconds ?: 0)

                    // Leere Felder sind erlaubt, ungültige Eingaben nicht
                    error = when {
                        repetitions.isNotBlank() && parsedRepetitions == null ->
                            "Bitte gültige Wiederholungen eingeben."

                        weight.isNotBlank() && parsedWeight == null ->
                            "Bitte ein gültiges Gewicht eingeben."

                        minutes.isNotBlank() && parsedMinutes == null ||
                            seconds.isNotBlank() && parsedSeconds == null ->
                            "Bitte eine gültige Zeit eingeben."

                        distance.isNotBlank() && parsedDistance == null ->
                            "Bitte eine gültige Distanz in ganzen Metern eingeben."

                        parsedRepetitions == null && duration == 0 && parsedDistance == null ->
                            "Bitte Wiederholungen, Zeit oder Distanz eingeben."

                        else -> null
                    }

                    if (error == null) {
                        onSave(
                            TrainingSet(
                                sessionId = sessionId,
                                exerciseId = exercise.id,
                                exerciseName = exercise.name,
                                repetitions = parsedRepetitions,
                                weight = parsedWeight,
                                durationSeconds = duration.takeIf { it > 0 },
                                distanceMeters = parsedDistance,
                                notes = notes.trim().ifEmpty { null }
                            )
                        )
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

@Composable
private fun NumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Number
) {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        modifier = modifier
    )
}
