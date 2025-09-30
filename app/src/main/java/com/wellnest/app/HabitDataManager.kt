package com.wellnest.app

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HabitDataManager(context: Context) {
    
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences("wellnest_habits", Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        private const val HABITS_KEY = "saved_habits"
        private const val DAILY_PROGRESS_KEY = "daily_progress_"
    }
    
    // Save habits to SharedPreferences
    fun saveHabits(habits: List<Habit>) {
        val habitsJson = gson.toJson(habits)
        sharedPreferences.edit()
            .putString(HABITS_KEY, habitsJson)
            .apply()
    }
    
    // Load habits from SharedPreferences
    fun loadHabits(): List<Habit> {
        val habitsJson = sharedPreferences.getString(HABITS_KEY, null)
        return if (habitsJson != null) {
            try {
                val type = object : TypeToken<List<Habit>>() {}.type
                gson.fromJson(habitsJson, type) ?: getDefaultHabits()
            } catch (e: Exception) {
                getDefaultHabits()
            }
        } else {
            getDefaultHabits()
        }
    }
    
    // Save daily progress for a specific date
    fun saveDailyProgress(date: String, completedHabits: List<Int>) {
        val progressJson = gson.toJson(completedHabits)
        sharedPreferences.edit()
            .putString("$DAILY_PROGRESS_KEY$date", progressJson)
            .apply()
    }
    
    // Load daily progress for a specific date
    fun loadDailyProgress(date: String): List<Int> {
        val progressJson = sharedPreferences.getString("$DAILY_PROGRESS_KEY$date", null)
        return if (progressJson != null) {
            try {
                val type = object : TypeToken<List<Int>>() {}.type
                gson.fromJson(progressJson, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
    }
    
    // Get default habits if none exist
    private fun getDefaultHabits(): List<Habit> {
        return listOf(
            Habit(1, "Drink 8 glasses of water", "Stay hydrated throughout the day", false, R.drawable.ic_water),
            Habit(2, "Morning exercise", "30 minutes of physical activity", false, R.drawable.ic_habit),
            Habit(3, "Read for 30 minutes", "Expand your knowledge daily", false, R.drawable.ic_habit),
            Habit(4, "Meditate for 10 minutes", "Practice mindfulness and relaxation", false, R.drawable.ic_mental_health),
            Habit(5, "Eat 5 servings of fruits/vegetables", "Maintain a healthy diet", false, R.drawable.ic_habit)
        )
    }
    
    // Get current date string
    fun getCurrentDate(): String {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        return sdf.format(java.util.Date())
    }
    
    // Clear all habits data (for fixing duplicates)
    fun clearAllHabits() {
        sharedPreferences.edit()
            .remove(HABITS_KEY)
            .apply()
    }
    
    // Remove duplicate habits based on title
    fun removeDuplicateHabits(habits: List<Habit>): List<Habit> {
        val seenTitles = mutableSetOf<String>()
        return habits.filter { habit ->
            val title = habit.title.lowercase().trim()
            if (seenTitles.contains(title)) {
                false // Skip duplicate
            } else {
                seenTitles.add(title)
                true // Keep first occurrence
            }
        }
    }
}


