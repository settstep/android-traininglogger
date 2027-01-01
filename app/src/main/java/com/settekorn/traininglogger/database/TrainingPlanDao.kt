package com.settekorn.traininglogger.database

import androidx.room.*
import com.settekorn.traininglogger.data.TrainingPlan
import com.settekorn.traininglogger.data.TrainingPlanExercise
import com.settekorn.traininglogger.data.TrainingPlanWithExercises
import kotlinx.coroutines.flow.Flow

@Dao
interface TrainingPlanDao {

    @Transaction
    @Query("SELECT * FROM training_plans ORDER BY name COLLATE NOCASE")
    fun getAll(): Flow<List<TrainingPlanWithExercises>>

    @Insert
    suspend fun insert(plan: TrainingPlan): Long

    @Update
    suspend fun update(plan: TrainingPlan)

    @Delete
    suspend fun delete(plan: TrainingPlan)

    @Insert
    suspend fun insertEntries(entries: List<TrainingPlanExercise>)

    @Query("DELETE FROM training_plan_exercises WHERE planId = :planId")
    suspend fun deleteEntries(planId: Long)

    // Legt den Plan an (id = 0) oder aktualisiert ihn und ersetzt seine Übungen
    @Transaction
    suspend fun save(plan: TrainingPlan, exerciseIds: List<Long>) {
        val planId = if (plan.id == 0L) {
            insert(plan)
        } else {
            update(plan)
            deleteEntries(plan.id)
            plan.id
        }
        insertEntries(
            exerciseIds.mapIndexed { index, exerciseId ->
                TrainingPlanExercise(planId, exerciseId, index)
            }
        )
    }
}
