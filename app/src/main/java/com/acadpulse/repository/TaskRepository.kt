package com.acadpulse.repository

import com.acadpulse.model.EffortLevel
import com.acadpulse.model.TaskModel
import com.acadpulse.model.TaskType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar
import java.util.UUID

/**
 * Local in-memory task repository.
 * Uses a shared companion object so all ViewModels see the same data.
 * Replace with Room DB or Firebase later for persistence.
 */
class TaskRepository {

    companion object {
        private val _tasks = MutableStateFlow(createSampleData())

        /** Pre-populate with sample tasks so the app isn't empty on first launch */
        private fun createSampleData(): List<TaskModel> {
            val cal = Calendar.getInstance()

            // Today
            val today = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }.time

            // Tomorrow
            val tomorrow = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
            }.time

            // 3 days from now
            val threeDays = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 3)
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
            }.time

            // 5 days from now
            val fiveDays = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 5)
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
            }.time

            // 7 days from now
            val sevenDays = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 7)
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
            }.time

            return listOf(
                TaskModel(
                    id = UUID.randomUUID().toString(),
                    userId = "demo",
                    subject = "Data Structures",
                    taskType = TaskType.ASSIGNMENT,
                    deadline = today,
                    effortLevel = EffortLevel.MEDIUM
                ),
                TaskModel(
                    id = UUID.randomUUID().toString(),
                    userId = "demo",
                    subject = "Operating Systems",
                    taskType = TaskType.EXAM,
                    deadline = tomorrow,
                    effortLevel = EffortLevel.HIGH
                ),
                TaskModel(
                    id = UUID.randomUUID().toString(),
                    userId = "demo",
                    subject = "Web Development",
                    taskType = TaskType.LAB_PROJECT,
                    deadline = threeDays,
                    effortLevel = EffortLevel.HIGH
                ),
                TaskModel(
                    id = UUID.randomUUID().toString(),
                    userId = "demo",
                    subject = "Linear Algebra",
                    taskType = TaskType.ASSIGNMENT,
                    deadline = fiveDays,
                    effortLevel = EffortLevel.LOW
                ),
                TaskModel(
                    id = UUID.randomUUID().toString(),
                    userId = "demo",
                    subject = "Machine Learning",
                    taskType = TaskType.EXAM,
                    deadline = sevenDays,
                    effortLevel = EffortLevel.MEDIUM
                )
            )
        }
    }

    /** Real-time stream of all tasks */
    fun getTasksFlow(): Flow<List<TaskModel>> = _tasks.asStateFlow()

    /** Save a new task */
    suspend fun addTask(task: TaskModel): Result<Unit> = runCatching {
        val newTask = task.copy(id = UUID.randomUUID().toString(), userId = "demo")
        _tasks.value = _tasks.value + newTask
    }

    /** Delete a task by ID */
    suspend fun deleteTask(taskId: String): Result<Unit> = runCatching {
        _tasks.value = _tasks.value.filter { it.id != taskId }
    }
}
