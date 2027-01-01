package com.settekorn.traininglogger.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.settekorn.traininglogger.data.TrainingRepository
import com.settekorn.traininglogger.data.TrainingSession
import com.settekorn.traininglogger.data.TrainingSet
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TrainingViewModel(
    private val repository: TrainingRepository
) : ViewModel() {

    val activeTraining =
        repository.getActive()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                null
            )

    val finishedTrainings =
        repository.getFinished()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    fun startTraining() {

        viewModelScope.launch {

            repository.start(
                System.currentTimeMillis()
            )
        }
    }

    fun addSet(
        sessionId: Long,
        exerciseId: Long,
        exerciseName: String,
        repetitions: Int,
        weight: Double?
    ) {

        viewModelScope.launch {

            repository.insertSet(
                TrainingSet(
                    sessionId = sessionId,
                    exerciseId = exerciseId,
                    exerciseName = exerciseName,
                    repetitions = repetitions,
                    weight = weight
                )
            )
        }
    }

    fun deleteSet(
        set: TrainingSet
    ) {

        viewModelScope.launch {

            repository.deleteSet(set)
        }
    }

    fun finishTraining(
        session: TrainingSession
    ) {

        viewModelScope.launch {

            repository.finish(
                session.id,
                System.currentTimeMillis()
            )
        }
    }

    fun discardTraining(
        session: TrainingSession
    ) {

        viewModelScope.launch {

            repository.delete(session)
        }
    }
}
