package com.wellnest.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class UpcomingHabitsAdapter(
    private val habits: MutableList<UpcomingHabit>
) : RecyclerView.Adapter<UpcomingHabitsAdapter.HabitViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_upcoming_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        holder.bind(habit)
    }

    override fun getItemCount(): Int = habits.size

    fun updateHabits(newHabits: List<UpcomingHabit>) {
        habits.clear()
        habits.addAll(newHabits)
        notifyDataSetChanged()
    }

    class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: androidx.cardview.widget.CardView = itemView.findViewById(R.id.cardHabit)
        private val iconImageView: ImageView = itemView.findViewById(R.id.ivHabitIcon)
        private val titleTextView: TextView = itemView.findViewById(R.id.tvHabitTitle)
        private val categoryTextView: TextView = itemView.findViewById(R.id.tvHabitCategory)
        private val timeTextView: TextView = itemView.findViewById(R.id.tvHabitTime)

        fun bind(habit: UpcomingHabit) {
            titleTextView.text = habit.title
            categoryTextView.text = habit.category
            timeTextView.text = habit.time
            
            // Set icon
            iconImageView.setImageResource(habit.icon)
            
            // Set background color
            val backgroundColor = ContextCompat.getColor(itemView.context, habit.color)
            cardView.setCardBackgroundColor(backgroundColor)
        }
    }
}





