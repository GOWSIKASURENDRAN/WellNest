package com.wellnest.app

import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import com.wellnest.app.databinding.ActivityProgressTrackingBinding
import java.text.SimpleDateFormat
import java.util.*

class ProgressTrackingActivity : BaseActivity() {
    
    private lateinit var binding: ActivityProgressTrackingBinding
    private lateinit var progressAdapter: ProgressTrackingAdapter
    private val progressList = mutableListOf<ProgressItem>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProgressTrackingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupNavigation()
        setToolbarTitle("Progress Tracking")
        
        if (bottomNav != null) {
            setBottomNavSelectedItem(R.id.nav_hydration)
        }
        
        setupRecyclerView()
        loadProgressData()
        setupClickListeners()
    }
    
    private fun setupRecyclerView() {
        progressAdapter = ProgressTrackingAdapter(progressList)
        binding.recyclerViewProgress.apply {
            layoutManager = LinearLayoutManager(this@ProgressTrackingActivity)
            adapter = progressAdapter
        }
    }
    
    private fun setupClickListeners() {
        binding.btnWeekly.setOnClickListener {
            binding.btnWeekly.isSelected = true
            binding.btnMonthly.isSelected = false
            binding.btnYearly.isSelected = false
            loadWeeklyData()
        }
        
        binding.btnMonthly.setOnClickListener {
            binding.btnWeekly.isSelected = false
            binding.btnMonthly.isSelected = true
            binding.btnYearly.isSelected = false
            loadMonthlyData()
        }
        
        binding.btnYearly.setOnClickListener {
            binding.btnWeekly.isSelected = false
            binding.btnMonthly.isSelected = false
            binding.btnYearly.isSelected = true
            loadYearlyData()
        }
    }
    
    private fun loadProgressData() {
        loadWeeklyData()
    }
    
    private fun loadWeeklyData() {
        progressList.clear()
        progressList.addAll(getWeeklyProgress())
        progressAdapter.notifyDataSetChanged()
        updateSummaryCards()
    }
    
    private fun loadMonthlyData() {
        progressList.clear()
        progressList.addAll(getMonthlyProgress())
        progressAdapter.notifyDataSetChanged()
        updateSummaryCards()
    }
    
    private fun loadYearlyData() {
        progressList.clear()
        progressList.addAll(getYearlyProgress())
        progressAdapter.notifyDataSetChanged()
        updateSummaryCards()
    }
    
    private fun updateSummaryCards() {
        // Update summary statistics
        val totalHydration = progressList.sumOf { it.value }
        val averageHydration = if (progressList.isNotEmpty()) totalHydration / progressList.size else 0
        val bestDay = progressList.maxByOrNull { it.value }?.value ?: 0
        
        binding.tvTotalHydration.text = "${totalHydration}ml"
        binding.tvAverageHydration.text = "${averageHydration}ml"
        binding.tvBestDay.text = "${bestDay}ml"
    }
    
    private fun getWeeklyProgress(): List<ProgressItem> {
        val calendar = Calendar.getInstance()
        val progressItems = mutableListOf<ProgressItem>()
        
        for (i in 6 downTo 0) {
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val date = SimpleDateFormat("MMM dd", Locale.getDefault()).format(calendar.time)
            val value = (1000..3000).random() // Simulated data
            progressItems.add(ProgressItem(date, value, "ml"))
        }
        
        return progressItems
    }
    
    private fun getMonthlyProgress(): List<ProgressItem> {
        val calendar = Calendar.getInstance()
        val progressItems = mutableListOf<ProgressItem>()
        
        for (i in 29 downTo 0) {
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val date = SimpleDateFormat("MMM dd", Locale.getDefault()).format(calendar.time)
            val value = (1000..3000).random() // Simulated data
            progressItems.add(ProgressItem(date, value, "ml"))
        }
        
        return progressItems
    }
    
    private fun getYearlyProgress(): List<ProgressItem> {
        val calendar = Calendar.getInstance()
        val progressItems = mutableListOf<ProgressItem>()
        
        for (i in 11 downTo 0) {
            calendar.add(Calendar.MONTH, -i)
            val date = SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(calendar.time)
            val value = (50000..90000).random() // Simulated monthly data
            progressItems.add(ProgressItem(date, value, "ml"))
        }
        
        return progressItems
    }
}

data class ProgressItem(
    val date: String,
    val value: Int,
    val unit: String
)





