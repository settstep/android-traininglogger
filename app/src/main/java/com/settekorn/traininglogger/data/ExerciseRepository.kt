package com.settekorn.traininglogger.data

import com.settekorn.traininglogger.database.ExerciseDao
import kotlinx.coroutines.flow.Flow

class ExerciseRepository(
    private val dao: ExerciseDao
) {

    fun getAll(): Flow<List<Exercise>> =
        dao.getAll()

    suspend fun insert(
        exercise: Exercise
    ) {
        dao.insert(exercise)
    }

    suspend fun update(
        exercise: Exercise
    ) {
        dao.update(exercise)
    }

    suspend fun delete(
        exercise: Exercise
    ) {
        dao.delete(exercise)
    }
}