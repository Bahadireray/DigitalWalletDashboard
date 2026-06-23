package com.example.digitalwalletdashboard.core.util

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object MoneyFormatter {

    private val trySymbols = DecimalFormatSymbols(Locale.US).apply {
        currencySymbol = "₺"
    }

    private val tryFormatter = DecimalFormat("¤#,##0.00", trySymbols)

    fun formatTry(amount: BigDecimal): String {
        return tryFormatter.format(amount)
    }

    fun formatSignedTry(amount: BigDecimal): String {
        val sign = when {
            amount.signum() > 0 -> "+"
            amount.signum() < 0 -> "-"
            else -> ""
        }

        return sign + formatTry(amount.abs())
    }

    fun format(
        amount: BigDecimal,
        currency: String
    ): String {
        return when (currency.uppercase()) {
            "TRY" -> formatTry(amount)
            else -> "${currency.uppercase()} ${amount.setScale(2)}"
        }
    }

    fun formatSigned(
        amount: BigDecimal,
        currency: String
    ): String {
        val sign = when {
            amount.signum() > 0 -> "+"
            amount.signum() < 0 -> "-"
            else -> ""
        }

        return sign + format(amount.abs(), currency)
    }
}