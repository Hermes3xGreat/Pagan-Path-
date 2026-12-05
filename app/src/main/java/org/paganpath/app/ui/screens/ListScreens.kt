package org.paganpath.app.ui.screens

import org.paganpath.app.data.isPersonal
import org.paganpath.app.data.PERSONAL
import org.paganpath.app.data.Festival
import androidx.compose.material3.Button
import org.paganpath.app.data.CalendarEntry
import androidx.compose.runtime.remember
import java.time.YearMonth
import java.time.LocalDate
import androidx.compose.ui.Alignment
import androidx.compose.material3.RadioButton
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.format.DateTimeFormatter
import org.paganpath.app.data.ContentRepository
import org.paganpath.app.data.Tradition
import org.paganpath.app.data.kindLabel
import org.paganpath.app.ui.InfoCard
import org.paganpath.app.ui.NoteText
import org.paganpath.app.ui.Paragraph
import org.paganpath.app.ui.SectionHeader
import org.paganpath.app.ui.theme.parseHex

@Composable
private fun TraditionFilter(traditions: List<Tradition>, selected: String?, allLabel: String = "All", onSelect: (String?) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(selected = selected == null, onClick = { onSelect(null) }, label = { Text(allLabel) })
        traditions.forEach { t ->
            FilterChip(selected = selected == t.id, onClick = { onSelect(if (selected == t.id) null else t.id) },
                label = { Text(t.name) })
        }
    }
}

@Composable
private fun ScreenTitle(title: String, subtitle: String) {
    Text(title, style = MaterialTheme.typography.headlineLarge)
    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(8.dp))
}

