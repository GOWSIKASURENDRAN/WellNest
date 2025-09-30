package com.wellnest.app

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.wellnest.app.databinding.ActivityMoodJournalBinding

class MoodJournalActivity : BaseActivity() {

    private lateinit var binding: ActivityMoodJournalBinding
    private lateinit var moodDataManager: MoodDataManager
    private lateinit var moodAdapter: MoodAdapter
    private var selectedMood: String? = null
    private var selectedEmoji: String? = null
    private var nextMoodId = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMoodJournalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup navigation after setContentView
        setupNavigation()
        setToolbarTitle("Mood Journal")

        // Set bottom navigation selected item
        if (bottomNav != null) {
            setBottomNavSelectedItem(R.id.nav_mood)
        }

        initializeComponents()
        setupRecyclerView()
        setupClickListeners()
        loadMoodData()
    }

    private fun initializeComponents() {
        moodDataManager = MoodDataManager(this)
        
        // Load existing moods to get next ID
        val existingMoods = moodDataManager.loadMoodEntries()
        nextMoodId = if (existingMoods.isNotEmpty()) existingMoods.maxOf { it.id } + 1 else 1
    }

    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(mutableListOf())
        binding.recyclerViewMoods.apply {
            layoutManager = LinearLayoutManager(this@MoodJournalActivity)
            adapter = moodAdapter
        }
    }

    private fun setupClickListeners() {
        // Mood emoji buttons
        binding.btnMood1.setOnClickListener { selectMood("😢", "Very Sad") }
        binding.btnMood2.setOnClickListener { selectMood("😔", "Sad") }
        binding.btnMood3.setOnClickListener { selectMood("😐", "Neutral") }
        binding.btnMood4.setOnClickListener { selectMood("😊", "Happy") }
        binding.btnMood5.setOnClickListener { selectMood("😄", "Very Happy") }

        // Save mood button
        binding.btnSaveMood.setOnClickListener { saveMoodEntry() }
    }

    private fun selectMood(emoji: String, moodType: String) {
        selectedEmoji = emoji
        selectedMood = moodType
        binding.tvSelectedMood.text = "Selected: $moodType"
        
        // Visual feedback - reset all buttons first
        resetMoodButtons()
        
        // Highlight selected button
        when (moodType) {
            "Very Sad" -> binding.btnMood1.alpha = 0.7f
            "Sad" -> binding.btnMood2.alpha = 0.7f
            "Neutral" -> binding.btnMood3.alpha = 0.7f
            "Happy" -> binding.btnMood4.alpha = 0.7f
            "Very Happy" -> binding.btnMood5.alpha = 0.7f
        }
    }

    private fun resetMoodButtons() {
        binding.btnMood1.alpha = 1.0f
        binding.btnMood2.alpha = 1.0f
        binding.btnMood3.alpha = 1.0f
        binding.btnMood4.alpha = 1.0f
        binding.btnMood5.alpha = 1.0f
    }

    private fun saveMoodEntry() {
        if (selectedMood == null || selectedEmoji == null) {
            Toast.makeText(this, "Please select a mood first", Toast.LENGTH_SHORT).show()
            return
        }

        val note = binding.etMoodNote.text.toString().trim()
        val (date, time) = moodDataManager.getCurrentDateTime()

        val moodEntry = MoodEntry(
            id = nextMoodId++,
            emoji = selectedEmoji!!,
            moodType = selectedMood!!,
            note = note,
            date = date,
            time = time
        )

        // Save to SharedPreferences
        moodDataManager.addMoodEntry(moodEntry)

        // Update RecyclerView
        moodAdapter.addMoodEntry(moodEntry)

        // Clear form
        binding.etMoodNote.text?.clear()
        selectedMood = null
        selectedEmoji = null
        binding.tvSelectedMood.text = "Select your mood"
        resetMoodButtons()

        Toast.makeText(this, "Mood entry saved!", Toast.LENGTH_SHORT).show()
    }

    private fun loadMoodData() {
        val moodEntries = moodDataManager.loadMoodEntries()
        moodAdapter.updateMoodEntries(moodEntries.reversed()) // Show newest first
    }
}