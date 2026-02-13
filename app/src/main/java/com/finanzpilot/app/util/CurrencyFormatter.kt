package com.finanzpilot.app.util

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

object CurrencyFormatter {
    private var currencyCode: String = "EUR"

    fun setCurrency(code: String) {
        currencyCode = code
    }

    fun format(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale.GERMANY)
        formatter.currency = Currency.getInstance(currencyCode)
        return formatter.format(amount)
    }

    fun formatCompact(amount: Double): String {
        return when {
            amount >= 1_000_000 -> String.format("%.1fM €", amount / 1_000_000)
            amount >= 1_000 -> String.format("%.1fK €", amount / 1_000)
            else -> format(amount)
        }
    }
}
