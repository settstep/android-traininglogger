package com.settekorn.traininglogger.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.settekorn.traininglogger.data.ExerciseRepository
import com.settekorn.traininglogger.data.TrainingPlan
import com.settekorn.traininglogger.data.TrainingPlanExercise
import com.settekorn.traininglogger.data.TrainingPlanRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// key is unique even for entries that are not saved yet
data class PlanDraftEntry(
    val key: Long,
    val entry: TrainingPlanExercise
)

// Draft of a plan. Only save() writes it to the database.
class PlanEditorViewModel(
    // 0 means: new plan
    private val planId: Long,
    private val repository: TrainingPlanRepository,
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    val isNewPlan = planId == 0L

    val exercises =
        exerciseRepository.getAll()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    var name by mutableStateOf("")
        private set
    var entries by mutableStateOf<List<PlanDraftEntry>>(emptyList())
        private set
    var nameError by mutableStateOf<String?>(null)
        private set

    // Entry whose settings are open
    var editingKey by mutableStateOf<Long?>(null)

    var loaded by mutableStateOf(isNewPlan)
        private set

    // true: saved, the page can close
    var closed by mutableStateOf(false)
        private set

    private var saving = false
    private var nextKey = 1L
    private var savedName = ""
    private var savedEntries = emptyList<TrainingPlanExercise>()

    val hasChanges: Boolean
        get() = name != savedName || entries.map { it.entry } != savedEntries

    init {
        if (!isNewPlan) {
            viewModelScope.launch {
                val item = repository.get(planId)
                if (item == null) {
                    closed = true
                } else {
                    savedName = item.plan.name
                    savedEntries = item.sortedEntries
                    name = savedName
                    entries = savedEntries.map { PlanDraftEntry(nextKey++, it) }
                    loaded = true
                }
            }
        }
    }

    fun changeName(value: String) {
        name = value
        nameError = null
    }

    fun addExercise(exerciseId: Long) {
        entries = entries +
            PlanDraftEntry(nextKey++, TrainingPlanExercise(exerciseId = exerciseId))
    }

    fun updateEntry(key: Long, entry: TrainingPlanExercise) {
        entries = entries.map { if (it.key == key) it.copy(entry = entry) else it }
    }

    fun removeEntry(key: Long) {
        entries = entries.filter { it.key != key }
    }

    fun moveEntry(from: Int, to: Int) {
        if (from in entries.indices && to in entries.indices) {
            entries = entries.toMutableList().apply { add(to, removeAt(from)) }
        }
    }

    fun save() {
        // A double tap must not create a second plan
        if (saving || !loaded) return

        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            nameError = "Bitte einen Namen eingeben."
            return
        }

        saving = true
        viewModelScope.launch {
            try {
                val nameTaken = repository.getAll().first().any {
                    it.plan.id != planId && it.plan.name.equals(trimmedName, ignoreCase = true)
                }
                if (nameTaken) {
                    nameError = "Ein Trainingsplan mit diesem Namen existiert bereits."
                } else {
                    // Leave out exercises that were deleted meanwhile
                    val existingIds = exerciseRepository.getAll().first().map { it.id }.toSet()
                    repository.save(
                        TrainingPlan(id = planId, name = trimmedName),
                        entries.map { it.entry }.filter { it.exerciseId in existingIds }
                    )
                    closed = true
                }
            } finally {
                saving = false
            }
        }
    }
}

class PlanEditorViewModelFactory(
    private val planId: Long,
    private val repository: TrainingPlanRepository,
    private val exerciseRepository: ExerciseRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T =
        PlanEditorViewModel(planId, repository, exerciseRepository) as T
}
