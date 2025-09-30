package com.wellnest.app

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.wellnest.app.databinding.ActivityDailyHabitBinding
import com.wellnest.app.databinding.DialogAddHabitBinding
import com.wellnest.app.databinding.DialogEditHabitBinding

class DailyHabitActivity : BaseActivity() {
    
    private lateinit var binding: ActivityDailyHabitBinding
    private lateinit var habitAdapter: HabitAdapter
    private lateinit var habitDataManager: HabitDataManager
    private val habits = mutableListOf<Habit>()
    private var nextHabitId = 1
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDailyHabitBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Initialize data manager
        habitDataManager = HabitDataManager(this)
        
        // Clear duplicates on first load (one-time cleanup)
        clearDuplicatesIfNeeded()
        
        // Setup navigation after setContentView
        setupNavigation()
        setToolbarTitle("Daily Habits")
        
        // Only set bottom nav selected item if bottomNav is not null
        if (bottomNav != null) {
        setBottomNavSelectedItem(R.id.nav_habits)
        }
        
        setupRecyclerView()
        setupClickListeners()
        loadHabits()
        updateProgress()
    }
    
    private fun setupRecyclerView() {
        try {
            habitAdapter = HabitAdapter(
                habits = habits,
                onHabitToggle = { habit, isCompleted ->
                    updateHabitCompletion(habit, isCompleted)
                },
                onHabitEdit = { habit ->
                    showEditHabitDialog(habit)
                },
                onHabitDelete = { habit ->
                    showDeleteHabitDialog(habit)
                }
            )
            
            binding.recyclerViewHabits.apply {
                layoutManager = LinearLayoutManager(this@DailyHabitActivity)
                adapter = habitAdapter
            }
        } catch (e: Exception) {
            android.util.Log.e("Habits", "Error setting up RecyclerView: ${e.message}")
            Toast.makeText(this, "Error setting up habits list", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun setupClickListeners() {
        // Add click listener for FAB
        binding.fabAddHabit.setOnClickListener {
            showAddHabitDialog()
        }
        
        // Add long click listener for FAB to clear duplicates (temporary debug feature)
        binding.fabAddHabit.setOnLongClickListener {
            clearAllDuplicates()
            true
        }
        
        // Add long click listener for progress text to show completed tasks options
        binding.tvProgress.setOnLongClickListener {
            showCompletedTasksOptions()
            true
        }
    }
    
    private fun loadHabits() {
        try {
            val savedHabits = habitDataManager.loadHabits()
            android.util.Log.d("Habits", "Loaded ${savedHabits.size} habits from storage")
            
            habits.clear()
            
            // Remove duplicates and add to habits list
            val uniqueHabits = habitDataManager.removeDuplicateHabits(savedHabits)
            android.util.Log.d("Habits", "After removing duplicates: ${uniqueHabits.size} habits")
            
            habits.addAll(uniqueHabits)
            
            // Update next ID
            nextHabitId = if (habits.isNotEmpty()) habits.maxOf { it.id } + 1 else 1
            
            // Load today's progress
            val today = habitDataManager.getCurrentDate()
            val completedHabitIds = habitDataManager.loadDailyProgress(today)
            
            // Update habit completion status based on today's progress
            habits.forEach { habit ->
                val isCompleted = completedHabitIds.contains(habit.id)
                if (habit.isCompleted != isCompleted) {
                    val updatedHabit = habit.copy(isCompleted = isCompleted)
                    val index = habits.indexOfFirst { it.id == habit.id }
                    if (index != -1) {
                        habits[index] = updatedHabit
                    }
                }
            }
            
            habitAdapter.notifyDataSetChanged()
            updateProgress()
            
            // Save the cleaned habits back to remove duplicates permanently
            if (uniqueHabits.size != savedHabits.size) {
                habitDataManager.saveHabits(uniqueHabits)
                android.util.Log.d("Habits", "Removed ${savedHabits.size - uniqueHabits.size} duplicate habits")
            }
        } catch (e: Exception) {
            android.util.Log.e("Habits", "Error loading habits: ${e.message}")
            Toast.makeText(this, "Error loading habits", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun updateHabitCompletion(habit: Habit, isCompleted: Boolean) {
        try {
            val updatedHabit = habit.copy(isCompleted = isCompleted)
            val index = habits.indexOfFirst { it.id == habit.id }
            if (index != -1) {
                habits[index] = updatedHabit
                habitAdapter.updateHabit(updatedHabit)
                
                // Save to SharedPreferences
                habitDataManager.saveHabits(habits)
                saveTodayProgress()
                
                // Show feedback
                val message = if (isCompleted) {
                    "Great job! Keep it up! 💪"
                } else {
                    "Habit unchecked"
                }
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                
                updateProgress()
            }
        } catch (e: Exception) {
            android.util.Log.e("Habits", "Error updating habit: ${e.message}")
            Toast.makeText(this, "Error updating habit", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun saveTodayProgress() {
        val completedHabitIds = habits.filter { it.isCompleted }.map { it.id }
        val today = habitDataManager.getCurrentDate()
        habitDataManager.saveDailyProgress(today, completedHabitIds)
    }
    
    private fun showAddHabitDialog() {
        val dialogBinding = DialogAddHabitBinding.inflate(LayoutInflater.from(this))
        
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .setCancelable(true)
            .create()
        
        dialogBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }
        
        dialogBinding.btnAdd.setOnClickListener {
            val title = dialogBinding.etHabitTitle.text.toString().trim()
            val description = dialogBinding.etHabitDescription.text.toString().trim()
            
            if (title.isNotEmpty()) {
                // Check for duplicate habit title
                val existingHabit = habits.find { 
                    it.title.lowercase().trim() == title.lowercase().trim() 
                }
                
                if (existingHabit != null) {
                    Toast.makeText(this, "Habit '$title' already exists!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                
                val newHabit = Habit(
                    id = nextHabitId++,
                    title = title,
                    description = description.ifEmpty { "No description" },
                    isCompleted = false,
                    iconRes = R.drawable.ic_habit
                )
                
                // Add to local list and update adapter
                habits.add(newHabit)
                habitAdapter.notifyItemInserted(habits.size - 1)
                habitDataManager.saveHabits(habits)
                updateProgress()
                
                Toast.makeText(this, "Habit added successfully!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Please enter a habit title", Toast.LENGTH_SHORT).show()
            }
        }
        
        dialog.show()
    }
    
    private fun showEditHabitDialog(habit: Habit) {
        val dialogBinding = DialogEditHabitBinding.inflate(LayoutInflater.from(this))
        
        // Pre-fill with current habit data
        dialogBinding.etHabitTitle.setText(habit.title)
        dialogBinding.etHabitDescription.setText(habit.description)
        
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .setCancelable(true)
            .create()
        
        dialogBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }
        
        dialogBinding.btnSave.setOnClickListener {
            val title = dialogBinding.etHabitTitle.text.toString().trim()
            val description = dialogBinding.etHabitDescription.text.toString().trim()
            
            if (title.isNotEmpty()) {
                val updatedHabit = habit.copy(
                    title = title,
                    description = description.ifEmpty { "No description" }
                )
                
                val index = habits.indexOfFirst { it.id == habit.id }
                if (index != -1) {
                    habits[index] = updatedHabit
                    habitAdapter.updateHabit(updatedHabit)
                    habitDataManager.saveHabits(habits)
                    
                    Toast.makeText(this, "Habit updated successfully!", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
            } else {
                Toast.makeText(this, "Please enter a habit title", Toast.LENGTH_SHORT).show()
            }
        }
        
        dialog.show()
    }
    
    private fun showDeleteHabitDialog(habit: Habit) {
        AlertDialog.Builder(this)
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete '${habit.title}'?")
            .setPositiveButton("Delete") { _, _ ->
                habits.removeAll { it.id == habit.id }
                habitAdapter.removeHabit(habit)
                habitDataManager.saveHabits(habits)
                saveTodayProgress()
                updateProgress()
                Toast.makeText(this, "Habit deleted successfully!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun updateProgress() {
        val completedHabits = habits.count { it.isCompleted }
        val totalHabits = habits.size
        val progress = if (totalHabits > 0) (completedHabits * 100) / totalHabits else 0
        
        binding.progressBarHabits.progress = progress
        binding.tvProgress.text = "$completedHabits/$totalHabits habits completed"
    }
    
    private fun clearDuplicatesIfNeeded() {
        try {
            val savedHabits = habitDataManager.loadHabits()
            val uniqueHabits = habitDataManager.removeDuplicateHabits(savedHabits)
            
            if (savedHabits.size != uniqueHabits.size) {
                android.util.Log.d("Habits", "Found ${savedHabits.size - uniqueHabits.size} duplicates, cleaning up...")
                habitDataManager.saveHabits(uniqueHabits)
                android.widget.Toast.makeText(this, "Removed ${savedHabits.size - uniqueHabits.size} duplicate habits", android.widget.Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            android.util.Log.e("Habits", "Error clearing duplicates: ${e.message}")
        }
    }
    
    private fun clearAllDuplicates() {
        try {
            val savedHabits = habitDataManager.loadHabits()
            val uniqueHabits = habitDataManager.removeDuplicateHabits(savedHabits)
            
            android.util.Log.d("Habits", "Before cleanup: ${savedHabits.size} habits")
            android.util.Log.d("Habits", "After cleanup: ${uniqueHabits.size} habits")
            
            // Save the cleaned habits
            habitDataManager.saveHabits(uniqueHabits)
            
            // Reload the habits list
            loadHabits()
            
            val removedCount = savedHabits.size - uniqueHabits.size
            android.widget.Toast.makeText(this, "Cleared $removedCount duplicate habits", android.widget.Toast.LENGTH_LONG).show()
            
        } catch (e: Exception) {
            android.util.Log.e("Habits", "Error clearing all duplicates: ${e.message}")
            android.widget.Toast.makeText(this, "Error clearing duplicates", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showCompletedTasksOptions() {
        val completedHabits = habits.filter { it.isCompleted }
        
        if (completedHabits.isEmpty()) {
            android.widget.Toast.makeText(this, "No completed tasks to manage", android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        
        val options = arrayOf(
            "Delete All Completed Tasks (${completedHabits.size})",
            "View Completed Tasks",
            "Cancel"
        )
        
        AlertDialog.Builder(this)
            .setTitle("Manage Completed Tasks")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showDeleteAllCompletedDialog(completedHabits)
                    1 -> showCompletedTasksList(completedHabits)
                    2 -> { /* Cancel - do nothing */ }
                }
            }
            .show()
    }
    
    private fun showDeleteAllCompletedDialog(completedHabits: List<Habit>) {
        AlertDialog.Builder(this)
            .setTitle("Delete All Completed Tasks")
            .setMessage("Are you sure you want to delete ${completedHabits.size} completed tasks? This action cannot be undone.")
            .setPositiveButton("Delete All") { _, _ ->
                deleteAllCompletedTasks(completedHabits)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun deleteAllCompletedTasks(completedHabits: List<Habit>) {
        try {
            // Remove completed habits from the list
            habits.removeAll { it.isCompleted }
            
            // Update adapter
            habitAdapter.notifyDataSetChanged()
            
            // Save updated habits
            habitDataManager.saveHabits(habits)
            
            // Update progress
            updateProgress()
            
            // Save today's progress (remove completed habit IDs)
            val today = habitDataManager.getCurrentDate()
            val completedHabitIds = habits.filter { it.isCompleted }.map { it.id }
            habitDataManager.saveDailyProgress(today, completedHabitIds)
            
            android.widget.Toast.makeText(this, "Deleted ${completedHabits.size} completed tasks", android.widget.Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            android.util.Log.e("Habits", "Error deleting completed tasks: ${e.message}")
            android.widget.Toast.makeText(this, "Error deleting completed tasks", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showCompletedTasksList(completedHabits: List<Habit>) {
        val habitTitles = completedHabits.map { it.title }.toTypedArray()
        
        AlertDialog.Builder(this)
            .setTitle("Completed Tasks (${completedHabits.size})")
            .setItems(habitTitles) { _, which ->
                val selectedHabit = completedHabits[which]
                showIndividualDeleteDialog(selectedHabit)
            }
            .setNegativeButton("Close", null)
            .show()
    }
    
    private fun showIndividualDeleteDialog(habit: Habit) {
        AlertDialog.Builder(this)
            .setTitle("Delete Completed Task")
            .setMessage("Delete '${habit.title}'? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                deleteIndividualCompletedTask(habit)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun deleteIndividualCompletedTask(habit: Habit) {
        try {
            // Remove the specific habit
            habits.removeAll { it.id == habit.id }
            
            // Update adapter
            habitAdapter.notifyDataSetChanged()
            
            // Save updated habits
            habitDataManager.saveHabits(habits)
            
            // Update progress
            updateProgress()
            
            // Save today's progress (remove this habit's ID if it was completed)
            val today = habitDataManager.getCurrentDate()
            val completedHabitIds = habits.filter { it.isCompleted }.map { it.id }
            habitDataManager.saveDailyProgress(today, completedHabitIds)
            
            android.widget.Toast.makeText(this, "Deleted '${habit.title}'", android.widget.Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            android.util.Log.e("Habits", "Error deleting individual task: ${e.message}")
            android.widget.Toast.makeText(this, "Error deleting task", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}