@Composable
fun CalendarScreen(
    repo: ContentRepository,
    onFestival: (String) -> Unit,
    allEntries: List<CalendarEntry> = repo.allFestivals,
    hiddenEntries: List<CalendarEntry> = emptyList(),
    onSaveEvent: (Festival) -> Unit = {},
    onDeleteEvent: (String) -> Unit = {},
    onRestore: (String) -> Unit = {},
) {
    // null = closed; an id of "" = new event, otherwise the event being edited.
    var editing by remember { mutableStateOf<String?>(null) }
    var showHidden by rememberSaveable { mutableStateOf(false) }
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    val today = remember { LocalDate.now() }
    var monthKey by rememberSaveable { mutableStateOf(YearMonth.from(today).toString()) }
    var selectedKey by rememberSaveable { mutableStateOf<String?>(null) }
    val month = YearMonth.parse(monthKey)
    val selected = selectedKey?.let { LocalDate.parse(it) }?.takeIf { YearMonth.from(it) == month }
    val entries = allEntries.filter { filter == null || it.tradition.id == filter }
    val filterTraditions = if (allEntries.any { it.festival.isPersonal() }) listOf(PERSONAL) + repo.traditions else repo.traditions
    val open: (CalendarEntry) -> Unit = { e -> if (e.festival.isPersonal()) editing = e.festival.id else onFestival(e.festival.id) }
    val byDay = festivalsByDay(entries, month)
    val undated = festivalsInMonthUndated(entries, month)
    val monthly = entries.filter { it.festival.month !in 1..12 }
    val shown: List<Pair<CalendarEntry, Int>> = if (selected != null) {
        byDay[selected.dayOfMonth].orEmpty().map { it to selected.dayOfMonth }
    } else {
        byDay.toSortedMap().flatMap { (d, list) -> list.map { it to d } }
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)) {
        item {
            ScreenTitle("Festival calendar", "The wheel of the year across six traditions")
            TraditionFilter(filterTraditions, filter) { filter = it }
            Spacer(Modifier.height(8.dp))
            MonthGrid(
                month = month,
                entries = entries,
                selected = selected,
                onSelect = { d -> selectedKey = if (d == selected) null else d.toString() },
                onPrev = { monthKey = month.minusMonths(1).toString(); selectedKey = null },
                onNext = { monthKey = month.plusMonths(1).toString(); selectedKey = null },
                onToday = { monthKey = YearMonth.from(today).toString(); selectedKey = null },
                today = today,
            )
            Button(onClick = { editing = "" }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                Text(if (selected != null) "Add an event on ${selected.dayOfMonth} ${monthName(month.monthValue)}" else "Add to my calendar")
            }
            SectionHeader(
                if (selected != null) "${selected.dayOfMonth} ${monthName(month.monthValue)}"
                else "In ${monthName(month.monthValue)}",
            )
            if (shown.isEmpty() && (selected != null || undated.isEmpty())) {
                NoteText(if (selected != null) "No festivals on this day. Tap another day, or tap it again to see the whole month." else "No fixed festivals this month.")
            }
        }
        items(shown, key = { "f-" + it.first.festival.id }) { (e, d) ->
            val date = month.atDay(d)
            InfoCard(
                title = e.festival.name,
                subtitle = "${date.format(DateTimeFormatter.ofPattern("EEE d MMM"))} · ${e.tradition.name}" +
                    if (!date.isBefore(today)) " · ${daysUntilText(date, today)}" else "",
                accent = parseHex(e.tradition.accent),
                onClick = { open(e) },
            )
        }
        if (selected == null && undated.isNotEmpty()) {
            items(undated, key = { "u-" + it.festival.id }) { e ->
                InfoCard(
                    title = e.festival.name,
                    subtitle = "${e.festival.dateText} · ${e.tradition.name}",
                    accent = parseHex(e.tradition.accent),
                    onClick = { open(e) },
                )
            }
        }
        if (monthly.isNotEmpty()) {
            item { SectionHeader("Every month") }
            items(monthly, key = { "m-" + it.festival.id }) { e ->
                InfoCard(
                    title = e.festival.name,
                    subtitle = "${e.festival.dateText} · ${e.tradition.name}",
                    accent = parseHex(e.tradition.accent),
                    onClick = { open(e) },
                )
            }
        }
        if (hiddenEntries.isNotEmpty()) {
            item {
                TextButton(onClick = { showHidden = !showHidden }) {
                    Text(if (showHidden) "Hide the list of hidden festivals" else "Hidden festivals (${hiddenEntries.size})")
                }
            }
            if (showHidden) {
                items(hiddenEntries, key = { "h-" + it.festival.id }) { e ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            InfoCard(title = e.festival.name, subtitle = "${e.festival.dateText} · ${e.tradition.name}", accent = parseHex(e.tradition.accent))
                        }
                        TextButton(onClick = { onRestore(e.festival.id) }) { Text("Restore") }
                    }
                }
            }
        }
        item {
            NoteText("Ancient Greek, Celtic and Norse festivals followed lunar or local calendars; the dates shown are the usual modern equivalents.")
            Spacer(Modifier.height(24.dp))
        }
    }
    editing?.let { id ->
        val existing = allEntries.firstOrNull { it.festival.id == id }?.festival
        EventEditor(
            initial = existing,
            defaultDate = selected ?: if (month == YearMonth.from(today)) today else month.atDay(1),
            onSave = { onSaveEvent(it); editing = null },
            onDelete = existing?.let { { onDeleteEvent(it.id); editing = null } },
            onDismiss = { editing = null },
        )
    }
}

private val KINDS = listOf("hymn", "prayer", "wisdom")

@Composable
fun TextsScreen(repo: ContentRepository, onText: (String) -> Unit) {
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    var kind by rememberSaveable { mutableStateOf<String?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    val q = query.trim().lowercase()
    val list = repo.allTexts.filter { e ->
        (filter == null || e.tradition.id == filter) &&
            (kind == null || e.text.kind == kind) &&
            (q.isEmpty() || e.text.title.lowercase().contains(q) || e.text.body.lowercase().contains(q) ||
                e.text.source.lowercase().contains(q))
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)) {
        item {
            ScreenTitle("Hymns & prayers", "Sacred texts with their sources and translators")
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search texts") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
            )
            TraditionFilter(repo.traditions, filter) { filter = it }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KINDS.forEach { k ->
                    FilterChip(selected = kind == k, onClick = { kind = if (kind == k) null else k }, label = { Text(kindLabel(k) + "s") })
                }
            }
        }
        items(list, key = { it.text.id }) { e ->
            InfoCard(
                title = e.text.title,
                subtitle = "${kindLabel(e.text.kind)} · ${e.tradition.name}",
                body = e.text.body.lineSequence().firstOrNull { it.isNotBlank() }?.take(110) ?: "",
                accent = parseHex(e.tradition.accent),
                onClick = { onText(e.text.id) },
            )
        }
        if (list.isEmpty()) item { NoteText("No texts match.") }
    }
}

