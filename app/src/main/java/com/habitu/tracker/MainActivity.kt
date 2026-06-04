package com.habitu.tracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.habitu.tracker.databinding.ActivityMainBinding
import com.habitu.tracker.notifications.NotificationScheduler
import com.habitu.tracker.data.DataManager
import com.habitu.tracker.ui.habits.HabitsFragment
import com.habitu.tracker.ui.mood.MoodFragment
import com.habitu.tracker.ui.calendar.CalendarFragment
import com.habitu.tracker.ui.settings.SettingsFragment
import com.habitu.tracker.widget.HabitWidgetProvider

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var notificationScheduler: NotificationScheduler
    
    companion object {
        private const val NOTIFICATION_PERMISSION_REQUEST_CODE = 1001
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        notificationScheduler = NotificationScheduler(this)
        
        setupBottomNavigation()
        requestNotificationPermission()
        scheduleNotifications()
        
        // Load default fragment
        if (savedInstanceState == null) {
            loadFragment(HabitsFragment())
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Update widget when app is resumed
        HabitWidgetProvider.updateAllWidgets(this)
    }
    
    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_habits -> {
                    loadFragment(HabitsFragment())
                    true
                }
                R.id.nav_mood -> {
                    loadFragment(MoodFragment())
                    true
                }
                R.id.nav_calendar -> {
                    loadFragment(CalendarFragment())
                    true
                }
                R.id.nav_settings -> {
                    loadFragment(SettingsFragment())
                    true
                }
                else -> false
            }
        }
    }
    
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
    
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_REQUEST_CODE
                )
            }
        }
    }
    
    private fun scheduleNotifications() {
        val settings = DataManager.getInstance(this).getSettings()
        if (settings.notificationsEnabled) {
            notificationScheduler.scheduleHabitReminders()
        } else {
            notificationScheduler.cancelAllReminders()
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            NOTIFICATION_PERMISSION_REQUEST_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    scheduleNotifications()
                }
            }
        }
    }
}
