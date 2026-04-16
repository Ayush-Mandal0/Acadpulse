package com.acadpulse.model

import java.util.Date

enum class TaskType { ASSIGNMENT, EXAM, LAB_PROJECT }
enum class EffortLevel(val weight: Int) { LOW(1), MEDIUM(2), HIGH(3) }

data class TaskModel(
    val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val taskType: TaskType = TaskType.ASSIGNMENT,
    val deadline: Date = Date(),
    val effortLevel: EffortLevel = EffortLevel.MEDIUM,
    val createdAt: Date = Date()
)
