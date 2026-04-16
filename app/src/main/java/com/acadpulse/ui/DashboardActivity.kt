package com.acadpulse.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.acadpulse.R
import com.acadpulse.databinding.ActivityDashboardBinding
import com.acadpulse.ui.adapter.TaskAdapter
import com.acadpulse.utils.ALICalculator
import com.acadpulse.viewmodel.DashboardViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter()
        binding.rvTodayTasks.apply {
            layoutManager = LinearLayoutManager(this@DashboardActivity)
            adapter = taskAdapter
        }
    }

    private fun setupClickListeners() {
        binding.btnAddTask.setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }
        binding.btnStressForecast.setOnClickListener {
            startActivity(Intent(this, StressForecastActivity::class.java))
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.ali.collectLatest { ali ->
                val pct = ali.roundToInt()
                binding.tvAliPercent.text = "$pct%"
                binding.tvAliLabel.text = ALICalculator.getLoadLabel(ali)
                binding.aliProgressBar.progress = pct
                updateAliColor(ali)
            }
        }

        lifecycleScope.launch {
            viewModel.todayTasks.collectLatest { tasks ->
                taskAdapter.submitList(tasks)
                binding.tvNoTasks.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
                binding.tvTodayCount.text = "${tasks.size} task(s) due today"
            }
        }
    }

    private fun updateAliColor(ali: Double) {
        val colorRes = when {
            ali < 40 -> R.color.load_low
            ali <= 70 -> R.color.load_medium
            else -> R.color.load_high
        }
        binding.tvAliPercent.setTextColor(getColor(colorRes))
        binding.aliProgressBar.setIndicatorColor(getColor(colorRes))
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.dashboard_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                // Clear local login state
                getSharedPreferences("acadpulse_prefs", MODE_PRIVATE)
                    .edit().clear().apply()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                true
            }
            R.id.action_weekly_summary -> {
                startActivity(Intent(this, WeeklySummaryActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
