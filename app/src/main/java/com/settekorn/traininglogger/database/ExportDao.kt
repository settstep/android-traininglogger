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

    // Auch ein noch laufendes Training gehört zum Export
    @Transaction
    @Query("SELECT * FROM training_sessions ORDER BY startedAt")
    suspend fun getSessions(): List<TrainingSessionWithSets>

    // Eine Transaktion, damit alle Listen denselben Stand zeigen
    @Transaction
    suspend fun readAll(): ExportData =
        ExportData(
            exercises = getExercises(),
            plans = getPlans(),
            sessions = getSessions()
        )
}
