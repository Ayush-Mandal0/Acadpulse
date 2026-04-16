package com.acadpulse.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.acadpulse.databinding.ActivityAddTaskBinding
import com.acadpulse.model.EffortLevel
import com.acadpulse.model.TaskType
import com.acadpulse.viewmodel.TaskUiState
import com.acadpulse.viewmodel.TaskViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AddTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTaskBinding
    private val viewModel: TaskViewModel by viewModels()
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Add Academic Task"

        updateDateDisplay()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        // Task Type radio buttons
        binding.rgTaskType.setOnCheckedChangeListener { _, checkedId ->
            viewModel.selectedTaskType.value = when (checkedId) {
                binding.rbAssignment.id -> TaskType.ASSIGNMENT
                binding.rbExam.id -> TaskType.EXAM
                binding.rbLabProject.id -> TaskType.LAB_PROJECT
                else -> TaskType.ASSIGNMENT
            }
        }

        // Effort Level chips / radio
        binding.rgEffort.setOnCheckedChangeListener { _, checkedId ->
            viewModel.selectedEffort.value = when (checkedId) {
                binding.rbLow.id -> EffortLevel.LOW
                binding.rbMedium.id -> EffortLevel.MEDIUM
                binding.rbHigh.id -> EffortLevel.HIGH
                else -> EffortLevel.MEDIUM
            }
        }

        // Date Picker
        binding.btnPickDate.setOnClickListener {
            val cal = Calendar.getInstance().apply { time = viewModel.selectedDeadline.value }
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    val selected = Calendar.getInstance().apply {
                        set(year, month, day, 23, 59, 59)
                    }.time
                    viewModel.selectedDeadline.value = selected
                    updateDateDisplay()
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).apply { datePicker.minDate = System.currentTimeMillis() }.show()
        }

        // Save
        binding.btnSave.setOnClickListener {
            viewModel.subjectName.value = binding.etSubject.text.toString()
            viewModel.saveTask()
        }
    }

    private fun updateDateDisplay() {
        binding.tvSelectedDate.text = dateFormat.format(viewModel.selectedDeadline.value)
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.uiState.collectLatest { state ->
                when (state) {
                    is TaskUiState.Loading -> {
                        binding.progressBar.visibility = View.VISIBLE
                        binding.btnSave.isEnabled = false
                    }
                    is TaskUiState.Success -> {
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(this@AddTaskActivity, "Task saved!", Toast.LENGTH_SHORT).show()
                        viewModel.resetState()
                        finish()
                    }
                    is TaskUiState.Error -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSave.isEnabled = true
                        Toast.makeText(this@AddTaskActivity, state.message, Toast.LENGTH_SHORT).show()
                    }
                    is TaskUiState.Idle -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSave.isEnabled = true
                    }
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
