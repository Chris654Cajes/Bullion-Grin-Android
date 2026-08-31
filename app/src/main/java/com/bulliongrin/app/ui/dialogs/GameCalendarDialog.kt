package com.bulliongrin.app.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.GridLayout
import android.widget.TextView
import com.bulliongrin.app.R
import com.bulliongrin.app.utils.InsetsUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * A fully custom, video-game-styled calendar modal for the Vault Records screen.
 * Supports both a single specific date and a start/end date range, toggled with chips.
 */
class GameCalendarDialog private constructor(
    private val activity: Activity,
    private val onApply: (start: Long, end: Long, label: String) -> Unit,
) {

    private val dialog = Dialog(activity)
    private lateinit var monthCalendar: Calendar
    private var rangeMode = false
    private var startDate: Calendar? = null
    private var endDate: Calendar? = null
    private val today = Calendar.getInstance()

    private lateinit var gridDays: GridLayout
    private lateinit var tvMonthYear: TextView
    private lateinit var tvSummary: TextView

    private fun build() {
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val view = LayoutInflater.from(activity).inflate(R.layout.dialog_game_calendar, null)
        dialog.setContentView(view)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (activity.resources.displayMetrics.widthPixels * 0.92).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )
        InsetsUtils.applySystemBarInsetsToDialog(dialog)

        gridDays = view.findViewById(R.id.gridDays)
        tvMonthYear = view.findViewById(R.id.tvMonthYear)
        tvSummary = view.findViewById(R.id.tvSelectionSummary)
        monthCalendar = Calendar.getInstance()

        setupWeekdayHeader(view.findViewById(R.id.gridWeekdays))

        view.findViewById<View>(R.id.btnCloseCalendar).setOnClickListener { dialog.dismiss() }
        view.findViewById<View>(R.id.btnPrevMonth).setOnClickListener {
            monthCalendar.add(Calendar.MONTH, -1)
            renderMonth()
        }
        view.findViewById<View>(R.id.btnNextMonth).setOnClickListener {
            monthCalendar.add(Calendar.MONTH, 1)
            renderMonth()
        }

        val chipGroup = view.findViewById<com.google.android.material.chip.ChipGroup>(R.id.cgMode)
        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            rangeMode = checkedIds.firstOrNull() == R.id.chipDateRange
            startDate = null
            endDate = null
            renderMonth()
        }

        view.findViewById<View>(R.id.btnClearDates).setOnClickListener {
            startDate = null
            endDate = null
            renderMonth()
        }

        view.findViewById<View>(R.id.btnApplyDates).setOnClickListener {
            val start = startDate
            if (start == null) {
                tvSummary.text = activity.getString(R.string.no_date_selected)
                return@setOnClickListener
            }
            val startMillis = startOfDay(start)
            val endMillis = endOfDay(endDate ?: start)
            val label = buildLabel()
            onApply(startMillis, endMillis, label)
            dialog.dismiss()
        }

        renderMonth()
    }

    private fun setupWeekdayHeader(grid: GridLayout) {
        val labels = listOf("SU", "MO", "TU", "WE", "TH", "FR", "SA")
        grid.removeAllViews()
        labels.forEach { label ->
            val tv = TextView(activity).apply {
                text = label
                gravity = Gravity.CENTER
                setTextColor(activity.getColor(R.color.text_muted))
                textSize = 11f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(labels.indexOf(label), 1f)
                }
            }
            grid.addView(tv)
        }
    }

    private fun renderMonth() {
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        tvMonthYear.text = sdf.format(monthCalendar.time)

        gridDays.removeAllViews()
        val firstOfMonth = monthCalendar.clone() as Calendar
        firstOfMonth.set(Calendar.DAY_OF_MONTH, 1)
        val startOffset = firstOfMonth.get(Calendar.DAY_OF_WEEK) - 1
        val daysInMonth = firstOfMonth.getActualMaximum(Calendar.DAY_OF_MONTH)

        for (i in 0 until startOffset) {
            gridDays.addView(emptyCell(i))
        }

        for (day in 1..daysInMonth) {
            val cellCal = firstOfMonth.clone() as Calendar
            cellCal.set(Calendar.DAY_OF_MONTH, day)
            gridDays.addView(dayCell(cellCal, startOffset + day - 1))
        }

        updateSummary()
    }

    private fun emptyCell(index: Int): View = View(activity).apply {
        layoutParams = GridLayout.LayoutParams().apply {
            width = 0
            height = dp(40)
            columnSpec = GridLayout.spec(index % 7, 1f)
        }
    }

    private fun dayCell(cellCal: Calendar, index: Int): View {
        val tv = TextView(activity)
        tv.text = cellCal.get(Calendar.DAY_OF_MONTH).toString()
        tv.gravity = Gravity.CENTER
        tv.textSize = 13f
        tv.layoutParams = GridLayout.LayoutParams().apply {
            width = 0
            height = dp(40)
            columnSpec = GridLayout.spec(index % 7, 1f)
            setMargins(dp(2), dp(2), dp(2), dp(2))
        }

        val isToday = isSameDay(cellCal, today)
        val isSelectedStart = startDate != null && isSameDay(cellCal, startDate!!)
        val isSelectedEnd = endDate != null && isSameDay(cellCal, endDate!!)
        val isInRange = rangeMode && startDate != null && endDate != null &&
            cellCal.timeInMillis in startOfDay(startDate!!)..endOfDay(endDate!!)

        when {
            isSelectedStart || isSelectedEnd -> {
                tv.setBackgroundResource(R.drawable.bg_calendar_day_selected)
                tv.setTextColor(activity.getColor(R.color.black_on_gold))
                tv.setTypeface(tv.typeface, android.graphics.Typeface.BOLD)
            }
            isInRange -> {
                tv.setBackgroundResource(R.drawable.bg_calendar_day_range)
                tv.setTextColor(activity.getColor(R.color.gold_amber_light))
            }
            isToday -> {
                tv.setBackgroundResource(R.drawable.bg_calendar_day_today)
                tv.setTextColor(activity.getColor(R.color.gold_amber))
            }
            else -> {
                tv.setBackgroundColor(Color.TRANSPARENT)
                tv.setTextColor(activity.getColor(R.color.text_primary))
            }
        }

        tv.setOnClickListener { onDayClicked(cellCal) }
        return tv
    }

    private fun onDayClicked(cellCal: Calendar) {
        if (!rangeMode) {
            startDate = cellCal
            endDate = null
        } else {
            when {
                startDate == null -> startDate = cellCal
                endDate == null -> {
                    if (cellCal.before(startDate)) {
                        endDate = startDate
                        startDate = cellCal
                    } else {
                        endDate = cellCal
                    }
                }
                else -> {
                    startDate = cellCal
                    endDate = null
                }
            }
        }
        renderMonth()
    }

    private fun updateSummary() {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        tvSummary.text = when {
            startDate == null -> activity.getString(R.string.no_date_selected)
            !rangeMode || endDate == null -> sdf.format(startDate!!.time)
            else -> "${sdf.format(startDate!!.time)}  →  ${sdf.format(endDate!!.time)}"
        }
    }

    private fun buildLabel(): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val start = startDate ?: return ""
        val end = endDate
        return if (end == null || !rangeMode) sdf.format(start.time) else "${sdf.format(start.time)} - ${sdf.format(end.time)}"
    }

    private fun isSameDay(a: Calendar, b: Calendar) =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

    private fun startOfDay(cal: Calendar): Long {
        val c = cal.clone() as Calendar
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun endOfDay(cal: Calendar): Long {
        val c = cal.clone() as Calendar
        c.set(Calendar.HOUR_OF_DAY, 23); c.set(Calendar.MINUTE, 59); c.set(Calendar.SECOND, 59); c.set(Calendar.MILLISECOND, 999)
        return c.timeInMillis
    }

    private fun dp(value: Int): Int = (value * activity.resources.displayMetrics.density).toInt()

    fun show() = dialog.show()

    companion object {
        fun create(activity: Activity, onApply: (start: Long, end: Long, label: String) -> Unit): GameCalendarDialog {
            val d = GameCalendarDialog(activity, onApply)
            d.build()
            return d
        }
    }
}
