package com.wellnest.app

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SharedPrefManager(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences("wellnest_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_PHONE = "user_phone"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_HABITS = "habits"
        private const val KEY_MOOD_ENTRIES = "mood_entries"
        private const val KEY_WATER_INTAKE = "water_intake"
        private const val KEY_WATER_GOAL = "water_goal"
        private const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_ACHIEVEMENTS = "achievements"
        private const val KEY_WELLNESS_TIPS_FAVORITES = "wellness_tips_favorites"
    }
    
    // User Profile
    fun saveUserProfile(name: String, email: String, phone: String = "") {
        prefs.edit()
            .putString(KEY_USER_NAME, name)
            .putString(KEY_USER_EMAIL, email)
            .putString(KEY_USER_PHONE, phone)
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .apply()
    }
    
    fun getUserName(): String = prefs.getString(KEY_USER_NAME, "") ?: ""
    fun getUserEmail(): String = prefs.getString(KEY_USER_EMAIL, "") ?: ""
    fun getUserPhone(): String = prefs.getString(KEY_USER_PHONE, "") ?: ""
    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    
    fun logout() {
        prefs.edit().clear().apply()
    }
    
    // Habits
    fun saveHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        prefs.edit().putString(KEY_HABITS, json).apply()
    }
    
    fun getHabits(): List<Habit> {
        val json = prefs.getString(KEY_HABITS, null) ?: return emptyList()
        val type = object : TypeToken<List<Habit>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
    
    // Mood Entries
    fun saveMoodEntries(entries: List<MoodEntry>) {
        val json = gson.toJson(entries)
        prefs.edit().putString(KEY_MOOD_ENTRIES, json).apply()
    }
    
    fun getMoodEntries(): List<MoodEntry> {
        val json = prefs.getString(KEY_MOOD_ENTRIES, null) ?: return emptyList()
        val type = object : TypeToken<List<MoodEntry>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
    
    // Water Intake
    fun saveWaterIntake(intake: Int) {
        prefs.edit().putInt(KEY_WATER_INTAKE, intake).apply()
    }
    
    fun getWaterIntake(): Int = prefs.getInt(KEY_WATER_INTAKE, 0)
    
    fun saveWaterGoal(goal: Int) {
        prefs.edit().putInt(KEY_WATER_GOAL, goal).apply()
    }
    
    fun getWaterGoal(): Int = prefs.getInt(KEY_WATER_GOAL, 8)
    
    // Settings
    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply()
    }
    
    fun isNotificationsEnabled(): Boolean = prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true)
    
    fun setDarkTheme(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, enabled).apply()
    }
    
    fun isDarkTheme(): Boolean = prefs.getBoolean(KEY_DARK_THEME, false)
    
    // Achievements
    fun saveAchievements(achievements: List<Achievement>) {
        val json = gson.toJson(achievements)
        prefs.edit().putString(KEY_ACHIEVEMENTS, json).apply()
    }
    
    fun getAchievements(): List<Achievement> {
        val json = prefs.getString(KEY_ACHIEVEMENTS, null) ?: return emptyList()
        val type = object : TypeToken<List<Achievement>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
    
    // Wellness Tips Favorites
    fun saveWellnessTipsFavorites(favorites: Set<String>) {
        prefs.edit().putStringSet(KEY_WELLNESS_TIPS_FAVORITES, favorites).apply()
    }
    
    fun getWellnessTipsFavorites(): Set<String> = prefs.getStringSet(KEY_WELLNESS_TIPS_FAVORITES, emptySet()) ?: emptySet()
    
    fun addWellnessTipFavorite(tipId: String) {
        val favorites = getWellnessTipsFavorites().toMutableSet()
        favorites.add(tipId)
        saveWellnessTipsFavorites(favorites)
    }
    
    fun removeWellnessTipFavorite(tipId: String) {
        val favorites = getWellnessTipsFavorites().toMutableSet()
        favorites.remove(tipId)
        saveWellnessTipsFavorites(favorites)
    }
    
    fun isWellnessTipFavorite(tipId: String): Boolean = getWellnessTipsFavorites().contains(tipId)
}

