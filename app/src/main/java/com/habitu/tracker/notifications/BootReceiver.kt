package com.habitu.tracker.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.habitu.tracker.data.DataManager

class BootReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                val settings = DataManager.getInstance(context).getSettings()
                val scheduler = NotificationScheduler(context)
                if (settings.notificationsEnabled) {
                    // Reschedule all habit reminders after device boot or app update
                    scheduler.scheduleHabitReminders()
                } else {
                    // Ensure nothing fires if disabled
                    scheduler.cancelAllReminders()
                }
            }
        }
    }
}
