package org.paganpath.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.paganpath.app.data.Tradition
import org.paganpath.app.data.basisLabel
import org.paganpath.app.data.kindLabel
import org.paganpath.app.ui.AppTopBar
import org.paganpath.app.ui.InfoCard
import org.paganpath.app.ui.NoteText
import org.paganpath.app.ui.Paragraph
import org.paganpath.app.ui.SectionHeader
import org.paganpath.app.ui.theme.parseHex

private val TABS = listOf("Overview", "Gods", "Rituals", "Festivals", "Texts")

@Composable
fun TraditionScreen(
    tradition: Tradition,
    onBack: () -> Unit,
    onRitual: (String) -> Unit,
    onText: (String) -> Unit,
    onFestival: (String) -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val accent = parseHex(tradition.accent)
    Column(Modifier.fillMaxSize()) {
        AppTopBar(tradition.name, onBack)
        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 12.dp, containerColor = MaterialTheme.colorScheme.background,
            contentColor = accent) {
            TABS.forEachIndexed { i, label ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(label) })
            }
        }
        LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)) {
            when (tab) {
                0 -> {
                    item {
                        Text(tradition.subtitle, style = MaterialTheme.typography.titleMedium, color = accent)
                        Text(tradition.region, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        Paragraph(tradition.summary)
                        SectionHeader("What the evidence says")
                        NoteText(tradition.evidence)
                    }
                    items(tradition.history) { s ->
                        SectionHeader(s.title)
                        Paragraph(s.body)
                    }
                    item {
                        SectionHeader("Sources")
                        tradition.sources.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 4.dp)) }
                        Spacer(Modifier.height(24.dp))
                    }
                }
                1 -> items(tradition.deities) { d ->
                    InfoCard(
                        title = d.name,
                        subtitle = listOf(d.domain, d.altNames).filter { it.isNotBlank() }.joinToString(" · "),
                        body = d.description,
                        accent = accent,
                    )
                }
                2 -> items(tradition.rituals) { r ->
                    InfoCard(
                        title = r.title,
                        subtitle = basisLabel(r.basis),
                        body = r.summary,
                        accent = accent,
                        onClick = { onRitual(r.id) },
                    )
                }
                3 -> items(tradition.festivals) { f ->
                    InfoCard(
                        title = f.name,
                        subtitle = f.dateText,
                        accent = accent,
                        onClick = { onFestival(f.id) },
                    )
                }
                else -> items(tradition.texts) { t ->
                    InfoCard(
                        title = t.title,
                        subtitle = "${kindLabel(t.kind)} · ${t.source}",
                        accent = accent,
                        onClick = { onText(t.id) },
                    )
                }
            }
        }
    }
}
