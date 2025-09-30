package com.wellnest.app

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.wellnest.app.databinding.ActivitySettingsBinding

class SettingsActivity : BaseActivity() {
    
    private lateinit var binding: ActivitySettingsBinding
    private lateinit var settingsDataManager: SettingsDataManager
    private lateinit var habitDataManager: HabitDataManager
    private lateinit var moodDataManager: MoodDataManager
    private lateinit var hydrationDataManager: HydrationDataManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Setup navigation after setContentView
        setupNavigation()
        setToolbarTitle("Settings")
        
        // Only set bottom nav selected item if bottomNav is not null
        if (bottomNav != null) {
        setBottomNavSelectedItem(R.id.nav_goals) // Settings typically accessed from Goals
        }
        
        initializeComponents()
        setupClickListeners()
        loadSettings()
    }
    
    private fun initializeComponents() {
        settingsDataManager = SettingsDataManager(this)
        habitDataManager = HabitDataManager(this)
        moodDataManager = MoodDataManager(this)
        hydrationDataManager = HydrationDataManager(this)
    }
    
    private fun setupClickListeners() {
        // App Settings
        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            settingsDataManager.setDarkModeEnabled(isChecked)
            Toast.makeText(this, "Dark mode ${if (isChecked) "enabled" else "disabled"}", Toast.LENGTH_SHORT).show()
        }
        
        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            settingsDataManager.setNotificationsEnabled(isChecked)
            Toast.makeText(this, "Notifications ${if (isChecked) "enabled" else "disabled"}", Toast.LENGTH_SHORT).show()
        }
        
        binding.switchDailyReminders.setOnCheckedChangeListener { _, isChecked ->
            settingsDataManager.setDailyRemindersEnabled(isChecked)
            Toast.makeText(this, "Daily reminders ${if (isChecked) "enabled" else "disabled"}", Toast.LENGTH_SHORT).show()
        }
        
        // Habit Settings
        binding.etHabitReminderTime.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val time = binding.etHabitReminderTime.text.toString()
                if (time.isNotEmpty()) {
                    settingsDataManager.setHabitReminderTime(time)
                    Toast.makeText(this, "Habit reminder time set to $time", Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        binding.btnResetHabits.setOnClickListener {
            showResetHabitsDialog()
        }
        
        // Data Management
        binding.btnExportData.setOnClickListener {
            exportData()
        }
        
        binding.btnClearAllData.setOnClickListener {
            showClearDataDialog()
        }
        
        // About
        binding.btnAbout.setOnClickListener {
            val intent = Intent(this, AboutActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun loadSettings() {
        // Load app settings
        binding.switchDarkMode.isChecked = settingsDataManager.isDarkModeEnabled()
        binding.switchNotifications.isChecked = settingsDataManager.areNotificationsEnabled()
        binding.switchDailyReminders.isChecked = settingsDataManager.areDailyRemindersEnabled()
        
        // Load habit settings
        binding.etHabitReminderTime.setText(settingsDataManager.getHabitReminderTime())
    }
    
    private fun showResetHabitsDialog() {
        AlertDialog.Builder(this)
            .setTitle("Reset All Habits")
            .setMessage("Are you sure you want to reset all habits? This action cannot be undone.")
            .setPositiveButton("Reset") { _, _ ->
                resetAllHabits()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun resetAllHabits() {
        // Clear all habit data
        habitDataManager.saveHabits(emptyList())
        
        // Clear daily progress
        val today = habitDataManager.getCurrentDate()
        habitDataManager.saveDailyProgress(today, emptyList())
        
        Toast.makeText(this, "All habits have been reset", Toast.LENGTH_SHORT).show()
    }
    
    private fun exportData() {
        // Create a simple data export
        val habits = habitDataManager.loadHabits()
        val moods = moodDataManager.loadMoodEntries()
        val hydration = hydrationDataManager.loadHydrationEntries()
        
        val exportData = """
            WellNest Data Export
            ===================
            
            Habits (${habits.size}):
            ${habits.joinToString("\n") { "- ${it.title}: ${if (it.isCompleted) "Completed" else "Pending"}" }}
            
            Mood Entries (${moods.size}):
            ${moods.takeLast(10).joinToString("\n") { "- ${it.date} ${it.time}: ${it.emoji} ${it.moodType}" }}
            
            Hydration Entries (${hydration.size}):
            ${hydration.takeLast(10).joinToString("\n") { "- ${it.date}: ${it.amount}ml" }}
            
            Generated on: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())}
        """.trimIndent()
        
        // Share the data
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, exportData)
            putExtra(Intent.EXTRA_SUBJECT, "WellNest Data Export")
        }
        startActivity(Intent.createChooser(shareIntent, "Export Data"))
    }
    
    private fun showClearDataDialog() {
        AlertDialog.Builder(this)
            .setTitle("Clear All Data")
            .setMessage("Are you sure you want to clear all data? This will delete all habits, moods, and hydration data. This action cannot be undone.")
            .setPositiveButton("Clear All") { _, _ ->
                clearAllData()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun clearAllData() {
        // Clear all data from all managers
        habitDataManager.saveHabits(emptyList())
        moodDataManager.saveMoodEntries(emptyList())
        hydrationDataManager.saveHydrationEntries(emptyList())
        
        // Clear settings
        settingsDataManager.clearAllSettings()
        
        Toast.makeText(this, "All data has been cleared", Toast.LENGTH_SHORT).show()
    }
}