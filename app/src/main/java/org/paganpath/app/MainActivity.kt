package org.paganpath.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import org.paganpath.app.data.ContentRepository
import org.paganpath.app.data.Prefs
import org.paganpath.app.ui.PaganPathApp
import org.paganpath.app.ui.theme.PaganPathTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = ContentRepository(this)
        val prefs = Prefs(this)
        setContent {
            PaganPathTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.fillMaxSize()) {
                        PaganPathApp(remember { repo }, remember { prefs })
                    }
                }
            }
        }
    }
}
