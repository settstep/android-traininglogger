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

    @Transaction
    @Query("SELECT * FROM training_plans WHERE id = :planId")
    suspend fun get(planId: Long): TrainingPlanWithExercises?

    @Insert
    suspend fun insert(plan: TrainingPlan): Long

    @Update
    suspend fun update(plan: TrainingPlan)

    @Delete
    suspend fun delete(plan: TrainingPlan)

    @Insert
    suspend fun insertEntries(entries: List<TrainingPlanExercise>)

    @Update
    suspend fun updateEntries(entries: List<TrainingPlanExercise>)

    @Query("DELETE FROM training_plan_exercises WHERE planId = :planId AND id NOT IN (:keepIds)")
    suspend fun deleteEntriesExcept(planId: Long, keepIds: List<Long>)

    // Creates the plan (id = 0) or updates it. The list order is the plan order.
    // Existing entries keep their id, so that the sets of a running training
    // still match them.
    @Transaction
    suspend fun save(plan: TrainingPlan, entries: List<TrainingPlanExercise>) {
        val planId = if (plan.id == 0L) {
            insert(plan)
        } else {
            update(plan)
            plan.id
        }
        val (newEntries, existingEntries) = entries
            .mapIndexed { index, entry -> entry.copy(planId = planId, position = index) }
            .partition { it.id == 0L }
        deleteEntriesExcept(planId, existingEntries.map { it.id })
        updateEntries(existingEntries)
        insertEntries(newEntries)
    }
}
