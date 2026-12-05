package org.paganpath.app.ui.screens

import org.paganpath.app.ui.ArtCard
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import java.time.LocalDate
import org.paganpath.app.ui.drawRays
import org.paganpath.app.ui.TraditionSymbol
import org.paganpath.app.R
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.Alignment
import androidx.compose.material3.Surface
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Checkbox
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
    rank: String = "seeker",
    doneSteps: Set<String> = emptySet(),
    onToggleStep: (String) -> Unit = {},
    pathHidden: Boolean = false,
    onTogglePath: () -> Unit = {},
    onboardedAt: Long = 0L,
    onStep: (StepTarget) -> Unit = {},
    festivals: List<org.paganpath.app.data.CalendarEntry> = repo.allFestivals,
) {
    val traditionId = ranking.firstOrNull()
    val level = repo.level(rank)
    val path = repo.onboarding.paths[rank]
    val steps = path?.steps.orEmpty()
    val days = if (onboardedAt > 0) ((System.currentTimeMillis() - onboardedAt) / 86_400_000L).toInt() else 0
    val tips = repo.onboarding.tips
    val showTip = rank == "seeker" && days in 0..6 && tips.isNotEmpty()
    val pathCoversStart = !pathHidden && steps.any { it.action == "intro" }
    val top = ranking.firstOrNull()?.let { repo.tradition(it) }
    val ordered = if (ranking.isEmpty()) repo.traditions else ranking.mapNotNull { repo.tradition(it) }
    val next = upcoming(festivals, 4)
    val fmt = DateTimeFormatter.ofPattern("d MMMM")

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
    ) {
        item {
            HomeHero(
                repo = repo,
                selected = traditionId,
                rankName = level?.name,
                onTradition = onTradition,
            )
            val nextUp = (if (traditionId != null) upcoming(festivals.filter { it.tradition.id == traditionId }, 1).firstOrNull() else null)
                ?: next.firstOrNull()
            if (nextUp != null) {
                val (entry, date) = nextUp
                Spacer(Modifier.height(16.dp))
                TodayCard(
                    dateLine = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d MMMM")),
                    festival = entry.festival.name,
                    detail = "${daysUntilText(date)} · ${date.format(fmt)} · ${entry.tradition.name}",
                    accent = parseHex(entry.tradition.accent),
                    symbol = entry.tradition.id,
                    onClick = { onFestival(entry.festival.id) },
                )
            }
        }
        val gods = ordered.flatMap { t -> t.deities.filter { it.art.isNotBlank() }.map { it to t } }.distinctBy { it.first.art }
        if (gods.isNotEmpty()) {
            item {
                SectionHeader("Gods and spirits")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(gods, key = { it.first.art }) { (d, t) ->
                        Column(Modifier.width(118.dp).clickable { onTradition(t.id) }) {
                            ArtCard(d.art, d.name, Modifier.fillMaxWidth(), zoomable = false)
                        }
                    }
                }
            }
        }
        if (showTip) {
            item {
                SectionHeader("Today's tip")
                InfoCard(title = "Day ${days + 1}", body = tips[days % tips.size])
            }
        }
        if (path != null && steps.isNotEmpty()) {
            if (pathHidden) {
                item { TextButton(onClick = onTogglePath) { Text("Show your guide: ${path.title}") } }
            } else {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) { SectionHeader(path.title) }
                        TextButton(onClick = onTogglePath) { Text("Hide") }
                    }
                    if (path.intro.isNotBlank()) {
                        Text(path.intro, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    val done = steps.count { it.id in doneSteps }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(progress = { done / steps.size.toFloat() }, modifier = Modifier.fillMaxWidth())
                    Text("$done of ${steps.size} done", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
                }
                items(steps, key = { "step-" + it.id }) { step ->
                    StepCard(
                        title = stepTitle(step, repo, traditionId),
                        body = stepBody(step, repo, traditionId),
                        done = step.id in doneSteps,
                        onToggle = { onToggleStep(step.id) },
                        onOpen = { onStep(resolveStep(step, repo, traditionId, festivals)) },
                    )
                }
            }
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
                    subtitle = "Answer five short questions for a rank and a suggested tradition.",
                    onClick = onRetakeQuiz,
                )
            }
        }
        if (!pathCoversStart) {
            item {
                SectionHeader("Start here")
                InfoCard(title = "An introduction to paganism", subtitle = "What the old religions were, and why they were called evil", onClick = onIntro)
                InfoCard(title = "Common misconceptions", subtitle = "Devil worship, Stonehenge, the Burning Times and more", onClick = onMisconceptions)
            }
        }
        item { SectionHeader("Coming up") }
        items(next) { (entry, date) ->
            InfoCard(
                title = entry.festival.name,
                subtitle = "${date.format(fmt)} · ${daysUntilText(date)} · ${entry.tradition.name}",
                accent = parseHex(entry.tradition.accent),
                onClick = { onFestival(entry.festival.id) },
                symbol = entry.tradition.id,
            )
        }
        item { SectionHeader("Traditions") }
        items(ordered) { t ->
            InfoCard(
                title = t.name,
                subtitle = t.subtitle,
                accent = parseHex(t.accent),
                onClick = { onTradition(t.id) },
                symbol = t.id,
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

@Composable
private fun StepCard(title: String, body: String, done: Boolean, onToggle: () -> Unit, onOpen: () -> Unit) {
    Card(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(Modifier.padding(end = 14.dp, top = 6.dp, bottom = 10.dp), verticalAlignment = Alignment.Top) {
            Checkbox(checked = done, onCheckedChange = { onToggle() })
            Column(Modifier.weight(1f).padding(top = 10.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (done) TextDecoration.LineThrough else null,
                    color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                )
                if (body.isNotBlank() && !done) {
                    Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp))
                }
            }
        }
    }
}

