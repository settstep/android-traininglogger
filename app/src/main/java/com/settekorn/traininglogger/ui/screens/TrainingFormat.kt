package com.settekorn.traininglogger.ui.screens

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

fun parseRepetitions(text: String): Int? =
    text.trim()
        .toIntOrNull()
        ?.takeIf { it in 1..999 }

fun formatWeight(weight: Double): String =
    NumberFormat.getInstance(Locale.GERMANY)
        .apply {
            isGroupingUsed = false
            maximumFractionDigits = 2
        }
        .format(weight)

fun formatSet(set: TrainingSet): String =
    if (set.weight == null) {
        "${set.repetitions} Wdh."
    } else {
        "${set.repetitions} Wdh. × ${formatWeight(set.weight)} kg"
    }

fun formatDateTime(
    millis: Long,
    zone: ZoneId = ZoneId.systemDefault()
): String =
    DateTimeFormatter
        .ofPattern("dd.MM.yyyy, HH:mm", Locale.GERMANY)
        .format(Instant.ofEpochMilli(millis).atZone(zone)) + " Uhr"
