package com.settekorn.traininglogger.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "training_sessions")
data class TrainingSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    // Zeitpunkte in Millisekunden seit 1970 (UTC)
    val startedAt: Long,
    // null, solange das Training noch läuft
    val finishedAt: Long? = null
)
