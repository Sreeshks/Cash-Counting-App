package com.example.ui.game

import java.util.UUID

data class CountingSession(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val denominationValue: Int,
    val noteCount: Int,
    val totalAmount: Int,
    val gameMode: String, // "Endless", "Speed Rush", "Target Match"
    val accuracy: Float,    // 0.0 to 1.0
    val durationSeconds: Int,
    val notesPerMinute: Int
)
