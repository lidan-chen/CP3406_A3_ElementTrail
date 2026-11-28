package com.example.elementtrail

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.elementtrail.data.ElementSource
import com.example.elementtrail.data.StudyRepository
import com.example.elementtrail.data.TrailDatabase
import com.example.elementtrail.data.Turn
import com.example.elementtrail.model.Element
import com.example.elementtrail.model.Mode
import com.example.elementtrail.model.starterDeck
import com.example.elementtrail.ui.PracticeScreen
import com.example.elementtrail.ui.SettingsScreen
import com.example.elementtrail.ui.TrailApp
import com.example.elementtrail.ui.TrailViewModel
import androidx.compose.runtime.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w390dp-h760dp")
class TrailUiTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    @Test fun choosingWrongAnswerShowsExplanationAndEnablesNextQuestion() {
        val question = Turn(
            id = 7, targetNumber = 8, answer = "Oxygen", mode = Mode.SYMBOL,
            cue = "O", prompt = "Which element has this symbol?",
            choices = listOf("Carbon", "Oxygen", "Neon", "Boron"), explanation = "O is Oxygen."
        )
        var nextId: Long? = null
        ui.setContent {
            var turn by remember { mutableStateOf(question) }
            MaterialTheme { PracticeScreen(turn, { _, choice -> turn = turn.copy(picked = choice) }, { nextId = it }) }
        }
        ui.onNodeWithText("Carbon").performScrollTo().performClick()
        ui.onNodeWithText("You chose Carbon.").assertExists()
        ui.onNodeWithText("O is Oxygen.").assertExists()
        ui.onNodeWithText("Next question").performScrollTo().performClick()
        ui.runOnIdle { assertEquals(7L, nextId) }
    }

    @Test fun phonePracticeUpdatesRealRoomProgressAndDownloadsTheFullDeck() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, TrailDatabase::class.java).build()
        val source = ElementSource { (1..36).map { Element(it, "X$it", "Test$it") } }
        val model = TrailViewModel(StudyRepository(database, source))
        try {
            ui.setContent { TrailApp(model) }
            ui.onNodeWithText("Start or resume practice").performScrollTo().performClick()
            val firstOption = starterDeck.map { hasText(it.name) }.reduce { a, b -> a or b }
            ui.waitUntil(10_000) { ui.onAllNodes(firstOption).fetchSemanticsNodes().size == 4 }
            ui.onAllNodes(firstOption)[0].performScrollTo().performClick()
            ui.waitUntil(10_000) { ui.onAllNodesWithText("Next question").fetchSemanticsNodes().isNotEmpty() }
            ui.onNodeWithText("Progress").performClick()
            val summary = hasText("out of 1", substring = true)
            ui.waitUntil(10_000) { ui.onAllNodes(summary).fetchSemanticsNodes().isNotEmpty() }
            ui.onNodeWithText("Home").performClick()
            ui.onNodeWithText("Download full deck").performScrollTo().performClick()
            ui.waitUntil(10_000) {
                ui.onAllNodesWithText("36 PubChem elements available.").fetchSemanticsNodes().isNotEmpty()
            }
        } finally {
            ui.activityRule.scenario.close()
            database.close()
        }
    }

    @Test
    @Config(sdk = [34], qualifiers = "w800dp-h900dp")
    fun tabletNavigationOpensProgressAndSystemBackReturnsHome() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, TrailDatabase::class.java).build()
        val repo = StudyRepository(database, ElementSource { error("This test is offline") })
        val model = TrailViewModel(repo)
        try {
            ui.setContent { TrailApp(model) }
            ui.onNodeWithText("Progress").performClick()
            ui.onNodeWithText("Your progress").assertIsDisplayed()
            ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
            ui.onNodeWithText("Element Trail").assertIsDisplayed()
        } finally {
            ui.activityRule.scenario.close()
            database.close()
        }
    }

    @Test fun changingModeAndCancellingDeletionPreserveUserControl() {
        var cleared = false
        ui.setContent {
            var mode by remember { mutableStateOf(Mode.SYMBOL) }
            MaterialTheme { SettingsScreen(mode, { mode = it }, { cleared = true }) }
        }
        ui.onNodeWithText("Atomic neighbours").performScrollTo().performClick().assertIsSelected()
        ui.onNodeWithText("Clear practice history").performScrollTo().performClick()
        ui.onNodeWithText("Cancel").performClick()
        ui.onNodeWithText("Clear all practice history?").assertDoesNotExist()
        ui.runOnIdle { assertFalse(cleared) }
    }
}
