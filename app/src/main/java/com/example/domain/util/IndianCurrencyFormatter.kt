package com.example.domain.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object IndianCurrencyFormatter {

    fun format(
        amount: Double,
        privacyHidden: Boolean = false,
        showDecimals: Boolean = false,
        showPlusSign: Boolean = false
    ): String {
        if (privacyHidden) return "₹ ••••••"
        val isNegative = amount < -0.004
        val absVal = abs(amount)
        val sign = when {
            isNegative -> "-"
            showPlusSign && absVal > 0.004 -> "+"
            else -> ""
        }

        val totalPaise = (absVal * 100.0).roundToLong()
        val integerPart = totalPaise / 100L
        val decimalPart = totalPaise % 100L

        val formattedInt = formatIndianInteger(integerPart)
        return if (showDecimals || decimalPart != 0L) {
            val decStr = decimalPart.toString().padStart(2, '0')
            "${sign}₹$formattedInt.$decStr"
        } else {
            "${sign}₹$formattedInt"
        }
    }

    fun formatCompact(amount: Double, privacyHidden: Boolean = false): String {
        if (privacyHidden) return "₹ ••••"
        val isNeg = amount < -0.004
        val absVal = abs(amount)
        val sign = if (isNeg) "-" else ""
        return when {
            absVal >= 10_000_000.0 -> "${sign}₹${String.format(Locale.US, "%.2f", absVal / 10_000_000.0)} Cr"
            absVal >= 100_000.0 -> "${sign}₹${String.format(Locale.US, "%.2f", absVal / 100_000.0)} L"
            else -> format(amount, privacyHidden = false)
        }
    }

    private fun formatIndianInteger(number: Long): String {
        val str = number.toString()
        if (str.length <= 3) return str
        val lastThree = str.takeLast(3)
        val remaining = str.dropLast(3)
        val sb = StringBuilder()
        var count = 0
        for (i in remaining.length - 1 downTo 0) {
            sb.append(remaining[i])
            count++
            if (count % 2 == 0 && i != 0) {
                sb.append(',')
            }
        }
        return "${sb.reverse()},$lastThree"
    }

    fun formatDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    fun formatMonthYear(millis: Long): String {
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    fun formatDateTime(millis: Long): String {
        if (millis <= 0L) return "Never"
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        return sdf.format(Date(millis))
    }
}
