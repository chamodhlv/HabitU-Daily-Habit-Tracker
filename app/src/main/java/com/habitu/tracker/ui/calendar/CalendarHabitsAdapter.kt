package com.habitu.tracker.ui.calendar

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.habitu.tracker.data.Habit
import com.habitu.tracker.databinding.ItemCalendarHabitBinding

class CalendarHabitsAdapter(
    private val habits: List<Habit>
) : RecyclerView.Adapter<CalendarHabitsAdapter.CalendarHabitViewHolder>() {
    
    private var currentDate: String = ""
    
    fun updateDate(date: String) {
        currentDate = date
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalendarHabitViewHolder {
        val binding = ItemCalendarHabitBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CalendarHabitViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: CalendarHabitViewHolder, position: Int) {
        holder.bind(habits[position])
    }
    
    override fun getItemCount(): Int = habits.size
    
    inner class CalendarHabitViewHolder(private val binding: ItemCalendarHabitBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(habit: Habit) {
            binding.apply {
                tvHabitName.text = habit.name
                cbCompleted.isChecked = habit.completedDates.contains(currentDate)
            }
        }
    }
}
