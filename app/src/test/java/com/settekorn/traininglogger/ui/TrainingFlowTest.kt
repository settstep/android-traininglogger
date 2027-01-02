package com.settekorn.traininglogger.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.settekorn.traininglogger.MainActivity
import com.settekorn.traininglogger.data.Exercise
import com.settekorn.traininglogger.data.TrainingPlan
import com.settekorn.traininglogger.data.TrainingPlanExercise
import com.settekorn.traininglogger.database.DatabaseProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
// Höher als der Standard von Robolectric, damit alle Felder Platz haben.
// Bei 390 dp Breite berechnet Robolectric Dialoge mit Textfeldern endlos neu.
@Config(qualifiers = "w320dp-h800dp")
class TrainingFlowTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun click(text: String) {
        rule.waitUntilAtLeastOneExists(hasText(text), 10_000)
        rule.onNodeWithText(text).performClick()
    }

    @Test
    fun training_canBeStartedLoggedSavedAndSeenAgain() {

        runBlocking {
            val database = DatabaseProvider.getDatabase(rule.activity)
            database.exerciseDao()
                .insert(Exercise(name = "Bankdrücken", description = ""))
            val exercise = database.exerciseDao().getAll().first()
                .single { it.name == "Bankdrücken" }
            database.trainingPlanDao()
                .save(TrainingPlan(name = "Push"), listOf(TrainingPlanExercise(exerciseId = exercise.id)))
        }

        click("Training starten")
        click("Push")
        click("+ Satz")
        // Ganz ohne Werte wird kein Satz gespeichert
        click("Speichern")
        rule.onNodeWithText("Bitte Wiederholungen, Zeit oder Distanz eingeben.").assertExists()

        rule.onNodeWithText("Wiederholungen").performTextInput("8")
        rule.onNodeWithText("Gewicht in kg").performTextInput("62,5")
        rule.onNodeWithText("Minuten").performTextInput("1")
        rule.onNodeWithText("Sekunden").performTextInput("30")
        rule.onNodeWithText("Distanz in m").performTextInput("20")
        rule.onNodeWithText("Notizen").performTextInput("Enger Griff")
        click("Speichern")
        rule.waitUntilAtLeastOneExists(hasText("Satz 1: 8 Wdh. × 62,5 kg, 1:30 Min., 20 m"), 10_000)

        // Der zweite Satz übernimmt die Werte des ersten
        click("+ Satz")
        click("Speichern")
        rule.waitUntilAtLeastOneExists(hasText("Satz 2: 8 Wdh. × 62,5 kg, 1:30 Min., 20 m"), 10_000)

        click("Training speichern")
        click("Push")
        rule.waitUntilAtLeastOneExists(hasText("Beendet:", substring = true), 10_000)
        rule.onNodeWithText("Satz 2: 8 Wdh. × 62,5 kg, 1:30 Min., 20 m").assertExists()
        rule.onNodeWithText("Enger Griff").assertExists()
    }
}
