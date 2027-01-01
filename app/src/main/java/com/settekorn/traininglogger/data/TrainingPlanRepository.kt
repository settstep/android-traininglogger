package com.settekorn.traininglogger.data

import com.settekorn.traininglogger.database.TrainingPlanDao
import kotlinx.coroutines.flow.Flow

class TrainingPlanRepository(
    private val dao: TrainingPlanDao
) {

    fun getAll(): Flow<List<TrainingPlanWithExercises>> =
        dao.getAll()

    suspend fun save(
        plan: TrainingPlan,
        exerciseIds: List<Long>
    ) {
        dao.save(plan, exerciseIds)
    }

    suspend fun delete(
        plan: TrainingPlan
    ) {
        dao.delete(plan)
    }
}
