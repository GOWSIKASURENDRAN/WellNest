package com.wellnest.app

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MoodDataManager(context: Context) {
    
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences("wellnest_moods", Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        private const val MOODS_KEY = "saved_moods"
    }
    
    // Save mood entries to SharedPreferences
    fun saveMoodEntries(moodEntries: List<MoodEntry>) {
        val moodsJson = gson.toJson(moodEntries)
        sharedPreferences.edit()
            .putString(MOODS_KEY, moodsJson)
            .apply()
    }
    
    // Load mood entries from SharedPreferences
    fun loadMoodEntries(): List<MoodEntry> {
        val moodsJson = sharedPreferences.getString(MOODS_KEY, null)
        return if (moodsJson != null) {
            try {
                val type = object : TypeToken<List<MoodEntry>>() {}.type
                gson.fromJson(moodsJson, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
    }
    
    // Add a new mood entry
    fun addMoodEntry(moodEntry: MoodEntry) {
        val currentMoods = loadMoodEntries().toMutableList()
        currentMoods.add(moodEntry)
        saveMoodEntries(currentMoods)
    }
    
    // Get current date and time
    fun getCurrentDateTime(): Pair<String, String> {
        val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val timeFormat = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
        val now = java.util.Date()
        return Pair(dateFormat.format(now), timeFormat.format(now))
    }
    
    // Get mood entries for a specific date
    fun getMoodEntriesForDate(date: String): List<MoodEntry> {
        return loadMoodEntries().filter { it.date == date }
    }
    
    // Get mood entries for the last 7 days
    fun getMoodEntriesForLastWeek(): List<MoodEntry> {
        val calendar = java.util.Calendar.getInstance()
        val lastWeek = mutableListOf<MoodEntry>()
        
        for (i in 6 downTo 0) {
            calendar.add(java.util.Calendar.DAY_OF_YEAR, -i)
            val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            val date = dateFormat.format(calendar.time)
            lastWeek.addAll(getMoodEntriesForDate(date))
            calendar.add(java.util.Calendar.DAY_OF_YEAR, i)
        }
        
        return lastWeek
    }
}








