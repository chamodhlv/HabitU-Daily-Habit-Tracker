package com.habitu.tracker.ui.mood

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.habitu.tracker.data.MoodEntry
import com.habitu.tracker.databinding.ItemMoodBinding
import java.text.SimpleDateFormat
import java.util.*

class MoodAdapter(
    private val moods: List<MoodEntry>,
    private val onDeleteClick: (MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val binding = ItemMoodBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MoodViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        holder.bind(moods[position])
    }
    
    override fun getItemCount(): Int = moods.size
    
    inner class MoodViewHolder(private val binding: ItemMoodBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(mood: MoodEntry) {
            binding.apply {
                tvEmoji.text = mood.emoji
                tvMoodName.text = mood.moodName
                
                // Format date and time
                val dateTime = formatDateTime(mood.timestamp)
                tvDateTime.text = dateTime
                
                // Show note if available
                if (mood.note.isNotEmpty()) {
                    tvNote.text = mood.note
                    tvNote.visibility = View.VISIBLE
                } else {
                    tvNote.visibility = View.GONE
                }
                
                // Set delete click listener
                ivDelete.setOnClickListener {
                    onDeleteClick(mood)
                }
            }
        }
        
        private fun formatDateTime(timestamp: Long): String {
            val date = Date(timestamp)
            val calendar = Calendar.getInstance()
            val today = Calendar.getInstance()
            calendar.time = date
            
            return when {
                isSameDay(calendar, today) -> {
                    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                    "Today, ${timeFormat.format(date)}"
                }
                isYesterday(calendar, today) -> {
                    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                    "Yesterday, ${timeFormat.format(date)}"
                }
                else -> {
                    val dateFormat = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
                    dateFormat.format(date)
                }
            }
        }
        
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
    }
}
