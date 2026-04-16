package com.acadpulse.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.acadpulse.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Check if user previously logged in
        val prefs = getSharedPreferences("acadpulse_prefs", MODE_PRIVATE)
        if (prefs.getBoolean("is_logged_in", false)) {
            navigateToDashboard()
        }

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (!validateInputs(email, password)) return@setOnClickListener

            showLoading(true)
            // Simulate login delay
            binding.root.postDelayed({
                saveLoginState(email)
                navigateToDashboard()
            }, 500)
        }

        binding.tvSignUp.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (!validateInputs(email, password)) return@setOnClickListener

            showLoading(true)
            // Simulate signup delay
            binding.root.postDelayed({
                saveLoginState(email)
                Toast.makeText(this, "Account created!", Toast.LENGTH_SHORT).show()
                navigateToDashboard()
            }, 500)
        }
    }

    private fun validateInputs(email: String, password: String): Boolean {
        if (email.isBlank()) {
            binding.etEmail.error = "Email is required"
            return false
        }
        if (!email.contains("@")) {
            binding.etEmail.error = "Enter a valid email"
            return false
        }
        if (password.length < 6) {
            binding.etPassword.error = "Password must be at least 6 characters"
            return false
        }
        return true
    }

    private fun saveLoginState(email: String) {
        getSharedPreferences("acadpulse_prefs", MODE_PRIVATE)
            .edit()
            .putBoolean("is_logged_in", true)
            .putString("user_email", email)
            .apply()
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !show
        binding.tvSignUp.isEnabled = !show
    }

    private fun navigateToDashboard() {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }
}
