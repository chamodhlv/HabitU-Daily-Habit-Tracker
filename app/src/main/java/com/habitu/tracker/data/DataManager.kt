package com.habitu.tracker.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class DataManager private constructor(context: Context) {
    
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        private const val PREFS_NAME = "habitu_prefs"
        private const val KEY_HABITS = "habits"
        private const val KEY_MOODS = "moods"
        private const val KEY_SETTINGS = "settings"
        
        @Volatile
        private var INSTANCE: DataManager? = null
        
        fun getInstance(context: Context): DataManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: DataManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    // Habit Management
    fun saveHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        sharedPreferences.edit().putString(KEY_HABITS, json).apply()
    }
    
    fun getHabits(): List<Habit> {
        val json = sharedPreferences.getString(KEY_HABITS, null)
        return if (json != null) {
            val type = object : TypeToken<List<Habit>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }
    
    fun addHabit(habit: Habit) {
        val habits = getHabits().toMutableList()
        habits.add(habit)
        saveHabits(habits)
    }
    
    fun updateHabit(updatedHabit: Habit) {
        val habits = getHabits().toMutableList()
        val index = habits.indexOfFirst { it.id == updatedHabit.id }
        if (index != -1) {
            habits[index] = updatedHabit
            saveHabits(habits)
        }
    }
    
    fun deleteHabit(habitId: String) {
        val habits = getHabits().toMutableList()
        habits.removeAll { it.id == habitId }
        saveHabits(habits)
    }
    
    fun getHabit(habitId: String): Habit? {
        return getHabits().find { it.id == habitId }
    }
    
    // Mood Management
    fun saveMoods(moods: List<MoodEntry>) {
        val json = gson.toJson(moods)
        sharedPreferences.edit().putString(KEY_MOODS, json).apply()
    }
    
    fun getMoods(): List<MoodEntry> {
        val json = sharedPreferences.getString(KEY_MOODS, null)
        return if (json != null) {
            val type = object : TypeToken<List<MoodEntry>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }
    
    fun addMoodEntry(moodEntry: MoodEntry) {
        val moods = getMoods().toMutableList()
        moods.add(moodEntry)
        saveMoods(moods)
    }

    // Add or replace today's mood so there is only one entry per day
    fun addOrReplaceTodayMood(moodEntry: MoodEntry) {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        val moods = getMoods().toMutableList()
        moods.removeAll { it.date == today }
        moods.add(moodEntry.copy(date = today))
        saveMoods(moods)
    }
    
    fun deleteMoodEntry(moodId: String) {
        val moods = getMoods().toMutableList()
        moods.removeAll { it.id == moodId }
        saveMoods(moods)
    }
    
    fun getMoodsForDate(date: String): List<MoodEntry> {
        return getMoods().filter { it.date == date }
    }
    
    // Settings Management
    fun saveSettings(settings: AppSettings) {
        val json = gson.toJson(settings)
        sharedPreferences.edit().putString(KEY_SETTINGS, json).apply()
    }
    
    fun getSettings(): AppSettings {
        val json = sharedPreferences.getString(KEY_SETTINGS, null)
        return if (json != null) {
            gson.fromJson(json, AppSettings::class.java)
        } else {
            AppSettings() // Default settings
        }
    }
    
    // Widget data
    fun getOverallCompletionPercentage(): Float {
        val habits = getHabits()
        if (habits.isEmpty()) return 0f
        
        val totalPercentage = habits.sumOf { it.getCompletionPercentage().toDouble() }
        return (totalPercentage / habits.size).toFloat()
    }

    // Today's completion across all habits (completed today / total habits * 100)
    fun getTodayCompletionPercentage(): Float {
        val habits = getHabits()
        if (habits.isEmpty()) return 0f

        val completedToday = habits.count { it.isCompletedToday() }
        return (completedToday.toFloat() / habits.size) * 100f
    }
}

data class AppSettings(
    val notificationsEnabled: Boolean = true,
    val dailyReminderTime: String = "09:00",
    val weekStartsOnMonday: Boolean = true,
    val darkMode: Boolean = false
)
