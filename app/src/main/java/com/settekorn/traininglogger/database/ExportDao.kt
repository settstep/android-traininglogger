package com.settekorn.traininglogger.database

import androidx.room.*
import com.settekorn.traininglogger.data.Exercise
import com.settekorn.traininglogger.data.ExportData
import com.settekorn.traininglogger.data.TrainingPlanWithExercises
import com.settekorn.traininglogger.data.TrainingSessionWithSets

@Dao
interface ExportDao {

    @Query("SELECT * FROM exercises ORDER BY id")
    suspend fun getExercises(): List<Exercise>

    @Transaction
    @Query("SELECT * FROM training_plans ORDER BY id")
    suspend fun getPlans(): List<TrainingPlanWithExercises>

    // A training that is still running is exported as well
    @Transaction
    @Query("SELECT * FROM training_sessions ORDER BY startedAt")
    suspend fun getSessions(): List<TrainingSessionWithSets>

    // One transaction, so that all lists show the same state
    @Transaction
    suspend fun readAll(): ExportData =
        ExportData(
            exercises = getExercises(),
            plans = getPlans(),
            sessions = getSessions()
        )
}
