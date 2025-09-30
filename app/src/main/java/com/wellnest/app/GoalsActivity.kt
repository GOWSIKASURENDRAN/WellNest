package com.wellnest.app

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.wellnest.app.databinding.ActivityGoalsBinding
import java.text.SimpleDateFormat
import java.util.*

class GoalsActivity : BaseActivity() {
    
    private lateinit var binding: ActivityGoalsBinding
    private lateinit var goalDataManager: GoalDataManager
    private lateinit var goalsAdapter: GoalsAdapter
    private val goals = mutableListOf<Goal>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGoalsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Initialize goal data manager
        goalDataManager = GoalDataManager(this)
        
        // Setup navigation after setContentView
        setupNavigation()
        setToolbarTitle("Goals")
        
        // Set bottom navigation selected item
        if (bottomNav != null) {
            setBottomNavSelectedItem(R.id.nav_goals)
        }
        
        setupRecyclerView()
        setupClickListeners()
        loadGoals()
    }
    
    private fun setupRecyclerView() {
        goalsAdapter = GoalsAdapter(goals, { goal -> editGoal(goal) }, { goal -> deleteGoal(goal) })
        binding.recyclerViewGoals.apply {
            layoutManager = LinearLayoutManager(this@GoalsActivity)
            adapter = goalsAdapter
        }
    }
    
    private fun setupClickListeners() {
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }
        
        binding.ivAddGoal.setOnClickListener {
            showAddGoalDialog()
        }
    }
    
    private fun loadGoals() {
        goals.clear()
        val allGoals = goalDataManager.loadGoals()
        goals.addAll(allGoals.sortedByDescending { it.createdAt })
        goalsAdapter.notifyDataSetChanged()
        
        // Show/hide empty state
        binding.layoutEmptyState.visibility = if (goals.isEmpty()) View.VISIBLE else View.GONE
    }
    
    private fun showAddGoalDialog() {
        val dialog = AddEditGoalDialog.newInstance(
            goalDataManager = goalDataManager,
            onGoalSaved = { goal ->
                goals.add(0, goal) // Add to top
                goalsAdapter.notifyItemInserted(0)
                binding.layoutEmptyState.visibility = View.GONE
            }
        )
        dialog.show(supportFragmentManager, "AddGoalDialog")
    }
    
    private fun editGoal(goal: Goal) {
        val dialog = AddEditGoalDialog.newInstance(
            goalDataManager = goalDataManager,
            existingGoal = goal,
            onGoalSaved = { updatedGoal ->
                val index = goals.indexOfFirst { it.id == goal.id }
                if (index != -1) {
                    goals[index] = updatedGoal
                    goalsAdapter.notifyItemChanged(index)
                }
            }
        )
        dialog.show(supportFragmentManager, "EditGoalDialog")
    }
    
    private fun deleteGoal(goal: Goal) {
        AlertDialog.Builder(this)
            .setTitle("Delete Goal")
            .setMessage("Are you sure you want to delete '${goal.title}'?")
            .setPositiveButton("Delete") { _, _ ->
                goalDataManager.deleteGoal(goal.id)
                val index = goals.indexOf(goal)
                if (index != -1) {
                    goals.removeAt(index)
                    goalsAdapter.notifyItemRemoved(index)
                }
                // Show empty state if no goals left
                if (goals.isEmpty()) {
                    binding.layoutEmptyState.visibility = View.VISIBLE
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}

class GoalsAdapter(
    private val goals: MutableList<Goal>,
    private val onEditClick: (Goal) -> Unit,
    private val onDeleteClick: (Goal) -> Unit
) : RecyclerView.Adapter<GoalsAdapter.GoalViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_goal, parent, false)
        return GoalViewHolder(view)
    }

    override fun onBindViewHolder(holder: GoalViewHolder, position: Int) {
        val goal = goals[position]
        holder.bind(goal, onEditClick, onDeleteClick)
    }

    override fun getItemCount(): Int = goals.size

    class GoalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val iconImageView: ImageView = itemView.findViewById(R.id.ivGoalIcon)
        private val titleTextView: TextView = itemView.findViewById(R.id.tvGoalTitle)
        private val categoryTextView: TextView = itemView.findViewById(R.id.tvGoalCategory)
        private val descriptionTextView: TextView = itemView.findViewById(R.id.tvGoalDescription)
        private val startDateTextView: TextView = itemView.findViewById(R.id.tvStartDate)
        private val endDateTextView: TextView = itemView.findViewById(R.id.tvEndDate)
        private val timeTextView: TextView = itemView.findViewById(R.id.tvGoalTime)
        private val editButton: ImageView = itemView.findViewById(R.id.ivEditGoal)
        private val deleteButton: ImageView = itemView.findViewById(R.id.ivDeleteGoal)

        fun bind(
            goal: Goal,
            onEditClick: (Goal) -> Unit,
            onDeleteClick: (Goal) -> Unit
        ) {
            titleTextView.text = goal.title
            categoryTextView.text = goal.category
            startDateTextView.text = formatDate(goal.startDate)
            endDateTextView.text = formatDate(goal.endDate)
            timeTextView.text = "${goal.startTime} - ${goal.endTime}"
            
            // Set icon
            iconImageView.setImageResource(goal.icon)
            
            // Set description if available
            if (goal.description.isNotEmpty()) {
                descriptionTextView.text = goal.description
                descriptionTextView.visibility = View.VISIBLE
            } else {
                descriptionTextView.visibility = View.GONE
            }
            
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
            
            // Setup click listeners
            editButton.setOnClickListener { onEditClick(goal) }
            deleteButton.setOnClickListener { onDeleteClick(goal) }
        }
        
        private fun formatDate(dateString: String): String {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val outputFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
                val date = inputFormat.parse(dateString)
                outputFormat.format(date ?: Date())
            } catch (e: Exception) {
                dateString
            }
        }
    }
}
