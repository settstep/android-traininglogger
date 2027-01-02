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

const val MAX_SHORT_TEXT_LENGTH = 24

// Green, stored as an ARGB value
const val DEFAULT_PLAN_COLOR = 0xFF2E7D32.toInt()

// One entry of a plan: a saved exercise with its settings.
// The same exercise may appear several times in a plan.
// Deleting the plan or the exercise only removes the entry.
@Entity(
    tableName = "training_plan_exercises",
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
    indices = [Index("planId"), Index("exerciseId")]
)
data class TrainingPlanExercise(
    // Stays the same when the plan is edited, training sets refer to it
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val planId: Long = 0,
    val exerciseId: Long,
    val position: Int = 0,
    val sets: Int = 1,
    // Per set, 0 means: no target
    val repetitions: Int = 0,
    val durationSeconds: Int = 0,
    // Before the exercise and after each set, 0 means: none
    val warmUpSeconds: Int = 0,
    val restSeconds: Int = 0,
    val color: Int = DEFAULT_PLAN_COLOR,
    val countdown: Boolean = true,
    val announcement: Boolean = true,
    val sound: Boolean = true,
    val autoStartNext: Boolean = true,
    val shortText: String = ""
)

data class TrainingPlanWithExercises(
    @Embedded
    val plan: TrainingPlan,
    @Relation(parentColumn = "id", entityColumn = "planId")
    val entries: List<TrainingPlanExercise>
) {
    // Room garantiert keine Reihenfolge innerhalb einer Relation
    val sortedEntries: List<TrainingPlanExercise>
        get() = entries.sortedBy { it.position }
}
