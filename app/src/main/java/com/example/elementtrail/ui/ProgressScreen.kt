package com.example.elementtrail.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.elementtrail.data.ReviewItem
import com.example.elementtrail.data.Totals

@Composable
fun ProgressScreen(totals: Totals, review: List<ReviewItem>) {
    StudyLayout("Your progress") {
        if (totals.answered == 0) {
            Text("Answer your first question to see your progress here.")
        } else {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text(totals.accuracy, style = MaterialTheme.typography.displayMedium)
                    Text("Accuracy · ${totals.correct} correct out of ${totals.answered}")
                }
            }
            Text("Elements to revisit", style = MaterialTheme.typography.titleLarge)
            if (review.isEmpty()) Text("You have answered every question correctly so far.")
            review.forEach { item ->
                val attempts = if (item.misses == 1) "1 miss" else "${item.misses} misses"
                Text("${item.answer} · atomic number ${item.targetNumber} · $attempts")
            }
        }
    }
}
