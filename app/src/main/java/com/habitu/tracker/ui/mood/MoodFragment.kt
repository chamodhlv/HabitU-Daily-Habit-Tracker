package com.habitu.tracker.ui.mood

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import android.graphics.drawable.ColorDrawable
import android.graphics.Color
import com.google.android.material.button.MaterialButton
import com.habitu.tracker.R
import com.habitu.tracker.data.DataManager
import com.habitu.tracker.data.MoodEntry
import com.habitu.tracker.databinding.FragmentMoodBinding
import java.text.SimpleDateFormat
import java.util.*
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.formatter.ValueFormatter
import kotlin.math.roundToInt

class MoodFragment : Fragment() {
    
    private var _binding: FragmentMoodBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var dataManager: DataManager
    private lateinit var moodAdapter: MoodAdapter
    private var moods = mutableListOf<MoodEntry>()
    private var weekOffset: Int = 0 // 0 = current week, -1 = previous week, etc.
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        dataManager = DataManager.getInstance(requireContext())
        setupRecyclerView()
        setupChart()
        setupWeekNav()
        setupClickListeners()
        loadMoods()
    }
    
    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(
            moods = moods,
            onDeleteClick = { mood ->
                showDeleteConfirmationDialog(mood)
            }
        )
        
        binding.rvMoods.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = moodAdapter
        }
    }
    
    private fun setupClickListeners() {
        binding.fabAddMood.setOnClickListener {
            onAddMoodClicked()
        }
    }

    

    private fun onAddMoodClicked() {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        val todayMoods = dataManager.getMoodsForDate(today)
        if (todayMoods.isNotEmpty()) {
            // Custom rounded dialog: Replace or Cancel
            val dialogView = layoutInflater.inflate(R.layout.dialog_replace_mood, null)
            val dialog = AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create()
            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

            val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btn_cancel)
            val btnReplace = dialogView.findViewById<MaterialButton>(R.id.btn_replace)
            btnCancel.setOnClickListener { dialog.dismiss() }
            btnReplace.setOnClickListener {
                dataManager.deleteMoodEntry(todayMoods.first().id)
                dialog.dismiss()
                loadMoods()
                showAddMoodDialog()
            }
            dialog.show()
        } else {
            showAddMoodDialog()
        }
    }
    
    private fun loadMoods() {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        val todayMoods = dataManager.getMoodsForDate(today).sortedByDescending { it.timestamp }
        moods.clear()
        // Keep only one (latest) mood for today
        if (todayMoods.isNotEmpty()) {
            moods.add(todayMoods.first())
        }
        moodAdapter.notifyDataSetChanged()

        // Show/hide empty state
        if (moods.isEmpty()) {
            binding.rvMoods.visibility = View.GONE
            binding.tvEmptyState.visibility = View.VISIBLE
        } else {
            binding.rvMoods.visibility = View.VISIBLE
            binding.tvEmptyState.visibility = View.GONE
        }

        updateChart()
    }
    
    private fun showAddMoodDialog() {
        val dialog = AddMoodDialog()
        dialog.setOnMoodSavedListener { moodEntry ->
            dataManager.addOrReplaceTodayMood(moodEntry)
            loadMoods()
        }
        dialog.show(childFragmentManager, "AddMoodDialog")
    }
    
    private fun showDeleteConfirmationDialog(mood: MoodEntry) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_confirm_delete, null)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialogView.findViewById<android.widget.TextView>(R.id.tv_title).text = getString(R.string.delete)
        dialogView.findViewById<android.widget.TextView>(R.id.tv_message).text = getString(R.string.confirm_delete)

        val btnCancel = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_cancel)
        val btnDelete = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_delete)
        btnCancel.setOnClickListener { dialog.dismiss() }
        btnDelete.setOnClickListener {
            dataManager.deleteMoodEntry(mood.id)
            dialog.dismiss()
            loadMoods()
        }
        dialog.show()
    }

    private fun setupChart() {
        binding.lineChartMood.apply {
            description.isEnabled = false
            legend.isEnabled = false
            axisRight.isEnabled = false

            axisLeft.apply {
                axisMinimum = 0f
                axisMaximum = 6f
                granularity = 1f
                setLabelCount(7, true)
                setDrawGridLines(true)
                valueFormatter = object : ValueFormatter() {
                    private val labels = arrayOf("", "😡", "😔", "😴", "😐", "😊", "😄")
                    override fun getAxisLabel(value: Float, axis: com.github.mikephil.charting.components.AxisBase?): String {
                        val i = value.toInt()
                        return if (i in labels.indices) labels[i] else ""
                    }
                }
            }

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                granularity = 1f
                isGranularityEnabled = true
                setLabelCount(7, true)
                axisMinimum = 0f
                axisMaximum = 6f
                setDrawGridLines(false)
            }

            setNoDataText("No mood data for the last 7 days")
        }
    }

    private fun setupWeekNav() {
        binding.btnPrevWeek.setOnClickListener {
            weekOffset -= 1
            updateWeekLabel()
            updateChart()
        }
        binding.btnNextWeek.setOnClickListener {
            if (weekOffset < 0) {
                weekOffset += 1
                updateWeekLabel()
                updateChart()
            }
        }
        updateWeekLabel()
    }

    private fun updateWeekLabel() {
        val (start, end) = getWeekBounds(weekOffset)
        val fmt = SimpleDateFormat("dd MMM", Locale.getDefault())
        val label = if (weekOffset == 0) getString(R.string.this_week, fmt.format(start.time), fmt.format(end.time))
        else if (weekOffset == -1) getString(R.string.last_week, fmt.format(start.time), fmt.format(end.time))
        else getString(R.string.week_range, fmt.format(start.time), fmt.format(end.time))
        binding.tvWeekLabel.text = label
        // prevent moving into future weeks
        binding.btnNextWeek.isEnabled = weekOffset < 0
    }

    private fun getWeekBounds(offset: Int): Pair<Calendar, Calendar> {
        val cal = Calendar.getInstance()
        // Move by week offset
        cal.add(Calendar.WEEK_OF_YEAR, offset)
        // Normalize to start of week
        val firstDay = Calendar.SUNDAY
        cal.firstDayOfWeek = firstDay
        cal.set(Calendar.DAY_OF_WEEK, firstDay)
        // Start at 00:00
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)

        val start = cal.clone() as Calendar
        val end = cal.clone() as Calendar
        end.add(Calendar.DAY_OF_YEAR, 6)
        end.set(Calendar.HOUR_OF_DAY, 23)
        end.set(Calendar.MINUTE, 59)
        end.set(Calendar.SECOND, 59)
        end.set(Calendar.MILLISECOND, 999)
        return start to end
    }

    private fun updateChart() {
        // Build labels and dates for the selected week's 7 days
        val dayLabelFormat = SimpleDateFormat("EEE", Locale.getDefault())
        val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        val (start, _) = getWeekBounds(weekOffset)
        val labels = mutableListOf<String>()
        val dateKeys = mutableListOf<String>()
        val cursor = start.clone() as Calendar
        for (i in 0..6) {
            labels.add(dayLabelFormat.format(cursor.time))
            dateKeys.add(keyFormat.format(cursor.time))
            cursor.add(Calendar.DAY_OF_YEAR, 1)
        }

        // Map moods by date (keep the latest per day)
        val moodsByDate: Map<String, MoodEntry> = dataManager.getMoods()
            .groupBy { it.date }
            .mapValues { entry -> entry.value.maxByOrNull { it.timestamp }!! }

        // Create entries only for days that have a mood
        val entries = mutableListOf<Entry>()
        dateKeys.forEachIndexed { index, key ->
            moodsByDate[key]?.let { mood ->
                entries.add(Entry(index.toFloat(), moodScore(mood.moodName).toFloat()))
            }
        }

        // Always show chart. If no entries, draw an empty transparent dataset over the 7-day x-axis
        binding.lineChartMood.visibility = View.VISIBLE

        // Configure x-axis labels with rounding to align 0..6
        binding.lineChartMood.xAxis.valueFormatter = object : ValueFormatter() {
            override fun getAxisLabel(value: Float, axis: com.github.mikephil.charting.components.AxisBase?): String {
                val i = value.roundToInt()
                return if (i in labels.indices) labels[i] else ""
            }
        }
        binding.lineChartMood.xAxis.setLabelCount(7, true)

        // Build dataset: real entries if present, otherwise transparent baseline so axes remain visible
        val dataSet = if (entries.isNotEmpty()) {
            LineDataSet(entries, "Mood Trend").apply {
                setColor(Color.parseColor("#4CAF50"))
                setCircleColor(Color.parseColor("#4CAF50"))
                setLineWidth(2f)
                setCircleRadius(3.5f)
                setDrawValues(false)
                setMode(LineDataSet.Mode.LINEAR)
            }
        } else {
            val emptyEntries = (0..6).map { Entry(it.toFloat(), 0f) }
            LineDataSet(emptyEntries, "").apply {
                setColor(Color.TRANSPARENT)
                setCircleColor(Color.TRANSPARENT)
                setDrawCircles(false)
                setLineWidth(0f)
                setDrawValues(false)
                setMode(LineDataSet.Mode.LINEAR)
            }
        }

        binding.lineChartMood.data = LineData(dataSet)
        binding.lineChartMood.animateY(500)
        binding.lineChartMood.invalidate()
    }

    private fun moodScore(moodName: String): Int = when (moodName) {
        "Great" -> 6
        "Happy" -> 5
        "Neutral" -> 4
        "Tired" -> 3
        "Sad" -> 2
        "Angry" -> 1
        else -> 0
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}