@Composable
private fun HomeHero(repo: ContentRepository, selected: String?, rankName: String?, onTradition: (String) -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    val bg = MaterialTheme.colorScheme.background
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surface),
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(Brush.radialGradient(listOf(primary.copy(alpha = 0.30f), Color.Transparent), center = Offset(size.width / 2, size.height * 0.33f), radius = size.width * 0.7f))
            drawRays(primary.copy(alpha = 0.06f), rays = 44, center = Offset(size.width / 2, size.height * 0.33f))
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, bg.copy(alpha = 0.55f)), startY = size.height * 0.55f))
        }
        Column(Modifier.fillMaxWidth().padding(vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.emblem),
                contentDescription = "Pagan Path emblem: a hand raising the thunderbolt",
                modifier = Modifier.height(190.dp),
                contentScale = ContentScale.Fit,
            )
            Spacer(Modifier.height(10.dp))
            Text("Pagan Path", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(
                selected?.let { repo.tradition(it)?.name }?.let { "Walking the $it path" } ?: "The ancestral religions of Europe and Egypt",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (rankName != null) {
                Spacer(Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(50), color = primary.copy(alpha = 0.16f)) {
                    Text(rankName.uppercase(), style = MaterialTheme.typography.labelLarge, color = primary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                repo.traditions.forEach { t ->
                    val on = selected == null || selected == t.id
                    Column(
                        Modifier.clip(RoundedCornerShape(12.dp)).clickable { onTradition(t.id) }.padding(horizontal = 2.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        TraditionSymbol(t.id, parseHex(t.accent).copy(alpha = if (on) 1f else 0.45f), size = 40.dp, glow = on)
                        Spacer(Modifier.height(4.dp))
                        Text(t.name.substringBefore('/').substringBefore(' '), style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayCard(dateLine: String, festival: String, detail: String, accent: Color, symbol: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.12f)),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(dateLine.uppercase(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text("Next festival", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(festival, style = MaterialTheme.typography.headlineSmall, color = accent)
                Text(detail, style = MaterialTheme.typography.bodyMedium)
            }
            TraditionSymbol(symbol, accent, size = 52.dp)
        }
    }
}
