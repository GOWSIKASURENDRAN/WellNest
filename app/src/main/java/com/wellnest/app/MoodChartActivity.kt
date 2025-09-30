package com.wellnest.app

import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.wellnest.app.databinding.ActivityMoodChartBinding
import java.text.SimpleDateFormat
import java.util.*

class MoodChartActivity : BaseActivity() {
    
    private lateinit var binding: ActivityMoodChartBinding
    private lateinit var moodDataManager: MoodDataManager
    private lateinit var moodAdapter: MoodAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMoodChartBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Setup navigation after setContentView
        setupNavigation()
        setToolbarTitle("Mood Chart")
        
        // Only set bottom nav selected item if bottomNav is not null
        if (bottomNav != null) {
        setBottomNavSelectedItem(R.id.nav_mood)
        }
        
        initializeComponents()
        setupRecyclerView()
        setupMoodChart()
        loadMoodChartData()
    }
    
    private fun initializeComponents() {
        moodDataManager = MoodDataManager(this)
    }
    
    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(mutableListOf())
        binding.recyclerViewRecentMoods.apply {
            layoutManager = LinearLayoutManager(this@MoodChartActivity)
            adapter = moodAdapter
        }
    }
    
    private fun setupMoodChart() {
        binding.lineChartMood.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            
            // Configure X-axis
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                isGranularityEnabled = true
            }
            
            // Configure Y-axis
            axisLeft.apply {
                setDrawGridLines(true)
                axisMinimum = 0f
                axisMaximum = 5f
                granularity = 1f
                isGranularityEnabled = true
            }
            
            axisRight.isEnabled = false
            
            // Configure legend
            legend.isEnabled = false
            
            // Configure animation
            animateX(1000)
        }
    }
    
    private fun loadMoodChartData() {
        val moodEntries = moodDataManager.getMoodEntriesForLastWeek()
        
        if (moodEntries.isEmpty()) {
            Toast.makeText(this, "No mood data available. Start logging your moods!", Toast.LENGTH_LONG).show()
            return
        }
        
        // Setup chart data
        setupChartData(moodEntries)
        
        // Update statistics
        updateMoodStatistics(moodEntries)
        
        // Update recent moods list
        moodAdapter.updateMoodEntries(moodEntries.takeLast(5).reversed())
    }
    
    private fun setupChartData(moodEntries: List<MoodEntry>) {
        val entries = mutableListOf<Entry>()
        val labels = mutableListOf<String>()
        
        // Group moods by date and get average mood for each day
        val moodByDate = moodEntries.groupBy { it.date }
        val last7Days = getLast7Days()
        
        last7Days.forEachIndexed { index, date ->
            val dayMoods = moodByDate[date] ?: emptyList()
            val averageMood = if (dayMoods.isNotEmpty()) {
                dayMoods.map { getMoodValue(it.moodType) }.average()
            } else {
                null
            }
            
            if (averageMood != null) {
                entries.add(Entry(index.toFloat(), averageMood.toFloat()))
            }
            
            // Format date for display
            val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
            val displayDate = try {
                val parsedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(date)
                dateFormat.format(parsedDate ?: Date())
            } catch (e: Exception) {
                date
            }
            labels.add(displayDate)
        }
        
        if (entries.isNotEmpty()) {
            val dataSet = LineDataSet(entries, "Mood Trend").apply {
                color = Color.parseColor("#4CAF50")
                setCircleColor(Color.parseColor("#4CAF50"))
                lineWidth = 3f
                circleRadius = 6f
                setDrawCircleHole(false)
                setDrawValues(false)
                setDrawFilled(true)
                fillColor = Color.parseColor("#4CAF50")
                fillAlpha = 50
            }
            
            val lineData = LineData(dataSet)
            binding.lineChartMood.data = lineData
            
            // Set X-axis labels
            binding.lineChartMood.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            
            binding.lineChartMood.invalidate()
        }
    }
    
    private fun updateMoodStatistics(moodEntries: List<MoodEntry>) {
        if (moodEntries.isEmpty()) return
        
        val moodValues = moodEntries.map { getMoodValue(it.moodType) }
        val averageMoodValue = moodValues.average()
        val bestMoodValue = moodValues.maxOrNull() ?: 0
        
        // Update average mood emoji
        binding.tvAverageMood.text = getMoodEmoji(averageMoodValue.toInt())
        
        // Update total entries
        binding.tvTotalEntries.text = moodEntries.size.toString()
        
        // Update best mood emoji
        binding.tvBestMood.text = getMoodEmoji(bestMoodValue)
    }
    
    private fun getMoodValue(moodType: String): Int {
        return when (moodType) {
            "Very Sad" -> 1
            "Sad" -> 2
            "Neutral" -> 3
            "Happy" -> 4
            "Very Happy" -> 5
            else -> 3
        }
    }
    
    private fun getMoodEmoji(moodValue: Int): String {
        return when (moodValue) {
            1 -> "😢"
            2 -> "😔"
            3 -> "😐"
            4 -> "😊"
            5 -> "😄"
            else -> "😐"
        }
    }
    
    private fun getLast7Days(): List<String> {
        val dates = mutableListOf<String>()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendar = Calendar.getInstance()
        
        for (i in 6 downTo 0) {
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            dates.add(dateFormat.format(calendar.time))
            calendar.add(Calendar.DAY_OF_YEAR, i)
        }
        
        return dates
    }
}