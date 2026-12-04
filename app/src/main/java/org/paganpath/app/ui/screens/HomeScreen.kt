package org.paganpath.app.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.format.DateTimeFormatter
import org.paganpath.app.data.ContentRepository
import org.paganpath.app.ui.InfoCard
import org.paganpath.app.ui.SectionHeader
import org.paganpath.app.ui.theme.parseHex

@Composable
fun HomeScreen(
    repo: ContentRepository,
    ranking: List<String>,
    onTradition: (String) -> Unit,
    onFestival: (String) -> Unit,
    onRetakeQuiz: () -> Unit,
    onTeachers: () -> Unit,
    onTexts: () -> Unit,
    onIntro: () -> Unit,
    onMisconceptions: () -> Unit,
) {
    val top = ranking.firstOrNull()?.let { repo.tradition(it) }
    val ordered = if (ranking.isEmpty()) repo.traditions else ranking.mapNotNull { repo.tradition(it) }
    val next = upcoming(repo.allFestivals, 4)
    val fmt = DateTimeFormatter.ofPattern("d MMMM")

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    ) {
        item {
            Text("Pagan Path", style = MaterialTheme.typography.headlineLarge)
            Text(
                "The ancestral religions of Europe",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (top != null) {
            item {
                SectionHeader("Your path")
                Card(
                    onClick = { onTradition(top.id) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = parseHex(top.accent).copy(alpha = 0.22f)),
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text(top.name, style = MaterialTheme.typography.headlineMedium, color = parseHex(top.accent))
                        Text(top.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Text(top.summary, style = MaterialTheme.typography.bodyMedium, maxLines = 4)
                    }
                }
                TextButton(onClick = onRetakeQuiz) { Text("Retake the path questions") }
            }
        } else {
            item {
                SectionHeader("Find your path")
                InfoCard(
                    title = "Not sure where to begin?",
                    subtitle = "Answer seven questions to get a suggested tradition.",
                    onClick = onRetakeQuiz,
                )
            }
        }
        item {
            SectionHeader("Start here")
            InfoCard(title = "An introduction to paganism", subtitle = "What the old religions were, and why they were called evil", onClick = onIntro)
            InfoCard(title = "Common misconceptions", subtitle = "Horned helmets, devil worship, the Burning Times and more", onClick = onMisconceptions)
        }
        item { SectionHeader("Coming up") }
        items(next) { (entry, date) ->
            InfoCard(
                title = entry.festival.name,
                subtitle = "${date.format(fmt)} · ${daysUntilText(date)} · ${entry.tradition.name}",
                accent = parseHex(entry.tradition.accent),
                onClick = { onFestival(entry.festival.id) },
            )
        }
        item { SectionHeader("Traditions") }
        items(ordered) { t ->
            InfoCard(
                title = t.name,
                subtitle = t.subtitle,
                accent = parseHex(t.accent),
                onClick = { onTradition(t.id) },
            )
        }
        item {
            SectionHeader("Explore")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    InfoCard(title = "Teachers", subtitle = "Philosophers & seers", onClick = onTeachers)
                }
                Column(Modifier.weight(1f)) {
                    InfoCard(title = "Hymns & prayers", subtitle = "Sacred texts", onClick = onTexts)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
