package com.bulliongrin.app.ui.activities

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bulliongrin.app.R
import com.bulliongrin.app.data.entity.SavingsRecord
import com.bulliongrin.app.databinding.ActivityRecordsBinding
import com.bulliongrin.app.ui.adapters.SavingsRecordAdapter
import com.bulliongrin.app.ui.dialogs.GameCalendarDialog
import com.bulliongrin.app.viewmodel.SavingsViewModel

class RecordsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecordsBinding
    private val viewModel: SavingsViewModel by viewModels()
    private lateinit var adapter: SavingsRecordAdapter

    private var allRecords: List<SavingsRecord> = emptyList()
    private var dateRangeStart: Long? = null
    private var dateRangeEnd: Long? = null
    private var dateRangeLabel: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecordsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupObservers()
        setupFilters()
        setupDateFilter()

        binding.btnBack.setOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = SavingsRecordAdapter()
        binding.rvRecords.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.allRecords.observe(this) { records ->
            allRecords = records ?: emptyList()
            applyFilters()
        }
    }

    private fun setupFilters() {
        binding.cgFilters.setOnCheckedStateChangeListener { _, _ -> applyFilters() }
    }

    private fun setupDateFilter() {
        binding.btnDateFilter.setOnClickListener {
            GameCalendarDialog.create(this) { start, end, label ->
                dateRangeStart = start
                dateRangeEnd = end
                dateRangeLabel = label
                binding.tvActiveDateFilter.visibility = View.VISIBLE
                binding.tvActiveDateFilter.text = getString(R.string.date_filter_active_format, label)
                applyFilters()
            }.show()
        }

        binding.tvActiveDateFilter.setOnClickListener {
            dateRangeStart = null
            dateRangeEnd = null
            dateRangeLabel = null
            binding.tvActiveDateFilter.visibility = View.GONE
            applyFilters()
        }
    }

    private fun applyFilters() {
        val checkedId = binding.cgFilters.checkedChipIds.firstOrNull()

        var filtered = when (checkedId) {
            binding.chipDaily.id -> allRecords.filter { it.frequency == "Daily" }
            binding.chipWeekly.id -> allRecords.filter { it.frequency == "Weekly" }
            binding.chipMonthly.id -> allRecords.filter { it.frequency == "Monthly" }
            else -> allRecords
        }

        val start = dateRangeStart
        val end = dateRangeEnd
        if (start != null && end != null) {
            filtered = filtered.filter { it.date in start..end }
        }

        adapter.submitList(filtered)

        if (filtered.isEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.rvRecords.visibility = View.GONE
        } else {
            binding.tvEmpty.visibility = View.GONE
            binding.rvRecords.visibility = View.VISIBLE
        }
    }
}
