package com.habitu.tracker.data

import java.util.*

data class MoodEntry(
    val id: String = UUID.randomUUID().toString(),
    val emoji: String,
    val moodName: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val date: String = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
) {
    companion object {
        // Exactly six moods for selection
        val MOOD_OPTIONS = listOf(
            MoodOption("😄", "Great"),
            MoodOption("😊", "Happy"),
            MoodOption("😐", "Neutral"),
            MoodOption("😴", "Tired"),
            MoodOption("😔", "Sad"),
            MoodOption("😡", "Angry")
        )
    }
}

data class MoodOption(
    val emoji: String,
    val name: String
)
