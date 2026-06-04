package com.habitu.tracker.ui.mood

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.habitu.tracker.data.MoodOption
import com.habitu.tracker.databinding.ItemMoodOptionBinding

class MoodOptionsAdapter(
    private val moodOptions: List<MoodOption>,
    private val onMoodSelected: (MoodOption) -> Unit
) : RecyclerView.Adapter<MoodOptionsAdapter.MoodOptionViewHolder>() {
    
    private var selectedPosition = -1
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodOptionViewHolder {
        val binding = ItemMoodOptionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MoodOptionViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: MoodOptionViewHolder, position: Int) {
        holder.bind(moodOptions[position], position)
    }
    
    override fun getItemCount(): Int = moodOptions.size
    
    inner class MoodOptionViewHolder(private val binding: ItemMoodOptionBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(moodOption: MoodOption, position: Int) {
            binding.apply {
                tvEmoji.text = moodOption.emoji
                tvMoodName.text = moodOption.name
                
                // Show/hide selection indicator
                selectionIndicator.visibility = if (selectedPosition == position) {
                    android.view.View.VISIBLE
                } else {
                    android.view.View.INVISIBLE
                }
                
                // Set click listener
                root.setOnClickListener {
                    val previousPosition = selectedPosition
                    selectedPosition = position
                    
                    // Notify changes for animation
                    if (previousPosition != -1) {
                        notifyItemChanged(previousPosition)
                    }
                    notifyItemChanged(selectedPosition)
                    
                    onMoodSelected(moodOption)
                }
            }
        }
    }
}
