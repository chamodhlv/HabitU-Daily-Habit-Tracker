package com.habitu.tracker.ui.habits

import android.app.Dialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.CheckBox
import androidx.fragment.app.DialogFragment
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.habitu.tracker.R
import com.habitu.tracker.data.Habit
import com.habitu.tracker.databinding.DialogAddEditHabitBinding
import java.text.SimpleDateFormat
import java.util.*

class AddEditHabitDialog : com.google.android.material.bottomsheet.BottomSheetDialogFragment() {
    
    private var _binding: DialogAddEditHabitBinding? = null
    private val binding get() = _binding!!
    
    private var habit: Habit? = null
    private var onHabitSavedListener: ((Habit) -> Unit)? = null
    private var selectedTime = "09:00"
    
    companion object {
        private const val ARG_HABIT = "habit"
        
        fun newInstance(habit: Habit? = null): AddEditHabitDialog {
            val dialog = AddEditHabitDialog()
            val args = Bundle()
            args.putSerializable(ARG_HABIT, habit)
            dialog.arguments = args
            return dialog
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Use Material3 bottom sheet dialog theme implicitly; full-width by default
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddEditHabitBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        habit = arguments?.getSerializable(ARG_HABIT) as? Habit
        
        setupViews()
        setupClickListeners()
        populateFields()
    }

    override fun onStart() {
        super.onStart()
        // Expand bottom sheet to avoid initial peek/collapsed state
        (dialog as? BottomSheetDialog)?.behavior?.apply {
            state = BottomSheetBehavior.STATE_EXPANDED
            skipCollapsed = true
        }
    }

    
    private fun setupViews() {
        // Set title
        binding.tvTitle.text = if (habit == null) {
            getString(R.string.add_habit)
        } else {
            getString(R.string.edit_habit)
        }
        
        // Setup category spinner
        val categories = arrayOf(
            getString(R.string.general),
            getString(R.string.health),
            getString(R.string.fitness),
            getString(R.string.productivity),
            getString(R.string.mindfulness),
            getString(R.string.social),
            getString(R.string.learning)
        )
        
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter
    }
    
    private fun setupClickListeners() {
        binding.switchReminder.setOnCheckedChangeListener { _, isChecked ->
            binding.llReminderSettings.visibility = if (isChecked) View.VISIBLE else View.GONE
        }
        
        binding.btnSelectTime.setOnClickListener {
            showTimePicker()
        }
        
        binding.btnCancel.setOnClickListener {
            dismiss()
        }
        
        binding.btnSave.setOnClickListener {
            saveHabit()
        }
    }
    
    private fun populateFields() {
        habit?.let { h ->
            binding.etHabitName.setText(h.name)
            binding.etHabitDescription.setText(h.description)
            
            // Set category
            val categories = resources.getStringArray(R.array.categories)
            val categoryIndex = categories.indexOf(h.category)
            if (categoryIndex >= 0) {
                binding.spinnerCategory.setSelection(categoryIndex)
            }
            
            // Set reminder settings
            binding.switchReminder.isChecked = h.isReminderEnabled
            if (h.isReminderEnabled) {
                binding.llReminderSettings.visibility = View.VISIBLE
                h.reminderTime?.let { time ->
                    selectedTime = time
                    updateTimeButton()
                }
                
                // Set reminder days
                val dayCheckBoxes = listOf(
                    binding.cbSunday, binding.cbMonday, binding.cbTuesday,
                    binding.cbWednesday, binding.cbThursday, binding.cbFriday,
                    binding.cbSaturday
                )
                
                h.reminderDays.forEach { day ->
                    if (day in 1..7) {
                        dayCheckBoxes[day - 1].isChecked = true
                    }
                }
            }
        }
    }
    
    private fun showTimePicker() {
        val timeParts = selectedTime.split(":")
        val hour = timeParts[0].toInt()
        val minute = timeParts[1].toInt()
        
        TimePickerDialog(
            requireContext(),
            { _, selectedHour, selectedMinute ->
                selectedTime = String.format("%02d:%02d", selectedHour, selectedMinute)
                updateTimeButton()
            },
            hour,
            minute,
            false
        ).show()
    }
    
    private fun updateTimeButton() {
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val displayFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        
        try {
            val time = timeFormat.parse(selectedTime)
            binding.btnSelectTime.text = displayFormat.format(time!!)
        } catch (e: Exception) {
            binding.btnSelectTime.text = selectedTime
        }
    }
    
    private fun saveHabit() {
        val name = binding.etHabitName.text.toString().trim()
        val description = binding.etHabitDescription.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem.toString()
        val isReminderEnabled = binding.switchReminder.isChecked
        
        if (name.isEmpty()) {
            binding.tilHabitName.error = "Habit name is required"
            return
        }
        if (name.length > 100) {
            binding.tilHabitName.error = "Max 100 characters"
            return
        }
        
        val reminderDays = if (isReminderEnabled) {
            val dayCheckBoxes = listOf(
                binding.cbSunday, binding.cbMonday, binding.cbTuesday,
                binding.cbWednesday, binding.cbThursday, binding.cbFriday,
                binding.cbSaturday
            )
            
            dayCheckBoxes.mapIndexedNotNull { index, checkBox ->
                if (checkBox.isChecked) index + 1 else null
            }
        } else {
            emptyList()
        }
        
        val savedHabit = if (habit == null) {
            Habit(
                name = name,
                description = description,
                category = category,
                reminderTime = if (isReminderEnabled) selectedTime else null,
                reminderDays = reminderDays,
                isReminderEnabled = isReminderEnabled
            )
        } else {
            habit!!.copy(
                name = name,
                description = description,
                category = category,
                reminderTime = if (isReminderEnabled) selectedTime else null,
                reminderDays = reminderDays,
                isReminderEnabled = isReminderEnabled
            )
        }
        
        onHabitSavedListener?.invoke(savedHabit)
        dismiss()
    }
    
    fun setOnHabitSavedListener(listener: (Habit) -> Unit) {
        onHabitSavedListener = listener
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
