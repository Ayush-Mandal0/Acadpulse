package com.acadpulse.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.acadpulse.R
import com.acadpulse.databinding.ActivityStressForecastBinding
import com.acadpulse.ui.adapter.DayLoadAdapter
import com.acadpulse.viewmodel.DashboardViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class StressForecastActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStressForecastBinding
    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var dayLoadAdapter: DayLoadAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStressForecastBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Stress Forecast"

        dayLoadAdapter = DayLoadAdapter()
        binding.rvWeeklyForecast.adapter = dayLoadAdapter
        binding.rvWeeklyForecast.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)

        binding.btnWeeklySummary.setOnClickListener {
            startActivity(Intent(this, WeeklySummaryActivity::class.java))
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.weeklyLoad.collectLatest { dayLoads ->
                dayLoadAdapter.submitList(dayLoads)
            }
        }

        lifecycleScope.launch {
            viewModel.weeklySummary.collectLatest { summary ->
                summary?.let {
                    val suggestionsText = it.suggestions.joinToString("\n\n")
                    binding.tvSuggestions.text = suggestionsText
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
