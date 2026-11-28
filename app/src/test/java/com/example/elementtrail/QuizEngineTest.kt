package com.example.elementtrail

import com.example.elementtrail.model.*
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class QuizEngineTest {
    @Test fun recallHasFourUniqueChoicesAndAvoidsImmediateRepeat() {
        repeat(40) { seed ->
            val q = QuizEngine.next(starterDeck, Mode.SYMBOL, 4, Random(seed))
            assertEquals(4, q.choices.distinct().size)
            assertTrue(q.element.name in q.choices)
            assertNotEquals(4, q.element.number)
            assertEquals(q.element.symbol, q.cue)
        }
    }

    @Test fun neighbourCueIsOneProtonBelowTheCorrectAnswer() {
        repeat(40) { seed ->
            val q = QuizEngine.next(starterDeck, Mode.NEIGHBOUR, random = Random(seed))
            val previous = starterDeck.single { it.number == q.element.number - 1 }
            assertEquals("${previous.symbol} · ${previous.number}", q.cue)
            assertTrue(q.prompt.contains(previous.name))
            assertTrue(q.choices.contains(q.element.name))
        }
    }
}
