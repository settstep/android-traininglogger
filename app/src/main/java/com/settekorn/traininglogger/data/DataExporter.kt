package com.settekorn.traininglogger.data

import com.settekorn.traininglogger.database.AppDatabase
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.util.Locale

data class ExportData(
    val exercises: List<Exercise>,
    val plans: List<TrainingPlanWithExercises>,
    val sessions: List<TrainingSessionWithSets>
)

class DataExporter(
    private val database: AppDatabase
) {

    suspend fun createJson(): String =
        database.exportDao().readAll().toJson(Instant.now())
}

// Increase on incompatible changes to the structure
private const val EXPORT_FORMAT_VERSION = 2

fun ExportData.toJson(exportedAt: Instant): String =
    JSONObject()
        .put("format", "traininglogger-export")
        .put("formatVersion", EXPORT_FORMAT_VERSION)
        .put("exportedAt", exportedAt.toString())
        .put("exercises", exercises.toJsonArray {
            JSONObject()
                .put("id", it.id)
                .put("name", it.name)
                .put("description", it.description)
        })
        .put("trainingPlans", plans.toJsonArray {
            JSONObject()
                .put("id", it.plan.id)
                .put("name", it.plan.name)
                // In plan order, for times and repetitions 0 means: none
                .put("exercises", it.sortedEntries.toJsonArray { entry ->
                    JSONObject()
                        .put("planEntryId", entry.id)
                        .put("exerciseId", entry.exerciseId)
                        .put("sets", entry.sets)
                        .put("repetitions", entry.repetitions)
                        .put("durationSeconds", entry.durationSeconds)
                        .put("warmUpSeconds", entry.warmUpSeconds)
                        .put("restSeconds", entry.restSeconds)
                        .put("color", "#%06X".format(Locale.ROOT, entry.color and 0xFFFFFF))
                        .put("countdown", entry.countdown)
                        .put("announcement", entry.announcement)
                        .put("sound", entry.sound)
                        .put("autoStartNext", entry.autoStartNext)
                        .put("shortText", entry.shortText)
                })
        })
        .put("trainingSessions", sessions.toJsonArray { item ->
            JSONObject()
                .put("id", item.session.id)
                .put("startedAt", item.session.startedAt.toIsoTime())
                // null: training is still running
                .put("finishedAt", item.session.finishedAt?.toIsoTime() ?: JSONObject.NULL)
                // null: free training, planId also after the plan was deleted
                .put("planId", item.session.planId ?: JSONObject.NULL)
                .put("planName", item.session.planName ?: JSONObject.NULL)
                .put("sets", item.sets.sortedBy { it.id }.toJsonArray {
                    JSONObject()
                        // null: free training
                        .put("planEntryId", it.planEntryId ?: JSONObject.NULL)
                        // null: exercise was deleted later
                        .put("exerciseId", it.exerciseId ?: JSONObject.NULL)
                        .put("exerciseName", it.exerciseName)
                        // null: not entered
                        .put("repetitions", it.repetitions ?: JSONObject.NULL)
                        .put("weightKg", it.weight ?: JSONObject.NULL)
                        .put("durationSeconds", it.durationSeconds ?: JSONObject.NULL)
                        .put("distanceMeters", it.distanceMeters ?: JSONObject.NULL)
                        .put("notes", it.notes ?: JSONObject.NULL)
                })
        })
        .toString(2)

private fun Long.toIsoTime(): String =
    Instant.ofEpochMilli(this).toString()

private fun <T> List<T>.toJsonArray(transform: (T) -> JSONObject): JSONArray =
    JSONArray(map(transform))
