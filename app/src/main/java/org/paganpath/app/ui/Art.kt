package org.paganpath.app.ui

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext

/** Loads an image bundled in assets (such as a deity art card), or null if it is missing. */
@Composable
fun rememberAssetImage(path: String): ImageBitmap? {
    val ctx = LocalContext.current
    return remember(path) {
        if (path.isBlank()) null
        else runCatching { ctx.assets.open(path).use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
    }
}
