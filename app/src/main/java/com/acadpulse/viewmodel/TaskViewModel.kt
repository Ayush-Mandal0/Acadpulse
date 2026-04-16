package com.acadpulse.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acadpulse.model.EffortLevel
import com.acadpulse.model.TaskModel
import com.acadpulse.model.TaskType
import com.acadpulse.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date

sealed class TaskUiState {
    object Idle : TaskUiState()
    object Loading : TaskUiState()
    object Success : TaskUiState()
    data class Error(val message: String) : TaskUiState()
}

class TaskViewModel(
    private val repository: TaskRepository = TaskRepository()
) : ViewModel() {

    private val _tasks = MutableStateFlow<List<TaskModel>>(emptyList())
    val tasks: StateFlow<List<TaskModel>> = _tasks.asStateFlow()

    private val _uiState = MutableStateFlow<TaskUiState>(TaskUiState.Idle)
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    // Form state
    var selectedTaskType = MutableStateFlow(TaskType.ASSIGNMENT)
    var subjectName = MutableStateFlow("")
    var selectedDeadline = MutableStateFlow(Date())
    var selectedEffort = MutableStateFlow(EffortLevel.MEDIUM)

    init {
        observeTasks()
    }

    private fun observeTasks() {
        viewModelScope.launch {
            try {
                repository.getTasksFlow().collect { taskList ->
                    _tasks.value = taskList
                }
            } catch (e: Exception) {
                _uiState.value = TaskUiState.Error(e.message ?: "Failed to load tasks")
            }
        }
    }

    fun saveTask() {
        if (subjectName.value.isBlank()) {
            _uiState.value = TaskUiState.Error("Subject name cannot be empty")
            return
        }

        _uiState.value = TaskUiState.Loading
        viewModelScope.launch {
            val task = TaskModel(
                subject = subjectName.value.trim(),
                taskType = selectedTaskType.value,
                deadline = selectedDeadline.value,
                effortLevel = selectedEffort.value
            )
            repository.addTask(task)
                .onSuccess { _uiState.value = TaskUiState.Success }
                .onFailure { _uiState.value = TaskUiState.Error(it.message ?: "Save failed") }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    fun resetState() {
        _uiState.value = TaskUiState.Idle
        subjectName.value = ""
        selectedTaskType.value = TaskType.ASSIGNMENT
        selectedDeadline.value = Date()
        selectedEffort.value = EffortLevel.MEDIUM
    }
}
