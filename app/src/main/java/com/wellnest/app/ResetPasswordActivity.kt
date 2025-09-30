package com.wellnest.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.wellnest.app.databinding.ActivityResetPasswordBinding

class ResetPasswordActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityResetPasswordBinding
    private var email: String = ""
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResetPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        email = intent.getStringExtra("email") ?: ""
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        binding.btnResetPassword.setOnClickListener {
            if (validateInput()) {
                resetPassword()
            }
        }
        
        binding.tvBackToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
    
    private fun validateInput(): Boolean {
        val newPassword = binding.etNewPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()
        
        if (newPassword.isEmpty()) {
            binding.tilNewPassword.error = "New password is required"
            return false
        }
        
        if (newPassword.length < 6) {
            binding.tilNewPassword.error = "Password must be at least 6 characters"
            return false
        }
        
        if (confirmPassword.isEmpty()) {
            binding.tilConfirmPassword.error = "Confirm password is required"
            return false
        }
        
        if (newPassword != confirmPassword) {
            binding.tilConfirmPassword.error = "Passwords do not match"
            return false
        }
        
        return true
    }
    
    private fun resetPassword() {
        binding.btnResetPassword.isEnabled = false
        binding.btnResetPassword.text = "Resetting..."
        
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            Toast.makeText(this, "Password reset successfully!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }, 1500)
    }
}

