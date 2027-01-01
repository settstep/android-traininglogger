package com.settekorn.traininglogger.database

import androidx.room.*
import com.settekorn.traininglogger.data.TrainingSession
import com.settekorn.traininglogger.data.TrainingSessionWithSets
import com.settekorn.traininglogger.data.TrainingSet
import kotlinx.coroutines.flow.Flow

@Dao
interface TrainingDao {

    @Transaction
    @Query("SELECT * FROM training_sessions WHERE finishedAt IS NULL ORDER BY id DESC LIMIT 1")
    fun getActive(): Flow<TrainingSessionWithSets?>

    @Transaction
    @Query("SELECT * FROM training_sessions WHERE finishedAt IS NOT NULL ORDER BY startedAt DESC")
    fun getFinished(): Flow<List<TrainingSessionWithSets>>

    @Query("SELECT COUNT(*) FROM training_sessions WHERE finishedAt IS NULL")
    suspend fun countActive(): Int

    @Insert
    suspend fun insertSession(session: TrainingSession)

    // Es läuft immer höchstens ein Training
    @Transaction
    suspend fun startIfNoneActive(
        startedAt: Long,
        planId: Long? = null,
        planName: String? = null
    ) {
        if (countActive() == 0) {
            insertSession(
                TrainingSession(
                    startedAt = startedAt,
                    planId = planId,
                    planName = planName
                )
            )
        }
    }

    @Query("UPDATE training_sessions SET finishedAt = :finishedAt WHERE id = :sessionId")
    suspend fun finish(sessionId: Long, finishedAt: Long)

    @Delete
    suspend fun deleteSession(session: TrainingSession)

    @Insert
    suspend fun insertSet(set: TrainingSet)

    @Delete
    suspend fun deleteSet(set: TrainingSet)
}
