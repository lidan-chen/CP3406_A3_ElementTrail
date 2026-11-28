package com.example.elementtrail.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(count: Int, busy: Boolean, message: String?, start: () -> Unit, download: () -> Unit) {
    StudyLayout("Element Trail") {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Periodic table practice", style = MaterialTheme.typography.titleLarge)
                Text("Recognise chemical symbols and predict which element comes next by atomic number.")
                Button(onClick = start) { Text("Start or resume practice") }
            }
        }
        Text("Offline deck", style = MaterialTheme.typography.titleLarge)
        Text(if (count == 10) "10 starter elements available." else "$count PubChem elements available.")
        Text("Download elements 1–36 from PubChem for more practice. Your answers stay on this device.")
        OutlinedButton(onClick = download, enabled = !busy) {
            Text(when {
                busy -> "Downloading…"
                count == 10 -> "Download full deck"
                else -> "Refresh deck"
            })
        }
        message?.let {
            Text(it, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        }
    }
}
