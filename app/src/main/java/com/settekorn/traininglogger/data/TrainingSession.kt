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
    // Zeitpunkte in Millisekunden seit 1970 (UTC)
    val startedAt: Long,
    // null, solange das Training noch läuft
    val finishedAt: Long? = null,
    // null bei freiem Training oder wenn der Plan später gelöscht wurde
    val planId: Long? = null,
    // Name beim Start, damit der Verlauf auch ohne den Plan lesbar bleibt
    val planName: String? = null
)
