package com.settekorn.traininglogger.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.settekorn.traininglogger.data.Exercise
import com.settekorn.traininglogger.data.ExerciseRepository
import com.settekorn.traininglogger.database.AppDatabase
import com.settekorn.traininglogger.viewmodel.ExerciseViewModel
import com.settekorn.traininglogger.viewmodel.ExerciseViewModelFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Drives the exercise screen the way a user does, with the real view model,
 * repository and an in-memory Room database behind it.
 *
 * The duplicate name check lives in the screen itself, so it is tested here.
 */
@RunWith(AndroidJUnit4::class)
class ExerciseScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private lateinit var database: AppDatabase
    private lateinit var repository: ExerciseRepository
    private val viewModelStore = ViewModelStore()

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        repository = ExerciseRepository(database.exerciseDao())
    }

    @After
    fun tearDown() {
        viewModelStore.clear()
        database.close()
    }

    // Adding

    @Test
    fun add_savesExerciseAndShowsItInTheList() {
        showScreen()
        compose.onNodeWithText(EMPTY_LIST).assertIsDisplayed()

        openAddDialog()
        enter(name = "Kniebeuge", description = "Langhantel")
        save()

        waitForText("Kniebeuge")
        compose.onNodeWithText("Langhantel").assertIsDisplayed()
        assertDialogClosed()
        assertSaved("Kniebeuge" to "Langhantel")
    }

    @Test
    fun add_trimsSpacesAroundTheName() {
        showScreen()

        openAddDialog()
        enter(name = "  Kniebeuge ")
        save()

        waitForText("Kniebeuge")
        assertSaved("Kniebeuge" to "")
    }

    @Test
    fun add_rejectsBlankName() {
        showScreen()

        openAddDialog()
        enter(name = "   ")
        save()

        compose.onNodeWithText(BLANK_NAME).assertIsDisplayed()
        assertSaved()
    }

    @Test
    fun add_cancelSavesNothing() {
        showScreen()

        openAddDialog()
        enter(name = "Kniebeuge")
        compose.onNodeWithText("Abbrechen").performClick()

        assertDialogClosed()
        assertSaved()
    }

    // Duplicate names

    @Test
    fun add_rejectsNameThatAlreadyExists() {
        showScreen("Kniebeuge" to "alt")

        openAddDialog()
        enter(name = "Kniebeuge", description = "neu")
        save()

        compose.onNodeWithText(DUPLICATE_NAME).assertIsDisplayed()
        assertSaved("Kniebeuge" to "alt")
    }

    @Test
    fun add_duplicateCheckIgnoresCaseAndSurroundingSpaces() {
        showScreen("Überzüge" to "")

        openAddDialog()
        enter(name = " üBERZÜGE ")
        save()

        compose.onNodeWithText(DUPLICATE_NAME).assertIsDisplayed()
        assertSaved("Überzüge" to "")
    }

    @Test
    fun add_canBeSavedAfterCorrectingADuplicateName() {
        showScreen("Kniebeuge" to "")

        openAddDialog()
        enter(name = "Kniebeuge")
        save()
        compose.onNodeWithText(DUPLICATE_NAME).assertIsDisplayed()

        enter(name = "Kniebeuge vorne")
        compose.onNodeWithText(DUPLICATE_NAME).assertDoesNotExist()
        save()

        waitForText("Kniebeuge vorne")
        assertSaved("Kniebeuge" to "", "Kniebeuge vorne" to "")
    }

    @Test
    fun edit_rejectsNameOfAnotherExercise() {
        showScreen("Bankdrücken" to "", "Kniebeuge" to "")

        openEditDialog(row = 1)
        enter(name = "bankdrücken")
        save()

        compose.onNodeWithText(DUPLICATE_NAME).assertIsDisplayed()
        assertSaved("Bankdrücken" to "", "Kniebeuge" to "")
    }

    @Test
    fun edit_allowsKeepingTheOwnName() {
        showScreen("Kniebeuge" to "alt")

        openEditDialog(row = 0)
        enter(name = "Kniebeuge", description = "neu")
        save()

        waitForText("neu")
        assertSaved("Kniebeuge" to "neu")
    }

    // Editing

    @Test
    fun edit_changesOnlyTheChosenExercise() {
        showScreen("Bankdrücken" to "flach", "Kniebeuge" to "tief")

        openEditDialog(row = 1)
        // The dialog starts with the values of the chosen exercise
        compose.onNode(hasSetTextAction() and hasText("Kniebeuge")).assertExists()
        compose.onNode(hasSetTextAction() and hasText("tief")).assertExists()
        enter(name = "Kreuzheben", description = "Langhantel")
        save()

        waitForText("Kreuzheben")
        assertDialogClosed()
        assertSaved("Bankdrücken" to "flach", "Kreuzheben" to "Langhantel")
    }

    // Deleting

    @Test
    fun delete_removesOnlyTheChosenExerciseAfterConfirmation() {
        showScreen("Bankdrücken" to "", "Kniebeuge" to "")

        openDeleteDialog(row = 0)
        compose.onNodeWithText(
            "Soll die Übung 'Bankdrücken' wirklich gelöscht werden?"
        ).assertIsDisplayed()
        compose.onNodeWithText("Löschen").performClick()

        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText("Bankdrücken").fetchSemanticsNodes().isEmpty()
        }
        assertSaved("Kniebeuge" to "")
    }

    @Test
    fun delete_cancelKeepsTheExercise() {
        showScreen("Kniebeuge" to "")

        openDeleteDialog(row = 0)
        compose.onNodeWithText("Abbrechen").performClick()

        compose.onNodeWithText("Übung löschen").assertDoesNotExist()
        compose.onNodeWithText("Kniebeuge").assertIsDisplayed()
        assertSaved("Kniebeuge" to "")
    }

    /** Opens the screen with the given name and description pairs already saved. */
    private fun showScreen(vararg existing: Pair<String, String>) {
        runBlocking {
            existing.forEach { (name, description) ->
                repository.insert(Exercise(name = name, description = description))
            }
        }
        val viewModel = ViewModelProvider(
            viewModelStore,
            ExerciseViewModelFactory(repository)
        )[ExerciseViewModel::class.java]

        compose.setContent { ExerciseScreen(viewModel) }
        existing.forEach { (name, _) -> waitForText(name) }
    }

    private fun openAddDialog() {
        compose.onNodeWithText("+ Neue Übung").performClick()
    }

    /** Rows are counted from 0 in the order shown, which is alphabetical. */
    private fun openEditDialog(row: Int) {
        compose.onAllNodesWithContentDescription("Bearbeiten")[row].performClick()
    }

    private fun openDeleteDialog(row: Int) {
        compose.onAllNodesWithContentDescription("Löschen")[row].performClick()
    }

    private fun enter(name: String, description: String? = null) {
        compose.onNode(hasSetTextAction() and hasText("Name"))
            .performTextReplacement(name)
        if (description != null) {
            compose.onNode(hasSetTextAction() and hasText("Beschreibung"))
                .performTextReplacement(description)
        }
    }

    private fun save() {
        compose.onNodeWithText("Speichern").performClick()
    }

    private fun waitForText(text: String) {
        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun assertDialogClosed() {
        compose.onNodeWithText("Speichern").assertDoesNotExist()
    }

    /** Checks the whole database content, in alphabetical order. */
    private fun assertSaved(vararg expected: Pair<String, String>) {
        compose.waitForIdle()
        val saved = runBlocking { repository.getAll().first() }
        assertEquals(expected.toList(), saved.map { it.name to it.description })
    }

    private companion object {
        const val TIMEOUT = 10_000L
        const val EMPTY_LIST = "Noch keine Übungen vorhanden"
        const val BLANK_NAME = "Bitte einen Namen eingeben."
        const val DUPLICATE_NAME = "Eine Übung mit diesem Namen existiert bereits."
    }
}
