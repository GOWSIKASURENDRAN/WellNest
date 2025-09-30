package com.wellnest.app

import java.io.Serializable

data class MoodEntry(
    val id: Int,
    val emoji: String,
    val moodType: String,
    val note: String,
    val date: String,
    val time: String,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable