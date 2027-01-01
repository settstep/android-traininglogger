package com.settekorn.traininglogger.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.settekorn.traininglogger.data.ExerciseRepository
import com.settekorn.traininglogger.data.TrainingPlan
import com.settekorn.traininglogger.data.TrainingPlanRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TrainingPlanViewModel(
    private val repository: TrainingPlanRepository,
    exerciseRepository: ExerciseRepository
) : ViewModel() {

    val plans =
        repository.getAll()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    val exercises =
        exerciseRepository.getAll()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    fun savePlan(
        plan: TrainingPlan,
        exerciseIds: List<Long>
    ) {
        viewModelScope.launch {
            repository.save(plan, exerciseIds)
        }
    }

    fun deletePlan(
        plan: TrainingPlan
    ) {
        viewModelScope.launch {
            repository.delete(plan)
        }
    }
}

class TrainingPlanViewModelFactory(
    private val repository: TrainingPlanRepository,
    private val exerciseRepository: ExerciseRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T =
        TrainingPlanViewModel(repository, exerciseRepository) as T
}
