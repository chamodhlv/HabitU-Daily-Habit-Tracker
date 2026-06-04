package com.habitu.tracker.ui.calendar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CalendarView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.habitu.tracker.R
import com.habitu.tracker.data.DataManager
import com.habitu.tracker.data.Habit
import com.habitu.tracker.data.MoodEntry
import com.habitu.tracker.databinding.FragmentCalendarBinding
import java.text.SimpleDateFormat
import java.util.*

class CalendarFragment : Fragment() {
    
    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var dataManager: DataManager
    private lateinit var dayHabitsAdapter: CalendarHabitsAdapter
    private lateinit var dayMoodsAdapter: CalendarMoodsAdapter
    
    private var selectedDate: String = ""
    private val dayHabits = mutableListOf<Habit>()
    private val dayMoods = mutableListOf<MoodEntry>()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        dataManager = DataManager.getInstance(requireContext())
        setupCalendarView()
        setupRecyclerViews()
        
        // Set today as default
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        selectedDate = today
        loadDayData(selectedDate)
    }
    
    private fun setupCalendarView() {
        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val calendar = Calendar.getInstance()
            calendar.set(year, month, dayOfMonth)
            selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            loadDayData(selectedDate)
        }
    }
    
    private fun setupRecyclerViews() {
        // Setup habits recycler view
        dayHabitsAdapter = CalendarHabitsAdapter(dayHabits)
        binding.rvDayHabits.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = dayHabitsAdapter
        }
        
        // Setup moods recycler view
        dayMoodsAdapter = CalendarMoodsAdapter(dayMoods)
        binding.rvDayMoods.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = dayMoodsAdapter
        }
    }
    
    private fun loadDayData(dateString: String) {
        // Update selected date display
        updateSelectedDateDisplay(dateString)
        
        // Load habits for the day
        dayHabits.clear()
        dayHabits.addAll(dataManager.getHabits())
        dayHabitsAdapter.updateDate(dateString)
        dayHabitsAdapter.notifyDataSetChanged()
        
        // Load moods for the day
        dayMoods.clear()
        dayMoods.addAll(dataManager.getMoodsForDate(dateString))
        dayMoodsAdapter.notifyDataSetChanged()
        
        // Update summaries (moods summary removed)
        updateHabitsSummary()
    }
    
    private fun updateSelectedDateDisplay(dateString: String) {
        val displayText = try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = inputFormat.parse(dateString)!!
            
            val today = Calendar.getInstance()
            val selectedCalendar = Calendar.getInstance()
            selectedCalendar.time = date
            
            when {
                isSameDay(selectedCalendar, today) -> {
                    val outputFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
                    "${getString(R.string.today)} - ${outputFormat.format(date)}"
                }
                isYesterday(selectedCalendar, today) -> {
                    val outputFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
                    "Yesterday - ${outputFormat.format(date)}"
                }
                else -> {
                    val outputFormat = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault())
                    outputFormat.format(date)
                }
            }
        } catch (e: Exception) {
            dateString
        }
        
        binding.tvSelectedDate.text = displayText
    }
    
    private fun updateHabitsSummary() {
        val completedCount = dayHabits.count { it.completedDates.contains(selectedDate) }
        val totalCount = dayHabits.size
        
        binding.tvHabitsSummary.text = if (totalCount > 0) {
            "$completedCount of $totalCount ${getString(R.string.habits_completed)}"
        } else {
            "No habits for this day"
        }
    }
    
    // Moods summary view removed from layout; list shows the single mood if present
    
    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
    
    private fun isYesterday(cal1: Calendar, cal2: Calendar): Boolean {
        val yesterday = Calendar.getInstance()
        yesterday.time = cal2.time
        yesterday.add(Calendar.DAY_OF_YEAR, -1)
        return isSameDay(cal1, yesterday)
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
