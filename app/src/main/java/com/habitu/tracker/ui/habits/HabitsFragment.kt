package com.habitu.tracker.ui.habits

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.habitu.tracker.R
import com.habitu.tracker.data.DataManager
import com.habitu.tracker.data.Habit
import com.habitu.tracker.databinding.FragmentHabitsBinding
import com.habitu.tracker.notifications.NotificationScheduler
import com.habitu.tracker.widget.HabitWidgetProvider
import android.graphics.drawable.ColorDrawable
import android.graphics.Color
import com.google.android.material.button.MaterialButton

class HabitsFragment : Fragment() {
    
    private var _binding: FragmentHabitsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var dataManager: DataManager
    private lateinit var habitsAdapter: HabitsAdapter
    private lateinit var notificationScheduler: NotificationScheduler
    private var habits = mutableListOf<Habit>()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHabitsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        dataManager = DataManager.getInstance(requireContext())
        notificationScheduler = NotificationScheduler(requireContext())
        setupRecyclerView()
        setupClickListeners()
        loadHabits()
    }
    
    private fun setupRecyclerView() {
        habitsAdapter = HabitsAdapter(
            habits = habits,
            onHabitClick = { habit ->
                // Toggle completion
                val updatedHabit = habit.copy()
                updatedHabit.toggleCompletion()
                dataManager.updateHabit(updatedHabit)
                loadHabits()
                updateWidget()
            },
            onEditClick = { habit ->
                showAddEditHabitDialog(habit)
            },
            onDeleteClick = { habit ->
                showDeleteConfirmationDialog(habit)
            }
        )
        
        binding.rvHabits.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = habitsAdapter
        }
    }
    
    private fun setupClickListeners() {
        binding.fabAddHabit.setOnClickListener {
            showAddEditHabitDialog()
        }
    }
    
    private fun loadHabits() {
        habits.clear()
        habits.addAll(dataManager.getHabits())
        habitsAdapter.notifyDataSetChanged()
        
        // Show/hide empty state
        if (habits.isEmpty()) {
            binding.rvHabits.visibility = View.GONE
            binding.tvEmptyState.visibility = View.VISIBLE
        } else {
            binding.rvHabits.visibility = View.VISIBLE
            binding.tvEmptyState.visibility = View.GONE
        }
    }
    
    private fun showAddEditHabitDialog(habit: Habit? = null) {
        val dialog = AddEditHabitDialog.newInstance(habit)
        dialog.setOnHabitSavedListener { savedHabit ->
            if (habit == null) {
                dataManager.addHabit(savedHabit)
            } else {
                dataManager.updateHabit(savedHabit)
            }
            
            // Update notifications for this habit respecting global toggle
            val settings = DataManager.getInstance(requireContext()).getSettings()
            if (settings.notificationsEnabled && savedHabit.isReminderEnabled) {
                notificationScheduler.scheduleHabitReminder(savedHabit)
            } else {
                notificationScheduler.cancelHabitReminder(savedHabit.id)
            }
            
            loadHabits()
            updateWidget()
        }
        dialog.show(childFragmentManager, "AddEditHabitDialog")
    }
    
    private fun showDeleteConfirmationDialog(habit: Habit) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_confirm_delete, null)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        // Set custom message
        dialogView.findViewById<android.widget.TextView>(R.id.tv_message)
            .text = getString(R.string.confirm_delete)

        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btn_cancel)
        val btnDelete = dialogView.findViewById<MaterialButton>(R.id.btn_delete)

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnDelete.setOnClickListener {
            dataManager.deleteHabit(habit.id)
            notificationScheduler.cancelHabitReminder(habit.id)
            dialog.dismiss()
            loadHabits()
            updateWidget()
        }
        dialog.show()
    }
    
    private fun updateWidget() {
        HabitWidgetProvider.updateAllWidgets(requireContext())
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
