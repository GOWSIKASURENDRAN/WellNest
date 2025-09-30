package com.wellnest.app

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val iconRes: Int,
    val isUnlocked: Boolean,
    val progress: Int
)

