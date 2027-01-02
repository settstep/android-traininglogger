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
    // null if the exercise was deleted later
    val exerciseId: Long?,
    // Name at the time of the training, so that the history
    // stays readable after the exercise is deleted
    val exerciseName: String,
    // All values are optional, null means: not entered
    val repetitions: Int? = null,
    // Weight in kg
    val weight: Double? = null,
    val durationSeconds: Int? = null,
    val distanceMeters: Int? = null,
    val notes: String? = null,
    // Entry of the plan, null for a free training. No foreign key on purpose:
    // the id is kept even if the entry is deleted later, so that the same
    // exercise done twice stays separate in the history.
    val planEntryId: Long? = null
)
