package com.settekorn.traininglogger.data

import androidx.room.Embedded
import androidx.room.Relation

data class TrainingSessionWithSets(
    @Embedded
    val session: TrainingSession,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val sets: List<TrainingSet>
) {

    // Sätze je Übung, in der Reihenfolge der Eingabe
    fun setsByExercise(): List<List<TrainingSet>> =
        sets.sortedBy { it.id }
            .groupBy { it.exerciseId ?: it.exerciseName }
            .values
            .toList()
}
