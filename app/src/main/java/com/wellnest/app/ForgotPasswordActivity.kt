package com.wellnest.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.wellnest.app.databinding.ActivityForgotPasswordBinding

class ForgotPasswordActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityForgotPasswordBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        binding.btnSendOtp.setOnClickListener {
            if (validateInput()) {
                sendOtp()
            }
        }
        
        binding.tvBackToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
    
    private fun validateInput(): Boolean {
        val email = binding.etEmail.text.toString().trim()
        
        if (email.isEmpty()) {
            binding.tilEmail.error = "Email is required"
            return false
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Please enter a valid email"
            return false
        }
        
        return true
    }
    
    private fun sendOtp() {
        binding.btnSendOtp.isEnabled = false
        binding.btnSendOtp.text = "Sending OTP..."
        
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            Toast.makeText(this, "OTP sent to your email!", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, OtpVerificationActivity::class.java)
            intent.putExtra("email", binding.etEmail.text.toString().trim())
            startActivity(intent)
            finish()
        }, 1500)
    }
}

