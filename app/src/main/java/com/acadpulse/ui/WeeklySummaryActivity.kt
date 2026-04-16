package com.acadpulse.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.acadpulse.R
import com.acadpulse.databinding.ActivityWeeklySummaryBinding
import com.acadpulse.utils.BurnoutRisk
import com.acadpulse.viewmodel.DashboardViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class WeeklySummaryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWeeklySummaryBinding
    private val viewModel: DashboardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWeeklySummaryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Weekly Summary"

        binding.btnBackDashboard.setOnClickListener { finish() }
        binding.btnShareMentor.setOnClickListener { shareSummaryWithMentor() }

        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.weeklySummary.collectLatest { summary ->
                summary?.let {
                    binding.tvAvgLoad.text = "${it.avgLoad.roundToInt()}%"
                    binding.tvHighLoadDays.text = "${it.highLoadDays} day(s)"
                    binding.tvBurnoutRisk.text = it.burnoutRisk.name

                    val (riskColorRes, riskBgRes) = when (it.burnoutRisk) {
                        BurnoutRisk.LOW -> Pair(R.color.load_low, R.color.bg_risk_low)
                        BurnoutRisk.MEDIUM -> Pair(R.color.load_medium, R.color.bg_risk_medium)
                        BurnoutRisk.HIGH -> Pair(R.color.load_high, R.color.bg_risk_high)
                    }
                    binding.tvBurnoutRisk.setTextColor(getColor(riskColorRes))
                    binding.cardBurnout.setCardBackgroundColor(getColor(riskBgRes))
                }
            }
        }
    }

    private fun shareSummaryWithMentor() {
        val summary = viewModel.weeklySummary.value ?: return
        val shareText = buildString {
            appendLine("📊 AcadPulse Weekly Academic Report")
            appendLine("━━━━━━━━━━━━━━━━━━━━━━")
            appendLine("📈 Average Load: ${summary.avgLoad.roundToInt()}%")
            appendLine("🔴 High Load Days: ${summary.highLoadDays}")
            appendLine("⚠️ Burnout Risk: ${summary.burnoutRisk.name}")
            appendLine()
            appendLine("💡 Suggestions:")
            summary.suggestions.forEach { appendLine("• $it") }
            appendLine()
            appendLine("Sent via AcadPulse App")
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "My Weekly Academic Load Summary")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(intent, "Share with Mentor via..."))
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
