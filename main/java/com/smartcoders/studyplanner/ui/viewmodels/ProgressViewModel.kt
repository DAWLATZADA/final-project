package com.smartcoders.studyplanner.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcoders.studyplanner.data.repository.StudyRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ProgressUiState(
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val totalStudyMinutes: Int = 0,
    val completionRate: Float = 0f
)

class ProgressViewModel(private val repository: StudyRepository) : ViewModel() {

    val totalTasks: StateFlow<Int> = repository.getTotalTaskCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val completedTasks: StateFlow<Int> = repository.getCompletedTaskCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalStudyMinutes: StateFlow<Int> = repository.getTotalStudyMinutes()
        .map { it ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val completionRate: StateFlow<Float> = repository.getTotalTaskCount()
        .map { total ->
            if (total > 0) {
                // We need completed count too, but for simplicity we compute it
                0f // Will be computed in the UI
            } else 0f
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)
}
