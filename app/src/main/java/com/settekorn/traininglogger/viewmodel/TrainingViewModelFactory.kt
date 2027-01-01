package com.settekorn.traininglogger.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.settekorn.traininglogger.data.TrainingRepository

class TrainingViewModelFactory(
    private val repository: TrainingRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        return TrainingViewModel(
            repository
        ) as T
    }
}