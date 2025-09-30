package com.wellnest.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.wellnest.app.databinding.ActivityProfileBinding

class ProfileActivity : BaseActivity() {
    
    private lateinit var binding: ActivityProfileBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Setup navigation after setContentView
        setupNavigation()
        
        // Only set bottom nav selected item if bottomNav is not null
        if (bottomNav != null) {
            setBottomNavSelectedItem(R.id.nav_goals)
        }
        
        setupClickListeners()
        loadProfileData()
    }
    
    private fun setupClickListeners() {
        // Back button click
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }
        
        // Profile picture click
        binding.ivProfilePicture.setOnClickListener {
            Toast.makeText(this, "Profile picture change coming soon!", Toast.LENGTH_SHORT).show()
        }
        
        // View All button click
        binding.btnViewAll.setOnClickListener {
            Toast.makeText(this, "View all classmates coming soon!", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun loadProfileData() {
        // Load profile data (in a real app, this would come from SharedPreferences or database)
        binding.tvUserName.text = "Anna Jones"
        binding.tvLevel.text = "Level 10"
        
        // Set circular progress to 85%
        binding.circularProgressView.setProgress(85f)
    }
}