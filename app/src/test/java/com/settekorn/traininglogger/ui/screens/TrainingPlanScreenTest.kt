package com.settekorn.traininglogger.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.settekorn.traininglogger.data.Exercise
import com.settekorn.traininglogger.data.ExerciseRepository
import com.settekorn.traininglogger.data.TrainingPlan
import com.settekorn.traininglogger.data.TrainingPlanRepository
import com.settekorn.traininglogger.database.AppDatabase
import com.settekorn.traininglogger.viewmodel.TrainingPlanViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Drives the plan screen with the real view model and an in-memory database. */
@RunWith(AndroidJUnit4::class)
class TrainingPlanScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private lateinit var database: AppDatabase
    private lateinit var plans: TrainingPlanRepository
    private lateinit var exercises: ExerciseRepository

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        plans = TrainingPlanRepository(database.trainingPlanDao())
        exercises = ExerciseRepository(database.exerciseDao())
        runBlocking {
            // ids 1 to 3
            listOf("Bankdrücken", "Kniebeuge", "Rudern").forEach {
                exercises.insert(Exercise(name = it, description = ""))
            }
        }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun add_savesExercisesInTheOrderTheyWereTapped() {
        showScreen()
        compose.onNodeWithText("+ Neuer Trainingsplan").performClick()
        nameField().performTextReplacement("  Ganzkörper ")
        tapExercise("Rudern")
        tapExercise("Bankdrücken")
        compose.onNodeWithText("Speichern").performClick()

        waitForText("Ganzkörper")
        compose.onNodeWithText("1. Rudern").assertIsDisplayed()
        compose.onNodeWithText("2. Bankdrücken").assertIsDisplayed()
        assertEquals(listOf("Ganzkörper" to listOf(3L, 1L)), saved())
    }

    @Test
    fun edit_changesNameAndExercisesOfTheSamePlan() {
        savePlan("Alt", 1, 2)
        showScreen()
        waitForText("Alt")
        compose.onNodeWithContentDescription("Bearbeiten").performClick()
        nameField().performTextReplacement("Neu")
        tapExercise("1. Bankdrücken")
        tapExercise("Rudern")
        compose.onNodeWithText("Speichern").performClick()

        waitForText("Neu")
        assertEquals(listOf("Neu" to listOf(2L, 3L)), saved())
    }

    @Test
    fun add_rejectsBlankAndDuplicateNames() {
        savePlan("Beine", 2)
        showScreen()
        waitForText("Beine")
        compose.onNodeWithText("+ Neuer Trainingsplan").performClick()

        compose.onNodeWithText("Speichern").performClick()
        compose.onNodeWithText("Bitte einen Namen eingeben.").assertIsDisplayed()

        nameField().performTextReplacement("beine ")
        compose.onNodeWithText("Speichern").performClick()
        compose.onNodeWithText("Ein Trainingsplan mit diesem Namen existiert bereits.")
            .assertIsDisplayed()
        assertEquals(1, saved().size)
    }

    @Test
    fun delete_removesThePlanButKeepsTheExercises() {
        savePlan("Beine", 2)
        showScreen()
        waitForText("Beine")
        compose.onNodeWithContentDescription("Löschen").performClick()
        compose.onNodeWithText("Löschen").performClick()

        waitForText("Noch keine Trainingspläne vorhanden")
        assertEquals(3, runBlocking { exercises.getAll().first() }.size)
    }

    @Test
    fun deletingAnExercise_removesItFromThePlanOnly() {
        savePlan("Ganzkörper", 1, 2, 3)
        runBlocking {
            exercises.delete(exercises.getAll().first().first { it.id == 2L })
        }
        assertEquals(listOf("Ganzkörper" to listOf(1L, 3L)), saved())
    }

    private fun showScreen() {
        val viewModel = TrainingPlanViewModel(plans, exercises)
        compose.setContent { TrainingPlanScreen(viewModel) }
        compose.waitUntil(5_000) {
            compose.waitForIdle()
            viewModel.exercises.value.size == 3
        }
    }

    private fun nameField() = compose.onNode(hasSetTextAction())

    private fun tapExercise(text: String) {
        compose.onNode(isToggleable() and hasText(text)).performClick()
    }

    private fun savePlan(name: String, vararg exerciseIds: Long) = runBlocking {
        plans.save(TrainingPlan(name = name), exerciseIds.toList())
    }

    private fun saved() = runBlocking {
        plans.getAll().first().map { it.plan.name to it.exerciseIds }
    }

    private fun waitForText(text: String) {
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
