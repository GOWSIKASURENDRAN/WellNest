package com.wellnest.app

import android.os.Bundle
import android.widget.Toast
import com.wellnest.app.databinding.ActivityStatisticsBinding

class StatisticsActivity : BaseActivity() {
    
    private lateinit var binding: ActivityStatisticsBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStatisticsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        
        // Setup navigation after setContentView
        setupNavigation()
        setToolbarTitle("Statistics")
        
        // Only set bottom nav selected item if bottomNav is not null
        if (bottomNav != null) {
            setBottomNavSelectedItem(R.id.nav_goals) // Statistics typically accessed from Goals
        }
        
        setupCharts()
        loadStatistics()
    }
    
    private fun setupCharts() {
        // Basic setup for simple layout
        Toast.makeText(this, "Statistics - Full features coming soon!", Toast.LENGTH_SHORT).show()
    }
    
    private fun loadStatistics() {
        // Load basic statistics
        Toast.makeText(this, "Loading statistics...", Toast.LENGTH_SHORT).show()
    }
}