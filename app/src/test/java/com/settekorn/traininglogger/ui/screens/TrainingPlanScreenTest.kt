package com.settekorn.traininglogger.ui.screens

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasParent
import androidx.compose.ui.test.hasSetTextAction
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
import com.settekorn.traininglogger.data.TrainingPlanExercise
import com.settekorn.traininglogger.data.TrainingPlanRepository
import com.settekorn.traininglogger.database.AppDatabase
import com.settekorn.traininglogger.viewmodel.PlanEditorViewModel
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
    fun add_savesExercisesInTheOrderTheyWereTapped_alsoTwice() {
        showScreen()
        click("+ Neuer Trainingsplan")
        nameField().performTextReplacement("  Ganzkörper ")
        click("+ Übung hinzufügen")
        click("Rudern")
        click("Bankdrücken")
        // "Rudern" is now also in the list behind the dialog, there as "1. Rudern"
        click("Rudern")
        compose.onNodeWithText("2× im Plan").assertIsDisplayed()
        click("Fertig")
        click("Speichern")

        waitForText("Trainingspläne")
        waitForText("Ganzkörper")
        compose.onNodeWithText("1. Rudern").assertIsDisplayed()
        compose.onNodeWithText("2. Bankdrücken").assertIsDisplayed()
        compose.onNodeWithText("3. Rudern").assertIsDisplayed()
        assertEquals(listOf("Ganzkörper" to listOf(3L, 1L, 3L)), saved())
    }

    @Test
    fun settings_areSavedAndShownAgain() {
        savePlan("Push", 1)
        showScreen()
        waitForText("Push")
        compose.onNodeWithContentDescription("Bearbeiten").performClick()
        click("1. Bankdrücken")

        enter("Sätze", "0")
        compose.onNodeWithText("Übernehmen").assertIsNotEnabled()
        enter("Sätze", "3")
        enter("Wiederholungen pro Satz", "1025")
        compose.onNodeWithText("Übernehmen").assertIsNotEnabled()
        enter("Wiederholungen pro Satz", "1024")
        enter("Zeit pro Satz in Sekunden", "45")
        enter("Aufwärmphase in Sekunden", "10")
        enter("Pause in Sekunden", "90")
        enter("Kurzer Text", "Ellenbogen eng am Körper halten")
        compose.onNodeWithContentDescription("Blau").performScrollTo().performClick()
        listOf("Countdown", "Ansage", "Ton", "Nächste Übung automatisch starten").forEach {
            compose.onNodeWithText(it).performScrollTo().performClick()
        }
        click("Übernehmen")
        click("Speichern")
        waitForText("Trainingspläne")

        val expected = TrainingPlanExercise(
            id = 1,
            planId = 1,
            exerciseId = 1,
            sets = 3,
            repetitions = 1024,
            durationSeconds = 45,
            warmUpSeconds = 10,
            restSeconds = 90,
            color = 0xFF1565C0.toInt(),
            countdown = false,
            announcement = false,
            sound = false,
            autoStartNext = false,
            shortText = "Ellenbogen eng am Körper"
        )
        assertEquals(expected, runBlocking { plans.get(1)!!.entries.single() })

        // Opening and applying again changes nothing
        compose.onNodeWithContentDescription("Bearbeiten").performClick()
        click("1. Bankdrücken")
        compose.onNodeWithText("90").assertExists()
        compose.onNodeWithContentDescription("Blau").assertIsSelected()
        click("Übernehmen")
        click("Speichern")
        waitForText("Trainingspläne")
        assertEquals(expected, runBlocking { plans.get(1)!!.entries.single() })
    }

    @Test
    fun dragging_changesTheOrder() {
        savePlan("Alt", 1, 2, 3)
        showScreen()
        waitForText("Alt")
        compose.onNodeWithContentDescription("Bearbeiten").performClick()
        waitForText("3. Rudern")

        // First entry below the second one
        drag(handle = 0, rows = 1.2f)
        waitForText("1. Kniebeuge")
        compose.onNodeWithText("2. Bankdrücken").assertIsDisplayed()

        // Last entry to the top
        drag(handle = 2, rows = -2.2f)
        waitForText("1. Rudern")
        compose.onNodeWithText("2. Kniebeuge").assertIsDisplayed()
        compose.onNodeWithText("3. Bankdrücken").assertIsDisplayed()

        nameField().performTextReplacement("Neu")
        compose.onNode(
            hasContentDescription("Entfernen") and
                hasParent(hasText("2. Kniebeuge"))
        ).performClick()
        click("Speichern")
        waitForText("Trainingspläne")
        assertEquals(listOf("Neu" to listOf(3L, 1L)), saved())
        // The remaining entries are still the same ones
        assertEquals(listOf(3L, 1L), runBlocking { plans.get(1)!!.sortedEntries.map { it.id } })
    }

    @Test
    fun dragging_atTheEdgeScrollsThroughALongPlan() {
        savePlan("Lang", 1, *LongArray(14) { 2 })
        showScreen()
        waitForText("Lang")
        compose.onNodeWithContentDescription("Bearbeiten").performClick()
        waitForText("1. Bankdrücken")

        val handle = compose.onAllNodesWithContentDescription("Verschieben", useUnmergedTree = true)[0]
        handle.performTouchInput {
            down(center)
            moveBy(Offset(0f, 2000f))
        }
        compose.waitUntil(20_000) {
            compose.onAllNodesWithText("15. Bankdrücken").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onRoot().performTouchInput { up() }
        click("Speichern")
        waitForText("Trainingspläne")
        assertEquals(List(14) { 2L } + 1L, saved().single().second)
    }

    @Test
    fun back_asksBeforeDiscardingChanges() {
        savePlan("Beine", 2)
        showScreen()
        waitForText("Beine")
        compose.onNodeWithContentDescription("Bearbeiten").performClick()
        nameField().performTextReplacement("Anders")

        compose.waitForIdle()
        compose.runOnUiThread { back() }
        click("Weiter bearbeiten")
        compose.onNodeWithText("Anders").assertIsDisplayed()

        compose.waitForIdle()
        compose.runOnUiThread { back() }
        click("Verwerfen")
        waitForText("Trainingspläne")
        assertEquals(listOf("Beine" to listOf(2L)), saved())
    }

    @Test
    fun add_rejectsBlankAndDuplicateNames() {
        savePlan("Beine", 2)
        showScreen()
        waitForText("Beine")
        click("+ Neuer Trainingsplan")

        click("Speichern")
        compose.onNodeWithText("Bitte einen Namen eingeben.").assertIsDisplayed()

        nameField().performTextReplacement("beine ")
        click("Speichern")
        waitForText("Ein Trainingsplan mit diesem Namen existiert bereits.")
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

    private lateinit var back: () -> Unit

    private fun showScreen() {
        val viewModel = TrainingPlanViewModel(plans, exercises)
        compose.setContent {
            val dispatcher = LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
            back = dispatcher::onBackPressed
            var editor by remember { mutableStateOf<PlanEditorViewModel?>(null) }
            editor?.let {
                PlanEditorScreen(it, onClose = { editor = null })
            } ?: TrainingPlanScreen(
                viewModel,
                onNewPlanClick = { editor = PlanEditorViewModel(0, plans, exercises) },
                onEditPlanClick = { plan -> editor = PlanEditorViewModel(plan.id, plans, exercises) }
            )
        }
        compose.waitUntil(5_000) {
            compose.waitForIdle()
            viewModel.exercises.value.size == 3
        }
    }

    private fun nameField() = run {
        waitForText("Name")
        compose.onNode(hasSetTextAction())
    }

    private fun enter(label: String, text: String) {
        compose.onNode(hasSetTextAction() and hasText(label)).performScrollTo()
            .performTextReplacement(text)
    }

    private fun drag(handle: Int, rows: Float) {
        val handles = compose.onAllNodesWithContentDescription("Verschieben", useUnmergedTree = true)
        val rowHeight = handles[1].getBoundsInRoot().top - handles[0].getBoundsInRoot().top
        handles[handle].performTouchInput {
            val distance = rowHeight.toPx() * rows
            down(center)
            repeat(20) { moveBy(Offset(0f, distance / 20)) }
        }
        compose.onRoot().performTouchInput { up() }
    }

    private fun click(text: String) {
        waitForText(text)
        compose.onNodeWithText(text).performClick()
    }

    private fun savePlan(name: String, vararg exerciseIds: Long) = runBlocking {
        plans.save(
            TrainingPlan(name = name),
            exerciseIds.map { TrainingPlanExercise(exerciseId = it) }
        )
    }

    private fun saved() = runBlocking {
        plans.getAll().first().map { item ->
            item.plan.name to item.sortedEntries.map { it.exerciseId }
        }
    }

    private fun waitForText(text: String) {
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
