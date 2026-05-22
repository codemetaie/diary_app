package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diary_entries")
data class DiaryEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val timestamp: Long,
    val mood: String, // "Great", "Good", "Okay", "Bad", "Awful"
    val location: String? = null,
    val tagline: String? = null,
    val mediaUris: String? = null
)
