package com.settekorn.traininglogger.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "training_sessions",
    foreignKeys = [
        ForeignKey(
            entity = TrainingPlan::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("planId")]
)
data class TrainingSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    // Points in time in milliseconds since 1970 (UTC)
    val startedAt: Long,
    // null while the training is still running
    val finishedAt: Long? = null,
    // null for a free training or if the plan was deleted later
    val planId: Long? = null,
    // Name at the start, so that the history stays readable without the plan
    val planName: String? = null
)
