package com.wellnest.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.appbar.MaterialToolbar

abstract class BaseActivity : AppCompatActivity() {
    
    protected var bottomNav: BottomNavigationView? = null
    protected var toolbar: MaterialToolbar? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Note: setContentView is called by the extending activity
    }
    
    protected fun setupNavigation() {
        // Find navigation elements with null checks
        val layoutBottomNav = findViewById<View>(R.id.layoutBottomNavigation)
        if (layoutBottomNav != null) {
            bottomNav = layoutBottomNav.findViewById(R.id.bottomNavigation)
        } else {
            // Fallback: try to find directly
            bottomNav = findViewById(R.id.bottomNavigation)
        }
        
        toolbar = findViewById(R.id.toolbar)
        
        // Debug logging
        android.util.Log.d("Navigation", "BottomNav found: ${bottomNav != null}")
        android.util.Log.d("Navigation", "Toolbar found: ${toolbar != null}")
        
        // Only setup if elements are found
        if (toolbar != null) {
            setupToolbar()
        }
        
        if (bottomNav != null) {
            setupBottomNavigation()
            android.util.Log.d("Navigation", "Bottom navigation setup completed")
        } else {
            android.util.Log.e("Navigation", "Bottom navigation not found!")
        }
    }
    
    protected open fun setupToolbar() {
        toolbar?.let { toolbar ->
            setSupportActionBar(toolbar)
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
            toolbar.setNavigationOnClickListener {
                onBackPressed()
            }
        }
    }
    
    protected open fun setupBottomNavigation() {
        bottomNav?.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    if (this !is HomeActivity) {
                        startActivity(Intent(this, HomeActivity::class.java))
                        finish()
                    }
                    true
                }
                R.id.nav_habits -> {
                    if (this !is DailyHabitActivity) {
                        startActivity(Intent(this, DailyHabitActivity::class.java))
                        finish()
                    }
                    true
                }
                R.id.nav_mood -> {
                    if (this !is MoodJournalActivity) {
                        startActivity(Intent(this, MoodJournalActivity::class.java))
                        finish()
                    }
                    true
                }
                R.id.nav_hydration -> {
                    if (this !is HydrationActivity) {
                        startActivity(Intent(this, HydrationActivity::class.java))
                        finish()
                    }
                    true
                }
                R.id.nav_goals -> {
                    if (this !is GoalsActivity) {
                        startActivity(Intent(this, GoalsActivity::class.java))
                        finish()
                    }
                    true
                }
                else -> {
                    // Log unknown item ID for debugging
                    android.util.Log.d("Navigation", "Unknown item ID: ${item.itemId}")
                    false
                }
            }
        }
    }
    
    protected fun setBottomNavSelectedItem(itemId: Int) {
        bottomNav?.let { 
            it.selectedItemId = itemId
        }
    }
    
    protected fun setToolbarTitle(title: String) {
        toolbar?.title = title
    }
}
