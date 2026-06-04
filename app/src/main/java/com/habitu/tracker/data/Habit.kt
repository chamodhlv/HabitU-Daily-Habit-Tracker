package com.habitu.tracker.data

import java.io.Serializable
import java.util.*

data class Habit(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val category: String = "General",
    val reminderTime: String? = null, // Format: "HH:mm"
    val reminderDays: List<Int> = listOf(), // 1=Sunday, 2=Monday, etc.
    val isReminderEnabled: Boolean = false,
    val createdDate: Long = System.currentTimeMillis(),
    val completedDates: MutableSet<String> = mutableSetOf() // Format: "yyyy-MM-dd"
) : Serializable {
    fun isCompletedToday(): Boolean {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            .format(Date())
        return completedDates.contains(today)
    }
    
    fun toggleCompletion(date: String = getTodayString()) {
        if (completedDates.contains(date)) {
            completedDates.remove(date)
        } else {
            completedDates.add(date)
        }
    }
    
    fun getCompletionPercentage(days: Int = 7): Float {
        val calendar = Calendar.getInstance()
        var completedCount = 0
        
        for (i in 0 until days) {
            val dateString = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(calendar.time)
            if (completedDates.contains(dateString)) {
                completedCount++
            }
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }
        
        return if (days > 0) (completedCount.toFloat() / days) * 100 else 0f
    }
    
    private fun getTodayString(): String {
        return java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            .format(Date())
    }
}
