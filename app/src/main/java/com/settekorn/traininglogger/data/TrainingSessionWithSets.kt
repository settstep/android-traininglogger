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

    // Sets per plan entry, otherwise per exercise, in the order they were entered
    fun setsByExercise(): List<List<TrainingSet>> =
        sets.sortedBy { it.id }
            .groupBy { it.planEntryId to (it.exerciseId ?: it.exerciseName) }
            .values
            .toList()
}
