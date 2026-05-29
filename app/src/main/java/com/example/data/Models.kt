package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cravings")
data class Craving(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val intensity: Int, // 1 = Low, 2 = Medium, 3 = High
    val triggerType: String, // Stress, Social, Post-meal, Boredom, Habit
    val notes: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quit_sessions")
data class QuitSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val startDate: Long,
    val endDate: Long,
    val durationMs: Long,
    val notes: String
)
