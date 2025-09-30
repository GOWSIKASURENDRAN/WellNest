package com.wellnest.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.wellnest.app.databinding.ItemHabitBinding

class HabitAdapter(
    private val habits: MutableList<Habit>,
    private val onHabitToggle: (Habit, Boolean) -> Unit,
    private val onHabitEdit: (Habit) -> Unit,
    private val onHabitDelete: (Habit) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    class HabitViewHolder(private val binding: ItemHabitBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(habit: Habit, onToggle: (Habit, Boolean) -> Unit, onEdit: (Habit) -> Unit, onDelete: (Habit) -> Unit) {
            binding.tvHabitTitle.text = habit.title
            binding.tvHabitDescription.text = habit.description
            binding.cbHabitCompleted.isChecked = habit.isCompleted
            
            // Set icon safely
            try {
                binding.ivHabitIcon.setImageResource(habit.iconRes)
            } catch (e: Exception) {
                // Fallback to default icon if resource not found
                binding.ivHabitIcon.setImageResource(R.drawable.ic_habit)
            }
            
            // Handle checkbox toggle
            binding.cbHabitCompleted.setOnCheckedChangeListener { _, isChecked ->
                onToggle(habit, isChecked)
            }
            
            // Handle long click for edit/delete options
            binding.root.setOnLongClickListener {
                showHabitOptions(habit, onEdit, onDelete)
                true
            }
        }
        
        private fun showHabitOptions(habit: Habit, onEdit: (Habit) -> Unit, onDelete: (Habit) -> Unit) {
            // This will be handled by the activity
            // For now, we'll use a simple approach
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val binding = ItemHabitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HabitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(habits[position], onHabitToggle, onHabitEdit, onHabitDelete)
    }

    override fun getItemCount(): Int = habits.size

    fun updateHabit(habit: Habit) {
        val index = habits.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            habits[index] = habit
            notifyItemChanged(index)
        }
    }
    
    // Removed addHabit method to prevent duplication
    // Use updateHabits() or notifyItemInserted() directly instead
    
    fun removeHabit(habit: Habit) {
        val index = habits.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            habits.removeAt(index)
            notifyItemRemoved(index)
        }
    }
    
    fun updateHabits(newHabits: List<Habit>) {
        habits.clear()
        habits.addAll(newHabits)
        notifyDataSetChanged()
    }
}