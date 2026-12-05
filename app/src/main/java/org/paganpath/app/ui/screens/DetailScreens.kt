package org.paganpath.app.ui.screens

import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import java.time.format.DateTimeFormatter
import org.paganpath.app.data.CalendarEntry
import org.paganpath.app.data.Links
import org.paganpath.app.data.Ritual
import org.paganpath.app.data.Teacher
import org.paganpath.app.data.TextEntry
import org.paganpath.app.data.Tradition
import org.paganpath.app.data.kindLabel
import org.paganpath.app.ui.AppTopBar
import org.paganpath.app.ui.BasisBadge
import org.paganpath.app.ui.LiturgyScript
import org.paganpath.app.ui.NoteText
import org.paganpath.app.ui.Paragraph
import org.paganpath.app.ui.ReadMoreButton
import org.paganpath.app.ui.SectionHeader
import org.paganpath.app.ui.theme.parseHex

@Composable
private fun DetailScaffold(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        AppTopBar(title, onBack)
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            content()
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
fun RitualScreen(ritual: Ritual, tradition: Tradition, showWhyByDefault: Boolean = false, onBack: () -> Unit) {
    var showWhy by remember(ritual.id) { mutableStateOf(showWhyByDefault) }
    val hasWhy = ritual.why.any { it.isNotBlank() }
    DetailScaffold(ritual.title, onBack) {
        Text(ritual.title, style = MaterialTheme.typography.headlineMedium)
        Text(tradition.name, style = MaterialTheme.typography.titleMedium, color = parseHex(tradition.accent))
        Spacer(Modifier.height(8.dp))
        BasisBadge(ritual.basis)
        Spacer(Modifier.height(10.dp))
        Paragraph(ritual.summary)
        if (ritual.basisNote.isNotBlank()) {
            SectionHeader("About the evidence")
            NoteText(ritual.basisNote)
        }
        if (ritual.materials.isNotEmpty()) {
            SectionHeader("You will need")
            ritual.materials.forEach { Text("• $it", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(bottom = 4.dp)) }
        }
        if (ritual.steps.isNotEmpty()) {
            SectionHeader("Steps")
            if (hasWhy) {
                TextButton(onClick = { showWhy = !showWhy }) {
                    Text(if (showWhy) "Hide why we do each step" else "Show why we do each step")
                }
            }
            ritual.steps.forEachIndexed { i, s ->
                Row(Modifier.padding(bottom = 10.dp)) {
                    Text("${i + 1}.", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(30.dp))
                    Column {
                        Text(s, style = MaterialTheme.typography.bodyLarge)
                        val why = ritual.why.getOrNull(i).orEmpty()
                        if (showWhy && why.isNotBlank()) {
                            Text(
                                "Why: $why",
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
            }
        }
        if (ritual.script.isNotBlank()) {
            SectionHeader("The rite")
            LiturgyScript(ritual.script)
        }
        if (ritual.credit.isNotBlank()) {
            Spacer(Modifier.height(16.dp))
            NoteText(ritual.credit)
        }
    }
}

@Composable
fun TextScreen(entry: TextEntry, links: Links, onBack: () -> Unit) {
    val t = entry.text
    DetailScaffold(t.title, onBack) {
        Text(t.title, style = MaterialTheme.typography.headlineMedium)
        Text("${kindLabel(t.kind)} · ${entry.tradition.name}", style = MaterialTheme.typography.titleMedium,
            color = parseHex(entry.tradition.accent))
        Spacer(Modifier.height(20.dp))
        t.body.split("\n\n").forEach { stanza ->
            Text(stanza, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(bottom = 16.dp))
        }
        SectionHeader("Source")
        Text(t.source, style = MaterialTheme.typography.bodyMedium)
        if (t.translator.isNotBlank()) Text("Translation: ${t.translator}", style = MaterialTheme.typography.bodyMedium)
        if (t.license.isNotBlank()) Text(t.license, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (t.note.isNotBlank()) {
            SectionHeader("Notes")
            NoteText(t.note)
        }
        links.texts[t.id]?.let { ReadMoreButton(links.siteName, it) }
    }
}

@Composable
fun FestivalScreen(entry: CalendarEntry, onBack: () -> Unit, onTradition: (String) -> Unit, onHide: (() -> Unit)? = null) {
    val f = entry.festival
    val next = nextOccurrence(entry)
    DetailScaffold(f.name, onBack) {
        Text(f.name, style = MaterialTheme.typography.headlineMedium)
        Text(entry.tradition.name, style = MaterialTheme.typography.titleMedium, color = parseHex(entry.tradition.accent))
        Spacer(Modifier.height(8.dp))
        BasisBadge(f.basis)
        SectionHeader("When")
        Text(f.dateText, style = MaterialTheme.typography.bodyLarge)
        if (next != null) {
            Text(
                "Next: ${next.format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy"))} (${daysUntilText(next)})",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (f.basis != "modern") NoteText("Dates for ancient lunar festivals are approximate equivalents on the modern calendar.")
        }
        SectionHeader("About")
        Paragraph(f.description)
        TextButton(onClick = { onTradition(entry.tradition.id) }) { Text("More about the ${entry.tradition.name} tradition") }
        if (onHide != null) {
            TextButton(onClick = onHide) { Text("Hide from my calendar") }
            NoteText("Hidden festivals disappear from your calendar and home screen. You can restore them at the bottom of the Calendar.")
        }
    }
}

@Composable
fun TeacherScreen(teacher: Teacher, tradition: Tradition?, links: Links, onBack: () -> Unit, onRitual: (String) -> Unit) {
    DetailScaffold(teacher.name, onBack) {
        Text(teacher.name, style = MaterialTheme.typography.headlineMedium)
        Text(teacher.dates, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            listOfNotNull(teacher.school.ifBlank { null }, tradition?.name).joinToString(" · "),
            style = MaterialTheme.typography.titleMedium,
            color = tradition?.let { parseHex(it.accent) } ?: MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(12.dp))
        Paragraph(teacher.bio)
        if (teacher.teachings.isNotEmpty()) {
            SectionHeader("Key teachings")
            teacher.teachings.forEach { Text("• $it", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(bottom = 6.dp)) }
        }
        if (teacher.quotes.isNotEmpty()) {
            SectionHeader("In their words")
            teacher.quotes.forEach { q ->
                Text("“${q.text}”", style = MaterialTheme.typography.bodyLarge, fontStyle = FontStyle.Italic)
                Text("— ${q.source}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))
            }
        }
        if (teacher.relatedRitualId.isNotBlank()) {
            TextButton(onClick = { onRitual(teacher.relatedRitualId) }) { Text("See the Rite of Honors") }
        }
        links.teachers[teacher.id]?.let { ReadMoreButton(links.siteName, it) }
    }
}