@Composable
fun TeachersScreen(repo: ContentRepository, onTeacher: (String) -> Unit) {
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    val list = repo.teachers.filter { filter == null || it.tradition == filter }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)) {
        item {
            ScreenTitle("Spiritual teachers", "Philosophers, priests and seers of the old ways")
            TraditionFilter(repo.traditions.filter { t -> repo.teachers.any { it.tradition == t.id } }, filter) { filter = it }
        }
        items(list, key = { it.id }) { t ->
            val trad = repo.tradition(t.tradition)
            InfoCard(
                title = t.name,
                subtitle = "${t.dates} · ${t.school}",
                accent = trad?.let { parseHex(it.accent) } ?: MaterialTheme.colorScheme.primary,
                onClick = { onTeacher(t.id) },
            )
        }
    }
}

@Composable
fun AboutScreen(
    levels: List<org.paganpath.app.data.Level>,
    traditions: List<Tradition>,
    traditionId: String?,
    onTradition: (String?) -> Unit,
    rank: String,
    onRank: (String) -> Unit,
    onRetakeQuiz: () -> Unit,
    onIntro: () -> Unit,
    onMisconceptions: () -> Unit,
) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)) {
        item {
            ScreenTitle("About Pagan Path", "Version 0.1")
            Paragraph("Pagan Path is a guide to the pre-Christian religions of Europe and ancient Egypt for anyone who honours, or wants to learn about, the old gods: Norse and Germanic, Celtic, Hellenic, Slavic, Roman and Egyptian.")
            TextButton(onClick = onIntro) { Text("Read the introduction to paganism") }
            TextButton(onClick = onMisconceptions) { Text("Common misconceptions") }
            SectionHeader("History and reconstruction")
            Paragraph("Most of these religions were interrupted by conversion, and much of what we know was written by outsiders or by Christians centuries later. Every ritual and festival in this app is marked:")
            Column(Modifier.padding(bottom = 8.dp)) {
                org.paganpath.app.ui.BasisBadge("historical")
                NoteText("Described in ancient or medieval sources, or a living folk custom.")
                org.paganpath.app.ui.BasisBadge("reconstructed")
                NoteText("Built by modern practitioners from attested elements; the outline is old, the details are new.")
                org.paganpath.app.ui.BasisBadge("modern")
                NoteText("A modern creation in the spirit of the tradition.")
            }
            SectionHeader("Respect")
            Paragraph("The old religions belong to everyone who comes to them in good faith. Pagan Path rejects the use of these traditions to promote racism or hatred. Practise safely: take care with fire, leave natural sites as you found them, and never harm animals.")
            SectionHeader("Texts and translations")
            Paragraph("Hymns and prayers come from public-domain translations (Evelyn-White 1914, Bellows 1923, Carmichael 1900, Long 1862) or are new renderings made for this app from the original languages. Quotations marked 'rendering' are close modern translations. Modern prayers are labelled as such.")
            Paragraph("The Rite of Honors is the work of Eric Claussen and is included with credit. The Romanist prayer and monthly holy day guides are summarised from his Romanist Society (romanistsociety.org).")
            SectionHeader("Art")
            Paragraph("The emblem, symbols and god cards were made for Pagan Path. The line art on the Egyptian god cards is adapted from drawings by Jeff Dahl (Wikimedia Commons) and is shared under the Creative Commons Attribution-ShareAlike 4.0 licence.")
            SectionHeader("Your tradition")
            NoteText("Your tradition is featured on the home screen and sets the colours of the app.")
            TraditionFilter(traditions, traditionId, allLabel = "None") { onTradition(it) }
            SectionHeader("Your rank")
            NoteText("Your rank sets how much guidance appears on the home screen. Everything stays open whichever you choose.")
            levels.forEach { lvl ->
                Row(
                    Modifier.fillMaxWidth().clickable { onRank(lvl.id) }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = rank == lvl.id, onClick = { onRank(lvl.id) })
                    Text(lvl.name, style = MaterialTheme.typography.bodyLarge)
                }
            }
            TextButton(onClick = onRetakeQuiz) { Text("Retake the path questions") }
            Spacer(Modifier.height(24.dp))
        }
    }
}
