package com.settekorn.traininglogger.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "training_sets",
    foreignKeys = [
        ForeignKey(
            entity = TrainingSession::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Exercise::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("sessionId"),
        Index("exerciseId")
    ]
)
data class TrainingSet(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sessionId: Long,
    // null, wenn die Übung später gelöscht wurde
    val exerciseId: Long?,
    // Name zum Zeitpunkt des Trainings, damit der Verlauf
    // auch nach dem Löschen der Übung lesbar bleibt
    val exerciseName: String,
    // Alle Werte sind optional, null bedeutet: nicht eingetragen
    val repetitions: Int? = null,
    // Gewicht in kg
    val weight: Double? = null,
    val durationSeconds: Int? = null,
    val distanceMeters: Int? = null,
    val notes: String? = null,
    // Entry of the plan, null for a free training. No foreign key on purpose:
    // the id is kept even if the entry is deleted later, so that the same
    // exercise done twice stays separate in the history.
    val planEntryId: Long? = null
)
