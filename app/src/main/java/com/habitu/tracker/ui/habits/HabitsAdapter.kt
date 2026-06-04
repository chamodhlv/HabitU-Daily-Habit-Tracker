package com.habitu.tracker.ui.habits

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.habitu.tracker.data.Habit
import com.habitu.tracker.databinding.ItemHabitBinding
import java.util.*

class HabitsAdapter(
    private val habits: List<Habit>,
    private val onHabitClick: (Habit) -> Unit,
    private val onEditClick: (Habit) -> Unit,
    private val onDeleteClick: (Habit) -> Unit
) : RecyclerView.Adapter<HabitsAdapter.HabitViewHolder>() {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val binding = ItemHabitBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HabitViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(habits[position])
    }
    
    override fun getItemCount(): Int = habits.size
    
    inner class HabitViewHolder(private val binding: ItemHabitBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(habit: Habit) {
            binding.apply {
                tvHabitName.text = habit.name
                tvHabitDescription.text = habit.description
                tvCategory.text = habit.category
                
                // Set completion status safely without triggering listener
                cbCompleted.setOnCheckedChangeListener(null)
                cbCompleted.isChecked = habit.isCompletedToday()
                cbCompleted.setOnCheckedChangeListener { _, _ ->
                    // Ensure adapter position is valid before acting
                    if (bindingAdapterPosition != RecyclerView.NO_POSITION) {
                        onHabitClick(habit)
                    }
                }
                
                // Calculate and display streak
                val streak = calculateStreak(habit)
                tvStreak.text = if (streak > 0) "$streak day streak" else "No streak"
                
                // Calculate and display progress
                val progress = habit.getCompletionPercentage(7).toInt()
                progressBar.progress = progress
                tvProgress.text = "$progress% this week"
                
                // Set click listeners
                root.setOnClickListener {
                    // Open edit dialog on item click instead of toggling completion to avoid unintended state changes
                    if (bindingAdapterPosition != RecyclerView.NO_POSITION) {
                        onEditClick(habit)
                    }
                }
                
                ivEdit.setOnClickListener {
                    onEditClick(habit)
                }
                
                ivDelete.setOnClickListener {
                    onDeleteClick(habit)
                }
            }
        }
        
        private fun calculateStreak(habit: Habit): Int {
            val calendar = Calendar.getInstance()
            var streak = 0
            
            // Check consecutive days from today backwards
            while (true) {
                val dateString = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(calendar.time)
                
                if (habit.completedDates.contains(dateString)) {
                    streak++
                    calendar.add(Calendar.DAY_OF_YEAR, -1)
                } else {
                    break
                }
            }
            
            return streak
        }
    }
}
