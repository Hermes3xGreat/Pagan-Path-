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
import org.paganpath.app.data.Quiz
import org.paganpath.app.ui.InfoCard
import org.paganpath.app.ui.theme.parseHex

/** Ranks tradition ids by summing the weights of the chosen options. */
fun scoreQuiz(quiz: Quiz, answers: List<Int>, traditionIds: List<String>): List<String> {
    val scores = traditionIds.associateWith { 0 }.toMutableMap()
    quiz.questions.forEachIndexed { i, q ->
        val choice = answers.getOrNull(i) ?: -1
        q.options.getOrNull(choice)?.weights?.forEach { (id, w) -> scores[id] = (scores[id] ?: 0) + w }
    }
    // Stable order: ties keep the default tradition order.
    return traditionIds.sortedByDescending { scores[it] ?: 0 }
}

@Composable
fun OnboardingScreen(repo: ContentRepository, onFinished: (ranking: List<String>, experience: Int) -> Unit) {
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
                    "The ancestral religions of Europe: Norse and Germanic, Celtic, Hellenic, Slavic and Roman. Rituals, festivals, history, hymns, prayers and the wisdom of the ancient teachers.",
                    style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))
                Text(quiz.intro, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center)
                Spacer(Modifier.height(32.dp))
                Button(onClick = { step = 1 }, modifier = Modifier.fillMaxWidth()) { Text("Find my path") }
                TextButton(
                    onClick = { onFinished(ids, -1) },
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
                val top = repo.tradition(ranking[0])
                val second = repo.tradition(ranking[1])
                val experience = answers.getOrNull(quiz.questions.indexOfFirst { it.id == "experience" }) ?: -1
                Spacer(Modifier.height(24.dp))
                Text("Your suggested path", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                if (top != null) {
                    Text(top.name, style = MaterialTheme.typography.headlineLarge, color = parseHex(top.accent))
                    Text(top.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Text(top.summary, style = MaterialTheme.typography.bodyLarge)
                }
                if (second != null) {
                    Spacer(Modifier.height(20.dp))
                    Text("You may also feel drawn to", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    InfoCard(title = second.name, subtitle = second.subtitle, accent = parseHex(second.accent))
                }
                Spacer(Modifier.height(16.dp))
                val tip = when (experience) {
                    0 -> "New to this? Start with the History tab, then try the simplest household rite. Nothing needs to be perfect: sincerity and respect matter most."
                    1 -> "A good next step is to try one ritual at home and mark the next festival on the calendar."
                    2 -> "Welcome. You'll find sources and evidence notes for each rite, so you can compare them with your own practice."
                    else -> ""
                }
                if (tip.isNotBlank()) Text(tip, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(28.dp))
                Button(onClick = { onFinished(ranking, experience) }, modifier = Modifier.fillMaxWidth()) { Text("Start exploring") }
                TextButton(onClick = { step = 1 }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Retake the questions") }
            }
        }
    }
}
