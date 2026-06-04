package com.habitu.tracker.ui.calendar

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.habitu.tracker.R
import com.habitu.tracker.data.MoodEntry
import com.habitu.tracker.databinding.ItemCalendarMoodBinding
import java.text.SimpleDateFormat
import java.util.*

class CalendarMoodsAdapter(
    private val moods: List<MoodEntry>
) : RecyclerView.Adapter<CalendarMoodsAdapter.CalendarMoodViewHolder>() {
    private val expandedIds = mutableSetOf<String>()
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalendarMoodViewHolder {
        val binding = ItemCalendarMoodBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CalendarMoodViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: CalendarMoodViewHolder, position: Int) {
        holder.bind(moods[position])
    }
    
    override fun getItemCount(): Int = moods.size
    
    inner class CalendarMoodViewHolder(private val binding: ItemCalendarMoodBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(mood: MoodEntry) {
            binding.apply {
                tvEmoji.text = mood.emoji
                tvMoodName.text = mood.moodName
                
                // Format time
                val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                tvTime.text = timeFormat.format(Date(mood.timestamp))

                // Note handling
                val noteText = if (mood.note.isBlank()) {
                    root.context.getString(R.string.no_note_added)
                } else mood.note
                tvNote.text = noteText

                val isExpanded = expandedIds.contains(mood.id)
                tvNote.visibility = if (isExpanded) View.VISIBLE else View.GONE
                btnToggleNote.rotation = if (isExpanded) 180f else 0f

                btnToggleNote.setOnClickListener {
                    if (expandedIds.contains(mood.id)) {
                        expandedIds.remove(mood.id)
                    } else {
                        expandedIds.add(mood.id)
                    }
                    notifyItemChanged(bindingAdapterPosition)
                }
            }
        }
    }
}
