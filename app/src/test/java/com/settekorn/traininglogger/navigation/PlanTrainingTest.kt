package com.settekorn.traininglogger.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.settekorn.traininglogger.data.Exercise
import com.settekorn.traininglogger.data.TrainingPlan
import com.settekorn.traininglogger.database.AppDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Starts a training from a saved plan on the home screen and finishes it. */
@RunWith(AndroidJUnit4::class)
// Same size as in TrainingFlowTest, see the reason there
@Config(qualifiers = "w320dp-h800dp")
class PlanTrainingTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun savedPlan_canBeStartedFromHomeAndLogged() {
        val database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        runBlocking {
            listOf("Bankdrücken", "Kniebeuge", "Rudern").forEach {
                database.exerciseDao().insert(Exercise(name = it, description = ""))
            }
            database.trainingPlanDao().save(TrainingPlan(name = "Ganzkörper"), listOf(3, 1))
        }
        compose.setContent { AppNavigation(database = database) }

        click("Trainingsplan starten")
        waitFor("Rudern, Bankdrücken")
        click("Ganzkörper")

        // Only the planned exercises, in plan order, before any set exists
        waitFor("Rudern")
        compose.onNodeWithText("Ganzkörper").assertIsDisplayed()
        compose.onNodeWithText("Bankdrücken").assertIsDisplayed()
        compose.onNodeWithText("Kniebeuge").assertDoesNotExist()
        compose.onNodeWithText("Training speichern").assertIsNotEnabled()

        compose.onAllNodesWithText("+ Satz")[0].performClick()
        compose.onNodeWithText("Wiederholungen").performTextInput("10")
        click("Speichern")
        waitFor("Satz 1: 10 Wdh.")

        click("Training speichern")
        waitFor("Bisherige Trainings")
        waitFor("Ganzkörper")

        val finished = runBlocking { database.trainingDao().getFinished().first().single() }
        assertEquals("Ganzkörper", finished.session.planName)
        assertEquals("Rudern", finished.sets.single().exerciseName)

        // Deleting the plan keeps the training and its plan name
        runBlocking {
            database.trainingPlanDao().delete(database.trainingPlanDao().getAll().first().single().plan)
            val session = database.trainingDao().getFinished().first().single().session
            assertNull(session.planId)
            assertEquals("Ganzkörper", session.planName)
        }
    }

    private fun waitFor(text: String) {
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun click(text: String) {
        waitFor(text)
        compose.onNodeWithText(text).performClick()
    }
}
