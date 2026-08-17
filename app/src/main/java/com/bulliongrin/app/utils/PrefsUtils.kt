package com.bulliongrin.app.utils

import android.content.Context

object PrefsUtils {
    private const val PREFS_NAME = "BullionGrinPrefs"
    private const val KEY_FIRST_RUN = "first_run"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isFirstRun(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_FIRST_RUN, true)
    }

    fun setFirstRunCompleted(context: Context) {
        prefs(context).edit().putBoolean(KEY_FIRST_RUN, false).apply()
    }
}