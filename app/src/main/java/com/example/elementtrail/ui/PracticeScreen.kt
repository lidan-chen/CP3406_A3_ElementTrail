package com.example.elementtrail.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.example.elementtrail.data.Turn

@Composable
fun PracticeScreen(turn: Turn?, answer: (Long, String) -> Unit, next: (Long) -> Unit) {
    if (turn == null) {
        StudyLayout("Practice") { CircularProgressIndicator() }
        return
    }
    key(turn.id) {
        StudyLayout(turn.mode.label) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(turn.cue, style = MaterialTheme.typography.displayMedium)
                    Text(turn.prompt, style = MaterialTheme.typography.titleMedium)
                }
            }
            if (turn.picked == null) {
                turn.choices.forEach { choice ->
                    OutlinedButton(onClick = { answer(turn.id, choice) }, modifier = Modifier.fillMaxWidth()) {
                        Text(choice)
                    }
                }
            } else {
                val feedback = if (turn.picked == turn.answer) "Correct!" else "You chose ${turn.picked}."
                Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                    Text(feedback, style = MaterialTheme.typography.titleLarge)
                    Text(turn.explanation)
                }
                Button(onClick = { next(turn.id) }) { Text("Next question") }
            }
        }
    }
}
