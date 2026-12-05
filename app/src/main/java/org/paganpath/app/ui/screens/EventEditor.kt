package org.paganpath.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import org.paganpath.app.data.Festival

private enum class Repeat(val label: String) { YEARLY("Every year"), MONTHLY("Every month"), ONCE("Once") }

/** Builds the readable date line for a personal event. */
fun personalDateText(date: LocalDate, repeatYearly: Boolean, monthly: Boolean): String = when {
    monthly -> "Every month on day ${date.dayOfMonth}"
    repeatYearly -> date.format(DateTimeFormatter.ofPattern("d MMMM")) + ", every year"
    else -> date.format(DateTimeFormatter.ofPattern("d MMMM yyyy"))
}

/**
 * Dialog to add or edit one of the user's own calendar events.
 * [initial] is null for a new event; [defaultDate] seeds the date.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventEditor(
    initial: Festival?,
    defaultDate: LocalDate,
    onSave: (Festival) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val startDate = remember(initial) {
        initial?.let { f ->
            val y = if (f.year > 0) f.year else defaultDate.year
            val m = if (f.month in 1..12) f.month else defaultDate.monthValue
            LocalDate.of(y, m, f.day.coerceIn(1, java.time.YearMonth.of(y, m).lengthOfMonth()))
        } ?: defaultDate
    }
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var note by remember(initial) { mutableStateOf(initial?.description.orEmpty()) }
    var date by remember(initial) { mutableStateOf(startDate) }
    var repeat by remember(initial) {
        mutableStateOf(
            when {
                initial == null -> Repeat.YEARLY
                initial.month == 0 -> Repeat.MONTHLY
                initial.year > 0 -> Repeat.ONCE
                else -> Repeat.YEARLY
            },
        )
    }
    var picking by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add to my calendar" else "Edit event") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it }, singleLine = true,
                    label = { Text("Name") }, placeholder = { Text("e.g. Grandmother's day, monthly offering") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedButton(onClick = { picking = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(personalDateText(date, repeat == Repeat.YEARLY, repeat == Repeat.MONTHLY))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Repeat.entries.forEach { r ->
                        FilterChip(selected = repeat == r, onClick = { repeat = r }, label = { Text(r.label) })
                    }
                }
                OutlinedTextField(
                    value = note, onValueChange = { note = it },
                    label = { Text("Notes (optional)") }, minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("Delete this event", color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    onSave(
                        Festival(
                            id = initial?.id ?: "user-${System.currentTimeMillis()}",
                            name = name.trim(),
                            month = if (repeat == Repeat.MONTHLY) 0 else date.monthValue,
                            day = date.dayOfMonth,
                            year = if (repeat == Repeat.ONCE) date.year else 0,
                            dateText = personalDateText(date, repeat == Repeat.YEARLY, repeat == Repeat.MONTHLY),
                            description = note.trim(),
                            basis = "personal",
                        ),
                    )
                },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )

    if (picking) {
        val state = rememberDatePickerState(initialSelectedDateMillis = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { picking = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
                    picking = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { picking = false }) { Text("Cancel") } },
        ) { DatePicker(state = state, modifier = Modifier.padding(4.dp)) }
    }
}
