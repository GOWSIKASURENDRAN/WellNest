package com.wellnest.app

import android.os.Bundle
import android.widget.Toast
import com.wellnest.app.databinding.ActivityWellnessTipsBinding

class WellnessTipsActivity : BaseActivity() {
    
    private lateinit var binding: ActivityWellnessTipsBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWellnessTipsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        
        // Setup navigation after setContentView
        setupNavigation()
        setToolbarTitle("Wellness Tips")
        
        // Only set bottom nav selected item if bottomNav is not null
        if (bottomNav != null) {
            setBottomNavSelectedItem(R.id.nav_goals) // Wellness Tips typically accessed from Goals
        }
        
        setupRecyclerView()
        setupClickListeners()
        loadWellnessTips()
    }
    
    private fun setupRecyclerView() {
        // Basic setup for simple layout
        Toast.makeText(this, "Wellness Tips - Full features coming soon!", Toast.LENGTH_SHORT).show()
    }
    
    private fun setupClickListeners() {
        // Basic click listeners
        Toast.makeText(this, "Wellness tips loading...", Toast.LENGTH_SHORT).show()
    }
    
    private fun loadWellnessTips() {
        // Load basic wellness tips
        Toast.makeText(this, "Loading wellness tips...", Toast.LENGTH_SHORT).show()
    }
}