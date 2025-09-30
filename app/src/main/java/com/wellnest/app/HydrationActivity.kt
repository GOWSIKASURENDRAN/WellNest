package com.wellnest.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.wellnest.app.databinding.ActivityHydrationBinding
import java.text.SimpleDateFormat
import java.util.*

class HydrationActivity : BaseActivity() {
    
    private lateinit var binding: ActivityHydrationBinding
    private lateinit var hydrationDataManager: HydrationDataManager
    private lateinit var hydrationAdapter: HydrationAdapter
    private lateinit var alarmManager: AlarmManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHydrationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Setup navigation after setContentView
        setupNavigation()
        setToolbarTitle("Hydration Tracker")
        
        // Only set bottom nav selected item if bottomNav is not null
        if (bottomNav != null) {
        setBottomNavSelectedItem(R.id.nav_hydration)
        }
        
        initializeComponents()
        setupRecyclerView()
        setupClickListeners()
        loadHydrationData()
        updateUI()
        
        // Remove any existing duplicates
        hydrationDataManager.removeDuplicateEntries()
    }
    
    private fun initializeComponents() {
        hydrationDataManager = HydrationDataManager(this)
        alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
    }
    
    private fun setupRecyclerView() {
        hydrationAdapter = HydrationAdapter(mutableListOf())
        binding.recyclerViewHydration.apply {
            layoutManager = LinearLayoutManager(this@HydrationActivity)
            adapter = hydrationAdapter
        }
    }
    
    private fun setupClickListeners() {
        // Quick add buttons
        binding.btnAdd100ml.setOnClickListener { addHydration(100) }
        binding.btnAdd250ml.setOnClickListener { addHydration(250) }
        binding.btnAdd500ml.setOnClickListener { addHydration(500) }
        
        // Complete task button
        binding.btnCompleteTask.setOnClickListener { completeTask() }
        
        // Navigation buttons
        binding.btnUpcomingHabits.setOnClickListener { 
            startActivity(Intent(this, UpcomingHabitsActivity::class.java))
        }
        
        binding.btnProgressTracking.setOnClickListener { 
            startActivity(Intent(this, ProgressTrackingActivity::class.java))
        }
        
        // Social share button
        binding.ivSocialShare.setOnClickListener { shareProgress() }
        
        // Long press on main goal card to clear today's entries (for testing)
        binding.cardMainGoal.setOnLongClickListener {
            android.app.AlertDialog.Builder(this)
                .setTitle("Clear Today's Entries")
                .setMessage("Are you sure you want to clear all today's hydration entries?")
                .setPositiveButton("Yes") { _, _ ->
                    hydrationDataManager.clearTodaysEntries()
                    updateUI()
                    android.widget.Toast.makeText(this, "Today's entries cleared!", android.widget.Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("No", null)
                .show()
            true
        }
    }
    
    private var lastClickTime = 0L
    private val clickDebounceTime = 1000L // 1 second debounce
    
    private fun addHydration(amount: Int) {
        val currentTime = System.currentTimeMillis()
        
        // Prevent rapid double clicks
        if (currentTime - lastClickTime < clickDebounceTime) {
            android.util.Log.d("HydrationActivity", "Click debounced - too soon after last click")
            return
        }
        
        lastClickTime = currentTime
        
        android.util.Log.d("HydrationActivity", "Adding hydration: $amount ml")
        
        hydrationDataManager.addHydrationEntry(amount)
        updateUI()
        Toast.makeText(this, "Added $amount ml of water!", Toast.LENGTH_SHORT).show()
    }
    
    private fun completeTask() {
        val totalHydration = hydrationDataManager.getTodaysTotalHydration()
        val dailyGoal = hydrationDataManager.getDailyGoal()
        
        if (totalHydration >= dailyGoal) {
            Toast.makeText(this, "Congratulations! You've completed your daily hydration goal!", Toast.LENGTH_LONG).show()
            // Mark task as completed
            hydrationDataManager.markTaskCompleted()
        } else {
            val remaining = dailyGoal - totalHydration
            Toast.makeText(this, "You need $remaining ml more to complete your goal!", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun shareProgress() {
        val totalHydration = hydrationDataManager.getTodaysTotalHydration()
        val dailyGoal = hydrationDataManager.getDailyGoal()
        val progress = hydrationDataManager.getHydrationProgress()
        
        val shareText = "I've consumed $totalHydration ml of water today! That's $progress% of my daily goal of $dailyGoal ml. Stay hydrated! 💧 #WellNest #Hydration"
        
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }
        startActivity(Intent.createChooser(shareIntent, "Share your hydration progress"))
    }
    
    // Settings functionality removed as it's not part of the new goal detail design
    // Users can adjust settings through the main settings activity if needed
    
    private fun setupHydrationReminder() {
        val intent = Intent(this, HydrationReminder::class.java)
        intent.action = HydrationReminder.ACTION_DRINK_WATER
        
        val pendingIntent = PendingIntent.getBroadcast(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val intervalMillis = hydrationDataManager.getReminderInterval() * 60 * 1000L
        
        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + intervalMillis,
            intervalMillis,
            pendingIntent
        )
    }
    
    private fun cancelHydrationReminder() {
        val intent = Intent(this, HydrationReminder::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
    
    private fun loadHydrationData() {
        val todaysEntries = hydrationDataManager.getTodaysHydrationEntries()
        hydrationAdapter.updateHydrationEntries(todaysEntries.reversed()) // Show newest first
        updateUI()
    }
    
    private fun updateUI() {
        val totalHydration = hydrationDataManager.getTodaysTotalHydration()
        val dailyGoal = hydrationDataManager.getDailyGoal()
        val progress = hydrationDataManager.getHydrationProgress()
        
        // Update circular progress
        binding.circularProgressView.setProgress(progress.toFloat())
        
        // Update goal title and time
        binding.tvGoalTitle.text = "Drink ${dailyGoal/250} cups water"
        binding.tvGoalTime.text = "06:00 am - 06:00 pm"
        
        // Update current date
        val currentDate = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault()).format(Date())
        binding.tvCurrentDateTime.text = currentDate
        
        // Update progress cards
        updateProgressCards(progress)
        
        // Update recent entries
        val todaysEntries = hydrationDataManager.getTodaysHydrationEntries()
        hydrationAdapter.updateHydrationEntries(todaysEntries.reversed())
    }
    
    private fun updateProgressCards(progress: Int) {
        // Update progress task percentage (simulate based on hydration progress)
        val progressTask = (progress * 0.8).toInt() // 80% of hydration progress
        val airPressure = (progress * 1.2).toInt().coerceAtMost(100) // 120% of hydration progress, max 100
        
        // These would be updated in the layout if we had specific TextViews for them
        // For now, we'll use the existing progress values
    }
}