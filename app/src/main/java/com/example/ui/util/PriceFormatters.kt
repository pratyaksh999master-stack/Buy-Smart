package com.example.ui.util

import java.text.DecimalFormat
import java.util.concurrent.TimeUnit

object PriceFormatters {
    private val wholeFormat = DecimalFormat("#,##0")
    private val decimalFormat = DecimalFormat("#,##0.##")

    fun formatPrice(amount: Double, currencySymbol: String): String {
        val formatted = if (amount % 1.0 == 0.0) {
            wholeFormat.format(amount)
        } else {
            decimalFormat.format(amount)
        }
        return "$currencySymbol$formatted"
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return "${DecimalFormat("#,##0").format(kb)} KB"
        val mb = kb / 1024.0
        return "${DecimalFormat("#,##0.1").format(mb)} MB"
    }

    fun formatRelativeTime(timestampMs: Long): String {
        val diff = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
        if (minutes < 1) return "Just now"
        if (minutes < 60) return "${minutes}m ago"
        val hours = TimeUnit.MILLISECONDS.toHours(diff)
        if (hours < 24) return "${hours}h ago"
        val days = TimeUnit.MILLISECONDS.toDays(diff)
        return "${days}d ago"
    }
}
