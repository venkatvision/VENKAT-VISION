package com.venkatvision.panels

import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.IsoFields
import java.util.Locale

data class ClockDisplay(
    val time: String,      // "2:05" or "14:05"
    val period: String,    // "PM" or "" in 24h mode
    val seconds: String,   // "09"
    val date: String,      // "Wednesday, 16 December 2026"
    val zone: String,      // "UTC+05:30 · Asia/Kolkata"
    val weekDay: String,   // "Week 51 · Day 350"
)

object ClockFormatter {
    fun format(now: ZonedDateTime, locale: Locale = Locale.getDefault(), use24h: Boolean = false): ClockDisplay {
        val time = DateTimeFormatter.ofPattern(if (use24h) "HH:mm" else "h:mm", locale).format(now)
        val period = if (use24h) "" else DateTimeFormatter.ofPattern("a", locale).format(now)
        val seconds = DateTimeFormatter.ofPattern("ss", locale).format(now)
        val date = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", locale).format(now)
        val offset = if (now.offset.totalSeconds == 0) "UTC" else "UTC" + now.offset.id
        val week = now.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
        return ClockDisplay(time, period, seconds, date, "$offset · ${now.zone.id}", "Week $week · Day ${now.dayOfYear}")
    }
}
