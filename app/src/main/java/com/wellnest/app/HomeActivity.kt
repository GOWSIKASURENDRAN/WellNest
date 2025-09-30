package com.wellnest.app

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.wellnest.app.databinding.ActivityHomeBinding

class HomeActivity : BaseActivity() {
    
    private lateinit var binding: ActivityHomeBinding
    private lateinit var ongoingGoalsAdapter: OngoingGoalsAdapter
    private lateinit var goalDataManager: GoalDataManager
    private val ongoingGoals = mutableListOf<OngoingGoal>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Initialize goal data manager
        goalDataManager = GoalDataManager(this)
        
        // Setup navigation after setContentView
        setupNavigation()
        setToolbarTitle("WellNest")
        
        // Only set bottom nav selected item if bottomNav is not null
        if (bottomNav != null) {
            setBottomNavSelectedItem(R.id.nav_home)
        }
        
        setupRecyclerView()
        setupClickListeners()
        updateMainGoal()
    }
    
    override fun onResume() {
        super.onResume()
        loadOngoingGoals()
    }
    
    private fun setupRecyclerView() {
        ongoingGoalsAdapter = OngoingGoalsAdapter(ongoingGoals)
        binding.recyclerViewOngoingGoals.apply {
            layoutManager = LinearLayoutManager(this@HomeActivity)
            adapter = ongoingGoalsAdapter
        }
    }
    
    private fun loadOngoingGoals() {
        ongoingGoals.clear()
        // Load from persistent storage
        val savedGoals = goalDataManager.loadGoals()
        val todayGoals = savedGoals.filter { goal ->
            goal.startDate <= goalDataManager.getCurrentDate() && 
            goal.endDate >= goalDataManager.getCurrentDate()
        }
        
        // Convert Goal to OngoingGoal for display
        val ongoingGoalsList = todayGoals.map { goal ->
            OngoingGoal(
                id = goal.id,
                title = goal.title,
                time = "${goal.startTime} - ${goal.endTime}",
                category = goal.category,
                icon = goal.icon
            )
        }
        
        // If no saved goals, show sample goals
        if (ongoingGoalsList.isEmpty()) {
            ongoingGoals.addAll(getSampleOngoingGoals())
        } else {
            ongoingGoals.addAll(ongoingGoalsList)
        }
        
        ongoingGoalsAdapter.notifyDataSetChanged()
    }
    
    private fun getSampleOngoingGoals(): List<OngoingGoal> {
        return listOf(
            // Stay fit and healthy activities
            OngoingGoal(
                id = 1,
                title = "Drink water",
                time = "08:00 am - 10:00 pm",
                category = "Health",
                icon = R.drawable.ic_water
            ),
            OngoingGoal(
                id = 2,
                title = "Exercise",
                time = "07:00 am - 08:00 am",
                category = "Fitness",
                icon = R.drawable.ic_fitness
            ),
            OngoingGoal(
                id = 3,
                title = "Eat Clean",
                time = "12:00 pm - 08:00 pm",
                category = "Health",
                icon = R.drawable.ic_leaf_wellness
            ),
            // Start my own business activities
            OngoingGoal(
                id = 4,
                title = "Call Clients",
                time = "10:00 am - 12:00 pm",
                category = "Work",
                icon = R.drawable.ic_work
            ),
            OngoingGoal(
                id = 5,
                title = "Review my week",
                time = "06:00 pm - 07:00 pm",
                category = "Work",
                icon = R.drawable.ic_book
            ),
            OngoingGoal(
                id = 6,
                title = "Read 200 pages",
                time = "08:00 pm - 10:00 pm",
                category = "Learning",
                icon = R.drawable.ic_learning
            )
        )
    }
    
    private fun setupClickListeners() {
        // Main goal card click
        binding.cardMainGoal.setOnClickListener {
            startActivity(Intent(this, HydrationActivity::class.java))
        }
        
        // Profile avatar click
        binding.ivProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        
        // Menu click
        binding.ivMenu.setOnClickListener {
            // Open navigation drawer or settings
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        
    }
    
    private fun updateMainGoal() {
        // Update the main goal progress
        binding.circularProgressView.setProgress(75f)
        binding.tvGoalTitle.text = "Stay fit and healthy"
        binding.tvGoalTime.text = "07:00 am - 10:00 pm"
    }
    
    
}

