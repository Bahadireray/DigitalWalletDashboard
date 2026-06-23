package com.example.digitalwalletdashboard.core.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateTimeUtils {
    private val formatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMM dd, yyyy • HH:mm", Locale.US)

    fun formatTransactionDate(
        value: String,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        return try {
            Instant.parse(value).atZone(zoneId).format(formatter)
        } catch (_: Exception) {
            value
        }
    }
}

fun String.formatTransactionDate(): String = DateTimeUtils.formatTransactionDate(this)
