package com.example.elementtrail.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.elementtrail.model.Mode

@Composable
fun SettingsScreen(mode: Mode, select: (Mode) -> Unit, clear: () -> Unit) {
    var confirm by rememberSaveable { mutableStateOf(false) }
    StudyLayout("Practice settings") {
        Text("Question type", style = MaterialTheme.typography.titleLarge)
        Text("Changes apply to the next new question.")
        Column(Modifier.selectableGroup()) {
            Mode.entries.forEach { item ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(
                        selected = item == mode, onClick = { select(item) }, role = Role.RadioButton
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = item == mode, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Text(item.label)
                }
            }
        }
        HorizontalDivider()
        Text("Local data", style = MaterialTheme.typography.titleLarge)
        Text("This app saves your answers on this device. Clearing practice history also removes your current question.")
        OutlinedButton(onClick = { confirm = true }) { Text("Clear practice history") }
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("Clear all practice history?") },
        text = { Text("Your deck and preferred question type will be kept.") },
        confirmButton = {
            TextButton(onClick = {
                confirm = false
                clear()
            }) { Text("Clear history") }
        },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } }
    )
}
