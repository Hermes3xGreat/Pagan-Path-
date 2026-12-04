package org.paganpath.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.paganpath.app.data.Intro
import org.paganpath.app.data.Misconception
import org.paganpath.app.ui.AppTopBar
import org.paganpath.app.ui.Paragraph
import org.paganpath.app.ui.SectionHeader

/**
 * The introduction to paganism. [onContinue] is shown as a button when the screen is part of
 * first-run onboarding; otherwise [onBack] gives a normal back arrow.
 */
@Composable
fun IntroScreen(
    intro: Intro,
    onBack: (() -> Unit)?,
    onMisconceptions: () -> Unit,
    onContinue: (() -> Unit)? = null,
) {
    Column(Modifier.fillMaxSize()) {
        AppTopBar(if (onContinue != null) "Introduction" else intro.title, onBack)
        LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)) {
            item {
                Text(intro.title, style = MaterialTheme.typography.headlineLarge)
                Text(intro.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(intro.sections) { s ->
                SectionHeader(s.title)
                s.body.split("\n\n").forEach { Paragraph(it) }
            }
            item {
                OutlinedButton(onClick = onMisconceptions, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text("Common misconceptions")
                }
                SectionHeader("Sources")
                intro.sources.forEach {
                    Text("• $it", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 4.dp))
                }
                if (onContinue != null) {
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) { Text("Begin") }
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun MisconceptionsScreen(items: List<Misconception>, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Common misconceptions", onBack)
        LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)) {
            item {
                Text(
                    "Myths about paganism, from both its critics and its admirers, and what the evidence actually shows.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            items(items) { m ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("MYTH", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD08770))
                        Text(m.myth, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 10.dp))
                        Text("WHAT THE EVIDENCE SAYS", style = MaterialTheme.typography.labelLarge, color = Color(0xFF7FB37A))
                        Text(m.truth, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}
