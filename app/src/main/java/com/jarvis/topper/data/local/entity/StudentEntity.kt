package com.jarvis.topper.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val heroName: String = "",
    val classLevel: String,
    val board: String,
    val subjects: String,
    val preferredLanguage: String = "Hindi",
    val schoolStartTime: String = "08:00",
    val schoolEndTime: String = "14:00",
    val examDate: String = "",
    val totalXp: Int = 0,
    val currentLevel: Int = 1,
    val currentRank: String = "Recruit",
    val avatarColor: String = "#00E5FF",
    val isGuest: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val lastActiveAt: Long = System.currentTimeMillis()
)
