package com.settekorn.traininglogger.ui

import com.settekorn.traininglogger.data.TrainingSet
import com.settekorn.traininglogger.ui.screens.formatDateTime
import com.settekorn.traininglogger.ui.screens.formatSet
import com.settekorn.traininglogger.ui.screens.formatWeight
import com.settekorn.traininglogger.ui.screens.parseNumber
import com.settekorn.traininglogger.ui.screens.parseWeight
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrainingFormatTest {

    @Test
    fun parseWeight_acceptsCommaAndPoint() {
        assertEquals(62.5, parseWeight("62,5")!!, 0.0)
        assertEquals(62.5, parseWeight(" 62.5 ")!!, 0.0)
        assertNull(parseWeight(""))
        assertNull(parseWeight("-5"))
        assertNull(parseWeight("1e3"))
    }

    @Test
    fun parseNumber_rejectsInvalidValues() {
        assertEquals(12, parseNumber("12", 1..999))
        assertNull(parseNumber("0", 1..999))
        assertNull(parseNumber("8,5", 1..999))
    }

    @Test
    fun formatSet_showsOnlyEnteredValues() {

        val set = TrainingSet(
            sessionId = 1,
            exerciseId = 1,
            exerciseName = "Übung"
        )

        assertEquals(
            "8 Wdh. × 62,5 kg",
            formatSet(set.copy(repetitions = 8, weight = 62.5))
        )
        assertEquals(
            "10 kg, 45 Sek.",
            formatSet(set.copy(weight = 10.0, durationSeconds = 45))
        )
        assertEquals(
            "26:05 Min., 5,25 km",
            formatSet(set.copy(durationSeconds = 1565, distanceMeters = 5250))
        )
        assertEquals("400 m", formatSet(set.copy(distanceMeters = 400)))
    }

    @Test
    fun format_usesGermanNotation() {
        assertEquals("62,5", formatWeight(62.5))
        assertEquals("1000", formatWeight(1000.0))
        assertEquals(
            "01.01.1970, 01:00 Uhr",
            formatDateTime(0, ZoneId.of("Europe/Berlin"))
        )
    }
}
