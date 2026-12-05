package org.paganpath.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import org.paganpath.app.data.Deity

/** Width / height of the art cards. */
const val ART_RATIO = 540f / 1034f

/** An art card image; tapping it opens the card full screen. */
@Composable
fun ArtCard(path: String, description: String, modifier: Modifier = Modifier, zoomable: Boolean = true) {
    val img = rememberAssetImage(path) ?: return
    var zoom by remember { mutableStateOf(false) }
    Image(
        bitmap = img,
        contentDescription = description,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .aspectRatio(ART_RATIO)
            .clip(RoundedCornerShape(10.dp))
            .let { if (zoomable) it.clickable { zoom = true } else it },
    )
    if (zoom) {
        Dialog(onDismissRequest = { zoom = false }) {
            Box(Modifier.fillMaxWidth().clickable { zoom = false }, contentAlignment = Alignment.Center) {
                Image(img, description, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().aspectRatio(ART_RATIO))
            }
        }
    }
}

/** A deity entry: art card beside the text when there is art, plain card otherwise. */
@Composable
fun DeityCard(d: Deity, accent: Color) {
    if (d.art.isBlank()) {
        InfoCard(
            title = d.name,
            subtitle = listOf(d.domain, d.altNames).filter { it.isNotBlank() }.joinToString(" · "),
            body = d.description,
            accent = accent,
        )
        return
    }
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    ) {
        Row(Modifier.padding(12.dp)) {
            ArtCard(d.art, "${d.name} art card", Modifier.width(112.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(d.name, style = MaterialTheme.typography.titleLarge, color = accent)
                val sub = listOf(d.domain, d.altNames).filter { it.isNotBlank() }.joinToString(" · ")
                if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Text(d.description, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
