package com.example.elementtrail.data

import androidx.room.withTransaction
import com.example.elementtrail.model.Mode
import com.example.elementtrail.model.QuizEngine
import com.example.elementtrail.model.starterDeck
import kotlinx.coroutines.flow.map

class StudyRepository(private val db: TrailDatabase, private val source: ElementSource) {
    private val dao = db.dao()
    val turn = dao.observeTurn()
    val totals = dao.totals()
    val review = dao.reviewItems()
    val mode = dao.preference().map { it?.mode ?: Mode.SYMBOL }
    val deckSize = dao.deckSize().map { if (it == 0) starterDeck.size else it }

    suspend fun refresh() {
        val downloaded = source.fetch()
        dao.storeElements(downloaded.map { ElementRow(it.number, it.symbol, it.name) })
    }

    suspend fun setMode(mode: Mode) = dao.setPreference(PreferenceRow(mode = mode))

    suspend fun ensureTurn() = advance(null)

    suspend fun advance(completedId: Long?) {
        db.withTransaction {
            val previous = dao.latestTurn()
            // A replayed tap must never create two questions or skip an unanswered one.
            if (previous?.id != completedId || (previous != null && previous.picked == null)) {
                return@withTransaction
            }
            val deck = dao.deck().map { it.toModel() }.ifEmpty { starterDeck }
            val mode = dao.currentPreference()?.mode ?: Mode.SYMBOL
            val q = QuizEngine.next(deck, mode, previous?.targetNumber)
            dao.insertTurn(Turn(
                targetNumber = q.element.number, answer = q.element.name, mode = mode,
                cue = q.cue, prompt = q.prompt, choices = q.choices, explanation = q.explanation
            ))
        }
    }

    suspend fun answer(id: Long, choice: String) {
        db.withTransaction {
            val current = dao.latestTurn() ?: return@withTransaction
            if (current.id == id && choice in current.choices) dao.answer(id, choice)
        }
    }

    suspend fun clearHistory() = dao.clearHistory()
}
