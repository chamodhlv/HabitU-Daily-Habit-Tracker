package com.habitu.tracker.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.*
import com.habitu.tracker.data.DataManager
import com.habitu.tracker.data.Habit
import java.util.*
import java.util.concurrent.TimeUnit

class NotificationScheduler(private val context: Context) {
    
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val dataManager = DataManager.getInstance(context)
    
    fun scheduleHabitReminders() {
        val habits = dataManager.getHabits().filter { it.isReminderEnabled }
        
        habits.forEach { habit ->
            scheduleHabitReminder(habit)
        }
    }
    
    
    fun scheduleHabitReminder(habit: Habit) {
        if (!habit.isReminderEnabled || habit.reminderTime == null) return
        
        val timeParts = habit.reminderTime.split(":")
        val hour = timeParts[0].toInt()
        val minute = timeParts[1].toInt()
        
        habit.reminderDays.forEach { dayOfWeek ->
            scheduleWeeklyReminder(habit.id, hour, minute, dayOfWeek)
        }
    }
    
    private fun scheduleWeeklyReminder(habitId: String, hour: Int, minute: Int, dayOfWeek: Int) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.DAY_OF_WEEK, dayOfWeek)
            
            // If the time has already passed today, schedule for next week
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.WEEK_OF_YEAR, 1)
            }
        }
        
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            action = NotificationReceiver.ACTION_HABIT_REMINDER
            putExtra("habit_id", habitId)
        }
        
        val requestCode = (habitId + dayOfWeek.toString()).hashCode()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            // Fallback to WorkManager if exact alarms are not allowed
            scheduleWithWorkManager(habitId, hour, minute, dayOfWeek)
        }
    }
    
    private fun scheduleWithWorkManager(habitId: String, hour: Int, minute: Int, dayOfWeek: Int) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.DAY_OF_WEEK, dayOfWeek)
            
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.WEEK_OF_YEAR, 1)
            }
        }
        
        val delay = calendar.timeInMillis - System.currentTimeMillis()
        
        val workRequest = OneTimeWorkRequestBuilder<HabitReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf("habit_id" to habitId))
            .build()
        
        WorkManager.getInstance(context).enqueue(workRequest)
    }
    
    fun cancelHabitReminder(habitId: String) {
        // Cancel all reminders for this habit (all days of week)
        for (dayOfWeek in 1..7) {
            val requestCode = (habitId + dayOfWeek.toString()).hashCode()
            val intent = Intent(context, NotificationReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            
            pendingIntent?.let {
                alarmManager.cancel(it)
                it.cancel()
            }
        }
        
        // Also cancel WorkManager tasks
        WorkManager.getInstance(context).cancelAllWorkByTag(habitId)
    }
    
    fun cancelAllReminders() {
        val habits = dataManager.getHabits()
        habits.forEach { habit ->
            cancelHabitReminder(habit.id)
        }
    }
}

class HabitReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    
    override fun doWork(): Result {
        val habitId = inputData.getString("habit_id") ?: return Result.failure()
        
        val intent = Intent(applicationContext, NotificationReceiver::class.java).apply {
            action = NotificationReceiver.ACTION_HABIT_REMINDER
            putExtra("habit_id", habitId)
        }
        
        applicationContext.sendBroadcast(intent)
        
        return Result.success()
    }
}

