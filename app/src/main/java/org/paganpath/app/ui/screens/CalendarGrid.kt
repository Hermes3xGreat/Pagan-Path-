package org.paganpath.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import org.paganpath.app.data.CalendarEntry
import org.paganpath.app.ui.theme.parseHex

/** Festivals with a fixed day in this month, keyed by day of month. */
fun festivalsByDay(entries: List<CalendarEntry>, month: YearMonth): Map<Int, List<CalendarEntry>> =
    entries.filter {
        val f = it.festival
        f.day in 1..31 && (f.month == month.monthValue || f.month == 0) && (f.year == 0 || f.year == month.year)
    }
        .groupBy { minOf(it.festival.day, month.lengthOfMonth()) }

/** Festivals that belong to this month but have no single fixed day. */
fun festivalsInMonthUndated(entries: List<CalendarEntry>, month: YearMonth): List<CalendarEntry> =
    entries.filter { it.festival.month == month.monthValue && it.festival.day !in 1..31 && (it.festival.year == 0 || it.festival.year == month.year) }

@Composable
fun MonthGrid(
    month: YearMonth,
    entries: List<CalendarEntry>,
    selected: LocalDate?,
    onSelect: (LocalDate) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit,
    today: LocalDate = LocalDate.now(),
) {
    val byDay = festivalsByDay(entries, month)
    val firstDow = DayOfWeek.MONDAY
    val lead = (month.atDay(1).dayOfWeek.value - firstDow.value + 7) % 7
    val cells = lead + month.lengthOfMonth()
    val rows = (cells + 6) / 7
    val primary = MaterialTheme.colorScheme.primary

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onPrev) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous month") }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(monthName(month.monthValue), style = MaterialTheme.typography.headlineSmall)
                Text(month.year.toString(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onNext) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next month") }
        }
        if (YearMonth.from(today) != month) {
            TextButton(onClick = onToday, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Back to today") }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth()) {
            (0 until 7).forEach { i ->
                val dow = firstDow.plus(i.toLong())
                Text(
                    dow.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                for (c in 0 until 7) {
                    val idx = r * 7 + c
                    val day = idx - lead + 1
                    Box(Modifier.weight(1f).aspectRatio(0.9f)) {
                        if (day in 1..month.lengthOfMonth()) {
                            val date = month.atDay(day)
                            val fests = byDay[day].orEmpty()
                            val isToday = date == today
                            val isSel = date == selected
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(1.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            isSel -> primary.copy(alpha = 0.28f)
                                            fests.isNotEmpty() -> parseHex(fests.first().tradition.accent).copy(alpha = 0.16f)
                                            else -> MaterialTheme.colorScheme.surface
                                        },
                                    )
                                    .then(if (isToday) Modifier.border(1.5.dp, primary, RoundedCornerShape(10.dp)) else Modifier)
                                    .clickable { onSelect(date) }
                                    .padding(top = 6.dp, bottom = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    day.toString(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isToday || fests.isNotEmpty()) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isToday) primary else MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(Modifier.weight(1f))
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    fests.take(3).forEach { e ->
                                        Box(Modifier.size(6.dp).clip(CircleShape).background(parseHex(e.tradition.accent)))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
