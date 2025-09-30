package com.wellnest.app

import android.content.Context
import android.content.SharedPreferences

class SettingsDataManager(context: Context) {
    
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences("wellnest_settings", Context.MODE_PRIVATE)
    
    companion object {
        private const val DARK_MODE_KEY = "dark_mode"
        private const val NOTIFICATIONS_KEY = "notifications_enabled"
        private const val DAILY_REMINDERS_KEY = "daily_reminders_enabled"
        private const val HABIT_REMINDER_TIME_KEY = "habit_reminder_time"
    }
    
    // Dark Mode
    fun isDarkModeEnabled(): Boolean {
        return sharedPreferences.getBoolean(DARK_MODE_KEY, false)
    }
    
    fun setDarkModeEnabled(enabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(DARK_MODE_KEY, enabled)
            .apply()
    }
    
    // Notifications
    fun areNotificationsEnabled(): Boolean {
        return sharedPreferences.getBoolean(NOTIFICATIONS_KEY, true)
    }
    
    fun setNotificationsEnabled(enabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(NOTIFICATIONS_KEY, enabled)
            .apply()
    }
    
    // Daily Reminders
    fun areDailyRemindersEnabled(): Boolean {
        return sharedPreferences.getBoolean(DAILY_REMINDERS_KEY, true)
    }
    
    fun setDailyRemindersEnabled(enabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(DAILY_REMINDERS_KEY, enabled)
            .apply()
    }
    
    // Habit Reminder Time
    fun getHabitReminderTime(): String {
        return sharedPreferences.getString(HABIT_REMINDER_TIME_KEY, "09:00") ?: "09:00"
    }
    
    fun setHabitReminderTime(time: String) {
        sharedPreferences.edit()
            .putString(HABIT_REMINDER_TIME_KEY, time)
            .apply()
    }
    
    // Clear all settings
    fun clearAllSettings() {
        sharedPreferences.edit().clear().apply()
    }
}








