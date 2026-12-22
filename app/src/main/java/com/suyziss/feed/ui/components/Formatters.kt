package com.suyziss.feed.ui.components

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatRelativeTime(timestamp: Long, now: Long = System.currentTimeMillis()): String {
    if (timestamp <= 0L) return "недавно"
    val diff = (now - timestamp).coerceAtLeast(0L)
    val seconds = diff / 1000L
    val minutes = seconds / 60L
    val hours = minutes / 60L
    val days = hours / 24L
    return when {
        seconds < 45 -> "сейчас"
        minutes < 60 -> "$minutes мин"
        hours < 24 -> "$hours ч"
        days == 1L -> "вчера"
        days < 7 -> "$days д"
        else -> SimpleDateFormat("d MMM", Locale.forLanguageTag("ru")).format(Date(timestamp))
    }
}

fun formatCompactCount(count: Int): String = when {
    count >= 1_000_000 -> String.format(Locale.US, "%.1fM", count / 1_000_000f).replace(".0M", "M")
    count >= 1_000 -> String.format(Locale.US, "%.1fK", count / 1_000f).replace(".0K", "K")
    else -> count.toString()
}
