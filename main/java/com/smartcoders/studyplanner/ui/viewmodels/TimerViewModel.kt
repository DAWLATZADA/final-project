package com.smartcoders.studyplanner.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcoders.studyplanner.data.local.entities.StudySession
import com.smartcoders.studyplanner.data.repository.StudyRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

data class TimerUiState(
    val timeRemainingSeconds: Int = 25 * 60,
    val totalSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val isBreak: Boolean = false,
    val sessionsCompleted: Int = 0,
    val selectedTaskId: Long? = null
)

class TimerViewModel(private val repository: StudyRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(TimerUiState())
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    companion object {
        const val WORK_DURATION = 25 * 60 // 25 minutes
        const val SHORT_BREAK = 5 * 60 // 5 minutes
        const val LONG_BREAK = 15 * 60 // 15 minutes
    }

    fun selectTask(taskId: Long) {
        _uiState.value = _uiState.value.copy(selectedTaskId = taskId)
    }

    fun startTimer() {
        if (_uiState.value.isRunning) return
        _uiState.value = _uiState.value.copy(isRunning = true)
        timerJob = viewModelScope.launch {
            while (_uiState.value.timeRemainingSeconds > 0 && _uiState.value.isRunning) {
                delay(1000)
                _uiState.value = _uiState.value.copy(
                    timeRemainingSeconds = _uiState.value.timeRemainingSeconds - 1
                )
            }
            if (_uiState.value.timeRemainingSeconds <= 0) {
                onTimerComplete()
            }
        }
    }

    fun pauseTimer() {
        _uiState.value = _uiState.value.copy(isRunning = false)
        timerJob?.cancel()
    }

    fun resetTimer() {
        timerJob?.cancel()
        val duration = if (_uiState.value.isBreak) SHORT_BREAK else WORK_DURATION
        _uiState.value = _uiState.value.copy(
            timeRemainingSeconds = duration,
            totalSeconds = duration,
            isRunning = false
        )
    }

    private fun onTimerComplete() {
        val currentState = _uiState.value
        if (!currentState.isBreak) {
            // Work session completed
            val newSessionCount = currentState.sessionsCompleted + 1
            val breakDuration = if (newSessionCount % 4 == 0) LONG_BREAK else SHORT_BREAK

            // Save study session
            viewModelScope.launch {
                val calendar = Calendar.getInstance()
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                repository.insertSession(
                    StudySession(
                        taskId = currentState.selectedTaskId ?: 0,
                        subject = "",
                        startTime = System.currentTimeMillis() - (WORK_DURATION * 1000L),
                        durationMinutes = WORK_DURATION / 60,
                        date = calendar.timeInMillis
                    )
                )
            }

            _uiState.value = currentState.copy(
                isBreak = true,
                isRunning = false,
                sessionsCompleted = newSessionCount,
                timeRemainingSeconds = breakDuration,
                totalSeconds = breakDuration
            )
        } else {
            // Break completed, start new work session
            _uiState.value = currentState.copy(
                isBreak = false,
                isRunning = false,
                timeRemainingSeconds = WORK_DURATION,
                totalSeconds = WORK_DURATION
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
