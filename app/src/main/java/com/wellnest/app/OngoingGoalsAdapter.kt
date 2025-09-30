package com.wellnest.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class OngoingGoalsAdapter(
    private val goals: MutableList<OngoingGoal>
) : RecyclerView.Adapter<OngoingGoalsAdapter.GoalViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ongoing_goal, parent, false)
        return GoalViewHolder(view)
    }

    override fun onBindViewHolder(holder: GoalViewHolder, position: Int) {
        val goal = goals[position]
        holder.bind(goal)
    }

    override fun getItemCount(): Int = goals.size

    fun updateGoals(newGoals: List<OngoingGoal>) {
        goals.clear()
        goals.addAll(newGoals)
        notifyDataSetChanged()
    }


    class GoalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val iconImageView: ImageView = itemView.findViewById(R.id.ivGoalIcon)
        private val titleTextView: TextView = itemView.findViewById(R.id.tvGoalTitle)
        private val timeTextView: TextView = itemView.findViewById(R.id.tvGoalTime)
        private val categoryTextView: TextView = itemView.findViewById(R.id.tvCategoryTag)
        fun bind(goal: OngoingGoal) {
            titleTextView.text = goal.title
            timeTextView.text = goal.time
            categoryTextView.text = goal.category
            
            // Set icon
            iconImageView.setImageResource(goal.icon)
            
            // Set background color based on category
            val backgroundColor = when (goal.category) {
                "Health" -> R.color.light_blue
                "Fitness" -> R.color.light_green
                "Work" -> R.color.light_orange
                "Learning" -> R.color.light_purple
                "Meditation" -> R.color.light_purple
                "Adventure" -> R.color.light_green
                "Social" -> R.color.light_blue
                "Personal" -> R.color.light_gray
                else -> R.color.light_gray
            }
            
            iconImageView.setBackgroundColor(
                ContextCompat.getColor(itemView.context, backgroundColor)
            )
        }
    }
}

data class OngoingGoal(
    val id: Int,
    val title: String,
    val time: String,
    val category: String,
    val icon: Int
)


