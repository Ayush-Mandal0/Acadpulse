package com.acadpulse.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acadpulse.model.TaskModel
import com.acadpulse.repository.TaskRepository
import com.acadpulse.utils.ALICalculator
import com.acadpulse.utils.BurnoutRisk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

data class DayLoad(val day: String, val aliPercent: Double)

data class WeeklySummary(
    val avgLoad: Double,
    val highLoadDays: Int,
    val burnoutRisk: BurnoutRisk,
    val suggestions: List<String>
)

class DashboardViewModel(
    private val repository: TaskRepository = TaskRepository()
) : ViewModel() {

    private val _tasks = MutableStateFlow<List<TaskModel>>(emptyList())
    val tasks: StateFlow<List<TaskModel>> = _tasks.asStateFlow()

    private val _ali = MutableStateFlow(0.0)
    val ali: StateFlow<Double> = _ali.asStateFlow()

    private val _todayTasks = MutableStateFlow<List<TaskModel>>(emptyList())
    val todayTasks: StateFlow<List<TaskModel>> = _todayTasks.asStateFlow()

    private val _weeklyLoad = MutableStateFlow<List<DayLoad>>(emptyList())
    val weeklyLoad: StateFlow<List<DayLoad>> = _weeklyLoad.asStateFlow()

    private val _weeklySummary = MutableStateFlow<WeeklySummary?>(null)
    val weeklySummary: StateFlow<WeeklySummary?> = _weeklySummary.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            try {
                repository.getTasksFlow().collect { allTasks ->
                    _tasks.value = allTasks
                    _ali.value = ALICalculator.calculateALI(allTasks)
                    _todayTasks.value = filterTodayTasks(allTasks)
                    computeWeeklyLoad(allTasks)
                }
            } catch (e: Exception) {
                // handle error silently — UI shows empty state
            }
        }
    }

    private fun filterTodayTasks(tasks: List<TaskModel>): List<TaskModel> {
        val cal = Calendar.getInstance()
        val todayStart = cal.apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
        }.time
        val todayEnd = cal.apply {
            set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59)
        }.time
        return tasks.filter {
            val d = it.deadline
            d.after(todayStart) && d.before(todayEnd)
        }
    }

    private fun computeWeeklyLoad(tasks: List<TaskModel>) {
        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val cal = Calendar.getInstance()
        // Find this week's Monday
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)

        val dayLoads = days.mapIndexed { index, day ->
            val dayStart = Calendar.getInstance().apply {
                time = cal.time
                add(Calendar.DAY_OF_YEAR, index)
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            }.time
            val dayEnd = Calendar.getInstance().apply {
                time = dayStart
                set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59)
            }.time

            val dayTasks = tasks.filter {
                val d = it.deadline
                !d.before(dayStart) && !d.after(dayEnd)
            }
            DayLoad(day, ALICalculator.calculateALI(dayTasks))
        }

        _weeklyLoad.value = dayLoads

        val avgLoad = dayLoads.map { it.aliPercent }.average()
        val highLoadDays = dayLoads.count { it.aliPercent > 70 }
        val burnoutRisk = ALICalculator.getBurnoutRisk(avgLoad)
        val suggestionMap = dayLoads.associate { it.day to it.aliPercent }
        val suggestions = ALICalculator.generateSuggestions(suggestionMap)

        _weeklySummary.value = WeeklySummary(avgLoad, highLoadDays, burnoutRisk, suggestions)
    }
}
