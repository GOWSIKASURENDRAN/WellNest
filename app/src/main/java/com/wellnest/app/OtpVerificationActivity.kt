package com.wellnest.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.wellnest.app.databinding.ActivityOtpVerificationBinding

class OtpVerificationActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityOtpVerificationBinding
    private var email: String = ""
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtpVerificationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        email = intent.getStringExtra("email") ?: ""
        binding.tvEmail.text = "We sent a verification code to $email"
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        binding.btnVerify.setOnClickListener {
            if (validateInput()) {
                verifyOtp()
            }
        }
        
        binding.tvResendOtp.setOnClickListener {
            resendOtp()
        }
        
        binding.tvBackToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
    
    private fun validateInput(): Boolean {
        val otp = binding.etOtp.text.toString().trim()
        
        if (otp.isEmpty()) {
            binding.tilOtp.error = "OTP is required"
            return false
        }
        
        if (otp.length != 6) {
            binding.tilOtp.error = "OTP must be 6 digits"
            return false
        }
        
        return true
    }
    
    private fun verifyOtp() {
        binding.btnVerify.isEnabled = false
        binding.btnVerify.text = "Verifying..."
        
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            // For demo purposes, accept any 6-digit OTP
            Toast.makeText(this, "OTP verified successfully!", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ResetPasswordActivity::class.java)
            intent.putExtra("email", email)
            startActivity(intent)
            finish()
        }, 1500)
    }
    
    private fun resendOtp() {
        binding.tvResendOtp.isEnabled = false
        binding.tvResendOtp.text = "Resending..."
        
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            Toast.makeText(this, "OTP resent to your email!", Toast.LENGTH_SHORT).show()
            binding.tvResendOtp.isEnabled = true
            binding.tvResendOtp.text = "Resend OTP"
        }, 2000)
    }
}

