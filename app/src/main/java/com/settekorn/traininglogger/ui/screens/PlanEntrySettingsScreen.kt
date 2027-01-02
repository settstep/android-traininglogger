package com.settekorn.traininglogger.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.settekorn.traininglogger.data.DEFAULT_PLAN_COLOR
import com.settekorn.traininglogger.data.MAX_SHORT_TEXT_LENGTH
import com.settekorn.traininglogger.data.TrainingPlanExercise

// Dark enough for white text on the glowing background
private val planColors = listOf(
    "Grün" to DEFAULT_PLAN_COLOR,
    "Türkis" to 0xFF00796B.toInt(),
    "Blau" to 0xFF1565C0.toInt(),
    "Violett" to 0xFF6A1B9A.toInt(),
    "Pink" to 0xFFAD1457.toInt(),
    "Rot" to 0xFFC62828.toInt(),
    "Orange" to 0xFFBF4A00.toInt(),
    "Grau" to 0xFF455A64.toInt()
)

private const val MAX_SETS = 99
private const val MAX_REPETITIONS = 1024
private const val MAX_SECONDS = 3600

// 0 as an empty field, so that the zero need not be deleted first
private fun Int.toFieldText(): String =
    if (this == 0) "" else toString()

// Empty means 0, null for invalid input
private fun parseOptional(text: String, max: Int): Int? =
    if (text.isBlank()) 0 else parseNumber(text, 0..max)

// Settings of an exercise in the plan. Applying only changes the draft.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlanEntrySettingsScreen(
    exerciseName: String,
    entry: TrainingPlanExercise,
    onApply: (TrainingPlanExercise) -> Unit,
    onCancel: () -> Unit
) {

    var sets by rememberSaveable { mutableStateOf(entry.sets.toString()) }
    var repetitions by rememberSaveable { mutableStateOf(entry.repetitions.toFieldText()) }
    var duration by rememberSaveable { mutableStateOf(entry.durationSeconds.toFieldText()) }
    var warmUp by rememberSaveable { mutableStateOf(entry.warmUpSeconds.toFieldText()) }
    var rest by rememberSaveable { mutableStateOf(entry.restSeconds.toFieldText()) }
    var shortText by rememberSaveable { mutableStateOf(entry.shortText) }
    var color by rememberSaveable { mutableStateOf(entry.color) }
    var countdown by rememberSaveable { mutableStateOf(entry.countdown) }
    var announcement by rememberSaveable { mutableStateOf(entry.announcement) }
    var sound by rememberSaveable { mutableStateOf(entry.sound) }
    var autoStartNext by rememberSaveable { mutableStateOf(entry.autoStartNext) }
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }

    val parsedSets = parseNumber(sets, 1..MAX_SETS)
    val parsedRepetitions = parseOptional(repetitions, MAX_REPETITIONS)
    val parsedDuration = parseOptional(duration, MAX_SECONDS)
    val parsedWarmUp = parseOptional(warmUp, MAX_SECONDS)
    val parsedRest = parseOptional(rest, MAX_SECONDS)

    // null while a field is invalid
    val result =
        if (parsedSets == null || parsedRepetitions == null || parsedDuration == null ||
            parsedWarmUp == null || parsedRest == null
        ) {
            null
        } else {
            entry.copy(
                sets = parsedSets,
                repetitions = parsedRepetitions,
                durationSeconds = parsedDuration,
                warmUpSeconds = parsedWarmUp,
                restSeconds = parsedRest,
                shortText = shortText.trim(),
                color = color,
                countdown = countdown,
                announcement = announcement,
                sound = sound,
                autoStartNext = autoStartNext
            )
        }

    BackHandler {
        if (result == entry) onCancel() else showDiscardDialog = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text = exerciseName,
            style = MaterialTheme.typography.headlineSmall
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            SettingField("Sätze", sets, { sets = it }, parsedSets != null, "1 bis $MAX_SETS")
            SettingField(
                "Wiederholungen pro Satz", repetitions, { repetitions = it },
                parsedRepetitions != null, "0 bis $MAX_REPETITIONS, leer = keine Vorgabe"
            )
            SettingField(
                "Zeit pro Satz in Sekunden", duration, { duration = it },
                parsedDuration != null, "0 bis $MAX_SECONDS, leer = ohne Zeit"
            )
            SettingField(
                "Aufwärmphase in Sekunden", warmUp, { warmUp = it },
                parsedWarmUp != null, "Vor der Übung, 0 bis $MAX_SECONDS, leer = keine"
            )
            SettingField(
                "Pause in Sekunden", rest, { rest = it },
                parsedRest != null, "Nach jedem Satz, 0 bis $MAX_SECONDS, leer = keine"
            )

            OutlinedTextField(
                value = shortText,
                onValueChange = { shortText = it.take(MAX_SHORT_TEXT_LENGTH) },
                label = { Text("Kurzer Text") },
                supportingText = { Text("${shortText.length} von $MAX_SHORT_TEXT_LENGTH Zeichen") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Farbe")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                planColors.forEach { (name, value) ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(value))
                            .selectable(
                                selected = color == value,
                                role = Role.RadioButton,
                                onClick = { color = value }
                            )
                            .semantics { contentDescription = name },
                        contentAlignment = Alignment.Center
                    ) {
                        if (color == value) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            SettingSwitch("Countdown", countdown) { countdown = it }
            SettingSwitch("Ansage", announcement) { announcement = it }
            SettingSwitch("Ton", sound) { sound = it }
            SettingSwitch("Nächste Übung automatisch starten", autoStartNext) { autoStartNext = it }
        }

        Button(
            onClick = { result?.let(onApply) },
            enabled = result != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Übernehmen")
        }
    }

    if (showDiscardDialog) {
        DiscardChangesDialog(
            onDiscard = onCancel,
            onDismiss = { showDiscardDialog = false }
        )
    }
}

@Composable
private fun SettingField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    valid: Boolean,
    hint: String
) {

    NumberField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        isError = !valid,
        supportingText = hint
    )
}

@Composable
private fun SettingSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = null
        )
    }
}
