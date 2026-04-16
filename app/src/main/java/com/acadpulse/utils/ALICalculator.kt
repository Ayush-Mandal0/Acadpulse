package com.acadpulse.utils

import com.acadpulse.model.TaskModel
import java.util.concurrent.TimeUnit
import kotlin.math.min

object ALICalculator {

    /**
     * Academic Load Index Formula:
     * ALI = (Effort Weight × Urgency Factor) / Remaining Days
     * Normalized to 0–100%
     */
    fun calculateALI(tasks: List<TaskModel>): Double {
        if (tasks.isEmpty()) return 0.0

        val now = System.currentTimeMillis()
        var totalScore = 0.0

        for (task in tasks) {
            val deadlineMillis = task.deadline.time
            val remainingMs = deadlineMillis - now
            val remainingDays = TimeUnit.MILLISECONDS.toDays(remainingMs).coerceAtLeast(1)

            val effortWeight = task.effortLevel.weight.toDouble()
            val urgencyFactor = when {
                remainingDays <= 2 -> 3.0
                remainingDays <= 5 -> 2.0
                else -> 1.0
            }

            val rawScore = (effortWeight * urgencyFactor) / remainingDays
            totalScore += rawScore
        }

        // Normalize: max theoretical score per task = 3*3/1 = 9
        // Normalize against tasks count
        val maxPossible = tasks.size * 9.0
        val normalized = (totalScore / maxPossible) * 100.0
        return min(normalized, 100.0)
    }

    fun getBurnoutRisk(ali: Double): BurnoutRisk = when {
        ali < 40 -> BurnoutRisk.LOW
        ali <= 70 -> BurnoutRisk.MEDIUM
        else -> BurnoutRisk.HIGH
    }

    fun getLoadLabel(ali: Double): String = when {
        ali < 40 -> "Low Load"
        ali <= 70 -> "Moderate Load"
        else -> "High Load"
    }

    fun generateSuggestions(dayLoads: Map<String, Double>): List<String> {
        val suggestions = mutableListOf<String>()
        dayLoads.forEach { (day, load) ->
            when {
                load > 70 -> suggestions.add("⚠️ High workload on $day — start early and break tasks into chunks.")
                load in 40.0..70.0 -> suggestions.add("📘 Moderate load on $day — plan focused study sessions.")
                load < 40 -> suggestions.add("✅ Light load on $day — great time for review or rest.")
            }
        }
        if (suggestions.isEmpty()) suggestions.add("🎉 Your week looks manageable. Keep up the great work!")
        return suggestions
    }
}

enum class BurnoutRisk { LOW, MEDIUM, HIGH }
