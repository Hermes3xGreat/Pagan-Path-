package org.paganpath.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.paganpath.app.data.ContentRepository
import org.paganpath.app.data.Level
import org.paganpath.app.data.Quiz
import org.paganpath.app.ui.InfoCard
import org.paganpath.app.ui.theme.parseHex

/** Ranks tradition ids by the weights of the chosen options. Empty when nothing was weighted. */
fun scoreQuiz(quiz: Quiz, answers: List<Int>, traditionIds: List<String>): List<String> {
    val scores = traditionIds.associateWith { 0 }.toMutableMap()
    quiz.questions.forEachIndexed { i, q ->
        val choice = answers.getOrNull(i) ?: -1
        q.options.getOrNull(choice)?.weights?.forEach { (id, w) -> scores[id] = (scores[id] ?: 0) + w }
    }
    if (scores.values.all { it == 0 }) return emptyList()
    // Stable order: ties keep the default tradition order.
    return traditionIds.sortedByDescending { scores[it] ?: 0 }
}

/** Sums experience points and returns the matching level (Seeker / Student / Practitioner). */
fun scoreLevel(quiz: Quiz, answers: List<Int>): Level? {
    val total = quiz.questions.indices.sumOf { i -> quiz.questions[i].options.getOrNull(answers.getOrNull(i) ?: -1)?.points ?: 0 }
    return quiz.levels.firstOrNull { total in it.min..it.max } ?: quiz.levels.lastOrNull { total >= it.min } ?: quiz.levels.firstOrNull()
}

@Composable
fun OnboardingScreen(repo: ContentRepository, onFinished: (ranking: List<String>, rankId: String) -> Unit) {
    val quiz = repo.quiz
    val ids = repo.traditions.map { it.id }
    // step 0 = welcome, 1..n = questions, n+1 = result
    var step by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateListOf<Int>().apply { repeat(quiz.questions.size) { add(-1) } } }
    val n = quiz.questions.size

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
    ) {
        when {
            step == 0 -> {
                Spacer(Modifier.height(40.dp))
                Text("☉", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(12.dp))
                Text("Pagan Path", style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(8.dp))
                Text(
                    "The ancestral religions of Europe and Egypt: Norse and Germanic, Celtic, Hellenic, Slavic, Roman and Egyptian. Rituals, festivals, history, hymns, prayers and the wisdom of the ancient teachers.",
                    style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))
                Text(quiz.intro, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center)
                Spacer(Modifier.height(32.dp))
                Button(onClick = { step = 1 }, modifier = Modifier.fillMaxWidth()) { Text("Find my path") }
                TextButton(
                    onClick = { onFinished(emptyList(), "seeker") },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) { Text("Skip and explore everything") }
            }
            step in 1..n -> {
                val qi = step - 1
                val q = quiz.questions[qi]
                LinearProgressIndicator(progress = { step / n.toFloat() }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Text("Question $step of $n", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                Text(q.text, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(20.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    q.options.forEachIndexed { oi, opt ->
                        val selected = answers[qi] == oi
                        Card(
                            onClick = {
                                answers[qi] = oi
                                step += 1
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Text(opt.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(16.dp))
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                TextButton(onClick = { step -= 1 }) { Text("Back") }
            }
            else -> {
                val ranking = scoreQuiz(quiz, answers, ids)
                val level = scoreLevel(quiz, answers)
                val top = ranking.firstOrNull()?.let { repo.tradition(it) }
                Spacer(Modifier.height(24.dp))
                Text("Your rank", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                Text(level?.name ?: "Seeker", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(12.dp))
                if (level != null && level.tip.isNotBlank()) Text(level.tip, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Everything in the app is open to you. Your rank only decides how much guidance appears on your home screen, and you can change it any time in About.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (top != null) {
                    Spacer(Modifier.height(20.dp))
                    Text("A tradition to start with", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    InfoCard(title = top.name, subtitle = top.subtitle, body = top.summary, accent = parseHex(top.accent))
                }
                Spacer(Modifier.height(28.dp))
                Button(onClick = { onFinished(ranking, level?.id ?: "seeker") }, modifier = Modifier.fillMaxWidth()) { Text("Start exploring") }
                TextButton(onClick = { step = 1 }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Retake the questions") }
            }
        }
    }
}
