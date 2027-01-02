package com.settekorn.traininglogger.data

import com.settekorn.traininglogger.database.TrainingPlanDao
import kotlinx.coroutines.flow.Flow

class TrainingPlanRepository(
    private val dao: TrainingPlanDao
) {

    fun getAll(): Flow<List<TrainingPlanWithExercises>> =
        dao.getAll()

    suspend fun get(
        planId: Long
    ): TrainingPlanWithExercises? =
        dao.get(planId)

    suspend fun save(
        plan: TrainingPlan,
        entries: List<TrainingPlanExercise>
    ) {
        dao.save(plan, entries)
    }

    suspend fun delete(
        plan: TrainingPlan
    ) {
        dao.delete(plan)
    }
}
