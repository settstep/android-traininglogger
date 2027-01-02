package com.settekorn.traininglogger.ui.screens

import com.settekorn.traininglogger.data.TrainingPlanExercise
import com.settekorn.traininglogger.data.TrainingSet
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val weightPattern = Regex("""\d{1,4}([.,]\d{1,2})?""")

// Akzeptiert Komma und Punkt, null bei ungültiger Eingabe
fun parseWeight(text: String): Double? =
    text.trim()
        .takeIf { weightPattern.matches(it) }
        ?.replace(',', '.')
        ?.toDouble()

// Ganze Zahl im erlaubten Bereich, null bei ungültiger Eingabe
fun parseNumber(text: String, range: IntRange): Int? =
    text.trim()
        .toIntOrNull()
        ?.takeIf { it in range }

private fun formatDecimal(value: Double): String =
    NumberFormat.getInstance(Locale.GERMANY)
        .apply {
            isGroupingUsed = false
            maximumFractionDigits = 3
        }
        .format(value)

fun formatWeight(weight: Double): String =
    formatDecimal(weight)

fun formatDuration(seconds: Int): String =
    if (seconds < 60) {
        "$seconds Sek."
    } else {
        "%d:%02d Min.".format(Locale.GERMANY, seconds / 60, seconds % 60)
    }

fun formatDistance(meters: Int): String =
    if (meters < 1000) {
        "$meters m"
    } else {
        "${formatDecimal(meters / 1000.0)} km"
    }

// Nur eingetragene Werte, Notizen werden getrennt angezeigt
fun formatSet(set: TrainingSet): String {

    val load = listOfNotNull(
        set.repetitions?.let { "$it Wdh." },
        set.weight?.let { "${formatWeight(it)} kg" }
    ).joinToString(" × ")

    return listOfNotNull(
        load.ifEmpty { null },
        set.durationSeconds?.let { formatDuration(it) },
        set.distanceMeters?.let { formatDistance(it) }
    ).joinToString(", ")
}

// Summary of the settings, leaves out what is 0
fun formatPlanEntry(entry: TrainingPlanExercise): String =
    listOfNotNull(
        entry.shortText.ifEmpty { null },
        if (entry.sets == 1) "1 Satz" else "${entry.sets} Sätze",
        entry.repetitions.takeIf { it > 0 }?.let { "$it Wdh." },
        entry.durationSeconds.takeIf { it > 0 }?.let { formatDuration(it) },
        entry.warmUpSeconds.takeIf { it > 0 }?.let { "Aufwärmen ${formatDuration(it)}" },
        entry.restSeconds.takeIf { it > 0 }?.let { "Pause ${formatDuration(it)}" }
    ).joinToString(" · ")

fun formatDateTime(
    millis: Long,
    zone: ZoneId = ZoneId.systemDefault()
): String =
    DateTimeFormatter
        .ofPattern("dd.MM.yyyy, HH:mm", Locale.GERMANY)
        .format(Instant.ofEpochMilli(millis).atZone(zone)) + " Uhr"
