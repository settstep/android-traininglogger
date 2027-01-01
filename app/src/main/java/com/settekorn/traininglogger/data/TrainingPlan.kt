package com.settekorn.traininglogger.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "training_plans")
data class TrainingPlan(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String
)

// Ordnet einem Plan eine gespeicherte Übung an einer festen Position zu.
// Wird der Plan oder die Übung gelöscht, verschwindet nur diese Zuordnung.
@Entity(
    tableName = "training_plan_exercises",
    primaryKeys = ["planId", "exerciseId"],
    foreignKeys = [
        ForeignKey(
            entity = TrainingPlan::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Exercise::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("exerciseId")]
)
data class TrainingPlanExercise(
    val planId: Long,
    val exerciseId: Long,
    val position: Int
)

data class TrainingPlanWithExercises(
    @Embedded
    val plan: TrainingPlan,
    @Relation(parentColumn = "id", entityColumn = "planId")
    val entries: List<TrainingPlanExercise>
) {
    // Room garantiert keine Reihenfolge innerhalb einer Relation
    val exerciseIds: List<Long>
        get() = entries.sortedBy { it.position }.map { it.exerciseId }
}
