package org.paganpath.app.ui.screens

import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale
import org.paganpath.app.data.CalendarEntry

/** Next date (today or later) a fixed-date festival falls on, or null for monthly/lunar ones. */
fun nextOccurrence(entry: CalendarEntry, today: LocalDate = LocalDate.now()): LocalDate? {
    val f = entry.festival
    if (f.month !in 1..12) return null
    val day = if (f.day in 1..31) f.day else 1
    fun dateIn(year: Int): LocalDate {
        val m = Month.of(f.month)
        val safeDay = minOf(day, m.length(java.time.Year.isLeap(year.toLong())))
        return LocalDate.of(year, m, safeDay)
    }
    val thisYear = dateIn(today.year)
    return if (thisYear.isBefore(today)) dateIn(today.year + 1) else thisYear
}

fun monthName(month: Int): String =
    Month.of(month).getDisplayName(TextStyle.FULL, Locale.getDefault())

fun upcoming(entries: List<CalendarEntry>, count: Int, today: LocalDate = LocalDate.now()): List<Pair<CalendarEntry, LocalDate>> =
    entries.mapNotNull { e -> nextOccurrence(e, today)?.let { e to it } }
        .sortedBy { it.second }
        .take(count)

fun daysUntilText(date: LocalDate, today: LocalDate = LocalDate.now()): String {
    val d = java.time.temporal.ChronoUnit.DAYS.between(today, date)
    return when {
        d == 0L -> "Today"
        d == 1L -> "Tomorrow"
        else -> "In $d days"
    }
}
