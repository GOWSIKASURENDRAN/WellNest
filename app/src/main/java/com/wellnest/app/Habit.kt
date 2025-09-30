package com.wellnest.app

import java.io.Serializable

data class Habit(
    val id: Int,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val iconRes: Int = R.drawable.ic_habit,
    val createdAt: Long = System.currentTimeMillis()
) : Serializable