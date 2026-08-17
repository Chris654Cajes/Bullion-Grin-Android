package com.bulliongrin.app.utils

import android.content.Context
import androidx.core.content.edit
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

object CurrencyUtils {
    private const val PREFS_NAME = "BullionGrinPrefs"
    private const val KEY_CURRENCY_CODE = "currency_code"

    fun getSelectedCurrencyCode(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_CURRENCY_CODE, "USD") ?: "USD"
    }

    fun saveSelectedCurrencyCode(context: Context, code: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit {
            putString(KEY_CURRENCY_CODE, code)
        }
    }

    fun formatAmount(context: Context, amount: Double): String {
        val code = getSelectedCurrencyCode(context)
        return try {
            val format = NumberFormat.getCurrencyInstance()
            format.currency = Currency.getInstance(code)
            format.format(amount)
        } catch (e: Exception) {
            String.format(Locale.getDefault(), "%s %.2f", code, amount)
        }
    }

    /** Every ISO-4217 currency available on-device, sorted alphabetically, ready for a dropdown. */
    fun getAllCurrencies(): List<Pair<String, String>> {
        return Currency.getAvailableCurrencies()
            .asSequence()
            .sortedBy { it.currencyCode }
            .map { currency ->
                val symbol = currency.getSymbol(Locale.getDefault())
                val display = if (symbol != currency.currencyCode) {
                    "${currency.currencyCode} ($symbol) - ${currency.displayName}"
                } else {
                    "${currency.currencyCode} - ${currency.displayName}"
                }
                currency.currencyCode to display
            }
            .toList()
    }
}
