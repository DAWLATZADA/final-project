package com.smartcoders.studyplanner.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcoders.studyplanner.data.local.entities.Task
import com.smartcoders.studyplanner.data.remote.ScheduleBlock
import com.smartcoders.studyplanner.data.repository.StudyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ScheduleUiState(
    val scheduleBlocks: List<ScheduleBlock> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class ScheduleViewModel(private val repository: StudyRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    fun generateSchedule(tasks: List<Task>) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val blocks = repository.generateAISchedule(tasks)
                _uiState.value = _uiState.value.copy(
                    scheduleBlocks = blocks,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to generate schedule: ${e.message}"
                )
            }
        }
    }
}
