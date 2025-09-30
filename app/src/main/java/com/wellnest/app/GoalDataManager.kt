package com.wellnest.app

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

data class Goal(
    val id: Int,
    val title: String,
    val description: String = "",
    val category: String,
    val icon: Int,
    val startDate: String, // Format: "yyyy-MM-dd"
    val endDate: String,   // Format: "yyyy-MM-dd"
    val startTime: String, // Format: "HH:mm"
    val endTime: String,   // Format: "HH:mm"
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

class GoalDataManager(context: Context) {
    
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences("wellnest_goals", Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        private const val GOALS_KEY = "goals"
    }
    
    // Save goals
    fun saveGoals(goals: List<Goal>) {
        val goalsJson = gson.toJson(goals)
        sharedPreferences.edit()
            .putString(GOALS_KEY, goalsJson)
            .apply()
    }
    
    // Load goals
    fun loadGoals(): List<Goal> {
        val goalsJson = sharedPreferences.getString(GOALS_KEY, null)
        return if (goalsJson != null) {
            try {
                val type = object : TypeToken<List<Goal>>() {}.type
                gson.fromJson(goalsJson, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
    }
    
    // Add new goal
    fun addGoal(goal: Goal) {
        val currentGoals = loadGoals().toMutableList()
        val newId = if (currentGoals.isNotEmpty()) currentGoals.maxOf { it.id } + 1 else 1
        val newGoal = goal.copy(id = newId)
        currentGoals.add(newGoal)
        saveGoals(currentGoals)
    }
    
    // Update existing goal
    fun updateGoal(updatedGoal: Goal) {
        val currentGoals = loadGoals().toMutableList()
        val index = currentGoals.indexOfFirst { it.id == updatedGoal.id }
        if (index != -1) {
            currentGoals[index] = updatedGoal
            saveGoals(currentGoals)
        }
    }
    
    // Delete goal
    fun deleteGoal(goalId: Int) {
        val currentGoals = loadGoals().toMutableList()
        currentGoals.removeAll { it.id == goalId }
        saveGoals(currentGoals)
    }
    
    // Get goal by ID
    fun getGoalById(goalId: Int): Goal? {
        return loadGoals().find { it.id == goalId }
    }
    
    // Get current date in yyyy-MM-dd format
    fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }
    
    // Get current time in HH:mm format
    fun getCurrentTime(): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }
    
    // Get goals for today
    fun getTodaysGoals(): List<Goal> {
        val today = getCurrentDate()
        return loadGoals().filter { 
            it.startDate <= today && it.endDate >= today 
        }
    }
    
    // Get upcoming goals
    fun getUpcomingGoals(): List<Goal> {
        val today = getCurrentDate()
        return loadGoals().filter { it.startDate > today }
    }
    
    // Get completed goals
    fun getCompletedGoals(): List<Goal> {
        return loadGoals().filter { it.isCompleted }
    }
}



