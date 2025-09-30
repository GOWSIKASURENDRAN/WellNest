package com.wellnest.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import com.wellnest.app.databinding.ActivityAboutBinding

class AboutActivity : BaseActivity() {
    
    private lateinit var binding: ActivityAboutBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Setup navigation after setContentView
        setupNavigation()
        setToolbarTitle("About")
        
        // Only set bottom nav selected item if bottomNav is not null
        if (bottomNav != null) {
            setBottomNavSelectedItem(R.id.nav_goals) // About is typically accessed from Goals
        }
        
        setupClickListeners()
        loadAppInfo()
    }
    
    private fun setupClickListeners() {
        // Basic click listeners for simple layout
        Toast.makeText(this, "About - Full features coming soon!", Toast.LENGTH_SHORT).show()
    }
    
    private fun loadAppInfo() {
        // Load basic app info
        Toast.makeText(this, "Loading app information...", Toast.LENGTH_SHORT).show()
    }
    
    private fun sendEmail() {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:contact@wellnest.app")
            putExtra(Intent.EXTRA_SUBJECT, "WellNest App Feedback")
        }
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun openWebsite() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.wellnest.app"))
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, "No browser found", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun shareApp() {
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Check out WellNest - Your personal wellness companion!")
        }
        startActivity(Intent.createChooser(shareIntent, "Share WellNest"))
    }
    
    private fun rateApp() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, "Play Store not available", Toast.LENGTH_SHORT).show()
        }
    }
}