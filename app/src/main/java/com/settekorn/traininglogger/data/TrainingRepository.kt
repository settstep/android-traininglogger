package com.settekorn.traininglogger.data

import com.settekorn.traininglogger.database.TrainingDao
import kotlinx.coroutines.flow.Flow

class TrainingRepository(
    private val dao: TrainingDao
) {

    fun getActive(): Flow<TrainingSessionWithSets?> =
        dao.getActive()

    fun getFinished(): Flow<List<TrainingSessionWithSets>> =
        dao.getFinished()

    suspend fun start(
        startedAt: Long,
        plan: TrainingPlan? = null
    ) {
        dao.startIfNoneActive(startedAt, plan?.id, plan?.name)
    }

    suspend fun finish(
        sessionId: Long,
        finishedAt: Long
    ) {
        dao.finish(sessionId, finishedAt)
    }

    suspend fun delete(
        session: TrainingSession
    ) {
        dao.deleteSession(session)
    }

    suspend fun insertSet(
        set: TrainingSet
    ) {
        dao.insertSet(set)
    }

    suspend fun deleteSet(
        set: TrainingSet
    ) {
        dao.deleteSet(set)
    }
}
