package com.wellnest.app

import android.os.Bundle
import androidx.recyclerview.widget.GridLayoutManager
import com.wellnest.app.databinding.ActivityUpcomingHabitsBinding
import java.text.SimpleDateFormat
import java.util.*

class UpcomingHabitsActivity : BaseActivity() {
    
    private lateinit var binding: ActivityUpcomingHabitsBinding
    private lateinit var habitsAdapter: UpcomingHabitsAdapter
    private val habitsList = mutableListOf<UpcomingHabit>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUpcomingHabitsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupNavigation()
        setToolbarTitle("Upcoming Habits")
        
        if (bottomNav != null) {
            setBottomNavSelectedItem(R.id.nav_hydration)
        }
        
        setupRecyclerView()
        loadHabits()
        setupClickListeners()
    }
    
    private fun setupRecyclerView() {
        habitsAdapter = UpcomingHabitsAdapter(habitsList)
        binding.recyclerViewHabits.apply {
            layoutManager = GridLayoutManager(this@UpcomingHabitsActivity, 2)
            adapter = habitsAdapter
        }
    }
    
    private fun setupClickListeners() {
        binding.btnHabits.setOnClickListener {
            // Switch to habits view
            binding.btnHabits.isSelected = true
            binding.btnTasks.isSelected = false
            loadHabits()
        }
        
        binding.btnTasks.setOnClickListener {
            // Switch to tasks view
            binding.btnHabits.isSelected = false
            binding.btnTasks.isSelected = true
            loadTasks()
        }
    }
    
    private fun loadHabits() {
        habitsList.clear()
        habitsList.addAll(getSampleHabits())
        habitsAdapter.notifyDataSetChanged()
    }
    
    private fun loadTasks() {
        habitsList.clear()
        habitsList.addAll(getSampleTasks())
        habitsAdapter.notifyDataSetChanged()
    }
    
    private fun getSampleHabits(): List<UpcomingHabit> {
        return listOf(
            UpcomingHabit(
                id = 1,
                title = "Don't smoke",
                category = "Health",
                color = R.color.light_blue,
                icon = R.drawable.ic_no_smoking,
                time = "06:00 am - 10:00 am"
            ),
            UpcomingHabit(
                id = 2,
                title = "Morning exercise",
                category = "Meditation",
                color = R.color.light_purple,
                icon = R.drawable.ic_meditation,
                time = "07:00 am - 08:00 am"
            ),
            UpcomingHabit(
                id = 3,
                title = "Get outside",
                category = "Adventure",
                color = R.color.light_green,
                icon = R.drawable.ic_nature,
                time = "09:00 am - 10:00 am"
            ),
            UpcomingHabit(
                id = 4,
                title = "Glass of water",
                category = "Health",
                color = R.color.light_pink,
                icon = R.drawable.ic_water_glass,
                time = "Every 2 hours"
            )
        )
    }
    
    private fun getSampleTasks(): List<UpcomingHabit> {
        return listOf(
            UpcomingHabit(
                id = 5,
                title = "Complete project",
                category = "Work",
                color = R.color.light_blue,
                icon = R.drawable.ic_work,
                time = "10:00 am - 12:00 pm"
            ),
            UpcomingHabit(
                id = 6,
                title = "Grocery shopping",
                category = "Personal",
                color = R.color.light_green,
                icon = R.drawable.ic_shopping,
                time = "02:00 pm - 03:00 pm"
            ),
            UpcomingHabit(
                id = 7,
                title = "Call family",
                category = "Social",
                color = R.color.light_purple,
                icon = R.drawable.ic_phone,
                time = "07:00 pm - 08:00 pm"
            ),
            UpcomingHabit(
                id = 8,
                title = "Read book",
                category = "Learning",
                color = R.color.light_orange,
                icon = R.drawable.ic_book,
                time = "08:00 pm - 09:00 pm"
            )
        )
    }
}

data class UpcomingHabit(
    val id: Int,
    val title: String,
    val category: String,
    val color: Int,
    val icon: Int,
    val time: String
)





