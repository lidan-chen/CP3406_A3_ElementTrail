package com.example.elementtrail

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.elementtrail.data.*
import com.example.elementtrail.model.*
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StudyRepositoryTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()
    private lateinit var db: TrailDatabase
    private val offline = ElementSource { throw IOException("offline") }
    private val name = "practice-test.db"

    @Before fun open() {
        db = Room.databaseBuilder(context, TrailDatabase::class.java, name).build()
    }
    @After fun close() {
        db.close()
        context.deleteDatabase(name)
    }

    @Test fun duplicateAnswerAndNextTapsDoNotChangeTheFirstResult() = runBlocking {
        val repo = StudyRepository(db, offline)
        repo.ensureTurn()
        val first = requireNotNull(db.dao().latestTurn())
        val wrong = first.choices.first { it != first.answer }
        repo.answer(first.id, "unknown option")
        assertEquals(Totals(0, 0), repo.totals.first())
        repo.answer(first.id, wrong)
        repo.answer(first.id, first.answer)
        assertEquals(Totals(1, 0), repo.totals.first())
        assertEquals(first.answer, repo.review.first().single().answer)
        repo.setMode(Mode.NEIGHBOUR)
        repo.advance(first.id)
        val second = requireNotNull(db.dao().latestTurn())
        repo.advance(first.id)
        assertEquals(second.id, db.dao().latestTurn()?.id)
        assertEquals(Mode.NEIGHBOUR, second.mode)
        repo.answer(second.id, second.answer)
        assertEquals("50%", repo.totals.first().accuracy)
    }

    @Test fun historyAndDeckSurviveReopenAndOfflineRefresh() = runBlocking {
        val full = (1..36).map { Element(it, "X$it", "Test$it") }
        val online = StudyRepository(db, ElementSource { full })
        online.refresh()
        online.setMode(Mode.NEIGHBOUR)
        online.ensureTurn()
        val q = requireNotNull(db.dao().latestTurn())
        online.answer(q.id, q.answer)
        db.close()
        open()
        val reopened = StudyRepository(db, offline)
        try {
            reopened.refresh()
            fail("The offline source should fail")
        } catch (_: IOException) {
            assertEquals(36, reopened.deckSize.first())
        }
        assertEquals(q.choices, db.dao().latestTurn()?.choices)
        assertEquals(Totals(1, 1), reopened.totals.first())
        reopened.clearHistory()
        assertEquals(Totals(0, 0), reopened.totals.first())
        assertEquals(Mode.NEIGHBOUR, reopened.mode.first())
        assertEquals(36, reopened.deckSize.first())
    }
}
