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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import org.paganpath.app.data.GlossaryTerm
import org.paganpath.app.data.GuidePage
import org.paganpath.app.ui.AppTopBar
import org.paganpath.app.ui.InfoCard
import org.paganpath.app.ui.NoteText
import org.paganpath.app.ui.Paragraph
import org.paganpath.app.ui.theme.parseHex

@Composable
fun GuidePageScreen(page: GuidePage, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        AppTopBar(page.title, onBack)
        LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)) {
            item {
                Text(page.title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(bottom = 12.dp))
                page.body.split("\n\n").forEach { Paragraph(it) }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun GlossaryScreen(terms: List<GlossaryTerm>, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Key words", onBack)
        LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)) {
            items(terms.sortedBy { it.term.lowercase() }) { t ->
                InfoCard(title = t.term, body = t.meaning)
            }
            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

@Composable
fun PlanListScreen(title: String, rows: List<PlanRow>, onBack: () -> Unit, onRoute: (String) -> Unit) {
    val uri = LocalUriHandler.current
    Column(Modifier.fillMaxSize()) {
        AppTopBar(title, onBack)
        LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)) {
            items(rows) { r ->
                val click: (() -> Unit)? = when {
                    r.route != null -> { { onRoute(r.route) } }
                    r.url != null -> { { runCatching { uri.openUri(r.url) } } }
                    else -> null
                }
                InfoCard(
                    title = r.title,
                    subtitle = r.subtitle + if (r.route == null && r.url != null) " · opens Plato Scroll" else "",
                    accent = r.accent?.let { parseHex(it) } ?: MaterialTheme.colorScheme.primary,
                    onClick = click,
                )
            }
            if (rows.isEmpty()) item { NoteText("Nothing here yet for this tradition.") }
            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}
