package com.example.elementtrail

import com.example.elementtrail.data.parseDeck
import org.junit.Assert.*
import org.junit.Test

class ElementApiTest {
    private fun feed(count: Int): String {
        val rows = (1..count).joinToString(",") { n ->
            """{"Cell":["Test$n","$n","X$n"]}"""
        }
        return """{"Table":{"Columns":{"Column":["Name","AtomicNumber","Symbol"]},"Row":[$rows]}}"""
    }

    @Test fun readsNamedColumnsAndLimitsTheDeckToThirtySix() {
        val deck = parseDeck(feed(40))
        assertEquals(36, deck.size)
        assertEquals("Test1", deck.first().name)
        assertEquals("X36", deck.last().symbol)
    }

    @Test fun incompleteResponseIsRejected() {
        assertThrows(IllegalArgumentException::class.java) { parseDeck(feed(35)) }
    }
}
