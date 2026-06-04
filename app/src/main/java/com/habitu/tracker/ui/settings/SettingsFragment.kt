package com.habitu.tracker.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.habitu.tracker.R
import com.habitu.tracker.data.AppSettings
import com.habitu.tracker.data.DataManager
import com.habitu.tracker.databinding.FragmentSettingsBinding
import com.habitu.tracker.notifications.NotificationScheduler

class SettingsFragment : Fragment() {
    
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var dataManager: DataManager
    private lateinit var settings: AppSettings
    private lateinit var notificationScheduler: NotificationScheduler
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        dataManager = DataManager.getInstance(requireContext())
        settings = dataManager.getSettings()
        notificationScheduler = com.habitu.tracker.notifications.NotificationScheduler(requireContext())
        
        setupClickListeners()
        loadSettings()
    }
    
    private fun setupClickListeners() {
        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            settings = settings.copy(notificationsEnabled = isChecked)
            saveSettings()
            if (isChecked) {
                // Enable all habit reminders
                notificationScheduler.scheduleHabitReminders()
            } else {
                // Disable all habit reminders
                notificationScheduler.cancelAllReminders()
            }
        }
    }
    
    private fun loadSettings() {
        binding.switchNotifications.isChecked = settings.notificationsEnabled
    }
    
    private fun saveSettings() {
        dataManager.saveSettings(settings)
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
