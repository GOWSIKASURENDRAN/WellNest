package com.wellnest.app

import android.app.DatePickerDialog
import android.app.Dialog
import android.app.TimePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.wellnest.app.databinding.DialogAddEditGoalBinding
import java.text.SimpleDateFormat
import java.util.*

class AddEditGoalDialog : DialogFragment() {
    
    private var _binding: DialogAddEditGoalBinding? = null
    private val binding get() = _binding!!
    
    private var goalDataManager: GoalDataManager? = null
    private var existingGoal: Goal? = null
    private var onGoalSaved: ((Goal) -> Unit)? = null
    
    // Category data
    private val categories = listOf(
        "Health" to R.drawable.ic_no_smoking,
        "Meditation" to R.drawable.ic_meditation,
        "Adventure" to R.drawable.ic_nature,
        "Work" to R.drawable.ic_work,
        "Fitness" to R.drawable.ic_fitness,
        "Learning" to R.drawable.ic_learning,
        "Social" to R.drawable.ic_social,
        "Personal" to R.drawable.ic_personal
    )
    
    private var selectedCategoryIndex = 0
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    
    companion object {
        fun newInstance(
            goalDataManager: GoalDataManager,
            existingGoal: Goal? = null,
            onGoalSaved: (Goal) -> Unit
        ): AddEditGoalDialog {
            return AddEditGoalDialog().apply {
                this.goalDataManager = goalDataManager
                this.existingGoal = existingGoal
                this.onGoalSaved = onGoalSaved
            }
        }
    }
    
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogAddEditGoalBinding.inflate(LayoutInflater.from(context))
        
        setupUI()
        setupClickListeners()
        loadExistingGoal()
        
        return AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .create()
    }
    
    private fun setupUI() {
        // Setup category spinner
        val categoryNames = categories.map { it.first }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categoryNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter
        
        // Set default values
        val today = goalDataManager?.getCurrentDate() ?: getCurrentDate()
        val currentTime = goalDataManager?.getCurrentTime() ?: getCurrentTime()
        
        binding.etStartDate.setText(today)
        binding.etEndDate.setText(today)
        binding.etStartTime.setText(currentTime)
        binding.etEndTime.setText(currentTime)
        
        // Update title
        binding.tvDialogTitle.text = if (existingGoal != null) "Edit Goal" else "Add New Goal"
        binding.btnSave.text = if (existingGoal != null) "Update Goal" else "Save Goal"
    }
    
    private fun setupClickListeners() {
        // Category selection
        binding.spinnerCategory.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedCategoryIndex = position
                binding.ivCategoryIcon.setImageResource(categories[position].second)
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
        
        // Date pickers
        binding.etStartDate.setOnClickListener { showDatePicker { date -> binding.etStartDate.setText(date) } }
        binding.etEndDate.setOnClickListener { showDatePicker { date -> binding.etEndDate.setText(date) } }
        
        // Time pickers
        binding.etStartTime.setOnClickListener { showTimePicker { time -> binding.etStartTime.setText(time) } }
        binding.etEndTime.setOnClickListener { showTimePicker { time -> binding.etEndTime.setText(time) } }
        
        // Action buttons
        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnSave.setOnClickListener { saveGoal() }
    }
    
    private fun loadExistingGoal() {
        existingGoal?.let { goal ->
            binding.etGoalTitle.setText(goal.title)
            binding.etGoalDescription.setText(goal.description)
            binding.etStartDate.setText(goal.startDate)
            binding.etEndDate.setText(goal.endDate)
            binding.etStartTime.setText(goal.startTime)
            binding.etEndTime.setText(goal.endTime)
            
            // Set category
            val categoryIndex = categories.indexOfFirst { it.first == goal.category }
            if (categoryIndex != -1) {
                binding.spinnerCategory.setSelection(categoryIndex)
                selectedCategoryIndex = categoryIndex
            }
        }
    }
    
    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val selectedDate = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth)
                }
                val dateString = dateFormat.format(selectedDate.time)
                onDateSelected(dateString)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }
    
    private fun showTimePicker(onTimeSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val timePickerDialog = TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                val selectedTime = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hourOfDay)
                    set(Calendar.MINUTE, minute)
                }
                val timeString = timeFormat.format(selectedTime.time)
                onTimeSelected(timeString)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        )
        timePickerDialog.show()
    }
    
    private fun saveGoal() {
        val title = binding.etGoalTitle.text.toString().trim()
        val description = binding.etGoalDescription.text.toString().trim()
        val startDate = binding.etStartDate.text.toString().trim()
        val endDate = binding.etEndDate.text.toString().trim()
        val startTime = binding.etStartTime.text.toString().trim()
        val endTime = binding.etEndTime.text.toString().trim()
        
        // Validation
        if (title.isEmpty()) {
            Toast.makeText(context, "Please enter a goal title", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (startDate.isEmpty() || endDate.isEmpty()) {
            Toast.makeText(context, "Please select start and end dates", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (startTime.isEmpty() || endTime.isEmpty()) {
            Toast.makeText(context, "Please select start and end times", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Validate date range
        if (startDate > endDate) {
            Toast.makeText(context, "End date must be after start date", Toast.LENGTH_SHORT).show()
            return
        }
        
        val selectedCategory = categories[selectedCategoryIndex]
        val goal = Goal(
            id = existingGoal?.id ?: 0,
            title = title,
            description = description,
            category = selectedCategory.first,
            icon = selectedCategory.second,
            startDate = startDate,
            endDate = endDate,
            startTime = startTime,
            endTime = endTime,
            isCompleted = existingGoal?.isCompleted ?: false
        )
        
        // Save goal
        goalDataManager?.let { manager ->
            if (existingGoal != null) {
                manager.updateGoal(goal)
                Toast.makeText(context, "Goal updated successfully", Toast.LENGTH_SHORT).show()
            } else {
                manager.addGoal(goal)
                Toast.makeText(context, "Goal added successfully", Toast.LENGTH_SHORT).show()
            }
            onGoalSaved?.invoke(goal)
        }
        
        dismiss()
    }
    
    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }
    
    private fun getCurrentTime(): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}



