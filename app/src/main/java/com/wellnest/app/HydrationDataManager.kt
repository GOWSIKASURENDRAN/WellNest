package com.wellnest.app

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Date

data class HydrationEntry(
    val id: Int,
    val amount: Int, // in ml
    val timestamp: Long = System.currentTimeMillis(),
    val date: String
)

class HydrationDataManager(context: Context) {
    
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences("wellnest_hydration", Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        private const val HYDRATION_ENTRIES_KEY = "hydration_entries"
        private const val DAILY_GOAL_KEY = "daily_goal"
        private const val REMINDER_INTERVAL_KEY = "reminder_interval"
        private const val REMINDER_ENABLED_KEY = "reminder_enabled"
        
        const val DEFAULT_DAILY_GOAL = 2000 // 2 liters
        const val DEFAULT_REMINDER_INTERVAL = 120 // 2 hours in minutes
    }
    
    // Save hydration entries
    fun saveHydrationEntries(entries: List<HydrationEntry>) {
        val entriesJson = gson.toJson(entries)
        sharedPreferences.edit()
            .putString(HYDRATION_ENTRIES_KEY, entriesJson)
            .apply()
    }
    
    // Load hydration entries
    fun loadHydrationEntries(): List<HydrationEntry> {
        val entriesJson = sharedPreferences.getString(HYDRATION_ENTRIES_KEY, null)
        return if (entriesJson != null) {
            try {
                val type = object : TypeToken<List<HydrationEntry>>() {}.type
                gson.fromJson(entriesJson, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
    }
    
    // Add new hydration entry
    fun addHydrationEntry(amount: Int) {
        val currentEntries = loadHydrationEntries().toMutableList()
        val date = getCurrentDate()
        val newId = if (currentEntries.isNotEmpty()) currentEntries.maxOf { it.id } + 1 else 1
        
        val newEntry = HydrationEntry(
            id = newId,
            amount = amount,
            date = date
        )
        
        // Check for potential duplicates (same amount within last 5 seconds)
        val currentTime = System.currentTimeMillis()
        val recentEntries = currentEntries.filter { 
            it.amount == amount && (currentTime - it.timestamp) < 5000 
        }
        
        if (recentEntries.isNotEmpty()) {
            android.util.Log.d("HydrationDataManager", "Potential duplicate detected, skipping entry")
            return
        }
        
        currentEntries.add(newEntry)
        saveHydrationEntries(currentEntries)
        android.util.Log.d("HydrationDataManager", "Added new entry: $amount ml at ${java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())}")
    }
    
    // Get today's hydration entries
    fun getTodaysHydrationEntries(): List<HydrationEntry> {
        val today = getCurrentDate()
        return loadHydrationEntries().filter { it.date == today }
    }
    
    // Get today's total hydration
    fun getTodaysTotalHydration(): Int {
        return getTodaysHydrationEntries().sumOf { it.amount }
    }
    
    // Get daily goal
    fun getDailyGoal(): Int {
        return sharedPreferences.getInt(DAILY_GOAL_KEY, DEFAULT_DAILY_GOAL)
    }
    
    // Set daily goal
    fun setDailyGoal(goal: Int) {
        sharedPreferences.edit()
            .putInt(DAILY_GOAL_KEY, goal)
            .apply()
    }
    
    // Get reminder interval
    fun getReminderInterval(): Int {
        return sharedPreferences.getInt(REMINDER_INTERVAL_KEY, DEFAULT_REMINDER_INTERVAL)
    }
    
    // Set reminder interval
    fun setReminderInterval(intervalMinutes: Int) {
        sharedPreferences.edit()
            .putInt(REMINDER_INTERVAL_KEY, intervalMinutes)
            .apply()
    }
    
    // Check if reminder is enabled
    fun isReminderEnabled(): Boolean {
        return sharedPreferences.getBoolean(REMINDER_ENABLED_KEY, true)
    }
    
    // Set reminder enabled
    fun setReminderEnabled(enabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(REMINDER_ENABLED_KEY, enabled)
            .apply()
    }
    
    // Get current date
    private fun getCurrentDate(): String {
        val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        return dateFormat.format(Date())
    }
    
    // Get hydration progress percentage
    fun getHydrationProgress(): Int {
        val total = getTodaysTotalHydration()
        val goal = getDailyGoal()
        return if (goal > 0) {
            ((total.toFloat() / goal) * 100).toInt().coerceAtMost(100)
        } else {
            0
        }
    }
    
    // Mark task as completed
    fun markTaskCompleted() {
        sharedPreferences.edit()
            .putBoolean("task_completed_${getCurrentDate()}", true)
            .apply()
    }
    
    // Check if task is completed today
    fun isTaskCompletedToday(): Boolean {
        return sharedPreferences.getBoolean("task_completed_${getCurrentDate()}", false)
    }
    
    // Remove duplicate entries (same amount within 10 seconds)
    fun removeDuplicateEntries() {
        val currentEntries = loadHydrationEntries().toMutableList()
        val uniqueEntries = mutableListOf<HydrationEntry>()
        
        for (entry in currentEntries.sortedBy { it.timestamp }) {
            val isDuplicate = uniqueEntries.any { 
                it.amount == entry.amount && 
                Math.abs(it.timestamp - entry.timestamp) < 10000 // 10 seconds
            }
            
            if (!isDuplicate) {
                uniqueEntries.add(entry)
            } else {
                android.util.Log.d("HydrationDataManager", "Removed duplicate entry: ${entry.amount}ml at ${java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(entry.timestamp))}")
            }
        }
        
        if (uniqueEntries.size != currentEntries.size) {
            saveHydrationEntries(uniqueEntries)
            android.util.Log.d("HydrationDataManager", "Removed ${currentEntries.size - uniqueEntries.size} duplicate entries")
        }
    }
    
    // Clear all today's entries (for testing)
    fun clearTodaysEntries() {
        val allEntries = loadHydrationEntries()
        val today = getCurrentDate()
        val filteredEntries = allEntries.filter { it.date != today }
        saveHydrationEntries(filteredEntries)
        android.util.Log.d("HydrationDataManager", "Cleared all today's entries")
    }
}

