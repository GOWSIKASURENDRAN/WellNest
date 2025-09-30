package com.wellnest.app

import android.os.Bundle
import android.widget.Toast
import com.wellnest.app.databinding.ActivityAchievementsBinding

class AchievementsActivity : BaseActivity() {
    
    private lateinit var binding: ActivityAchievementsBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAchievementsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        
        // Setup navigation after setContentView
        setupNavigation()
        setToolbarTitle("Achievements")
        
        // Only set bottom nav selected item if bottomNav is not null
        if (bottomNav != null) {
            setBottomNavSelectedItem(R.id.nav_goals) // Achievements typically accessed from Goals
        }
        
        setupRecyclerView()
        loadAchievements()
    }
    
    private fun setupRecyclerView() {
        // Basic setup for simple layout
        Toast.makeText(this, "Achievements - Full features coming soon!", Toast.LENGTH_SHORT).show()
    }
    
    private fun loadAchievements() {
        // Load basic achievements info
        Toast.makeText(this, "Loading achievements...", Toast.LENGTH_SHORT).show()
    }
}