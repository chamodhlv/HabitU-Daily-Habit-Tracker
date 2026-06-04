package com.habitu.tracker.ui.mood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import androidx.recyclerview.widget.GridLayoutManager
import com.habitu.tracker.data.MoodEntry
import com.habitu.tracker.data.MoodOption
import com.habitu.tracker.databinding.DialogAddMoodBinding

class AddMoodDialog : com.google.android.material.bottomsheet.BottomSheetDialogFragment() {
    
    private var _binding: DialogAddMoodBinding? = null
    private val binding get() = _binding!!
    
    private var onMoodSavedListener: ((MoodEntry) -> Unit)? = null
    private var selectedMoodOption: MoodOption? = null
    private lateinit var moodOptionsAdapter: MoodOptionsAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddMoodBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupMoodOptionsRecyclerView()
        setupClickListeners()
    }

    override fun onStart() {
        super.onStart()
        // Ensure the bottom sheet opens expanded and full width
        (dialog as? BottomSheetDialog)?.let { sheetDialog ->
            // Expand behavior
            sheetDialog.behavior.apply {
                state = BottomSheetBehavior.STATE_EXPANDED
                skipCollapsed = true
                isFitToContents = true
            }
            // Force bottom sheet container to match parent width
            val bottomSheet = sheetDialog.findViewById<android.widget.FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.layoutParams = bottomSheet?.layoutParams?.apply {
                width = ViewGroup.LayoutParams.MATCH_PARENT
            }
        }
    }
    
    private fun setupMoodOptionsRecyclerView() {
        moodOptionsAdapter = MoodOptionsAdapter(
            moodOptions = MoodEntry.MOOD_OPTIONS,
            onMoodSelected = { moodOption ->
                selectedMoodOption = moodOption
                binding.btnSave.isEnabled = true
            }
        )
        
        binding.rvMoodOptions.apply {
            layoutManager = GridLayoutManager(requireContext(), 3)
            adapter = moodOptionsAdapter
        }
    }
    
    private fun setupClickListeners() {
        binding.btnCancel.setOnClickListener {
            dismiss()
        }
        
        binding.btnSave.setOnClickListener {
            saveMood()
        }
    }
    
    private fun saveMood() {
        val selectedMood = selectedMoodOption ?: return
        val note = binding.etNote.text.toString().trim()
        
        val moodEntry = MoodEntry(
            emoji = selectedMood.emoji,
            moodName = selectedMood.name,
            note = note
        )
        
        onMoodSavedListener?.invoke(moodEntry)
        dismiss()
    }
    
    fun setOnMoodSavedListener(listener: (MoodEntry) -> Unit) {
        onMoodSavedListener = listener
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
