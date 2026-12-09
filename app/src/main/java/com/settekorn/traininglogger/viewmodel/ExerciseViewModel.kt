package com.settekorn.traininglogger.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.settekorn.traininglogger.data.Exercise
import com.settekorn.traininglogger.data.ExerciseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExerciseViewModel(
    private val repository: ExerciseRepository
) : ViewModel() {

    val exercises =
        repository.getAll()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    fun addExercise(
        name: String,
        description: String
    ) {

        viewModelScope.launch {

            repository.insert(
                Exercise(
                    name = name,
                    description = description
                )
            )
        }
    }

    fun updateExercise(
        exercise: Exercise,
        name: String,
        description: String
    ) {

        viewModelScope.launch {

            repository.update(
                exercise.copy(
                    name = name,
                    description = description
                )
            )
        }
    }

    fun deleteExercise(
        exercise: Exercise
    ) {

        viewModelScope.launch {

            repository.delete(exercise)
        }
    }
}