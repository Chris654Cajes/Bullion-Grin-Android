package com.bulliongrin.app.ui.activities

import android.Manifest
import android.app.TimePickerDialog
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.CompoundButton
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bulliongrin.app.databinding.ActivitySettingsBinding
import com.bulliongrin.app.R
import com.bulliongrin.app.ui.dialogs.ReportOptionsDialog
import com.bulliongrin.app.utils.CurrencyUtils
import com.bulliongrin.app.utils.NotificationHelper
import com.bulliongrin.app.utils.ReminderScheduler
import com.bulliongrin.app.utils.SummaryPeriod
import java.util.Locale

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                // Permission denied — reflect that the toggles won't actually deliver notifications.
                binding.switchNotifications.isChecked = false
                ReminderScheduler.setReminderEnabled(this, false)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        setupCurrencyDropdown()
        setupReminderSwitch()
        setupSummarySwitches()
        setupTimePicker()
        setupReportGeneration()
    }

    private fun setupCurrencyDropdown() {
        val currencies = CurrencyUtils.getAllCurrencies()
        val adapter = ArrayAdapter(
            this,
            R.layout.item_dropdown,
            currencies.map { it.second },
        )
        binding.actvCurrency.setAdapter(adapter)

        val currentCode = CurrencyUtils.getSelectedCurrencyCode(this)
        val currentIndex = currencies.indexOfFirst { it.first == currentCode }
        if (currentIndex >= 0) {
            binding.actvCurrency.setText(currencies[currentIndex].second, false)
        }

        binding.actvCurrency.setOnItemClickListener { _, _, position, _ ->
            val selectedCode = currencies[position].first
            CurrencyUtils.saveSelectedCurrencyCode(this, selectedCode)
        }
    }

    private fun setupReminderSwitch() {
        binding.switchNotifications.isChecked = ReminderScheduler.isReminderEnabled(this)
        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            handleToggle(isChecked) { enabled -> ReminderScheduler.setReminderEnabled(this, enabled) }
        }
    }

    private fun setupSummarySwitches() {
        bindSummarySwitch(binding.switchSummaryDaily, SummaryPeriod.DAILY)
        bindSummarySwitch(binding.switchSummaryWeekly, SummaryPeriod.WEEKLY)
        bindSummarySwitch(binding.switchSummaryMonthly, SummaryPeriod.MONTHLY)
        bindSummarySwitch(binding.switchSummaryYearly, SummaryPeriod.YEARLY)
    }

    private fun bindSummarySwitch(switch: CompoundButton, period: SummaryPeriod) {
        switch.isChecked = ReminderScheduler.isSummaryEnabled(this, period)
        switch.setOnCheckedChangeListener { _, isChecked ->
            handleToggle(isChecked) { enabled -> ReminderScheduler.setSummaryEnabled(this, period, enabled) }
        }
    }

    /** Requests the POST_NOTIFICATIONS runtime permission (Android 13+) before actually enabling a toggle. */
    private fun handleToggle(isChecked: Boolean, apply: (Boolean) -> Unit) {
        if (isChecked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasNotificationPermission(this)
        ) {
            apply(true)
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            apply(isChecked)
        }
    }

    private fun setupTimePicker() {
        updateTimeButtonLabel()
        binding.btnNotificationTime.setOnClickListener {
            val hour = ReminderScheduler.getHour(this)
            val minute = ReminderScheduler.getMinute(this)
            TimePickerDialog(
                this,
                { _, selectedHour, selectedMinute ->
                    ReminderScheduler.setTime(this, selectedHour, selectedMinute)
                    updateTimeButtonLabel()
                },
                hour,
                minute,
                false,
            ).show()
        }
    }

    private fun updateTimeButtonLabel() {
        val hour = ReminderScheduler.getHour(this)
        val minute = ReminderScheduler.getMinute(this)
        val amPm = if (hour >= 12) "PM" else "AM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        binding.btnNotificationTime.text = String.format(Locale.getDefault(), "%d:%02d %s", displayHour, minute, amPm)
    }

    private fun setupReportGeneration() {
        binding.btnGenerateReport.setOnClickListener {
            ReportOptionsDialog.show(this)
        }
    }
}
