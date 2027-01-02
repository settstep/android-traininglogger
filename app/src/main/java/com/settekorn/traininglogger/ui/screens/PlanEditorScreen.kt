package com.settekorn.traininglogger.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.settekorn.traininglogger.data.Exercise
import com.settekorn.traininglogger.viewmodel.PlanDraftEntry
import com.settekorn.traininglogger.viewmodel.PlanEditorViewModel

@Composable
fun PlanEditorScreen(
    viewModel: PlanEditorViewModel,
    onClose: () -> Unit
) {

    val exercises by viewModel.exercises.collectAsState()
    // Up here, so that the list keeps its position after visiting the settings
    val listState = rememberLazyListState()

    LaunchedEffect(viewModel.closed) {
        if (viewModel.closed) onClose()
    }

    // Briefly empty until the plan is loaded from the database
    if (!viewModel.loaded) return

    val editing = viewModel.entries.find { it.key == viewModel.editingKey }

    if (editing != null) {
        PlanEntrySettingsScreen(
            exerciseName = exercises.nameOf(editing),
            entry = editing.entry,
            onApply = {
                viewModel.updateEntry(editing.key, it)
                viewModel.editingKey = null
            },
            onCancel = { viewModel.editingKey = null }
        )
    } else {
        PlanOverview(viewModel, exercises, listState, onClose)
    }
}

private fun List<Exercise>.nameOf(item: PlanDraftEntry): String =
    find { it.id == item.entry.exerciseId }?.name.orEmpty()

@Composable
private fun PlanOverview(
    viewModel: PlanEditorViewModel,
    exercises: List<Exercise>,
    listState: LazyListState,
    onClose: () -> Unit
) {

    var showExercisePicker by rememberSaveable { mutableStateOf(false) }
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }

    val entries = viewModel.entries
    val dragState = rememberDragReorderState(
        listState = listState,
        keys = { viewModel.entries.map { it.key } },
        onMove = viewModel::moveEntry
    )

    BackHandler(enabled = viewModel.hasChanges) {
        showDiscardDialog = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text = if (viewModel.isNewPlan) "Neuer Trainingsplan" else "Trainingsplan bearbeiten",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = viewModel.name,
            onValueChange = viewModel::changeName,
            label = { Text("Name") },
            isError = viewModel.nameError != null,
            supportingText = viewModel.nameError?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = if (entries.isEmpty()) "Noch keine Übungen im Plan"
            else "Antippen zum Einstellen, am Griff ziehen zum Verschieben",
            style = MaterialTheme.typography.bodySmall
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f)
        ) {

            itemsIndexed(entries, key = { _, item -> item.key }) { index, item ->

                val dragged = dragState.draggedKey == item.key

                PlanEntryRow(
                    title = "${index + 1}. ${exercises.nameOf(item)}",
                    item = item,
                    dragged = dragged,
                    handleModifier = Modifier.dragHandle(dragState, item.key),
                    onClick = { viewModel.editingKey = item.key },
                    onRemove = { viewModel.removeEntry(item.key) },
                    onMoveUp = { viewModel.moveEntry(index, index - 1) }
                        .takeIf { index > 0 },
                    onMoveDown = { viewModel.moveEntry(index, index + 1) }
                        .takeIf { index < entries.lastIndex },
                    modifier =
                        if (dragged) {
                            Modifier
                                .zIndex(1f)
                                .graphicsLayer {
                                    translationY = dragState.offsetOf(item.key)
                                }
                        } else {
                            Modifier.animateItem()
                        }
                )
            }
        }

        OutlinedButton(
            onClick = { showExercisePicker = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Übung hinzufügen")
        }

        Button(
            onClick = viewModel::save,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Speichern")
        }
    }

    if (showExercisePicker) {
        ExercisePickerDialog(
            exercises = exercises,
            countInPlan = { id -> entries.count { it.entry.exerciseId == id } },
            onExerciseClick = viewModel::addExercise,
            onDismiss = { showExercisePicker = false }
        )
    }

    if (showDiscardDialog) {
        DiscardChangesDialog(
            onDiscard = {
                showDiscardDialog = false
                onClose()
            },
            onDismiss = { showDiscardDialog = false }
        )
    }
}

@Composable
private fun PlanEntryRow(
    title: String,
    item: PlanDraftEntry,
    dragged: Boolean,
    handleModifier: Modifier,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    onMoveUp: (() -> Unit)?,
    onMoveDown: (() -> Unit)?,
    modifier: Modifier = Modifier
) {

    Surface(
        modifier = modifier,
        tonalElevation = if (dragged) 6.dp else 0.dp,
        shadowElevation = if (dragged) 6.dp else 0.dp
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = "Einstellen", onClick = onClick)
                // Moving without dragging, e.g. with TalkBack
                .semantics {
                    customActions = listOfNotNull(
                        onMoveUp?.let {
                            CustomAccessibilityAction("Nach oben") { it(); true }
                        },
                        onMoveDown?.let {
                            CustomAccessibilityAction("Nach unten") { it(); true }
                        }
                    )
                },
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = handleModifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.DragHandle,
                    contentDescription = "Verschieben"
                )
            }

            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(Color(item.entry.color), CircleShape)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = formatPlanEntry(item.entry),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Entfernen"
                )
            }
        }
    }
}

// Stays open, so that several exercises can be tapped in a row
@Composable
private fun ExercisePickerDialog(
    exercises: List<Exercise>,
    countInPlan: (Long) -> Int,
    onExerciseClick: (Long) -> Unit,
    onDismiss: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Übungen hinzufügen") },
        text = {
            if (exercises.isEmpty()) {
                Text("Lege zuerst Übungen an, um sie hier auszuwählen.")
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 400.dp)
                ) {
                    items(
                        exercises.sortedBy { it.name.lowercase() },
                        key = { it.id }
                    ) { exercise ->

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onExerciseClick(exercise.id) }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = exercise.name,
                                modifier = Modifier.weight(1f)
                            )
                            val count = countInPlan(exercise.id)
                            if (count > 0) {
                                Text("$count× im Plan")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fertig")
            }
        }
    )
}

@Composable
internal fun DiscardChangesDialog(
    onDiscard: () -> Unit,
    onDismiss: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Änderungen verwerfen") },
        text = { Text("Die Änderungen sind noch nicht gespeichert. Trotzdem zurück?") },
        confirmButton = {
            TextButton(onClick = onDiscard) {
                Text("Verwerfen")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Weiter bearbeiten")
            }
        }
    )
}
