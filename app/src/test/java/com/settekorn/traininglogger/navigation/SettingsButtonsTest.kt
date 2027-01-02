package com.settekorn.traininglogger.navigation

import android.net.Uri
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.core.app.ActivityOptionsCompat
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.settekorn.traininglogger.data.Exercise
import com.settekorn.traininglogger.data.TrainingPlan
import com.settekorn.traininglogger.data.TrainingPlanExercise
import com.settekorn.traininglogger.data.TrainingSet
import com.settekorn.traininglogger.database.AppDatabase
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.shadows.ShadowToast

/** Presses the two settings buttons in the whole app, from the home screen on. */
@RunWith(AndroidJUnit4::class)
class SettingsButtonsTest {

    @get:Rule
    val compose = createComposeRule()

    @get:Rule
    val folder = TemporaryFolder()

    private var suggestedName: Any? = null
    private var chosenFile: Uri? = null

    // Stands in for the system file picker
    private val picker = object : ActivityResultRegistry() {
        override fun <I, O> onLaunch(
            requestCode: Int,
            contract: ActivityResultContract<I, O>,
            input: I,
            options: ActivityOptionsCompat?
        ) {
            suggestedName = input
            dispatchResult(requestCode, chosenFile)
        }
    }

    @Test
    fun settingsButtons_openPlansAndWriteTheExport() {
        val database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        runBlocking {
            database.exerciseDao().insert(Exercise(name = "Kniebeuge", description = "Tief \"ATG\""))
            database.exerciseDao().insert(Exercise(name = "Rudern", description = ""))
            database.trainingPlanDao().save(
                TrainingPlan(name = "Ganzkörper"),
                listOf(
                    TrainingPlanExercise(exerciseId = 2, sets = 3, repetitions = 10, restSeconds = 60, shortText = "Eng"),
                    TrainingPlanExercise(exerciseId = 1, durationSeconds = 30, warmUpSeconds = 5, sound = false)
                )
            )

            val trainings = database.trainingDao()
            trainings.startIfNoneActive(0)
            trainings.insertSet(TrainingSet(sessionId = 1, exerciseId = 1, exerciseName = "Kniebeuge", repetitions = 8, weight = 62.5, planEntryId = 2))
            trainings.insertSet(TrainingSet(sessionId = 1, exerciseId = null, exerciseName = "Gelöscht", repetitions = null, weight = null, durationSeconds = 90, distanceMeters = 400, notes = "locker"))
            trainings.finish(1, 60_000)
            trainings.startIfNoneActive(120_000)
        }
        // An older, longer file must be replaced completely
        val file = folder.newFile().apply { writeText("x".repeat(100_000)) }

        compose.setContent {
            CompositionLocalProvider(
                LocalActivityResultRegistryOwner provides object : ActivityResultRegistryOwner {
                    override val activityResultRegistry = picker
                }
            ) {
                AppNavigation(database = database)
            }
        }
        compose.onNodeWithText("Einstellungen").performClick()

        // Cancelling the picker does nothing
        compose.onNodeWithText("Daten exportieren").performClick()
        compose.waitForIdle()
        assertEquals(0, ShadowToast.shownToastCount())

        chosenFile = Uri.fromFile(file)
        compose.onNodeWithText("Daten exportieren").performClick()
        compose.waitUntil(5_000) {
            compose.waitForIdle()
            ShadowToast.getTextOfLatestToast() == "Daten exportiert"
        }
        assertTrue(
            suggestedName.toString()
                .matches(Regex("""traininglogger-export-\d{4}-\d\d-\d\d\.json"""))
        )

        val json = JSONObject(file.readText())
        assertEquals(2, json.getInt("formatVersion"))
        val exercises = json.getJSONArray("exercises")
        assertEquals(2, exercises.length())
        assertEquals("Tief \"ATG\"", exercises.getJSONObject(0).getString("description"))
        val plan = json.getJSONArray("trainingPlans").getJSONObject(0)
        assertEquals("Ganzkörper", plan.getString("name"))
        val planned = plan.getJSONArray("exercises")
        assertEquals(2, planned.length())
        planned.getJSONObject(0).let {
            assertEquals(2, it.getInt("exerciseId"))
            assertEquals(3, it.getInt("sets"))
            assertEquals(10, it.getInt("repetitions"))
            assertEquals(60, it.getInt("restSeconds"))
            assertEquals("Eng", it.getString("shortText"))
            assertEquals("#2E7D32", it.getString("color"))
            assertTrue(it.getBoolean("sound"))
        }
        planned.getJSONObject(1).let {
            assertEquals(1, it.getInt("exerciseId"))
            assertEquals(2, it.getInt("planEntryId"))
            assertEquals(30, it.getInt("durationSeconds"))
            assertEquals(5, it.getInt("warmUpSeconds"))
            assertEquals(false, it.getBoolean("sound"))
        }

        val sessions = json.getJSONArray("trainingSessions")
        assertEquals(2, sessions.length())
        assertEquals("1970-01-01T00:01:00Z", sessions.getJSONObject(0).getString("finishedAt"))
        assertTrue(sessions.getJSONObject(1).isNull("finishedAt"))
        val sets = sessions.getJSONObject(0).getJSONArray("sets")
        assertEquals(62.5, sets.getJSONObject(0).getDouble("weightKg"), 0.0)
        assertEquals(2, sets.getJSONObject(0).getInt("planEntryId"))
        assertTrue(sets.getJSONObject(1).isNull("planEntryId"))
        assertEquals("Gelöscht", sets.getJSONObject(1).getString("exerciseName"))
        assertTrue(sets.getJSONObject(1).isNull("exerciseId"))
        assertTrue(sets.getJSONObject(1).isNull("weightKg"))
        assertTrue(sets.getJSONObject(1).isNull("repetitions"))
        assertEquals(90, sets.getJSONObject(1).getInt("durationSeconds"))
        assertEquals(400, sets.getJSONObject(1).getInt("distanceMeters"))
        assertEquals("locker", sets.getJSONObject(1).getString("notes"))
        assertTrue(sets.getJSONObject(0).isNull("notes"))

        compose.onNodeWithText("Trainingspläne verwalten").performClick()
        compose.onNodeWithText("+ Neuer Trainingsplan").assertIsDisplayed()
    }
}
