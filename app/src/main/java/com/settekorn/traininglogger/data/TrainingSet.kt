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
    val repetitions: Int,
    // Gewicht in kg, null bei Übungen ohne Zusatzgewicht
    val weight: Double?
)
