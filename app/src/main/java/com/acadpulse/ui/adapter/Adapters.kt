package com.acadpulse.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.acadpulse.R
import com.acadpulse.databinding.ItemTaskBinding
import com.acadpulse.databinding.ItemDayLoadBinding
import com.acadpulse.model.EffortLevel
import com.acadpulse.model.TaskModel
import com.acadpulse.viewmodel.DayLoad
import java.text.SimpleDateFormat
import java.util.Locale

// ─── TaskAdapter ─────────────────────────────────────────────────────────────

class TaskAdapter : ListAdapter<TaskModel, TaskAdapter.TaskVH>(TaskDiff) {

    inner class TaskVH(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(task: TaskModel) {
            binding.tvSubject.text = task.subject
            binding.tvTaskType.text = task.taskType.name.replace("_", "/")
            binding.tvDeadline.text = SimpleDateFormat(
                "dd MMM yyyy", Locale.getDefault()
            ).format(task.deadline)

            val (effortLabel, effortColor) = when (task.effortLevel) {
                EffortLevel.LOW -> "Low Effort" to R.color.load_low
                EffortLevel.MEDIUM -> "Medium Effort" to R.color.load_medium
                EffortLevel.HIGH -> "High Effort" to R.color.load_high
            }
            binding.tvEffort.text = effortLabel
            binding.tvEffort.setTextColor(binding.root.context.getColor(effortColor))
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = TaskVH(
        ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: TaskVH, position: Int) =
        holder.bind(getItem(position))

    object TaskDiff : DiffUtil.ItemCallback<TaskModel>() {
        override fun areItemsTheSame(a: TaskModel, b: TaskModel) = a.id == b.id
        override fun areContentsTheSame(a: TaskModel, b: TaskModel) = a == b
    }
}

// ─── DayLoadAdapter ──────────────────────────────────────────────────────────

class DayLoadAdapter : ListAdapter<DayLoad, DayLoadAdapter.DayVH>(DayDiff) {

    inner class DayVH(private val binding: ItemDayLoadBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(dayLoad: DayLoad) {
            binding.tvDay.text = dayLoad.day
            binding.tvLoadPercent.text = "${dayLoad.aliPercent.toInt()}%"
            binding.loadBar.progress = dayLoad.aliPercent.toInt()

            val colorRes = when {
                dayLoad.aliPercent < 40 -> R.color.load_low
                dayLoad.aliPercent <= 70 -> R.color.load_medium
                else -> R.color.load_high
            }
            val ctx = binding.root.context
            binding.loadBar.setIndicatorColor(ctx.getColor(colorRes))
            binding.tvLoadPercent.setTextColor(ctx.getColor(colorRes))
            binding.tvLoadLabel.text = when {
                dayLoad.aliPercent < 40 -> "Low"
                dayLoad.aliPercent <= 70 -> "Medium"
                else -> "High"
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = DayVH(
        ItemDayLoadBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: DayVH, position: Int) = holder.bind(getItem(position))

    object DayDiff : DiffUtil.ItemCallback<DayLoad>() {
        override fun areItemsTheSame(a: DayLoad, b: DayLoad) = a.day == b.day
        override fun areContentsTheSame(a: DayLoad, b: DayLoad) = a == b
    }
}
