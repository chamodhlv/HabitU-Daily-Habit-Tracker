package com.habitu.tracker.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.habitu.tracker.MainActivity
import com.habitu.tracker.R
import com.habitu.tracker.data.DataManager

class HabitWidgetProvider : AppWidgetProvider() {
    
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // Update all widget instances
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }
    
    override fun onEnabled(context: Context) {
        // Enter relevant functionality for when the first widget is created
    }
    
    override fun onDisabled(context: Context) {
        // Enter relevant functionality for when the last widget is disabled
    }
    
    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val dataManager = DataManager.getInstance(context)
            val todayProgress = dataManager.getTodayCompletionPercentage()
            val habits = dataManager.getHabits()
            val totalHabits = habits.size
            val completedToday = habits.count { it.isCompletedToday() }
            
            // Create an Intent to launch MainActivity
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            // Construct the RemoteViews object
            val views = RemoteViews(context.packageName, R.layout.widget_habit_progress)
            
            // Update widget content (today's progress)
            views.setProgressBar(R.id.progress_overall, 100, todayProgress.toInt(), false)
            // Show counts like "2/3 Habits completed"
            views.setTextViewText(R.id.tv_progress_percentage, "$completedToday/$totalHabits Habits completed")
            
            // Set click listener to open the app
            views.setOnClickPendingIntent(R.id.tv_widget_title, pendingIntent)
            
            // Instruct the widget manager to update the widget
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
        
        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(
                android.content.ComponentName(context, HabitWidgetProvider::class.java)
            )
            
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId)
            }
        }
    }
}
